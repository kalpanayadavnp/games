package com.example.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [ExplorerProfile::class, GameProgress::class, UnlockedSticker::class],
    version = 3,
    exportSchema = false
)
abstract class SafariDatabase : RoomDatabase() {
    abstract fun safariDao(): SafariDao

    companion object {
        @Volatile
        private var INSTANCE: SafariDatabase? = null

        fun getInstance(context: Context): SafariDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    SafariDatabase::class.java,
                    "safari_sprouts.db"
                )
                    .fallbackToDestructiveMigration(true)
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
