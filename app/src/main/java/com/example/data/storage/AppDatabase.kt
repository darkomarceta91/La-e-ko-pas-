package com.example.data.storage

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [
        KeyValueEntity::class,
        PlayerStatsEntity::class,
        GameHistoryEntity::class,
        CustomCategoryEntity::class,
        CustomWordPairEntity::class,
        RecentPlayerEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun prefsDao(): PrefsDao
    abstract fun playerStatsDao(): PlayerStatsDao
    abstract fun gameHistoryDao(): GameHistoryDao
    abstract fun customWordsDao(): CustomWordsDao
    abstract fun recentPlayersDao(): RecentPlayersDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "liars_table.db"
                ).fallbackToDestructiveMigration(dropAllTables = true).build().also { INSTANCE = it }
            }
        }
    }
}
