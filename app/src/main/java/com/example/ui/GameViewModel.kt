package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import com.example.data.AppLanguage
import com.example.data.AppScreen
import com.example.data.AppSettings
import com.example.data.CustomWordCategory
import com.example.data.CustomWordPairItem
import com.example.data.GameConfig
import com.example.data.GameHistoryRecord
import com.example.data.GamePhase
import com.example.data.GameSession
import com.example.data.PlayerRole
import com.example.data.PlayerSetupEntry
import com.example.data.PlayerStatsRecord
import com.example.data.PlayerValidationResult
import com.example.data.WordCategory
import com.example.data.storage.GameRepository
import com.example.data.translations.stringsFor
import com.example.data.words.WordDatabase
import com.example.game.GameEngine
import com.example.utils.AudioFeedback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.util.UUID

private val DEFAULT_PLAYER_NAMES = listOf("Ana", "Marko", "Sofija", "Luka", "Milica", "Viktor")

private fun makeDefaultPlayers(count: Int): List<PlayerSetupEntry> =
    List(count) { idx ->
        PlayerSetupEntry(
            id = "p_${idx + 1}",
            name = DEFAULT_PLAYER_NAMES.getOrElse(idx) { "Player ${idx + 1}" },
            avatarIndex = idx % 12,
            colorIndex = idx % 8,
        )
    }

private fun sanitizeSessionOnResume(session: GameSession): GameSession = when (session.phase) {
    GamePhase.ROLE_REVEAL_SHOWN -> session.copy(phase = GamePhase.ROLE_REVEAL_HANDOFF)
    GamePhase.VOTE_SELECT -> session.copy(phase = GamePhase.VOTE_HANDOFF)
    else -> session
}

data class GameUiState(
    val settings: AppSettings = AppSettings(),
    val config: GameConfig = GameConfig(),
    val players: List<PlayerSetupEntry> = makeDefaultPlayers(4),
    val recentPlayers: List<PlayerSetupEntry> = emptyList(),
    val customCategories: List<CustomWordCategory> = emptyList(),
    val customPairs: List<CustomWordPairItem> = emptyList(),
    val stats: List<PlayerStatsRecord> = emptyList(),
    val history: List<GameHistoryRecord> = emptyList(),
    val activeSession: GameSession? = null,
    val showResumePrompt: Boolean = false,
    val screen: AppScreen = AppScreen.HOME,
    val privacyMasked: Boolean = false,
) {
    val hasCustomWordPairs: Boolean
        get() = WordDatabase.toWordPairs(customCategories, customPairs).isNotEmpty()
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repo = GameRepository(appContext)
    private val previousSpecialRoles = mutableMapOf<String, PlayerRole>()

    private val _state = MutableStateFlow(loadInitialState())
    val state: StateFlow<GameUiState> = _state.asStateFlow()

    private fun loadInitialState(): GameUiState {
        val settings = repo.loadSettings()
        val config = repo.loadLastConfig()
        val saved = repo.loadActiveSession()
            ?.takeIf { it.phase != GamePhase.VICTORY }
            ?.let(::sanitizeSessionOnResume)
        return GameUiState(
            settings = settings,
            config = config,
            players = makeDefaultPlayers(config.playerCount),
            recentPlayers = repo.loadRecentPlayers(),
            customCategories = repo.loadCustomCategories(),
            customPairs = repo.loadCustomPairs(),
            stats = repo.loadPlayerStats(),
            history = repo.loadGameHistory(),
            activeSession = saved,
            showResumePrompt = saved != null,
        )
    }

    private fun tap() {
        val s = _state.value.settings
        AudioFeedback.tap(appContext, s.soundEnabled, s.vibrationEnabled)
    }

    private fun syncPlayersLength(current: List<PlayerSetupEntry>, nextCount: Int): List<PlayerSetupEntry> {
        if (current.size == nextCount) return current
        if (current.size > nextCount) return current.take(nextCount)
        val extras = List(nextCount - current.size) { offset ->
            val idx = current.size + offset
            PlayerSetupEntry(
                id = "p_${idx + 1}_${UUID.randomUUID().toString().take(6)}",
                name = DEFAULT_PLAYER_NAMES.getOrElse(idx) { "Player ${idx + 1}" },
                avatarIndex = idx % 12,
                colorIndex = idx % 8,
            )
        }
        return current + extras
    }

    private fun recordSpecialRolesFromSession(session: GameSession) {
        session.players.forEach { p ->
            if (p.role != PlayerRole.CIVILIAN) {
                previousSpecialRoles[p.name.trim().lowercase()] = p.role
            }
        }
    }

    private fun buildNewRoundSession(
        baseConfig: GameConfig,
        playerEntries: List<PlayerSetupEntry>,
        previousSession: GameSession?,
        continueMatch: Boolean,
    ): GameSession {
        val cur = _state.value
        val effectiveCategory = if (baseConfig.category == WordCategory.CUSTOM && !cur.hasCustomWordPairs) {
            WordCategory.HOME_EVERYDAY
        } else baseConfig.category
        val finalConfig = baseConfig.copy(category = effectiveCategory)

        val usedWords = previousSession?.usedWordIds?.toSet() ?: emptySet()
        val usedQuestions = previousSession?.usedQuestionIds?.toSet() ?: emptySet()
        val pair = WordDatabase.selectWordPair(
            category = finalConfig.category,
            difficulty = finalConfig.difficulty,
            mixCustomWords = finalConfig.mixCustomWords,
            customCategories = cur.customCategories,
            customItems = cur.customPairs,
            usedWordIds = usedWords,
        )
        val strings = stringsFor(cur.settings.language)
        val categoryLabel = strings.categories[pair.category] ?: strings.categories[finalConfig.category] ?: ""

        val newSession = GameEngine.createSession(
            config = finalConfig,
            playerEntries = playerEntries,
            wordPair = pair,
            language = cur.settings.language,
            categoryLabel = categoryLabel,
            previousUsedWordIds = usedWords,
            previousUsedQuestionIds = usedQuestions,
            previousSpecialRoles = previousSpecialRoles.toMap(),
            existingMatchScores = if (continueMatch && previousSession != null) previousSession.matchScores else null,
            matchRound = if (continueMatch && previousSession != null) previousSession.matchRound + 1 else 1,
            sessionId = if (continueMatch && previousSession != null) previousSession.sessionId else UUID.randomUUID().toString(),
            previousStarterPlayerId = previousSession?.speakerSequenceIds?.firstOrNull(),
        )
        recordSpecialRolesFromSession(newSession)
        return newSession
    }

    private fun updateSession(session: GameSession?) {
        _state.update { it.copy(activeSession = session) }
        repo.saveActiveSession(session)
        if (session != null && session.phase == GamePhase.VICTORY && !session.statsRecorded) {
            if (_state.value.settings.statisticsEnabled) {
                val (newStats, newHistory) = repo.recordCompletedMatch(session)
                val marked = session.copy(statsRecorded = true)
                _state.update { it.copy(stats = newStats, history = newHistory, activeSession = marked) }
                repo.saveActiveSession(marked)
            } else {
                val marked = session.copy(statsRecorded = true)
                _state.update { it.copy(activeSession = marked) }
                repo.saveActiveSession(marked)
            }
        }
    }

    fun onAppBackgrounded() {
        val curr = _state.value.activeSession ?: return
        if (curr.phase == GamePhase.ROLE_REVEAL_SHOWN || curr.phase == GamePhase.VOTE_SELECT) {
            val sanitized = sanitizeSessionOnResume(curr)
            _state.update { it.copy(activeSession = sanitized, privacyMasked = true) }
            repo.saveActiveSession(sanitized)
        }
    }

    fun dismissPrivacyShield() {
        tap()
        _state.update { it.copy(privacyMasked = false) }
    }

    fun navigateTo(screen: AppScreen) {
        tap()
        _state.update { it.copy(screen = screen, showResumePrompt = false) }
    }

    fun resumeGame() {
        tap()
        _state.update {
            it.copy(
                showResumePrompt = false,
                screen = if (it.activeSession != null) AppScreen.ACTIVE_GAME else AppScreen.HOME,
            )
        }
    }

    fun dismissResumePrompt() {
        _state.update { it.copy(showResumePrompt = false) }
    }

    fun discardSavedGame() {
        tap()
        _state.update { it.copy(activeSession = null, showResumePrompt = false) }
        repo.saveActiveSession(null)
    }

    fun updateConfig(updater: (GameConfig) -> GameConfig) {
        tap()
        _state.update { st ->
            val next = updater(st.config)
            repo.saveLastConfig(next)
            val nextPlayers = if (next.playerCount != st.config.playerCount) {
                syncPlayersLength(st.players, next.playerCount)
            } else st.players
            st.copy(config = next, players = nextPlayers)
        }
    }

    fun updateSettings(updater: (AppSettings) -> AppSettings) {
        tap()
        _state.update { st ->
            val next = updater(st.settings)
            repo.saveSettings(next)
            st.copy(settings = next)
        }
    }

    fun changeLanguage(language: AppLanguage) = updateSettings { it.copy(language = language) }

    fun continueToPlayers() {
        tap()
        _state.update { st ->
            st.copy(
                players = syncPlayersLength(st.players, st.config.playerCount),
                screen = AppScreen.PLAYER_SETUP,
            )
        }
    }

    fun updatePlayer(index: Int, updater: (PlayerSetupEntry) -> PlayerSetupEntry) {
        _state.update { st ->
            st.copy(players = st.players.mapIndexed { i, p -> if (i == index) updater(p) else p })
        }
    }

    fun movePlayer(fromIndex: Int, toIndex: Int) {
        val list = _state.value.players.toMutableList()
        if (toIndex !in list.indices || fromIndex !in list.indices) return
        tap()
        val moved = list.removeAt(fromIndex)
        list.add(toIndex, moved)
        _state.update { it.copy(players = list) }
    }

    fun startGame() {
        val st = _state.value
        if (GameEngine.validatePlayers(st.players) != PlayerValidationResult.VALID) return
        AudioFeedback.hostCue(appContext, st.settings.soundEnabled, st.settings.vibrationEnabled)
        repo.saveRecentPlayers(st.players)
        val session = buildNewRoundSession(st.config, st.players, null, continueMatch = false)
        _state.update {
            it.copy(
                recentPlayers = repo.loadRecentPlayers(),
                activeSession = session,
                showResumePrompt = false,
                screen = AppScreen.ACTIVE_GAME,
            )
        }
        repo.saveActiveSession(session)
    }

    fun revealRole() {
        val s = _state.value.settings
        AudioFeedback.cardReveal(appContext, s.soundEnabled, s.vibrationEnabled)
        _state.value.activeSession?.let { updateSession(GameEngine.revealCurrentPlayerRole(it)) }
    }

    fun hideRole() {
        _state.value.activeSession?.let { updateSession(GameEngine.hideCurrentPlayerRole(it)) }
    }

    fun acknowledgeRole() {
        tap()
        _state.value.activeSession?.let { updateSession(GameEngine.acknowledgeCurrentPlayerRole(it)) }
    }

    fun startGuidedQuestions() {
        val s = _state.value.settings
        AudioFeedback.hostCue(appContext, s.soundEnabled, s.vibrationEnabled)
        _state.value.activeSession?.let { updateSession(GameEngine.beginActionRound(it)) }
    }

    fun stopDiscussionAndVote(expired: Boolean = false) {
        val st = _state.value
        if (expired) {
            AudioFeedback.timerEnd(appContext, st.settings.soundEnabled, st.settings.vibrationEnabled)
        } else {
            AudioFeedback.hostCue(appContext, st.settings.soundEnabled, st.settings.vibrationEnabled)
        }
        st.activeSession?.let { updateSession(GameEngine.stopDiscussionAndStartVoting(it)) }
    }

    fun timerTickCue() {
        val s = _state.value.settings
        AudioFeedback.timerTick(appContext, s.soundEnabled, s.vibrationEnabled)
    }

    fun startVoting() {
        tap()
        _state.value.activeSession?.let { updateSession(GameEngine.startVoting(it)) }
    }

    fun openVoterBallot() {
        val s = _state.value.settings
        AudioFeedback.cardReveal(appContext, s.soundEnabled, s.vibrationEnabled)
        _state.value.activeSession?.let { updateSession(GameEngine.openVoterBallot(it)) }
    }

    fun castSecretVote(targetId: String) {
        val st = _state.value
        val curr = st.activeSession ?: return
        val next = GameEngine.castSecretVote(curr, targetId)
        if (next.phase == GamePhase.VOTE_RESULT) {
            AudioFeedback.voteResult(appContext, st.settings.soundEnabled, st.settings.vibrationEnabled)
        } else {
            AudioFeedback.voteLocked(appContext, st.settings.soundEnabled, st.settings.vibrationEnabled)
        }
        updateSession(next)
    }

    fun advanceToNextVoter() {
        tap()
        _state.value.activeSession?.let { updateSession(GameEngine.advanceToNextVoter(it)) }
    }

    fun proceedAfterVoteResult() {
        val st = _state.value
        val curr = st.activeSession ?: return
        tap()
        val next = GameEngine.proceedAfterVoteResult(curr, st.settings.scoring, st.settings.language)
        if (next.phase == GamePhase.VICTORY || next.phase == GamePhase.ROUND_SUMMARY) {
            AudioFeedback.victory(appContext, st.settings.soundEnabled, st.settings.vibrationEnabled)
        }
        updateSession(next)
    }

    fun submitSecretWordGuess(guess: String) {
        val st = _state.value
        val curr = st.activeSession ?: return
        val next = GameEngine.submitSecretWordGuess(curr, guess, st.settings.scoring, st.settings.language)
        if (next.phase == GamePhase.VICTORY || next.phase == GamePhase.ROUND_SUMMARY) {
            AudioFeedback.victory(appContext, st.settings.soundEnabled, st.settings.vibrationEnabled)
        } else {
            AudioFeedback.voteResult(appContext, st.settings.soundEnabled, st.settings.vibrationEnabled)
        }
        updateSession(next)
    }

    fun nextMatchRound() {
        val curr = _state.value.activeSession ?: return
        val s = _state.value.settings
        AudioFeedback.hostCue(appContext, s.soundEnabled, s.vibrationEnabled)
        val entries = curr.players.map { PlayerSetupEntry(it.id, it.name, it.avatarIndex, it.colorIndex) }
        updateSession(buildNewRoundSession(curr.config, entries, curr, continueMatch = true))
    }

    fun playAgain() {
        val curr = _state.value.activeSession ?: return
        val s = _state.value.settings
        AudioFeedback.hostCue(appContext, s.soundEnabled, s.vibrationEnabled)
        val entries = curr.players.map { PlayerSetupEntry(it.id, it.name, it.avatarIndex, it.colorIndex) }
        updateSession(buildNewRoundSession(curr.config, entries, curr, continueMatch = false))
    }

    fun exitToHomeFromGame(clearIfFinished: Boolean = false) {
        tap()
        val curr = _state.value.activeSession
        if (clearIfFinished && curr?.phase == GamePhase.VICTORY) {
            updateSession(null)
        }
        _state.update { it.copy(showResumePrompt = false, screen = AppScreen.HOME) }
    }

    fun addCustomCategory(name: String) {
        tap()
        val newCat = CustomWordCategory(id = "cat_${UUID.randomUUID()}", name = name, enabled = true)
        _state.update { st ->
            val next = st.customCategories + newCat
            repo.saveCustomCategories(next)
            st.copy(customCategories = next)
        }
    }

    fun toggleCustomCategory(categoryId: String, enabled: Boolean) {
        tap()
        _state.update { st ->
            val next = st.customCategories.map { if (it.id == categoryId) it.copy(enabled = enabled) else it }
            repo.saveCustomCategories(next)
            st.copy(customCategories = next)
        }
    }

    fun deleteCustomCategory(categoryId: String) {
        tap()
        _state.update { st ->
            val nextCats = st.customCategories.filterNot { it.id == categoryId }
            val nextPairs = st.customPairs.filterNot { it.categoryId == categoryId }
            repo.saveCustomCategories(nextCats)
            repo.saveCustomPairs(nextPairs)
            st.copy(customCategories = nextCats, customPairs = nextPairs)
        }
    }

    fun saveCustomPair(categoryId: String, wordA: String, wordB: String, difficulty: com.example.data.Difficulty, editId: String?) {
        tap()
        _state.update { st ->
            val next = if (editId != null) {
                st.customPairs.map {
                    if (it.id == editId) it.copy(categoryId = categoryId, wordA = wordA, wordB = wordB, difficulty = difficulty) else it
                }
            } else {
                st.customPairs + CustomWordPairItem(
                    id = "pair_${UUID.randomUUID()}",
                    categoryId = categoryId,
                    wordA = wordA,
                    wordB = wordB,
                    difficulty = difficulty,
                )
            }
            repo.saveCustomPairs(next)
            st.copy(customPairs = next)
        }
    }

    fun deleteCustomPair(pairId: String) {
        tap()
        _state.update { st ->
            val next = st.customPairs.filterNot { it.id == pairId }
            repo.saveCustomPairs(next)
            st.copy(customPairs = next)
        }
    }

    fun resetStatistics() {
        tap()
        repo.clearAllStatistics()
        _state.update { it.copy(stats = emptyList(), history = emptyList()) }
    }
}
