package com.example.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

enum class AppLanguage(val code: String, val displayName: String, val shortLabel: String) {
    ENGLISH("en", "English", "EN"),
    NEPALI("ne", "नेपाली", "ने");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == NEPALI.code) NEPALI else ENGLISH
    }
}

enum class GradeLevel(val number: Int, val label: String, val ageTag: String) {
    CLASS_1(1, "Class 1", "Class 1"),
    BRIDGE_TO_CLASS_2(3, "Class 2 Prep", "2 Mo to Class 2"),
    CLASS_2(2, "Class 2", "Class 2");

    companion object {
        fun fromInt(value: Int): GradeLevel = when (value) {
            2 -> CLASS_2
            3 -> BRIDGE_TO_CLASS_2
            else -> CLASS_1
        }
    }
}

enum class AnimalBuddy(
    val key: String,
    val displayName: String,
    val displayNameNe: String,
    val cheerLine: String,
    val cheerLineNe: String
) {
    AARAV(
        key = "aarav",
        displayName = "Aarav Hero",
        displayNameNe = "आरव हिरो",
        cheerLine = "Superstar Aarav!",
        cheerLineNe = "सुपरस्टार आरव!"
    ),
    LION(
        key = "lion",
        displayName = "Leo Lion",
        displayNameNe = "लियो सिंह",
        cheerLine = "Roar-some thinking!",
        cheerLineNe = "सिंह जस्तै साहसी दिमाग!"
    ),
    ELEPHANT(
        key = "elephant",
        displayName = "Pippa Elephant",
        displayNameNe = "पिप्पा हात्ती",
        cheerLine = "Trumpet cheers for you!",
        cheerLineNe = "हात्तीको ताली तिम्रो लागि!"
    ),
    TOUCAN(
        key = "toucan",
        displayName = "Tiki Toucan",
        displayNameNe = "टिकी चरा",
        cheerLine = "Wing-tastic work!",
        cheerLineNe = "चरा जस्तै चनाखो उत्तर!"
    );

    fun localizedName(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) displayNameNe else displayName

    fun localizedCheer(lang: AppLanguage): String =
        if (lang == AppLanguage.NEPALI) cheerLineNe else cheerLine

    companion object {
        fun fromKey(key: String): AnimalBuddy =
            entries.firstOrNull { it.key == key } ?: AARAV
    }
}

enum class SubjectArea(val label: String) {
    MATH("Math"),
    LANGUAGE_ARTS("Language Arts")
}

enum class GameId(
    val key: String,
    val title: String,
    val subject: SubjectArea
) {
    MANGO_MATH(
        key = "mango_math",
        title = "Mango Tree Math",
        subject = SubjectArea.MATH
    ),
    MULTIPLY_SAFARI(
        key = "multiply_safari",
        title = "Jungle Multiplication",
        subject = SubjectArea.MATH
    ),
    RIVER_HOP(
        key = "river_hop",
        title = "River Hop Math",
        subject = SubjectArea.MATH
    ),
    PARROT_PHONICS(
        key = "parrot_phonics",
        title = "Parrot Word Nest",
        subject = SubjectArea.LANGUAGE_ARTS
    ),
    MONKEY_SENTENCES(
        key = "monkey_sentences",
        title = "Monkey Vine Sentences",
        subject = SubjectArea.LANGUAGE_ARTS
    );

    companion object {
        fun fromKey(key: String): GameId =
            entries.firstOrNull { it.key == key } ?: MANGO_MATH
    }
}

@Entity(tableName = "explorer_profiles")
data class ExplorerProfile(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val buddyKey: String,
    val gradeLevel: Int = GradeLevel.BRIDGE_TO_CLASS_2.number,
    val totalStars: Int = 0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "game_progress",
    foreignKeys = [
        ForeignKey(
            entity = ExplorerProfile::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId", "gameKey", "gradeLevel"], unique = true)]
)
data class GameProgress(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val gameKey: String,
    val gradeLevel: Int,
    val roundsPlayed: Int = 0,
    val bestStars: Int = 0,
    val totalCorrect: Int = 0,
    val lastPlayedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "unlocked_stickers",
    foreignKeys = [
        ForeignKey(
            entity = ExplorerProfile::class,
            parentColumns = ["id"],
            childColumns = ["profileId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index(value = ["profileId", "stickerKey"], unique = true)]
)
data class UnlockedSticker(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val profileId: Long,
    val stickerKey: String,
    val unlockedAt: Long = System.currentTimeMillis()
)
