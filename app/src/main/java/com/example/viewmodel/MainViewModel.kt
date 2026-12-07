package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioController
import com.example.curriculum.AppStrings
import com.example.data.AnimalBuddy
import com.example.data.AppLanguage
import com.example.data.ExplorerProfile
import com.example.data.GameId
import com.example.data.GameProgress
import com.example.data.GradeLevel
import com.example.data.SafariRepository
import com.example.data.SubjectArea
import com.example.data.UnlockedSticker
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface AppDestination {
    data object Hub : AppDestination
    data class PlayingGame(val gameId: GameId) : AppDestination
    data object DoodlePad : AppDestination
    data object StickerAlbum : AppDestination
    data object ProfileManager : AppDestination
}

enum class SubjectFilter {
    ALL,
    MATH,
    LANGUAGE_ARTS
}

data class MainUiState(
    val isLoaded: Boolean = false,
    val profiles: List<ExplorerProfile> = emptyList(),
    val activeProfile: ExplorerProfile? = null,
    val progressByGame: Map<String, GameProgress> = emptyMap(),
    val unlockedStickers: List<UnlockedSticker> = emptyList(),
    val selectedFilter: SubjectFilter = SubjectFilter.ALL,
    val language: AppLanguage = AppLanguage.ENGLISH,
    val isMuted: Boolean = false,
    val destination: AppDestination = AppDestination.Hub
) {
    val activeGrade: GradeLevel
        get() = GradeLevel.fromInt(activeProfile?.gradeLevel ?: GradeLevel.BRIDGE_TO_CLASS_2.number)

    val filteredGames: List<GameId>
        get() = when (selectedFilter) {
            SubjectFilter.ALL -> GameId.entries
            SubjectFilter.MATH -> GameId.entries.filter { it.subject == SubjectArea.MATH }
            SubjectFilter.LANGUAGE_ARTS -> GameId.entries.filter { it.subject == SubjectArea.LANGUAGE_ARTS }
        }
}

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModel(
    private val repository: SafariRepository,
    private val audio: AudioController
) : ViewModel() {

    private val selectedFilter = MutableStateFlow(SubjectFilter.ALL)
    private val destination = MutableStateFlow<AppDestination>(AppDestination.Hub)
    private val isInitialized = MutableStateFlow(false)

    private val activeProfileFlow = repository.activeProfileId.flatMapLatest { id ->
        if (id > 0L) repository.observeProfile(id) else flowOf(null)
    }

    private val progressFlow = repository.activeProfileId.flatMapLatest { id ->
        if (id > 0L) repository.observeGameProgress(id) else flowOf(emptyList())
    }

    private val stickersFlow = repository.activeProfileId.flatMapLatest { id ->
        if (id > 0L) repository.observeUnlockedStickers(id) else flowOf(emptyList())
    }

    val uiState: StateFlow<MainUiState> = combine(
        isInitialized,
        repository.observeProfiles(),
        activeProfileFlow,
        progressFlow,
        stickersFlow,
        selectedFilter,
        repository.appLanguage,
        audio.isMuted,
        destination
    ) { values ->
        val loaded = values[0] as Boolean
        @Suppress("UNCHECKED_CAST")
        val profiles = values[1] as List<ExplorerProfile>
        val activeProfile = values[2] as ExplorerProfile?
        @Suppress("UNCHECKED_CAST")
        val progress = values[3] as List<GameProgress>
        @Suppress("UNCHECKED_CAST")
        val stickers = values[4] as List<UnlockedSticker>
        val filter = values[5] as SubjectFilter
        val lang = values[6] as AppLanguage
        val muted = values[7] as Boolean
        val dest = values[8] as AppDestination

        val currentGrade = GradeLevel.fromInt(activeProfile?.gradeLevel ?: GradeLevel.BRIDGE_TO_CLASS_2.number)
        val progressMap = progress
            .filter { it.gradeLevel == currentGrade.number }
            .associateBy { it.gameKey }

        MainUiState(
            isLoaded = loaded,
            profiles = profiles,
            activeProfile = activeProfile ?: profiles.firstOrNull(),
            progressByGame = progressMap,
            unlockedStickers = stickers,
            selectedFilter = filter,
            language = lang,
            isMuted = muted,
            destination = dest
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MainUiState()
    )

    init {
        viewModelScope.launch {
            repository.ensureDefaultProfile()
            isInitialized.value = true
        }
    }

    fun selectFilter(filter: SubjectFilter) {
        audio.playTapPop()
        selectedFilter.value = filter
    }

    fun toggleLanguage() {
        val next = if (uiState.value.language == AppLanguage.ENGLISH) {
            AppLanguage.NEPALI
        } else {
            AppLanguage.ENGLISH
        }
        setLanguage(next)
    }

    fun setLanguage(language: AppLanguage) {
        audio.playTapPop()
        repository.setLanguage(language)
        audio.setLanguage(language)
        val msg = if (language == AppLanguage.NEPALI) {
            "नेपाली भाषा छानियो!"
        } else {
            "English language selected!"
        }
        audio.speak(msg)
    }

    fun toggleMute() {
        val nextMuted = !audio.isMuted.value
        audio.setMuted(nextMuted)
        repository.setMutedPreference(nextMuted)
        if (!nextMuted) {
            audio.playTapPop()
            val msg = if (uiState.value.language == AppLanguage.NEPALI) "आवाज खुल्यो!" else "Sound is on!"
            audio.speak(msg)
        }
    }

    fun setGradeLevel(gradeLevel: GradeLevel) {
        val profile = uiState.value.activeProfile ?: return
        if (profile.gradeLevel == gradeLevel.number) return
        audio.playTapPop()
        viewModelScope.launch {
            repository.updateGradeLevel(profile.id, gradeLevel)
            val label = AppStrings.gradeLabel(gradeLevel, uiState.value.language)
            val msg = if (uiState.value.language == AppLanguage.NEPALI) {
                "$label को खेल तयार छ!"
            } else {
                "$label adventure ready!"
            }
            audio.speak(msg)
        }
    }

    fun openGame(gameId: GameId) {
        audio.playTapPop()
        destination.value = AppDestination.PlayingGame(gameId)
    }

    fun openStickerAlbum() {
        audio.playTapPop()
        destination.value = AppDestination.StickerAlbum
    }

    fun openDoodlePad() {
        audio.playTapPop()
        destination.value = AppDestination.DoodlePad
    }

    fun openProfileManager() {
        audio.playTapPop()
        destination.value = AppDestination.ProfileManager
    }

    fun navigateToHub() {
        audio.stopSpeaking()
        destination.value = AppDestination.Hub
    }

    fun switchProfile(profileId: Long) {
        audio.playTapPop()
        repository.selectProfile(profileId)
        destination.value = AppDestination.Hub
    }

    fun createProfile(name: String, buddy: AnimalBuddy, gradeLevel: GradeLevel) {
        audio.playCorrectChime()
        viewModelScope.launch {
            repository.createProfile(name, buddy, gradeLevel)
            val clean = name.trim().ifBlank { "Aarav Yadav" }
            val msg = if (uiState.value.language == AppLanguage.NEPALI) {
                "स्वागत छ, $clean!"
            } else {
                "Welcome, $clean!"
            }
            audio.speak(msg)
            destination.value = AppDestination.Hub
        }
    }

    fun deleteProfile(profileId: Long) {
        val all = uiState.value.profiles
        if (all.size <= 1) return
        val fallback = all.firstOrNull { it.id != profileId }?.id
        audio.playTapPop()
        viewModelScope.launch {
            repository.deleteProfile(profileId, fallback)
        }
    }

    fun speakGreeting() {
        val profile = uiState.value.activeProfile ?: return
        val lang = uiState.value.language
        val msg = if (lang == AppLanguage.NEPALI) {
            "नमस्ते ${profile.name}! कक्षा २ पुग्न दुई महिना बाँकी छ, आज रमाइलो खेल खेलौँ!"
        } else {
            "Hi ${profile.name}! Only 2 months until Class 2! Let's play and learn together!"
        }
        audio.speak(msg)
    }

    class Factory(
        private val repository: SafariRepository,
        private val audio: AudioController
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return MainViewModel(repository, audio) as T
        }
    }
}
