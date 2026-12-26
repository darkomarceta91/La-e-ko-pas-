package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppScreen
import com.example.data.GamePhase
import com.example.data.translations.stringsFor
import com.example.ui.GameViewModel
import com.example.ui.screens.CustomWordsScreen
import com.example.ui.screens.DiscussionTimerScreen
import com.example.ui.screens.GameSetupScreen
import com.example.ui.screens.GuessWordScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.HowToPlayScreen
import com.example.ui.screens.PlayerSetupScreen
import com.example.ui.screens.PrivacyShieldOverlay
import com.example.ui.screens.RoleRevealScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StatisticsScreen
import com.example.ui.screens.VictoryScreen
import com.example.ui.screens.VotingScreen
import com.example.ui.theme.LazesKoPasTheme

class MainActivity : ComponentActivity() {
    private val gameViewModel: GameViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        setContent {
            val state by gameViewModel.state.collectAsStateWithLifecycle()
            val darkMode = state.settings.darkModeEnabled

            SideEffect {
                val barStyle = if (darkMode) {
                    SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
                } else {
                    SystemBarStyle.light(
                        scrim = android.graphics.Color.TRANSPARENT,
                        darkScrim = android.graphics.Color.TRANSPARENT,
                    )
                }
                enableEdgeToEdge(
                    statusBarStyle = barStyle,
                    navigationBarStyle = barStyle,
                )
            }

            LazesKoPasTheme(darkMode = darkMode) {
                LazesKoPasApp(viewModel = gameViewModel)
            }
        }
    }
}

@Composable
private fun LazesKoPasApp(viewModel: GameViewModel) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val strings = remember(state.settings.language) { stringsFor(state.settings.language) }
    val lifecycleOwner = LocalLifecycleOwner.current

    // Trigger privacy shield immediately when leaving the app while a secret card is visible
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_PAUSE) {
                viewModel.onAppBackgrounded()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val activeSession = state.activeSession
    val navKey = when (state.screen) {
        AppScreen.ACTIVE_GAME -> {
            when (activeSession?.phase) {
                GamePhase.ROLE_REVEAL_HANDOFF, GamePhase.ROLE_REVEAL_SHOWN, GamePhase.READY_TO_PLAY -> "active_reveal"
                GamePhase.GUIDED_QUESTION, GamePhase.GUIDED_QUESTION_PASS, GamePhase.READY_TO_VOTE -> "active_timer_${activeSession.currentRound}"
                GamePhase.VOTE_HANDOFF, GamePhase.VOTE_SELECT, GamePhase.VOTE_NEUTRAL_PASS, GamePhase.VOTE_RESULT -> "active_vote_${activeSession.phase}"
                GamePhase.GUESS_WORD -> "active_guess"
                GamePhase.ROUND_SUMMARY, GamePhase.VICTORY -> "active_victory_${activeSession.phase}"
                null -> "home"
            }
        }
        else -> state.screen.name
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = navKey,
            transitionSpec = {
                (fadeIn(tween(240)) + scaleIn(tween(260), initialScale = 0.97f)) togetherWith
                    fadeOut(tween(180))
            },
            label = "screenTransition",
        ) { _ ->
            when (state.screen) {
                AppScreen.HOME -> HomeScreen(
                    strings = strings,
                    hasActiveSession = activeSession != null && activeSession.phase != GamePhase.VICTORY,
                    showResumePrompt = state.showResumePrompt && activeSession != null && activeSession.phase != GamePhase.VICTORY,
                    onNewGame = { viewModel.navigateTo(AppScreen.GAME_SETUP) },
                    onResumeGame = viewModel::resumeGame,
                    onDismissResume = viewModel::dismissResumePrompt,
                    onDiscardSavedGame = viewModel::discardSavedGame,
                    onOpenHowToPlay = { viewModel.navigateTo(AppScreen.HOW_TO_PLAY) },
                    onOpenStatistics = { viewModel.navigateTo(AppScreen.STATISTICS) },
                    onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                )

                AppScreen.GAME_SETUP -> GameSetupScreen(
                    strings = strings,
                    config = state.config,
                    language = state.settings.language,
                    statisticsEnabled = state.settings.statisticsEnabled,
                    hasCustomWordPairs = state.hasCustomWordPairs,
                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                    onUpdateConfig = viewModel::updateConfig,
                    onChangeLanguage = viewModel::changeLanguage,
                    onToggleStats = { enabled ->
                        viewModel.updateSettings { it.copy(statisticsEnabled = enabled) }
                    },
                    onContinueToPlayers = viewModel::continueToPlayers,
                )

                AppScreen.PLAYER_SETUP -> PlayerSetupScreen(
                    strings = strings,
                    players = state.players,
                    recentPlayers = state.recentPlayers,
                    onBack = { viewModel.navigateTo(AppScreen.GAME_SETUP) },
                    onUpdatePlayer = viewModel::updatePlayer,
                    onMovePlayer = viewModel::movePlayer,
                    onStartGame = viewModel::startGame,
                )

                AppScreen.ACTIVE_GAME -> {
                    if (activeSession == null) {
                        HomeScreen(
                            strings = strings,
                            hasActiveSession = false,
                            showResumePrompt = false,
                            onNewGame = { viewModel.navigateTo(AppScreen.GAME_SETUP) },
                            onResumeGame = viewModel::resumeGame,
                            onDismissResume = viewModel::dismissResumePrompt,
                            onDiscardSavedGame = viewModel::discardSavedGame,
                            onOpenHowToPlay = { viewModel.navigateTo(AppScreen.HOW_TO_PLAY) },
                            onOpenStatistics = { viewModel.navigateTo(AppScreen.STATISTICS) },
                            onOpenSettings = { viewModel.navigateTo(AppScreen.SETTINGS) },
                        )
                    } else {
                        when (activeSession.phase) {
                            GamePhase.ROLE_REVEAL_HANDOFF,
                            GamePhase.ROLE_REVEAL_SHOWN,
                            GamePhase.READY_TO_PLAY,
                            -> RoleRevealScreen(
                                strings = strings,
                                session = activeSession,
                                animateEnabled = state.settings.revealAnimationEnabled,
                                onExitToHome = { viewModel.exitToHomeFromGame(clearIfFinished = false) },
                                onReveal = viewModel::revealRole,
                                onHide = viewModel::hideRole,
                                onAcknowledge = viewModel::acknowledgeRole,
                                onStartRound = viewModel::startGuidedQuestions,
                            )

                            GamePhase.GUIDED_QUESTION,
                            GamePhase.GUIDED_QUESTION_PASS,
                            GamePhase.READY_TO_VOTE,
                            -> DiscussionTimerScreen(
                                strings = strings,
                                session = activeSession,
                                animateEnabled = state.settings.revealAnimationEnabled,
                                onExitToHome = { viewModel.exitToHomeFromGame(clearIfFinished = false) },
                                onTimerTickCue = viewModel::timerTickCue,
                                onStopAndVote = viewModel::stopDiscussionAndVote,
                            )

                            GamePhase.VOTE_HANDOFF,
                            GamePhase.VOTE_SELECT,
                            GamePhase.VOTE_NEUTRAL_PASS,
                            GamePhase.VOTE_RESULT,
                            -> VotingScreen(
                                strings = strings,
                                session = activeSession,
                                animateEnabled = state.settings.revealAnimationEnabled,
                                onExitToHome = { viewModel.exitToHomeFromGame(clearIfFinished = false) },
                                onOpenBallot = viewModel::openVoterBallot,
                                onCastSecretVote = viewModel::castSecretVote,
                                onNextVoter = viewModel::advanceToNextVoter,
                                onProceedAfterResult = viewModel::proceedAfterVoteResult,
                            )

                            GamePhase.GUESS_WORD -> GuessWordScreen(
                                strings = strings,
                                session = activeSession,
                                animateEnabled = state.settings.revealAnimationEnabled,
                                onExitToHome = { viewModel.exitToHomeFromGame(clearIfFinished = false) },
                                onSubmitGuess = viewModel::submitSecretWordGuess,
                            )

                            GamePhase.ROUND_SUMMARY,
                            GamePhase.VICTORY,
                            -> VictoryScreen(
                                strings = strings,
                                session = activeSession,
                                animateEnabled = state.settings.revealAnimationEnabled,
                                onNextRound = viewModel::nextMatchRound,
                                onPlayAgain = viewModel::playAgain,
                                onBackToHome = { viewModel.exitToHomeFromGame(clearIfFinished = true) },
                            )
                        }
                    }
                }

                AppScreen.HOW_TO_PLAY -> HowToPlayScreen(
                    strings = strings,
                    scoring = state.settings.scoring,
                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                    onPlayNow = { viewModel.navigateTo(AppScreen.GAME_SETUP) },
                )

                AppScreen.STATISTICS -> StatisticsScreen(
                    strings = strings,
                    stats = state.stats,
                    history = state.history,
                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                    onResetStats = viewModel::resetStatistics,
                )

                AppScreen.SETTINGS -> SettingsScreen(
                    strings = strings,
                    settings = state.settings,
                    onBack = { viewModel.navigateTo(AppScreen.HOME) },
                    onOpenCustomWords = { viewModel.navigateTo(AppScreen.CUSTOM_WORDS) },
                    onUpdateSettings = viewModel::updateSettings,
                )

                AppScreen.CUSTOM_WORDS -> CustomWordsScreen(
                    strings = strings,
                    categories = state.customCategories,
                    pairs = state.customPairs,
                    onBack = { viewModel.navigateTo(AppScreen.SETTINGS) },
                    onAddCategory = viewModel::addCustomCategory,
                    onToggleCategory = viewModel::toggleCustomCategory,
                    onDeleteCategory = viewModel::deleteCustomCategory,
                    onSavePair = viewModel::saveCustomPair,
                    onDeletePair = viewModel::deleteCustomPair,
                )
            }
        }

        if (state.privacyMasked) {
            PrivacyShieldOverlay(
                strings = strings,
                onDismiss = viewModel::dismissPrivacyShield,
            )
        }
    }
}
