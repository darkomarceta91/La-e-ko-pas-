package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.GamePhase
import com.example.ui.AppScreen
import com.example.ui.GameViewModel
import com.example.ui.screens.CustomWordsScreen
import com.example.ui.screens.GameSetupScreen
import com.example.ui.screens.GuessWordScreen
import com.example.ui.screens.GuidedQuestionScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToPlayScreen
import com.example.ui.screens.PlayerSetupScreen
import com.example.ui.screens.PrivacyShieldOverlay
import com.example.ui.screens.RoleRevealScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.VictoryScreen
import com.example.ui.screens.VotingScreen
import com.example.ui.theme.LiarsTableTheme

class MainActivity : ComponentActivity() {
    private val viewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.light(android.graphics.Color.TRANSPARENT, android.graphics.Color.TRANSPARENT)
        )
        setContent {
            LiarsTableTheme {
                LiarsTableApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
fun LiarsTableApp(viewModel: GameViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val stats by viewModel.playerStats.collectAsStateWithLifecycle()
    val history by viewModel.gameHistory.collectAsStateWithLifecycle()
    val customCategories by viewModel.customCategories.collectAsStateWithLifecycle()
    val customPairs by viewModel.customPairs.collectAsStateWithLifecycle()
    val recentPlayers by viewModel.recentPlayers.collectAsStateWithLifecycle()

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val hasEnabledCustomPairs = customPairs.any { pair ->
        customCategories.any { cat -> cat.id == pair.categoryId && cat.enabled }
    }

    // Intercept system back button for all secondary screens
    BackHandler(enabled = state.currentScreen != AppScreen.Home) {
        if (state.privacyShieldActive) {
            // Stay behind privacy shield until player confirms they are alone
        } else {
            viewModel.navigateBack()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Crossfade(
            targetState = state.currentScreen,
            animationSpec = tween(260),
            label = "app_screen_crossfade"
        ) { screen ->
            when (screen) {
                AppScreen.Home -> {
                    HomeScreen(
                        strings = state.strings,
                        hasActiveResume = (state.activeSession != null && state.activeSession?.phase != GamePhase.VICTORY) ||
                            state.recoverableSession != null,
                        showResumeDialog = state.showResumeDialog,
                        onNewGame = { viewModel.navigateTo(AppScreen.GameSetup) },
                        onResumeGame = {
                            if (state.recoverableSession != null) viewModel.resumeRecoverableGame()
                            else viewModel.openResumeFromHome()
                        },
                        onDiscardResume = { viewModel.discardRecoverableGame() },
                        onHowToPlay = { viewModel.navigateTo(AppScreen.HowToPlay) },
                        onStatistics = { viewModel.navigateTo(AppScreen.Statistics) },
                        onSettings = { viewModel.navigateTo(AppScreen.Settings) }
                    )
                }

                AppScreen.GameSetup -> {
                    GameSetupScreen(
                        strings = state.strings,
                        config = state.config,
                        settings = state.settings,
                        hasEnabledCustomPairs = hasEnabledCustomPairs,
                        onBack = { viewModel.navigateBack() },
                        onPlayerCountChange = { viewModel.updatePlayerCount(it) },
                        onModeChange = { viewModel.updateGameMode(it) },
                        onCategoryChange = { viewModel.updateCategory(it) },
                        onDifficultyChange = { viewModel.updateDifficulty(it) },
                        onQuestionsPerRoundChange = { viewModel.updateQuestionsPerRound(it) },
                        onGameLengthChange = { viewModel.updateGameLength(it) },
                        onMrWhiteChange = { viewModel.updateMrWhite(it) },
                        onMixCustomChange = { viewModel.updateMixCustomWords(it) },
                        onStatsToggleChange = { viewModel.updateStatsEnabled(it) },
                        onLanguageChange = { viewModel.updateLanguage(it) },
                        onNext = { viewModel.navigateTo(AppScreen.PlayerSetup) }
                    )
                }

                AppScreen.PlayerSetup -> {
                    PlayerSetupScreen(
                        strings = state.strings,
                        players = state.players,
                        recentPlayers = recentPlayers,
                        validationError = state.playerValidationError,
                        onBack = { viewModel.navigateBack() },
                        onNameChange = { idx, name -> viewModel.updatePlayerName(idx, name) },
                        onAvatarChange = { idx, av -> viewModel.updatePlayerAvatar(idx, av) },
                        onColorChange = { idx, col -> viewModel.updatePlayerColor(idx, col) },
                        onMovePlayer = { idx, delta -> viewModel.movePlayer(idx, delta) },
                        onApplyRecent = { idx, recent -> viewModel.applyRecentPlayer(idx, recent) },
                        onStartGame = { viewModel.startNewMatch() }
                    )
                }

                AppScreen.ActiveGame -> {
                    val session = state.activeSession
                    if (session == null) {
                        androidx.compose.runtime.LaunchedEffect(Unit) {
                            viewModel.navigateTo(AppScreen.Home)
                        }
                    } else {
                        when (session.phase) {
                            GamePhase.ROLE_REVEAL_HANDOFF,
                            GamePhase.ROLE_REVEAL_SHOWN,
                            GamePhase.READY_TO_PLAY -> {
                                RoleRevealScreen(
                                    strings = state.strings,
                                    session = session,
                                    animateReveal = state.settings.revealAnimationEnabled,
                                    onReveal = { viewModel.revealRole() },
                                    onHide = { viewModel.hideRole() },
                                    onAcknowledgeAndHide = { viewModel.acknowledgeRoleAndPass() },
                                    onBeginActionRound = { viewModel.beginActionRound() },
                                    onExitHome = { viewModel.navigateBack() }
                                )
                            }

                            GamePhase.GUIDED_QUESTION,
                            GamePhase.GUIDED_QUESTION_PASS,
                            GamePhase.READY_TO_VOTE -> {
                                GuidedQuestionScreen(
                                    strings = state.strings,
                                    session = session,
                                    onBack = { viewModel.navigateBack() },
                                    onAllAnswered = { viewModel.advanceGuidedQuestion() },
                                    onStartVoting = { viewModel.startVotingFromHost() }
                                )
                            }

                            GamePhase.VOTE_HANDOFF,
                            GamePhase.VOTE_SELECT,
                            GamePhase.VOTE_NEUTRAL_PASS,
                            GamePhase.VOTE_RESULT -> {
                                VotingScreen(
                                    strings = state.strings,
                                    session = session,
                                    onBack = { viewModel.navigateBack() },
                                    onConfirmVoterIdentity = { viewModel.confirmVoterIdentity() },
                                    onCastVote = { voter, target -> viewModel.castVote(voter, target) },
                                    onCastGroupVote = { target -> viewModel.castGroupVote(target) },
                                    onAdvanceFromNeutralPass = { viewModel.advanceFromNeutralPass() },
                                    onProceedResult = { viewModel.proceedAfterVoteResult() }
                                )
                            }

                            GamePhase.GUESS_WORD -> {
                                GuessWordScreen(
                                    strings = state.strings,
                                    session = session,
                                    onBack = { viewModel.navigateBack() },
                                    onSubmitGuess = { viewModel.submitWordGuess(it) }
                                )
                            }

                            GamePhase.ROUND_SUMMARY,
                            GamePhase.VICTORY -> {
                                VictoryScreen(
                                    strings = state.strings,
                                    session = session,
                                    onNextMatchRound = { viewModel.startNextMatchRound() },
                                    onPlayAgain = { viewModel.playAgainSameTable() },
                                    onBackToHome = { viewModel.returnHomeFromVictory() }
                                )
                            }
                        }
                    }
                }

                AppScreen.HowToPlay -> {
                    HowToPlayScreen(
                        strings = state.strings,
                        scoring = state.settings.scoring,
                        onBack = { viewModel.navigateBack() },
                        onPlayNow = { viewModel.navigateTo(AppScreen.GameSetup) }
                    )
                }

                AppScreen.Statistics -> {
                    StatisticsScreen(
                        strings = state.strings,
                        stats = stats,
                        history = history,
                        onBack = { viewModel.navigateBack() },
                        onResetStats = { viewModel.resetStatistics() }
                    )
                }

                AppScreen.Settings -> {
                    SettingsScreen(
                        strings = state.strings,
                        settings = state.settings,
                        onBack = { viewModel.navigateBack() },
                        onLanguageChange = { viewModel.updateLanguage(it) },
                        onSoundChange = { viewModel.updateSound(it) },
                        onVibrationChange = { viewModel.updateVibration(it) },
                        onRevealAnimChange = { viewModel.updateRevealAnimation(it) },
                        onEnglishFallbackChange = { viewModel.updateEnglishFallback(it) },
                        onStatsEnabledChange = { viewModel.updateStatsEnabled(it) },
                        onScoringChange = { viewModel.updateScoring(it) },
                        onOpenCustomWords = { viewModel.navigateTo(AppScreen.CustomWords) }
                    )
                }

                AppScreen.CustomWords -> {
                    CustomWordsScreen(
                        strings = state.strings,
                        categories = customCategories,
                        pairs = customPairs,
                        onBack = { viewModel.navigateBack() },
                        onAddCategory = { viewModel.addCustomCategory(it) },
                        onToggleCategory = { viewModel.toggleCustomCategory(it) },
                        onDeleteCategory = { viewModel.deleteCustomCategory(it) },
                        onSavePair = { id, catId, a, b, diff ->
                            viewModel.saveCustomWordPair(id, catId, a, b, diff)
                        },
                        onDeletePair = { viewModel.deleteCustomWordPair(it) }
                    )
                }
            }
        }

        if (state.privacyShieldActive) {
            PrivacyShieldOverlay(
                strings = state.strings,
                onDismiss = { viewModel.dismissPrivacyShield() }
            )
        }
    }
}
