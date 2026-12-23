package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.GameHistoryRecord
import com.example.data.model.PlayerStatsRecord
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldDivider
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryConfirmDialog
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.Danger
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun StatisticsScreen(
    strings: AppStrings,
    stats: List<PlayerStatsRecord>,
    history: List<GameHistoryRecord>,
    onBack: () -> Unit,
    onResetStats: () -> Unit
) {
    var showResetConfirm by remember { mutableStateOf(false) }
    val topPlayer = stats.maxByOrNull { it.totalScore }
    val bestStreak = stats.maxOfOrNull { it.longestStreak } ?: 0

    TableBackdropBox(showImage = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            ScreenTopBar(
                title = strings.statistics,
                onBack = onBack,
                backContentDescription = strings.back
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(text = strings.statsSubtitle, style = MaterialTheme.typography.bodyMedium)

                // Overview KPI row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    KpiCard(strings.totalGamesLabel, "${history.size}", Modifier.weight(1f))
                    KpiCard(strings.topPlayerLabel, topPlayer?.playerName?.take(9) ?: "—", Modifier.weight(1f))
                    KpiCard(strings.bestStreakLabel, "$bestStreak", Modifier.weight(1f))
                }

                if (stats.isEmpty()) {
                    LuxuryCard(contentPadding = PaddingValues(28.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.noStatsYet,
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    SectionLabel(strings.leaderboardTitle)
                    stats.forEachIndexed { idx, record ->
                        LuxuryCard(
                            highlighted = idx == 0,
                            backgroundColor = if (idx == 0) com.example.ui.theme.YellowSurface else com.example.ui.theme.CardWhite,
                            borderColorOverride = if (idx == 0) com.example.ui.theme.YellowAccent else com.example.ui.theme.SoftBorder,
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${record.playerName}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = if (idx == 0) GoldAccent else TextPrimary
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = "${strings.winsLabel}: ${record.wins} • ${strings.lossesLabel}: ${record.losses} • ${strings.winRateLabel}: ${record.winRatePercent}%",
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = String.format(
                                            strings.roleCountsFormat,
                                            record.timesImposter,
                                            record.timesUndercover,
                                            record.timesMrWhite
                                        ) + " • ${strings.streakShortLabel} ${record.longestStreak}",
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "${record.totalScore}",
                                        style = MaterialTheme.typography.headlineMedium.copy(
                                            color = GoldAccent,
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

                    if (history.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        SectionLabel(strings.matchHistoryTitle)
                        LuxuryCard(contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth()) {
                            history.take(15).forEachIndexed { idx, match ->
                                Column(modifier = Modifier.fillMaxWidth()) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = strings.modeTitle(match.mode),
                                            style = MaterialTheme.typography.titleMedium.copy(color = GoldAccent)
                                        )
                                        Text(
                                            text = "${match.playerCount} ${strings.playersUnit}",
                                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = "${strings.winnerTitle(match.winnerTeam)} • ${match.civilianWord}",
                                        style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                                    )
                                    if (idx < history.take(15).lastIndex) {
                                        GoldDivider(modifier = Modifier.padding(vertical = 10.dp))
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    OutlinedButton(
                        onClick = { showResetConfirm = true },
                        border = BorderStroke(1.dp, Danger.copy(alpha = 0.6f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Danger),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("stats_reset_button")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = null, tint = Danger)
                        Text("  ${strings.resetStatsButton}", style = MaterialTheme.typography.labelLarge.copy(color = Danger))
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showResetConfirm) {
        LuxuryConfirmDialog(
            title = strings.resetStatsConfirmTitle,
            message = strings.resetStatsConfirmBody,
            confirmText = strings.reset,
            dismissText = strings.cancel,
            destructive = true,
            onConfirm = {
                showResetConfirm = false
                onResetStats()
            },
            onDismiss = { showResetConfirm = false }
        )
    }
}

@Composable
private fun KpiCard(label: String, value: String, modifier: Modifier = Modifier) {
    LuxuryCard(contentPadding = PaddingValues(14.dp), modifier = modifier) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(color = GoldAccent, fontWeight = FontWeight.Bold),
                maxLines = 1
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted),
                maxLines = 1
            )
        }
    }
}
