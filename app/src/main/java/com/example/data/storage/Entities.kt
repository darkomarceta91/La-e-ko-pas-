package com.example.data.storage

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "key_value_prefs")
data class KeyValueEntity(
    @PrimaryKey val key: String,
    val jsonValue: String
)

@Entity(tableName = "player_stats")
data class PlayerStatsEntity(
    @PrimaryKey val normalizedName: String,
    val displayName: String,
    val totalGames: Int,
    val wins: Int,
    val losses: Int,
    val totalScore: Int,
    val timesImposter: Int,
    val timesUndercover: Int,
    val timesAgent: Int,
    val timesMrWhite: Int,
    val currentStreak: Int,
    val longestStreak: Int
)

@Entity(tableName = "game_history")
data class GameHistoryEntity(
    @PrimaryKey val sessionId: String,
    val playedAtMillis: Long,
    val modeName: String,
    val playerCount: Int,
    val winnerTeamName: String,
    val civilianWord: String,
    val altWord: String,
    val winnerNames: String,
    val allPlayerNames: String,
    val roundsPlayed: Int
)

@Entity(tableName = "custom_categories")
data class CustomCategoryEntity(
    @PrimaryKey val id: String,
    val name: String,
    val enabled: Boolean,
    val createdAt: Long
)

@Entity(tableName = "custom_word_pairs")
data class CustomWordPairEntity(
    @PrimaryKey val id: String,
    val categoryId: String,
    val wordA: String,
    val wordB: String,
    val difficultyName: String
)

@Entity(tableName = "recent_players")
data class RecentPlayerEntity(
    @PrimaryKey val normalizedName: String,
    val displayName: String,
    val avatarIndex: Int,
    val colorIndex: Int,
    val lastUsedMillis: Long
)
