package com.example.data.storage

import com.example.data.model.AppSettings
import com.example.data.model.CustomWordCategory
import com.example.data.model.CustomWordPairItem
import com.example.data.model.Difficulty
import com.example.data.model.GameConfig
import com.example.data.model.GameHistoryRecord
import com.example.data.model.GameMode
import com.example.data.model.GameSession
import com.example.data.model.PlayerRole
import com.example.data.model.PlayerSetupEntry
import com.example.data.model.PlayerStatsRecord
import com.example.data.model.WinnerTeam
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class GameRepository(private val db: AppDatabase) {
    private val prefsDao = db.prefsDao()
    private val statsDao = db.playerStatsDao()
    private val historyDao = db.gameHistoryDao()
    private val customDao = db.customWordsDao()
    private val recentDao = db.recentPlayersDao()

    companion object {
        private const val KEY_SETTINGS = "app_settings"
        private const val KEY_GAME_CONFIG = "last_game_config"
        private const val KEY_ACTIVE_SESSION = "active_game_session"
    }

    val playerStats: Flow<List<PlayerStatsRecord>> = statsDao.observeAllStats().map { list ->
        list.map {
            PlayerStatsRecord(
                playerName = it.displayName,
                normalizedName = it.normalizedName,
                totalGames = it.totalGames,
                wins = it.wins,
                losses = it.losses,
                totalScore = it.totalScore,
                timesImposter = it.timesImposter,
                timesUndercover = it.timesUndercover,
                timesMrWhite = it.timesMrWhite,
                currentStreak = it.currentStreak,
                longestStreak = it.longestStreak
            )
        }
    }

    val gameHistory: Flow<List<GameHistoryRecord>> = historyDao.observeHistory().map { list ->
        list.map {
            GameHistoryRecord(
                sessionId = it.sessionId,
                playedAtMillis = it.playedAtMillis,
                mode = runCatching { GameMode.valueOf(it.modeName) }.getOrDefault(GameMode.CLASSIC_IMPOSTER),
                playerCount = it.playerCount,
                winnerTeam = runCatching { WinnerTeam.valueOf(it.winnerTeamName) }.getOrDefault(WinnerTeam.CIVILIANS),
                civilianWord = it.civilianWord,
                altWord = it.altWord,
                winnerNames = it.winnerNames,
                allPlayerNames = it.allPlayerNames,
                roundsPlayed = it.roundsPlayed
            )
        }
    }

    val customCategories: Flow<List<CustomWordCategory>> = customDao.observeCategories().map { list ->
        list.map { CustomWordCategory(id = it.id, name = it.name, enabled = it.enabled, createdAt = it.createdAt) }
    }

    val customPairs: Flow<List<CustomWordPairItem>> = customDao.observeAllPairs().map { list ->
        list.map {
            CustomWordPairItem(
                id = it.id,
                categoryId = it.categoryId,
                wordA = it.wordA,
                wordB = it.wordB,
                difficulty = runCatching { Difficulty.valueOf(it.difficultyName) }.getOrDefault(Difficulty.NORMAL)
            )
        }
    }

    val recentPlayers: Flow<List<PlayerSetupEntry>> = recentDao.observeRecent().map { list ->
        list.map {
            PlayerSetupEntry(
                id = "recent_${it.normalizedName}",
                name = it.displayName,
                avatarIndex = it.avatarIndex,
                colorIndex = it.colorIndex
            )
        }
    }

    suspend fun loadSettings(): AppSettings {
        val json = prefsDao.getValue(KEY_SETTINGS) ?: return AppSettings()
        return SessionSerializer.decodeSettings(json) ?: AppSettings()
    }

    suspend fun saveSettings(settings: AppSettings) {
        prefsDao.putValue(KeyValueEntity(KEY_SETTINGS, SessionSerializer.encodeSettings(settings)))
    }

    suspend fun loadLastConfig(): GameConfig {
        val json = prefsDao.getValue(KEY_GAME_CONFIG) ?: return GameConfig()
        return SessionSerializer.decodeConfig(json) ?: GameConfig()
    }

    suspend fun saveLastConfig(config: GameConfig) {
        prefsDao.putValue(KeyValueEntity(KEY_GAME_CONFIG, SessionSerializer.encodeConfig(config)))
    }

    suspend fun loadActiveSession(): GameSession? {
        val json = prefsDao.getValue(KEY_ACTIVE_SESSION) ?: return null
        return SessionSerializer.decodeSession(json)
    }

    suspend fun saveActiveSession(session: GameSession?) {
        if (session == null) {
            prefsDao.deleteValue(KEY_ACTIVE_SESSION)
        } else {
            prefsDao.putValue(KeyValueEntity(KEY_ACTIVE_SESSION, SessionSerializer.encodeSession(session)))
        }
    }

    suspend fun saveRecentPlayers(players: List<PlayerSetupEntry>) {
        val now = System.currentTimeMillis()
        val entities = players.mapIndexed { idx, p ->
            RecentPlayerEntity(
                normalizedName = p.name.trim().lowercase(),
                displayName = p.name.trim(),
                avatarIndex = p.avatarIndex,
                colorIndex = p.colorIndex,
                lastUsedMillis = now + idx
            )
        }
        recentDao.upsertAll(entities)
    }

    suspend fun saveCustomCategory(category: CustomWordCategory) {
        customDao.upsertCategory(
            CustomCategoryEntity(
                id = category.id,
                name = category.name.trim(),
                enabled = category.enabled,
                createdAt = category.createdAt
            )
        )
    }

    suspend fun deleteCustomCategory(categoryId: String) {
        customDao.deletePairsByCategory(categoryId)
        customDao.deleteCategory(categoryId)
    }

    suspend fun saveCustomPair(pair: CustomWordPairItem) {
        customDao.upsertPair(
            CustomWordPairEntity(
                id = pair.id,
                categoryId = pair.categoryId,
                wordA = pair.wordA.trim(),
                wordB = pair.wordB.trim(),
                difficultyName = pair.difficulty.name
            )
        )
    }

    suspend fun deleteCustomPair(pairId: String) {
        customDao.deletePair(pairId)
    }

    suspend fun recordCompletedMatch(session: GameSession) {
        val winnerTeam = session.winnerTeam ?: return
        val maxScore = session.matchScores.values.maxOrNull() ?: 0
        val winnerSet = if (session.matchTotalRounds > 1 && session.matchScores.isNotEmpty()) {
            session.matchScores.filterValues { it == maxScore }.keys
        } else {
            session.winnerPlayerIds.toSet()
        }

        val updatedStats = session.players.map { player ->
            val norm = player.name.trim().lowercase()
            val prev = statsDao.getByName(norm)
            val won = winnerSet.contains(player.id)
            val scoreGained = session.matchScores[player.id]
                ?: session.playerScoreBreakdown[player.id]?.total
                ?: player.roundScore
            val newCurrentStreak = if (won) (prev?.currentStreak ?: 0) + 1 else 0
            val newLongestStreak = maxOf(prev?.longestStreak ?: 0, newCurrentStreak)

            PlayerStatsEntity(
                normalizedName = norm,
                displayName = player.name.trim(),
                totalGames = (prev?.totalGames ?: 0) + 1,
                wins = (prev?.wins ?: 0) + if (won) 1 else 0,
                losses = (prev?.losses ?: 0) + if (won) 0 else 1,
                totalScore = (prev?.totalScore ?: 0) + scoreGained,
                timesImposter = (prev?.timesImposter ?: 0) + if (player.role == PlayerRole.IMPOSTER) 1 else 0,
                timesUndercover = (prev?.timesUndercover ?: 0) + if (player.role == PlayerRole.UNDERCOVER) 1 else 0,
                timesAgent = prev?.timesAgent ?: 0,
                timesMrWhite = (prev?.timesMrWhite ?: 0) + if (player.role == PlayerRole.MR_WHITE) 1 else 0,
                currentStreak = newCurrentStreak,
                longestStreak = newLongestStreak
            )
        }
        statsDao.upsertAll(updatedStats)

        val winnerNames = session.players.filter { winnerSet.contains(it.id) }.joinToString(", ") { it.name }
        val allNames = session.players.joinToString(", ") { it.name }
        historyDao.insert(
            GameHistoryEntity(
                sessionId = session.sessionId,
                playedAtMillis = System.currentTimeMillis(),
                modeName = session.config.mode.name,
                playerCount = session.players.size,
                winnerTeamName = winnerTeam.name,
                civilianWord = session.civilianWord,
                altWord = session.altWord,
                winnerNames = winnerNames,
                allPlayerNames = allNames,
                roundsPlayed = session.currentRound
            )
        )
    }

    suspend fun clearAllStatistics() {
        statsDao.clearAll()
        historyDao.clearAll()
    }
}
