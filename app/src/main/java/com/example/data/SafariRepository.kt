package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class RoundSaveOutcome(
    val starsEarned: Int,
    val newlyUnlockedStickers: List<SafariStickerSpec>
)

class SafariRepository(
    private val dao: SafariDao,
    context: Context
) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences("safari_prefs", Context.MODE_PRIVATE)

    private val _activeProfileId = MutableStateFlow(prefs.getLong(KEY_ACTIVE_PROFILE_ID, -1L))
    val activeProfileId: StateFlow<Long> = _activeProfileId.asStateFlow()

    private val _appLanguage = MutableStateFlow(AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, AppLanguage.ENGLISH.code)))
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    val isMutedInitially: Boolean
        get() = prefs.getBoolean(KEY_MUTED, false)

    fun setMutedPreference(muted: Boolean) {
        prefs.edit().putBoolean(KEY_MUTED, muted).apply()
    }

    fun setLanguage(language: AppLanguage) {
        _appLanguage.value = language
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun observeProfiles(): Flow<List<ExplorerProfile>> = dao.observeProfiles()

    fun observeProfile(profileId: Long): Flow<ExplorerProfile?> = dao.observeProfile(profileId)

    fun observeGameProgress(profileId: Long): Flow<List<GameProgress>> =
        dao.observeGameProgress(profileId)

    fun observeUnlockedStickers(profileId: Long): Flow<List<UnlockedSticker>> =
        dao.observeUnlockedStickers(profileId)

    suspend fun ensureDefaultProfile(): Long {
        val existingId = _activeProfileId.value
        if (existingId > 0 && dao.getProfileById(existingId) != null) {
            return existingId
        }
        val count = dao.getProfileCount()
        if (count == 0) {
            return createProfile(
                name = "Aarav Yadav",
                buddy = AnimalBuddy.AARAV,
                gradeLevel = GradeLevel.BRIDGE_TO_CLASS_2
            )
        }
        return existingId
    }

    suspend fun createProfile(
        name: String,
        buddy: AnimalBuddy,
        gradeLevel: GradeLevel
    ): Long {
        val cleanName = name.trim().ifBlank { "Aarav Yadav" }.take(22)
        val id = dao.insertProfile(
            ExplorerProfile(
                name = cleanName,
                buddyKey = buddy.key,
                gradeLevel = gradeLevel.number,
                totalStars = 0
            )
        )
        dao.insertSticker(UnlockedSticker(profileId = id, stickerKey = "welcome_scout"))
        selectProfile(id)
        return id
    }

    fun selectProfile(profileId: Long) {
        _activeProfileId.value = profileId
        prefs.edit().putLong(KEY_ACTIVE_PROFILE_ID, profileId).apply()
    }

    suspend fun updateGradeLevel(profileId: Long, gradeLevel: GradeLevel) {
        val current = dao.getProfileById(profileId) ?: return
        dao.updateProfile(current.copy(gradeLevel = gradeLevel.number))
    }

    suspend fun deleteProfile(profileId: Long, fallbackId: Long?) {
        dao.deleteProfile(profileId)
        if (_activeProfileId.value == profileId) {
            val nextId = fallbackId ?: -1L
            _activeProfileId.value = nextId
            prefs.edit().putLong(KEY_ACTIVE_PROFILE_ID, nextId).apply()
        }
    }

    suspend fun recordRoundResult(
        profileId: Long,
        gameId: GameId,
        gradeLevel: GradeLevel,
        correctCount: Int,
        totalQuestions: Int
    ): RoundSaveOutcome {
        val starsEarned = when {
            correctCount >= totalQuestions -> 3
            correctCount >= (totalQuestions * 3) / 4 -> 2
            else -> 1
        }
        val existing = dao.getProgressForGame(profileId, gameId.key, gradeLevel.number)
        val updatedProgress = if (existing == null) {
            GameProgress(
                profileId = profileId,
                gameKey = gameId.key,
                gradeLevel = gradeLevel.number,
                roundsPlayed = 1,
                bestStars = starsEarned,
                totalCorrect = correctCount,
                lastPlayedAt = System.currentTimeMillis()
            )
        } else {
            existing.copy(
                roundsPlayed = existing.roundsPlayed + 1,
                bestStars = maxOf(existing.bestStars, starsEarned),
                totalCorrect = existing.totalCorrect + correctCount,
                lastPlayedAt = System.currentTimeMillis()
            )
        }
        dao.upsertProgress(updatedProgress)

        val profile = dao.getProfileById(profileId)
        val updatedTotalStars = (profile?.totalStars ?: 0) + starsEarned
        if (profile != null) {
            dao.updateProfile(profile.copy(totalStars = updatedTotalStars))
        }

        val unlocked = evaluateAndUnlockStickers(
            profileId = profileId,
            gameId = gameId,
            gradeLevel = gradeLevel,
            starsEarned = starsEarned,
            totalStars = updatedTotalStars
        )
        return RoundSaveOutcome(starsEarned = starsEarned, newlyUnlockedStickers = unlocked)
    }

    private suspend fun evaluateAndUnlockStickers(
        profileId: Long,
        gameId: GameId,
        gradeLevel: GradeLevel,
        starsEarned: Int,
        totalStars: Int
    ): List<SafariStickerSpec> {
        val alreadyUnlocked = dao.getUnlockedStickerKeys(profileId).toSet()
        val progressList = dao.getGameProgressList(profileId)
        val candidates = mutableListOf<String>()

        candidates += "welcome_scout"
        candidates += "first_star"
        candidates += "bilingual_star"

        when (gameId) {
            GameId.MANGO_MATH -> candidates += "mango_picker"
            GameId.MULTIPLY_SAFARI -> candidates += "times_tiger"
            GameId.RIVER_HOP -> candidates += "river_jumper"
            GameId.PARROT_PHONICS -> candidates += "parrot_speller"
            GameId.MONKEY_SENTENCES -> candidates += "vine_storyteller"
        }

        if (starsEarned == 3) candidates += "perfect_round"
        if (totalStars >= 5) candidates += "star_collector_5"
        if (totalStars >= 15) candidates += "star_collector_15"
        if (totalStars >= 30) candidates += "star_collector_30"
        if (gradeLevel == GradeLevel.CLASS_2 || gradeLevel == GradeLevel.BRIDGE_TO_CLASS_2) {
            candidates += "class2_scholar"
        }

        val playedGames = progressList.map { it.gameKey }.toSet()
        if (playedGames.containsAll(GameId.entries.map { it.key })) {
            candidates += "all_rounder"
        }

        val bestStarsByGame = progressList.groupBy { it.gameKey }
            .mapValues { entry -> entry.value.maxOfOrNull { it.bestStars } ?: 0 }
        if ((bestStarsByGame[GameId.MANGO_MATH.key] ?: 0) >= 3 &&
            (bestStarsByGame[GameId.MULTIPLY_SAFARI.key] ?: 0) >= 3
        ) {
            candidates += "math_whiz"
        }
        if ((bestStarsByGame[GameId.PARROT_PHONICS.key] ?: 0) >= 3 &&
            (bestStarsByGame[GameId.MONKEY_SENTENCES.key] ?: 0) >= 3
        ) {
            candidates += "word_wizard"
        }

        val totalRounds = progressList.sumOf { it.roundsPlayed }
        if (totalRounds >= 5) candidates += "kind_heart"

        val totalCorrect = progressList.sumOf { it.totalCorrect }
        if (totalCorrect >= 50) candidates += "rocket_learner"

        val newlyUnlocked = mutableListOf<SafariStickerSpec>()
        for (key in candidates.distinct()) {
            if (key !in alreadyUnlocked) {
                dao.insertSticker(UnlockedSticker(profileId = profileId, stickerKey = key))
                StickerCatalog.byKey(key)?.let { newlyUnlocked += it }
            }
        }
        return newlyUnlocked
    }

    companion object {
        private const val KEY_ACTIVE_PROFILE_ID = "active_profile_id"
        private const val KEY_MUTED = "sound_muted"
        private const val KEY_LANGUAGE = "app_language"
    }
}
