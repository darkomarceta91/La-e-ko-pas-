package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.CustomWordCategory
import com.example.data.model.CustomWordPairItem
import com.example.data.model.Difficulty
import com.example.data.model.GameConfig
import com.example.data.model.GameHistoryRecord
import com.example.data.model.GameLength
import com.example.data.model.GameMode
import com.example.data.model.GamePhase
import com.example.data.model.GameSession
import com.example.data.model.PlayerRole
import com.example.data.model.PlayerSetupEntry
import com.example.data.model.PlayerStatsRecord
import com.example.data.model.QuestionsPerRound
import com.example.data.model.ScoringConfig
import com.example.data.model.SpeakingOrder
import com.example.data.model.WordCategory
import com.example.data.storage.AppDatabase
import com.example.data.storage.GameRepository
import com.example.data.translations.AppStrings
import com.example.data.translations.stringsFor
import com.example.data.words.WordDatabase
import com.example.game.engine.GameEngine
import com.example.game.engine.PlayerValidationResult
import com.example.utils.AudioFeedbackManager
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

sealed interface AppScreen {
    data object Home : AppScreen
    data object GameSetup : AppScreen
    data object PlayerSetup : AppScreen
    data object ActiveGame : AppScreen
    data object HowToPlay : AppScreen
    data object Statistics : AppScreen
    data object Settings : AppScreen
    data object CustomWords : AppScreen
}

data class MainUiState(
    val currentScreen: AppScreen = AppScreen.Home,
    val settings: AppSettings = AppSettings(),
    val config: GameConfig = GameConfig(),
    val players: List<PlayerSetupEntry> = defaultPlayers(4),
    val playerValidationError: PlayerValidationResult? = null,
    val activeSession: GameSession? = null,
    val recoverableSession: GameSession? = null,
    val showResumeDialog: Boolean = false,
    val privacyShieldActive: Boolean = false,
    val usedWordIds: Set<String> = emptySet(),
    val usedQuestionIds: Set<String> = emptySet(),
    val timerFinishedAlert: Boolean = false,
    val initialized: Boolean = false
) {
    val strings: AppStrings get() = stringsFor(settings.language)
}

private fun defaultPlayers(count: Int): List<PlayerSetupEntry> {
    val defaultNames = listOf("Ana", "Marko", "Sofija", "Luka", "Milica", "Viktor")
    return List(count) { idx ->
        PlayerSetupEntry(
            id = "p_${idx + 1}",
            name = defaultNames.getOrElse(idx) { "Player ${idx + 1}" },
            avatarIndex = idx % 12,
            colorIndex = idx % 8
        )
    }
}

class GameViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = GameRepository(AppDatabase.getInstance(application))
    private val feedback = AudioFeedbackManager(application)

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val playerStats: StateFlow<List<PlayerStatsRecord>> = repository.playerStats
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val gameHistory: StateFlow<List<GameHistoryRecord>> = repository.gameHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customCategories: StateFlow<List<CustomWordCategory>> = repository.customCategories
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val customPairs: StateFlow<List<CustomWordPairItem>> = repository.customPairs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentPlayers: StateFlow<List<PlayerSetupEntry>> = repository.recentPlayers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private var timerJob: Job? = null
    private var lastSpecialRoles: Map<String, PlayerRole> = emptyMap()
    private var lastStarterPlayerId: String? = null

    init {
        viewModelScope.launch {
            val savedSettings = repository.loadSettings()
            val savedConfig = repository.loadLastConfig()
            val savedSession = repository.loadActiveSession()
            val initialPlayers = defaultPlayers(savedConfig.playerCount)

            val recoverable = if (savedSession != null && savedSession.phase != GamePhase.VICTORY) {
                // Never automatically expose secret roles on recovery
                when (savedSession.phase) {
                    GamePhase.ROLE_REVEAL_SHOWN -> savedSession.copy(phase = GamePhase.ROLE_REVEAL_HANDOFF, timerRunning = false)
                    GamePhase.VOTE_SELECT -> savedSession.copy(phase = GamePhase.VOTE_HANDOFF, timerRunning = false)
                    else -> savedSession.copy(timerRunning = false)
                }
            } else null

            _uiState.update {
                it.copy(
                    settings = savedSettings,
                    config = savedConfig,
                    players = initialPlayers,
                    recoverableSession = recoverable,
                    showResumeDialog = recoverable != null,
                    usedWordIds = savedSession?.usedWordIds?.toSet() ?: emptySet(),
                    usedQuestionIds = savedSession?.usedQuestionIds?.toSet() ?: emptySet(),
                    initialized = true
                )
            }
        }
    }

    fun navigateTo(screen: AppScreen) {
        tapFeedback()
        _uiState.update { it.copy(currentScreen = screen, playerValidationError = null) }
    }

    fun navigateBack() {
        tapFeedback()
        val current = _uiState.value.currentScreen
        val next = when (current) {
            AppScreen.Home -> AppScreen.Home
            AppScreen.GameSetup -> AppScreen.Home
            AppScreen.PlayerSetup -> AppScreen.GameSetup
            AppScreen.ActiveGame -> AppScreen.Home
            AppScreen.HowToPlay -> AppScreen.Home
            AppScreen.Statistics -> AppScreen.Home
            AppScreen.Settings -> AppScreen.Home
            AppScreen.CustomWords -> AppScreen.Settings
        }
        if (current == AppScreen.ActiveGame) {
            pauseTimerIfRunning()
        }
        _uiState.update { it.copy(currentScreen = next, playerValidationError = null) }
    }

    fun onAppBackgrounded() {
        val session = _uiState.value.activeSession ?: return
        val maskedSession = when (session.phase) {
            GamePhase.ROLE_REVEAL_SHOWN -> session.copy(phase = GamePhase.ROLE_REVEAL_HANDOFF, timerRunning = false)
            GamePhase.VOTE_SELECT -> session.copy(phase = GamePhase.VOTE_HANDOFF, timerRunning = false)
            else -> session.copy(timerRunning = false)
        }
        val sensitive = session.phase == GamePhase.ROLE_REVEAL_SHOWN || session.phase == GamePhase.VOTE_SELECT
        if (sensitive && _uiState.value.currentScreen == AppScreen.ActiveGame) {
            _uiState.update { it.copy(activeSession = maskedSession, privacyShieldActive = true) }
        } else if (session.timerRunning) {
            _uiState.update { it.copy(activeSession = maskedSession) }
        }
        if (session.timerRunning) {
            timerJob?.cancel()
        }
        persistSession(maskedSession)
    }

    fun dismissPrivacyShield() {
        tapFeedback()
        _uiState.update { it.copy(privacyShieldActive = false) }
    }

    fun resumeRecoverableGame() {
        val recovered = _uiState.value.recoverableSession ?: return
        tapFeedback()
        _uiState.update {
            it.copy(
                activeSession = recovered,
                recoverableSession = null,
                showResumeDialog = false,
                privacyShieldActive = recovered.phase == GamePhase.ROLE_REVEAL_HANDOFF || recovered.phase == GamePhase.VOTE_HANDOFF,
                currentScreen = AppScreen.ActiveGame
            )
        }
    }

    fun discardRecoverableGame() {
        tapFeedback()
        _uiState.update { it.copy(recoverableSession = null, showResumeDialog = false) }
        viewModelScope.launch { repository.saveActiveSession(null) }
    }

    fun openResumeFromHome() {
        val existing = _uiState.value.activeSession ?: _uiState.value.recoverableSession ?: return
        tapFeedback()
        _uiState.update {
            it.copy(
                activeSession = existing.copy(timerRunning = false),
                recoverableSession = null,
                showResumeDialog = false,
                currentScreen = AppScreen.ActiveGame
            )
        }
    }

    // Config updates
    fun updatePlayerCount(count: Int) {
        tapFeedback()
        val safeCount = count.coerceIn(4, 6)
        _uiState.update { state ->
            val updatedConfig = state.config.copy(playerCount = safeCount)
            val currentPlayers = state.players
            val updatedPlayers = if (currentPlayers.size >= safeCount) {
                currentPlayers.take(safeCount)
            } else {
                val defaults = defaultPlayers(safeCount)
                currentPlayers + defaults.drop(currentPlayers.size)
            }
            state.copy(config = updatedConfig, players = updatedPlayers)
        }
        viewModelScope.launch { repository.saveLastConfig(_uiState.value.config) }
    }

    fun updateGameMode(mode: GameMode) {
        tapFeedback()
        _uiState.update { it.copy(config = it.config.copy(mode = mode)) }
        viewModelScope.launch { repository.saveLastConfig(_uiState.value.config) }
    }

    fun updateCategory(category: WordCategory) {
        tapFeedback()
        _uiState.update { it.copy(config = it.config.copy(category = category)) }
        viewModelScope.launch { repository.saveLastConfig(_uiState.value.config) }
    }

    fun updateDifficulty(difficulty: Difficulty) {
        tapFeedback()
        _uiState.update { it.copy(config = it.config.copy(difficulty = difficulty)) }
        viewModelScope.launch { repository.saveLastConfig(_uiState.value.config) }
    }

    fun updateTimerSeconds(seconds: Int) {
        tapFeedback()
        _uiState.update { it.copy(config = it.config.copy(discussionSeconds = seconds)) }
        viewModelScope.launch { repository.saveLastConfig(_uiState.value.config) }
    }

    fun updateQuestionsPerRound(questionsPerRound: QuestionsPerRound) {
        tapFeedback()
        _uiState.update { it.copy(config = it.config.copy(questionsPerRound = questionsPerRound)) }
        viewModelScope.launch { repository.saveLastConfig(_uiState.value.config) }
    }

    fun updateGameLength(length: GameLength) {
        tapFeedback()
        _uiState.update { it.copy(config = it.config.copy(gameLength = length)) }
        viewModelScope.launch { repository.saveLastConfig(_uiState.value.config) }
    }

    fun updateMrWhite(enabled: Boolean) {
        tapFeedback()
        _uiState.update { it.copy(config = it.config.copy(includeMrWhite = enabled)) }
        viewModelScope.launch { repository.saveLastConfig(_uiState.value.config) }
    }

    fun updateMixCustomWords(enabled: Boolean) {
        tapFeedback()
        _uiState.update { it.copy(config = it.config.copy(mixCustomWords = enabled)) }
        viewModelScope.launch { repository.saveLastConfig(_uiState.value.config) }
    }

    // Player setup updates
    fun updatePlayerName(index: Int, name: String) {
        _uiState.update { state ->
            val updated = state.players.mapIndexed { i, p -> if (i == index) p.copy(name = name) else p }
            state.copy(players = updated, playerValidationError = null)
        }
    }

    fun updatePlayerAvatar(index: Int, avatarIndex: Int) {
        tapFeedback()
        _uiState.update { state ->
            val updated = state.players.mapIndexed { i, p -> if (i == index) p.copy(avatarIndex = avatarIndex % 12) else p }
            state.copy(players = updated)
        }
    }

    fun updatePlayerColor(index: Int, colorIndex: Int) {
        tapFeedback()
        _uiState.update { state ->
            val updated = state.players.mapIndexed { i, p -> if (i == index) p.copy(colorIndex = colorIndex % 8) else p }
            state.copy(players = updated)
        }
    }

    fun movePlayer(index: Int, delta: Int) {
        tapFeedback()
        _uiState.update { state ->
            val target = index + delta
            if (target !in state.players.indices) return@update state
            val mutable = state.players.toMutableList()
            val item = mutable.removeAt(index)
            mutable.add(target, item)
            state.copy(players = mutable)
        }
    }

    fun applyRecentPlayer(slotIndex: Int, recent: PlayerSetupEntry) {
        tapFeedback()
        _uiState.update { state ->
            val updated = state.players.mapIndexed { i, p ->
                if (i == slotIndex) p.copy(
                    name = recent.name,
                    avatarIndex = recent.avatarIndex,
                    colorIndex = recent.colorIndex
                ) else p
            }
            state.copy(players = updated, playerValidationError = null)
        }
    }

    fun startNewMatch() {
        val state = _uiState.value
        val validation = GameEngine.validatePlayers(state.players)
        if (validation != PlayerValidationResult.Valid) {
            _uiState.update { it.copy(playerValidationError = validation) }
            return
        }
        tapFeedback()
        launchMatchRound(
            players = state.players,
            existingMatchScores = null,
            matchRound = 1,
            sessionId = UUID.randomUUID().toString(),
            usedWordIds = state.usedWordIds,
            usedQuestionIds = state.usedQuestionIds
        )
    }

    fun startNextMatchRound() {
        val current = _uiState.value.activeSession ?: return
        tapFeedback()
        val entries = current.players.map {
            PlayerSetupEntry(id = it.id, name = it.name, avatarIndex = it.avatarIndex, colorIndex = it.colorIndex)
        }
        launchMatchRound(
            players = entries,
            existingMatchScores = current.matchScores,
            matchRound = current.matchRound + 1,
            sessionId = current.sessionId,
            usedWordIds = current.usedWordIds.toSet(),
            usedQuestionIds = current.usedQuestionIds.toSet()
        )
    }

    private fun launchMatchRound(
        players: List<PlayerSetupEntry>,
        existingMatchScores: Map<String, Int>?,
        matchRound: Int,
        sessionId: String,
        usedWordIds: Set<String>,
        usedQuestionIds: Set<String>
    ) {
        val state = _uiState.value
        val pair = WordDatabase.selectWordPair(
            category = state.config.category,
            difficulty = state.config.difficulty,
            mixCustomWords = state.config.mixCustomWords,
            customCategories = customCategories.value,
            customItems = customPairs.value,
            usedWordIds = usedWordIds
        )
        val catLabel = if (pair.isCustom) {
            customCategories.value.find { it.id == pair.customCategoryId }?.name ?: state.strings.catCustom
        } else {
            state.strings.categoryTitle(pair.category)
        }

        val session = GameEngine.createSession(
            config = state.config,
            playerEntries = players,
            wordPair = pair,
            language = state.settings.language,
            allowEnglishFallback = state.settings.englishFallbackForSerbian,
            categoryLabel = catLabel,
            previousUsedWordIds = usedWordIds,
            previousUsedQuestionIds = usedQuestionIds,
            previousSpecialRoles = lastSpecialRoles,
            existingMatchScores = existingMatchScores,
            matchRound = matchRound,
            sessionId = sessionId,
            previousStarterPlayerId = lastStarterPlayerId
        )
        lastSpecialRoles = session.players
            .filter { it.role != PlayerRole.CIVILIAN }
            .associate { it.name.trim().lowercase() to it.role }
        lastStarterPlayerId = session.speakerSequenceIds.firstOrNull()

        timerJob?.cancel()
        _uiState.update {
            it.copy(
                activeSession = session,
                recoverableSession = null,
                showResumeDialog = false,
                privacyShieldActive = false,
                usedWordIds = session.usedWordIds.toSet(),
                usedQuestionIds = session.usedQuestionIds.toSet(),
                timerFinishedAlert = false,
                currentScreen = AppScreen.ActiveGame
            )
        }
        viewModelScope.launch {
            repository.saveRecentPlayers(players)
            repository.saveActiveSession(session)
        }
    }

    fun playAgainSameTable() {
        startNewMatch()
    }

    // Active game actions
    fun revealRole() {
        val session = _uiState.value.activeSession ?: return
        val s = _uiState.value.settings
        feedback.cardReveal(s.soundEnabled, s.vibrationEnabled)
        val updated = GameEngine.revealCurrentPlayerRole(session)
        updateAndPersistSession(updated)
    }

    fun hideRole() {
        val session = _uiState.value.activeSession ?: return
        val updated = GameEngine.hideCurrentPlayerRole(session)
        if (updated != session) {
            updateAndPersistSession(updated)
        }
    }

    fun acknowledgeRoleAndPass() {
        val session = _uiState.value.activeSession ?: return
        tapFeedback()
        val updated = GameEngine.acknowledgeCurrentPlayerRole(session)
        updateAndPersistSession(updated)
    }

    fun beginActionRound() {
        val session = _uiState.value.activeSession ?: return
        val s = _uiState.value.settings
        feedback.hostCue(s.soundEnabled, s.vibrationEnabled)
        val updated = GameEngine.beginActionRound(session)
        updateAndPersistSession(updated)
    }

    fun advanceGuidedQuestion() {
        val session = _uiState.value.activeSession ?: return
        val s = _uiState.value.settings
        val updated = GameEngine.advanceGuidedQuestion(session)
        if (updated.phase == GamePhase.VOTE_HANDOFF) {
            feedback.timerEnded(s.soundEnabled, s.vibrationEnabled)
        } else {
            feedback.hostCue(s.soundEnabled, s.vibrationEnabled)
        }
        updateAndPersistSession(updated)
    }

    fun setSpeakingOrder(order: SpeakingOrder) {
        val session = _uiState.value.activeSession ?: return
        tapFeedback()
        val updated = GameEngine.toggleSpeakingOrder(session, order)
        updateAndPersistSession(updated)
    }

    private fun pauseTimerIfRunning() {
        timerJob?.cancel()
        val session = _uiState.value.activeSession ?: return
        if (session.timerRunning) {
            val updated = session.copy(timerRunning = false)
            _uiState.update { it.copy(activeSession = updated) }
            persistSession(updated)
        }
    }

    fun startVotingFromHost() {
        val session = _uiState.value.activeSession ?: return
        timerJob?.cancel()
        val s = _uiState.value.settings
        feedback.hostCue(s.soundEnabled, s.vibrationEnabled)
        val updated = GameEngine.startVoting(session)
        _uiState.update { it.copy(activeSession = updated, timerFinishedAlert = false) }
        persistSession(updated)
    }

    fun confirmVoterIdentity() {
        val session = _uiState.value.activeSession ?: return
        tapFeedback()
        val updated = GameEngine.confirmVoterIdentity(session)
        updateAndPersistSession(updated)
    }

    fun castVote(voterId: String, targetId: String) {
        val session = _uiState.value.activeSession ?: return
        val s = _uiState.value.settings
        val updated = GameEngine.castVote(session, voterId, targetId)
        if (updated.phase == GamePhase.VOTE_RESULT) {
            feedback.voteResult(s.soundEnabled, s.vibrationEnabled)
        } else {
            tapFeedback()
        }
        updateAndPersistSession(updated)
    }

    fun castGroupVote(targetId: String) {
        val session = _uiState.value.activeSession ?: return
        val s = _uiState.value.settings
        val updated = GameEngine.castGroupVote(session, targetId)
        if (updated.phase == GamePhase.VOTE_RESULT) {
            feedback.voteResult(s.soundEnabled, s.vibrationEnabled)
            updateAndPersistSession(updated)
        }
    }

    fun triggerPeekFeedback() {
        val s = _uiState.value.settings
        feedback.cardReveal(s.soundEnabled, s.vibrationEnabled)
    }

    fun advanceFromNeutralPass() {
        val session = _uiState.value.activeSession ?: return
        tapFeedback()
        val updated = GameEngine.advanceFromNeutralPass(session)
        updateAndPersistSession(updated)
    }

    fun proceedAfterVoteResult() {
        val session = _uiState.value.activeSession ?: return
        val s = _uiState.value.settings
        val updated = GameEngine.proceedAfterVoteResult(session, s.scoring, s.language)
        updateAndPersistSession(updated)
        when (updated.phase) {
            GamePhase.GUIDED_QUESTION, GamePhase.READY_TO_VOTE -> {
                timerJob?.cancel()
                feedback.hostCue(s.soundEnabled, s.vibrationEnabled)
            }
            GamePhase.ROUND_SUMMARY -> {
                timerJob?.cancel()
                feedback.victory(s.soundEnabled, s.vibrationEnabled)
            }
            GamePhase.VICTORY -> handleVictoryReached(updated)
            else -> timerJob?.cancel()
        }
    }

    fun submitWordGuess(guess: String) {
        val session = _uiState.value.activeSession ?: return
        val s = _uiState.value.settings
        val updated = GameEngine.submitSecretWordGuess(session, guess, s.scoring, s.language)
        updateAndPersistSession(updated)
        when (updated.phase) {
            GamePhase.ROUND_SUMMARY -> {
                timerJob?.cancel()
                feedback.victory(s.soundEnabled, s.vibrationEnabled)
            }
            GamePhase.VICTORY -> handleVictoryReached(updated)
            GamePhase.GUIDED_QUESTION -> {
                timerJob?.cancel()
                feedback.hostCue(s.soundEnabled, s.vibrationEnabled)
            }
            else -> timerJob?.cancel()
        }
    }

    private fun handleVictoryReached(session: GameSession) {
        timerJob?.cancel()
        val s = _uiState.value.settings
        feedback.victory(s.soundEnabled, s.vibrationEnabled)
        if (s.statisticsEnabled && !session.statsRecorded) {
            val marked = session.copy(statsRecorded = true)
            _uiState.update { it.copy(activeSession = marked) }
            viewModelScope.launch {
                repository.recordCompletedMatch(marked)
                repository.saveActiveSession(null)
            }
        } else {
            viewModelScope.launch { repository.saveActiveSession(null) }
        }
    }

    fun returnHomeFromVictory() {
        tapFeedback()
        timerJob?.cancel()
        _uiState.update { it.copy(activeSession = null, currentScreen = AppScreen.Home) }
        viewModelScope.launch { repository.saveActiveSession(null) }
    }

    // Settings
    fun updateLanguage(language: AppLanguage) {
        updateSettings { it.copy(language = language) }
    }

    fun updateSound(enabled: Boolean) {
        updateSettings { it.copy(soundEnabled = enabled) }
    }

    fun updateVibration(enabled: Boolean) {
        updateSettings { it.copy(vibrationEnabled = enabled) }
    }

    fun updateRevealAnimation(enabled: Boolean) {
        updateSettings { it.copy(revealAnimationEnabled = enabled) }
    }

    fun updateEnglishFallback(enabled: Boolean) {
        updateSettings { it.copy(englishFallbackForSerbian = enabled) }
    }

    fun updateStatsEnabled(enabled: Boolean) {
        updateSettings { it.copy(statisticsEnabled = enabled) }
    }

    fun updateScoring(scoring: ScoringConfig) {
        updateSettings { it.copy(scoring = scoring) }
    }

    private fun updateSettings(transform: (AppSettings) -> AppSettings) {
        val next = transform(_uiState.value.settings)
        _uiState.update { it.copy(settings = next) }
        tapFeedback()
        viewModelScope.launch { repository.saveSettings(next) }
    }

    // Custom words
    fun addCustomCategory(name: String) {
        val clean = name.trim()
        if (clean.isEmpty()) return
        tapFeedback()
        val category = CustomWordCategory(id = UUID.randomUUID().toString(), name = clean, enabled = true)
        viewModelScope.launch { repository.saveCustomCategory(category) }
    }

    fun toggleCustomCategory(category: CustomWordCategory) {
        tapFeedback()
        viewModelScope.launch { repository.saveCustomCategory(category.copy(enabled = !category.enabled)) }
    }

    fun deleteCustomCategory(categoryId: String) {
        tapFeedback()
        viewModelScope.launch { repository.deleteCustomCategory(categoryId) }
    }

    fun saveCustomWordPair(existingId: String?, categoryId: String, wordA: String, wordB: String, difficulty: Difficulty) {
        tapFeedback()
        val item = CustomWordPairItem(
            id = existingId ?: UUID.randomUUID().toString(),
            categoryId = categoryId,
            wordA = wordA.trim(),
            wordB = wordB.trim(),
            difficulty = difficulty
        )
        viewModelScope.launch { repository.saveCustomPair(item) }
    }

    fun deleteCustomWordPair(pairId: String) {
        tapFeedback()
        viewModelScope.launch { repository.deleteCustomPair(pairId) }
    }

    fun resetStatistics() {
        tapFeedback()
        viewModelScope.launch { repository.clearAllStatistics() }
    }

    private fun updateAndPersistSession(updated: GameSession) {
        _uiState.update { it.copy(activeSession = updated) }
        persistSession(updated)
    }

    private fun persistSession(session: GameSession) {
        viewModelScope.launch {
            if (session.phase == GamePhase.VICTORY) {
                repository.saveActiveSession(null)
            } else {
                repository.saveActiveSession(session)
            }
        }
    }

    private fun tapFeedback() {
        val s = _uiState.value.settings
        feedback.tap(s.soundEnabled, s.vibrationEnabled)
    }

    override fun onCleared() {
        timerJob?.cancel()
        super.onCleared()
    }
}
