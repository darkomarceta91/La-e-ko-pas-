package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameHistoryRecord
import com.example.data.GameMode
import com.example.data.PlayerStatsRecord
import com.example.data.translations.AppStrings
import com.example.data.translations.fmt
import com.example.data.translations.modeTitle
import com.example.data.translations.winnerTitle
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryConfirmDialog
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.AppColors
import java.text.DateFormat
import java.util.Date

@Composable
fun StatisticsScreen(
    strings: AppStrings,
    stats: List<PlayerStatsRecord>,
    history: List<GameHistoryRecord>,
    onBack: () -> Unit,
    onResetStats: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var confirmResetOpen by remember { mutableStateOf(false) }

    val totalMatches = history.size
    val topPlayer = stats.firstOrNull()?.playerName ?: "—"
    val bestStreak = stats.maxOfOrNull { it.longestStreak } ?: 0
    val dateFormat = remember { DateFormat.getDateInstance(DateFormat.SHORT) }

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = strings.statistics,
                onBack = onBack,
                backLabel = strings.back,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = strings.statsSubtitle,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.MutedGrey,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                // 3 KPI Cards
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    KpiCard(
                        label = strings.totalGamesLabel,
                        value = totalMatches.toString(),
                        icon = Icons.Rounded.BarChart,
                        color = AppColors.BlueDark,
                        bg = AppColors.BlueSurface,
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        label = strings.topPlayerLabel,
                        value = topPlayer,
                        icon = Icons.Rounded.EmojiEvents,
                        color = AppColors.YellowDark,
                        bg = AppColors.YellowSurface,
                        modifier = Modifier.weight(1f),
                    )
                    KpiCard(
                        label = strings.bestStreakLabel,
                        value = bestStreak.toString(),
                        icon = Icons.Rounded.LocalFireDepartment,
                        color = AppColors.CoralDark,
                        bg = AppColors.CoralSurface,
                        modifier = Modifier.weight(1f),
                    )
                }

                if (stats.isEmpty() && history.isEmpty()) {
                    LuxuryCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(56.dp)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(AppColors.SoftNeutral),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.BarChart,
                                    contentDescription = null,
                                    tint = AppColors.SubtleGrey,
                                    modifier = Modifier.size(28.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = strings.noStatsYet,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.MutedGrey,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    if (stats.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionLabel(
                                text = strings.leaderboardTitle,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            stats.forEachIndexed { idx, record ->
                                LuxuryCard {
                                    Column(modifier = Modifier.padding(16.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Row(
                                                modifier = Modifier.weight(1f),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(28.dp)
                                                        .clip(CircleShape)
                                                        .background(if (idx == 0) AppColors.YellowAccent else AppColors.SoftNeutral),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Text(
                                                        text = "${idx + 1}",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.Black,
                                                        color = if (idx == 0) AppColors.Charcoal else AppColors.MutedGrey,
                                                    )
                                                }
                                                Text(
                                                    text = record.playerName,
                                                    fontSize = 16.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = AppColors.Charcoal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            SoftPillBadge(
                                                text = "${record.totalScore} ${strings.pointsShort}",
                                                backgroundColor = AppColors.MintSurface,
                                                textColor = AppColors.MintText,
                                            )
                                        }

                                        Spacer(modifier = Modifier.height(12.dp))
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(14.dp))
                                                .background(AppColors.WarmBg)
                                                .padding(vertical = 10.dp, horizontal = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceEvenly,
                                        ) {
                                            MiniStat(strings.winsLabel, record.wins.toString(), Modifier.weight(1f))
                                            MiniStat(strings.lossesLabel, record.losses.toString(), Modifier.weight(1f))
                                            MiniStat(strings.winRateLabel, "${record.winRatePercent}%", Modifier.weight(1f))
                                            MiniStat(strings.streakShortLabel, record.currentStreak.toString(), Modifier.weight(1f))
                                        }

                                        Spacer(modifier = Modifier.height(10.dp))
                                        Text(
                                            text = fmt(
                                                strings.roleCountsFormat,
                                                record.timesImposter,
                                                record.timesUndercover,
                                                record.timesMrWhite,
                                            ),
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.MutedGrey,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    if (history.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionLabel(
                                text = strings.matchHistoryTitle,
                                modifier = Modifier.padding(horizontal = 4.dp),
                            )
                            history.take(15).forEach { item ->
                                LuxuryCard {
                                    Column(modifier = Modifier.padding(14.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                        ) {
                                            Text(
                                                text = strings.winnerTitle(item.winnerTeam),
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AppColors.Charcoal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .padding(end = 8.dp),
                                            )
                                            SoftPillBadge(
                                                text = strings.modeTitle(item.mode),
                                                backgroundColor = AppColors.BlueSurface,
                                                textColor = AppColors.BlueDark,
                                            )
                                        }
                                        Spacer(modifier = Modifier.height(6.dp))
                                        val wordsText = if (
                                            item.mode == GameMode.UNDERCOVER &&
                                            item.altWord.isNotBlank() &&
                                            item.altWord != item.civilianWord
                                        ) {
                                            "${item.civilianWord} / ${item.altWord}"
                                        } else {
                                            item.civilianWord
                                        }
                                        Text(
                                            text = "$wordsText • ${item.winnerNames}",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = AppColors.MutedGrey,
                                        )
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(
                                            text = "${dateFormat.format(Date(item.playedAtMillis))} • ${item.playerCount} ${strings.playersUnit}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Medium,
                                            color = AppColors.SubtleGrey,
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Reset Statistics
                    OutlinedButton(
                        onClick = { confirmResetOpen = true },
                        shape = RoundedCornerShape(18.dp),
                        border = BorderStroke(1.5.dp, AppColors.Coral),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = AppColors.CoralSurface,
                            contentColor = AppColors.CoralDark,
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 6.dp)
                            .height(50.dp)
                            .testTag("reset_stats_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.resetStatsButton,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold,
                        )
                    }
                }
            }
        }

        LuxuryConfirmDialog(
            open = confirmResetOpen,
            title = strings.resetStatsConfirmTitle,
            body = strings.resetStatsConfirmBody,
            confirmText = strings.delete,
            cancelText = strings.cancel,
            destructive = true,
            onConfirm = {
                confirmResetOpen = false
                onResetStats()
            },
            onCancel = { confirmResetOpen = false },
        )
    }
}

@Composable
private fun KpiCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    bg: Color,
    modifier: Modifier = Modifier,
) {
    LuxuryCard(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(bg),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(18.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                fontSize = 16.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.Charcoal,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label.uppercase(),
                fontSize = 9.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.5.sp,
                color = AppColors.MutedGrey,
                maxLines = 2,
                textAlign = TextAlign.Center,
                lineHeight = 12.sp,
            )
        }
    }
}

@Composable
private fun MiniStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = FontWeight.Black,
            color = AppColors.Charcoal,
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.MutedGrey,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}
