package com.example.data.storage

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface PrefsDao {
    @Query("SELECT jsonValue FROM key_value_prefs WHERE `key` = :key LIMIT 1")
    suspend fun getValue(key: String): String?

    @Query("SELECT jsonValue FROM key_value_prefs WHERE `key` = :key LIMIT 1")
    fun observeValue(key: String): Flow<String?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun putValue(entity: KeyValueEntity)

    @Query("DELETE FROM key_value_prefs WHERE `key` = :key")
    suspend fun deleteValue(key: String)
}

@Dao
interface PlayerStatsDao {
    @Query("SELECT * FROM player_stats ORDER BY totalScore DESC, wins DESC")
    fun observeAllStats(): Flow<List<PlayerStatsEntity>>

    @Query("SELECT * FROM player_stats WHERE normalizedName = :normalizedName LIMIT 1")
    suspend fun getByName(normalizedName: String): PlayerStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(items: List<PlayerStatsEntity>)

    @Query("DELETE FROM player_stats")
    suspend fun clearAll()
}

@Dao
interface GameHistoryDao {
    @Query("SELECT * FROM game_history ORDER BY playedAtMillis DESC LIMIT 50")
    fun observeHistory(): Flow<List<GameHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entity: GameHistoryEntity)

    @Query("DELETE FROM game_history")
    suspend fun clearAll()
}

@Dao
interface CustomWordsDao {
    @Query("SELECT * FROM custom_categories ORDER BY createdAt DESC")
    fun observeCategories(): Flow<List<CustomCategoryEntity>>

    @Query("SELECT * FROM custom_word_pairs ORDER BY id ASC")
    fun observeAllPairs(): Flow<List<CustomWordPairEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategory(entity: CustomCategoryEntity)

    @Query("DELETE FROM custom_categories WHERE id = :id")
    suspend fun deleteCategory(id: String)

    @Query("DELETE FROM custom_word_pairs WHERE categoryId = :categoryId")
    suspend fun deletePairsByCategory(categoryId: String)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertPair(entity: CustomWordPairEntity)

    @Query("DELETE FROM custom_word_pairs WHERE id = :id")
    suspend fun deletePair(id: String)
}

@Dao
interface RecentPlayersDao {
    @Query("SELECT * FROM recent_players ORDER BY lastUsedMillis DESC LIMIT 16")
    fun observeRecent(): Flow<List<RecentPlayerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(players: List<RecentPlayerEntity>)
}
