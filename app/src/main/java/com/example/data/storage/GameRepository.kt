package com.example.data.storage

import android.content.Context
import android.content.SharedPreferences
import com.example.data.AppSettings
import com.example.data.CustomWordCategory
import com.example.data.CustomWordPairItem
import com.example.data.GameConfig
import com.example.data.GameHistoryRecord
import com.example.data.GameSession
import com.example.data.PlayerRole
import com.example.data.PlayerSetupEntry
import com.example.data.PlayerStatsRecord
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import kotlin.math.max

class GameRepository(context: Context) {
    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    private inline fun <reified T> read(key: String, fallback: T): T {
        val raw = prefs.getString(key, null) ?: return fallback
        return runCatching { json.decodeFromString<T>(raw) }.getOrDefault(fallback)
    }

    private inline fun <reified T> write(key: String, value: T) {
        runCatching {
            prefs.edit().putString(key, json.encodeToString(value)).apply()
        }
    }

    fun loadSettings(): AppSettings = read(KEY_SETTINGS, AppSettings())
    fun saveSettings(settings: AppSettings) = write(KEY_SETTINGS, settings)

    fun loadLastConfig(): GameConfig = read(KEY_GAME_CONFIG, GameConfig())
    fun saveLastConfig(config: GameConfig) = write(KEY_GAME_CONFIG, config)

    fun loadActiveSession(): GameSession? {
        val raw = prefs.getString(KEY_ACTIVE_SESSION, null) ?: return null
        return runCatching { json.decodeFromString<GameSession>(raw) }.getOrNull()
    }

    fun saveActiveSession(session: GameSession?) {
        if (session == null) {
            prefs.edit().remove(KEY_ACTIVE_SESSION).apply()
        } else {
            write(KEY_ACTIVE_SESSION, session)
        }
    }

    fun loadPlayerStats(): List<PlayerStatsRecord> =
        read<List<PlayerStatsRecord>>(KEY_STATS, emptyList())
            .sortedWith(compareByDescending<PlayerStatsRecord> { it.totalScore }.thenByDescending { it.wins })

    private fun savePlayerStats(stats: List<PlayerStatsRecord>) = write(KEY_STATS, stats)

    fun loadGameHistory(): List<GameHistoryRecord> =
        read<List<GameHistoryRecord>>(KEY_HISTORY, emptyList())
            .sortedByDescending { it.playedAtMillis }

    private fun saveGameHistory(history: List<GameHistoryRecord>) = write(KEY_HISTORY, history)

    fun loadCustomCategories(): List<CustomWordCategory> = read(KEY_CUSTOM_CATS, emptyList())
    fun saveCustomCategories(categories: List<CustomWordCategory>) = write(KEY_CUSTOM_CATS, categories)

    fun loadCustomPairs(): List<CustomWordPairItem> = read(KEY_CUSTOM_PAIRS, emptyList())
    fun saveCustomPairs(pairs: List<CustomWordPairItem>) = write(KEY_CUSTOM_PAIRS, pairs)

    fun loadRecentPlayers(): List<PlayerSetupEntry> = read(KEY_RECENT_PLAYERS, emptyList())

    fun saveRecentPlayers(players: List<PlayerSetupEntry>) {
        val existing = loadRecentPlayers()
        data class Stamp(val entry: PlayerSetupEntry, val lastUsed: Long)
        val map = LinkedHashMap<String, Stamp>()
        existing.forEachIndexed { idx, p ->
            map[p.name.trim().lowercase()] = Stamp(p, idx.toLong())
        }
        val now = System.currentTimeMillis()
        players.forEachIndexed { idx, p ->
            val norm = p.name.trim().lowercase()
            map[norm] = Stamp(
                entry = PlayerSetupEntry(
                    id = "recent_$norm",
                    name = p.name.trim(),
                    avatarIndex = p.avatarIndex,
                    colorIndex = p.colorIndex,
                ),
                lastUsed = now + idx,
            )
        }
        val merged = map.values
            .sortedByDescending { it.lastUsed }
            .take(12)
            .map { it.entry }
        write(KEY_RECENT_PLAYERS, merged)
    }

    fun recordCompletedMatch(session: GameSession): Pair<List<PlayerStatsRecord>, List<GameHistoryRecord>> {
        val winnerTeam = session.winnerTeam ?: return loadPlayerStats() to loadGameHistory()

        val scoreValues = session.matchScores.values
        val maxScore = scoreValues.maxOrNull() ?: 0
        val winnerSet = if (session.matchTotalRounds > 1 && scoreValues.isNotEmpty()) {
            session.matchScores.filterValues { it == maxScore }.keys
        } else {
            session.winnerPlayerIds.toSet()
        }

        val statsMap = loadPlayerStats().associateBy { it.normalizedName }.toMutableMap()
        for (player in session.players) {
            val norm = player.name.trim().lowercase()
            val prev = statsMap[norm]
            val won = player.id in winnerSet
            val scoreGained = session.matchScores[player.id]
                ?: session.playerScoreBreakdown[player.id]?.total
                ?: player.roundScore
            val newStreak = if (won) (prev?.currentStreak ?: 0) + 1 else 0
            val newLongest = max(prev?.longestStreak ?: 0, newStreak)

            statsMap[norm] = PlayerStatsRecord(
                playerName = player.name.trim(),
                normalizedName = norm,
                totalGames = (prev?.totalGames ?: 0) + 1,
                wins = (prev?.wins ?: 0) + if (won) 1 else 0,
                losses = (prev?.losses ?: 0) + if (won) 0 else 1,
                totalScore = (prev?.totalScore ?: 0) + scoreGained,
                timesImposter = (prev?.timesImposter ?: 0) + if (player.role == PlayerRole.IMPOSTER) 1 else 0,
                timesUndercover = (prev?.timesUndercover ?: 0) + if (player.role == PlayerRole.UNDERCOVER) 1 else 0,
                timesMrWhite = (prev?.timesMrWhite ?: 0) + if (player.role == PlayerRole.MR_WHITE) 1 else 0,
                currentStreak = newStreak,
                longestStreak = newLongest,
            )
        }

        val updatedStats = statsMap.values
            .sortedWith(compareByDescending<PlayerStatsRecord> { it.totalScore }.thenByDescending { it.wins })
        savePlayerStats(updatedStats)

        val winnerNames = session.players.filter { it.id in winnerSet }.joinToString(", ") { it.name }
        val allPlayerNames = session.players.joinToString(", ") { it.name }
        val newRecord = GameHistoryRecord(
            sessionId = session.sessionId,
            playedAtMillis = System.currentTimeMillis(),
            mode = session.config.mode,
            playerCount = session.players.size,
            winnerTeam = winnerTeam,
            civilianWord = session.civilianWord,
            altWord = session.altWord,
            winnerNames = winnerNames,
            allPlayerNames = allPlayerNames,
            roundsPlayed = session.currentRound,
        )
        val updatedHistory = listOf(newRecord) + loadGameHistory().filterNot { it.sessionId == session.sessionId }
        saveGameHistory(updatedHistory)

        return updatedStats to updatedHistory
    }

    fun clearAllStatistics() {
        prefs.edit().remove(KEY_STATS).remove(KEY_HISTORY).apply()
    }

    companion object {
        private const val PREFS_NAME = "lazes_ko_pas_prefs"
        private const val KEY_SETTINGS = "lazes_app_settings"
        private const val KEY_GAME_CONFIG = "lazes_last_game_config"
        private const val KEY_ACTIVE_SESSION = "lazes_active_game_session"
        private const val KEY_STATS = "lazes_player_stats"
        private const val KEY_HISTORY = "lazes_game_history"
        private const val KEY_CUSTOM_CATS = "lazes_custom_categories"
        private const val KEY_CUSTOM_PAIRS = "lazes_custom_pairs"
        private const val KEY_RECENT_PLAYERS = "lazes_recent_players"
    }
}
