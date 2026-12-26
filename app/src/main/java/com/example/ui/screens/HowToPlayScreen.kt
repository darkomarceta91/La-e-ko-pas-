package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameMode
import com.example.data.ScoringConfig
import com.example.data.translations.AppStrings
import com.example.data.translations.fmt
import com.example.data.translations.modeTitle
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.AppColors

@Composable
fun HowToPlayScreen(
    strings: AppStrings,
    scoring: ScoringConfig,
    onBack: () -> Unit,
    onPlayNow: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var previewMode by remember { mutableStateOf(GameMode.CLASSIC_IMPOSTER) }

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = strings.howToPlay,
                onBack = onBack,
                backLabel = strings.back,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                Text(
                    text = strings.howToPlayIntro,
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = AppColors.MutedGrey,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                // Interactive Mode Preview
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(GameMode.CLASSIC_IMPOSTER, GameMode.UNDERCOVER).forEach { mode ->
                                val selected = previewMode == mode
                                val isClassic = mode == GameMode.CLASSIC_IMPOSTER
                                val accent = if (isClassic) AppColors.Coral else AppColors.BlueAccent
                                val icon = if (isClassic) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility
                                Surface(
                                    onClick = { previewMode = mode },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent else AppColors.WarmBg,
                                    border = BorderStroke(1.5.dp, if (selected) accent else AppColors.SoftBorder),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp),
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.Center,
                                        modifier = Modifier.padding(horizontal = 10.dp),
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = null,
                                            tint = if (selected) Color.White else AppColors.Charcoal,
                                            modifier = Modifier.size(16.dp),
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = strings.modeTitle(mode),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) Color.White else AppColors.Charcoal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(12.dp))
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppColors.WarmBg)
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            Text(
                                text = strings.winConditionLabel.uppercase(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 0.8.sp,
                                color = AppColors.MutedGrey,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (previewMode == GameMode.CLASSIC_IMPOSTER) {
                                    strings.classicWinCond
                                } else {
                                    strings.undercoverWinCond
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 18.sp,
                                color = AppColors.Charcoal,
                            )
                        }
                    }
                }

                // Step 1
                StepCard(
                    badge = fmt(strings.howToStepBadgeFormat, 1),
                    title = strings.howToStep1Title,
                    body = strings.howToStep1Body,
                    icon = Icons.Rounded.VisibilityOff,
                    accent = AppColors.Coral,
                    surface = AppColors.CoralSurface,
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    BulletBox(
                        lines = listOf(
                            strings.howToStep1CivilianLine,
                            strings.howToStep1ImposterLine,
                            strings.howToStep1UndercoverLine,
                        ),
                        footnote = strings.howToStep1SecretNote,
                    )
                }

                // Step 2
                StepCard(
                    badge = fmt(strings.howToStepBadgeFormat, 2),
                    title = strings.howToStep2Title,
                    body = strings.howToStep2Body,
                    icon = Icons.Rounded.ChatBubbleOutline,
                    accent = AppColors.BlueAccent,
                    surface = AppColors.BlueSurface,
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .background(AppColors.YellowSurface)
                            .border(1.dp, AppColors.YellowAccent.copy(alpha = 0.7f), RoundedCornerShape(14.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.Top,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Lightbulb,
                            contentDescription = null,
                            tint = AppColors.YellowDark,
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(16.dp),
                        )
                        Text(
                            text = strings.howToStep2Example,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold,
                            lineHeight = 17.sp,
                            color = AppColors.Charcoal,
                        )
                    }
                }

                // Step 3
                StepCard(
                    badge = fmt(strings.howToStepBadgeFormat, 3),
                    title = strings.howToStep3Title,
                    body = strings.howToStep3Body,
                    icon = Icons.Rounded.Hearing,
                    accent = AppColors.MintStrong,
                    surface = AppColors.MintSurface,
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    BulletBox(
                        lines = listOf(
                            strings.howToStep3CivilianLine,
                            strings.howToStep3ImposterLine,
                        ),
                    )
                }

                // Step 4
                StepCard(
                    badge = fmt(strings.howToStepBadgeFormat, 4),
                    title = strings.howToStep4Title,
                    body = strings.howToStep4Body,
                    icon = Icons.Rounded.HowToVote,
                    accent = AppColors.YellowStrong,
                    surface = AppColors.YellowSurface,
                )

                // Step 5
                StepCard(
                    badge = fmt(strings.howToStepBadgeFormat, 5),
                    title = strings.howToStep5Title,
                    body = strings.howToStep5Body,
                    icon = Icons.Rounded.EmojiEvents,
                    accent = AppColors.PurpleAccent,
                    surface = AppColors.PurpleSurface,
                ) {
                    Spacer(modifier = Modifier.height(12.dp))
                    BulletBox(
                        lines = listOf(
                            strings.howToStep5CivilianLine,
                            strings.howToStep5ImposterLine,
                        ),
                    )
                }

                // Live Scoring Card
                LuxuryCard(
                    backgroundColor = AppColors.YellowSurface,
                    borderColor = AppColors.YellowAccent,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = AppColors.YellowDark,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = strings.howToScoringTitle,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Black,
                                color = AppColors.Charcoal,
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.howToScoringSubtitle,
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.MutedGrey,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            ScoreRow(strings.scoreCivilianWin, scoring.civilianWinPoints, strings.pointsShort)
                            ScoreRow(strings.scoreImposterSurvive, scoring.imposterSurvivePoints, strings.pointsShort)
                            ScoreRow(strings.scoreImposterGuess, scoring.imposterGuessWinPoints, strings.pointsShort)
                            ScoreRow(strings.scoreUndercoverSurvive, scoring.undercoverSurvivePoints, strings.pointsShort)
                            ScoreRow(strings.scoreMrWhiteGuess, scoring.mrWhiteGuessWinPoints, strings.pointsShort)
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text = strings.howToScoringNote,
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = AppColors.MutedGrey,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Sticky Bottom CTA
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(AppColors.WarmBg.copy(alpha = 0.96f)),
            ) {
                HorizontalDivider(color = AppColors.SoftBorder, thickness = 1.dp)
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    GoldPrimaryButton(
                        text = strings.howToPlayNowButton,
                        icon = Icons.Rounded.PlayArrow,
                        color = AppColors.MintStrong,
                        onClick = onPlayNow,
                        testTag = "how_to_play_now_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun StepCard(
    badge: String,
    title: String,
    body: String,
    icon: ImageVector,
    accent: Color,
    surface: Color,
    extra: (@Composable ColumnScope.() -> Unit)? = null,
) {
    LuxuryCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(surface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(22.dp),
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    SoftPillBadge(text = badge, backgroundColor = surface, textColor = accent)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = title,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.Black,
                        color = AppColors.Charcoal,
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = body,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 19.sp,
                        color = AppColors.MutedGrey,
                    )
                }
            }
            if (extra != null) {
                extra()
            }
        }
    }
}

@Composable
private fun BulletBox(
    lines: List<String>,
    footnote: String? = null,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(14.dp))
            .background(AppColors.WarmBg)
            .padding(12.dp),
        verticalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        lines.forEach { line ->
            Text(
                text = "• $line",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 17.sp,
                color = AppColors.Charcoal,
            )
        }
        if (footnote != null) {
            Text(
                text = footnote,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = AppColors.MutedGrey,
                modifier = Modifier.padding(top = 2.dp),
            )
        }
    }
}

@Composable
private fun ScoreRow(label: String, pts: Int, unit: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .background(AppColors.ChipSurface)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.Charcoal,
            modifier = Modifier
                .weight(1f)
                .padding(end = 8.dp),
        )
        Text(
            text = "+$pts $unit",
            fontSize = 13.sp,
            fontWeight = FontWeight.Black,
            color = AppColors.YellowDark,
        )
    }
}
