package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface SafariDao {

    @Query("SELECT * FROM explorer_profiles ORDER BY createdAt ASC")
    fun observeProfiles(): Flow<List<ExplorerProfile>>

    @Query("SELECT * FROM explorer_profiles WHERE id = :profileId LIMIT 1")
    fun observeProfile(profileId: Long): Flow<ExplorerProfile?>

    @Query("SELECT * FROM explorer_profiles WHERE id = :profileId LIMIT 1")
    suspend fun getProfileById(profileId: Long): ExplorerProfile?

    @Query("SELECT COUNT(*) FROM explorer_profiles")
    suspend fun getProfileCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertProfile(profile: ExplorerProfile): Long

    @Update
    suspend fun updateProfile(profile: ExplorerProfile)

    @Query("DELETE FROM explorer_profiles WHERE id = :profileId")
    suspend fun deleteProfile(profileId: Long)

    @Query("SELECT * FROM game_progress WHERE profileId = :profileId")
    fun observeGameProgress(profileId: Long): Flow<List<GameProgress>>

    @Query("SELECT * FROM game_progress WHERE profileId = :profileId")
    suspend fun getGameProgressList(profileId: Long): List<GameProgress>

    @Query(
        "SELECT * FROM game_progress WHERE profileId = :profileId AND gameKey = :gameKey AND gradeLevel = :gradeLevel LIMIT 1"
    )
    suspend fun getProgressForGame(
        profileId: Long,
        gameKey: String,
        gradeLevel: Int
    ): GameProgress?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: GameProgress)

    @Query("SELECT * FROM unlocked_stickers WHERE profileId = :profileId ORDER BY unlockedAt ASC")
    fun observeUnlockedStickers(profileId: Long): Flow<List<UnlockedSticker>>

    @Query("SELECT stickerKey FROM unlocked_stickers WHERE profileId = :profileId")
    suspend fun getUnlockedStickerKeys(profileId: Long): List<String>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSticker(sticker: UnlockedSticker)
}
