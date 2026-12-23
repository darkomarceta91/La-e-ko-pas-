package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameMode
import com.example.data.model.GamePhase
import com.example.data.model.GameSession
import com.example.data.model.PlayerRole
import com.example.data.model.WinnerTeam
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySecondaryButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.SectionLabel
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.Danger
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.PrimarySurface
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.Success
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBackground

@Composable
fun VictoryScreen(
    strings: AppStrings,
    session: GameSession,
    onNextMatchRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToHome: () -> Unit
) {
    val isRoundSummary = session.phase == GamePhase.ROUND_SUMMARY
    val winnerTeam = session.winnerTeam ?: WinnerTeam.CIVILIANS
    val winnerAccent = when (winnerTeam) {
        WinnerTeam.CIVILIANS -> Success
        WinnerTeam.IMPOSTER -> Danger
        WinnerTeam.UNDERCOVER -> com.example.ui.theme.BlueAccent
        WinnerTeam.MR_WHITE -> TextPrimary
    }
    val winnerSet = session.winnerPlayerIds.toSet()
    val sortedStandings = session.players.sortedByDescending { session.matchScores[it.id] ?: 0 }
    val matchChampion = sortedStandings.firstOrNull()
    var showHero by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { showHero = true }

    TableBackdropBox(showImage = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                AnimatedVisibility(
                    visible = showHero,
                    enter = fadeIn(tween(450)) + scaleIn(tween(450), initialScale = 0.9f)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(82.dp)
                                .clip(CircleShape)
                                .background(winnerAccent.copy(alpha = 0.16f))
                                .border(1.5.dp, winnerAccent, CircleShape)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = strings.victoryTitle,
                                tint = winnerAccent,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = if (isRoundSummary) {
                                "${strings.roundSummaryTitle}  •  ${String.format(strings.matchRoundFormat, session.matchRound, session.matchTotalRounds)}"
                            } else {
                                "${strings.victoryTitle}  •  ${String.format(strings.matchRoundFormat, session.matchRound, session.matchTotalRounds)}"
                            },
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = TextSecondary,
                                letterSpacing = 0.8.sp
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.winnerTitle(winnerTeam),
                            style = MaterialTheme.typography.displayMedium.copy(color = winnerAccent),
                            textAlign = TextAlign.Center
                        )
                        if (!isRoundSummary && matchChampion != null) {
                            Spacer(modifier = Modifier.height(10.dp))
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = com.example.ui.theme.YellowSurface,
                                border = BorderStroke(1.dp, com.example.ui.theme.YellowAccent)
                            ) {
                                Text(
                                    text = "${strings.matchWinnerLabel}: ${matchChampion.name.uppercase()} (${session.matchScores[matchChampion.id] ?: 0} ${strings.pointsShort})",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.Bold
                                    ),
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }
                        if (!session.lastGuessText.isNullOrBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            val outcome = if (session.lastGuessCorrect == true) {
                                String.format(strings.guessOutcomeCorrect, session.lastGuessText)
                            } else {
                                String.format(strings.guessOutcomeWrong, session.lastGuessText)
                            }
                            Text(
                                text = outcome,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = if (session.lastGuessCorrect == true) GoldAccent else TextSecondary
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }

                // Secret word reveal card
                LuxuryCard(
                    highlighted = false,
                    backgroundColor = PrimarySurface,
                    borderColorOverride = com.example.ui.theme.BlueAccent.copy(alpha = 0.35f),
                    contentPadding = PaddingValues(18.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = strings.secretWordRevealLabel,
                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = session.civilianWord.uppercase(),
                                style = MaterialTheme.typography.headlineMedium.copy(color = GoldAccent)
                            )
                        }
                        if (session.config.mode == GameMode.UNDERCOVER) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = strings.altWordRevealLabel,
                                    style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = session.altWord.uppercase(),
                                    style = MaterialTheme.typography.headlineMedium.copy(color = TextPrimary)
                                )
                            }
                        }
                    }
                }

                // Full role reveal & score breakdown
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionLabel(strings.allRolesTitle)
                    session.players.forEach { p ->
                        val isWinner = winnerSet.contains(p.id)
                        val roleAccent = when (p.role) {
                            PlayerRole.CIVILIAN -> Success
                            PlayerRole.IMPOSTER -> Danger
                            PlayerRole.UNDERCOVER -> com.example.ui.theme.BlueAccent
                            PlayerRole.MR_WHITE -> TextPrimary
                        }
                        val breakdown = session.playerScoreBreakdown[p.id]
                        LuxuryCard(
                            highlighted = isWinner,
                            backgroundColor = if (isWinner) com.example.ui.theme.YellowSurface else PrimarySurface,
                            borderColorOverride = if (isWinner) com.example.ui.theme.YellowAccent else com.example.ui.theme.SoftBorder,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PlayerAvatarBadge(
                                    avatarIndex = p.avatarIndex,
                                    colorIndex = p.colorIndex,
                                    size = 44.dp,
                                    highlighted = isWinner,
                                    dimmed = !p.isAlive
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Text(
                                            text = p.name,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = if (isWinner) TextPrimary else TextSecondary
                                            )
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = if (p.isAlive) Success.copy(alpha = 0.14f) else Danger.copy(alpha = 0.14f)
                                        ) {
                                            Text(
                                                text = if (p.isAlive) strings.survivedTag else strings.eliminatedTag,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = if (p.isAlive) Success else Danger,
                                                    fontSize = 9.sp
                                                ),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = strings.roleTitle(p.role) +
                                            if (p.secretWord != null) " • ${p.secretWord}" else " • ${strings.noWordLabel}",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = roleAccent)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "+${breakdown?.total ?: p.roundScore}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = if ((breakdown?.total ?: 0) > 0) GoldAccent else TextMuted,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Text(
                                        text = strings.pointsShort,
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                    )
                                }
                            }
                        }
                    }
                }

                // Cumulative Match Scoreboard
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionLabel(strings.cumulativeScoreboardTitle)
                    LuxuryCard(contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth()) {
                        sortedStandings.forEachIndexed { rank, p ->
                            val totalScore = session.matchScores[p.id] ?: 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "#${rank + 1}",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (rank == 0) GoldAccent else TextMuted
                                    ),
                                    modifier = Modifier.width(28.dp)
                                )
                                PlayerAvatarBadge(p.avatarIndex, p.colorIndex, size = 34.dp, highlighted = rank == 0)
                                Text(
                                    text = p.name,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = if (rank == 0) GoldAccent else TextPrimary,
                                        fontWeight = if (rank == 0) FontWeight.Bold else FontWeight.Medium
                                    ),
                                    modifier = Modifier.weight(1f)
                                )
                                Text(
                                    text = "$totalScore ${strings.pointsShort}",
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        color = GoldAccent,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            if (rank < sortedStandings.lastIndex) {
                                GoldDivider(modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }

                // Voting history summary
                if (session.history.isNotEmpty()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SectionLabel(strings.votingHistoryTitle)
                        LuxuryCard(contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth()) {
                            session.history.forEachIndexed { idx, entry ->
                                val elimName = session.players.find { it.id == entry.eliminatedPlayerId }?.name
                                val summaryText = when {
                                    entry.wasTie && !entry.isRunoff -> strings.tieRoundSummary
                                    entry.wasTie && entry.isRunoff -> strings.noEliminationSummary
                                    elimName != null -> String.format(strings.eliminatedSummary, elimName)
                                    else -> strings.noEliminationSummary
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = String.format(strings.roundLabel, entry.round) +
                                            if (entry.isRunoff) " (${strings.runoffSuffix})" else "",
                                        style = MaterialTheme.typography.labelMedium.copy(color = GoldAccent)
                                    )
                                    Text(
                                        text = summaryText,
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                                    )
                                }
                                if (idx < session.history.lastIndex) {
                                    GoldDivider(modifier = Modifier.padding(vertical = 6.dp))
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                color = VoidBackground.copy(alpha = 0.94f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (isRoundSummary) {
                        GoldPrimaryButton(
                            text = "${strings.nextMatchRoundButton} (${session.matchRound + 1}/${session.matchTotalRounds})",
                            onClick = onNextMatchRound,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "round_summary_next_button"
                        )
                        LuxurySecondaryButton(
                            text = strings.backToHome,
                            onClick = onBackToHome,
                            icon = Icons.Rounded.Home,
                            testTag = "round_summary_home_button"
                        )
                    } else {
                        GoldPrimaryButton(
                            text = strings.playAgain,
                            onClick = onPlayAgain,
                            icon = Icons.Rounded.Replay,
                            testTag = "victory_play_again_button"
                        )
                        LuxurySecondaryButton(
                            text = strings.backToHome,
                            onClick = onBackToHome,
                            icon = Icons.Rounded.Home,
                            testTag = "victory_home_button"
                        )
                    }
                }
            }
        }
    }
}
