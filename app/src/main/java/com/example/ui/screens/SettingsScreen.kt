package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Book
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.AppSettings
import com.example.data.ScoringConfig
import com.example.data.translations.AppStrings
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.SelectPill
import com.example.ui.components.SettingSwitchRow
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.AppColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    strings: AppStrings,
    settings: AppSettings,
    onBack: () -> Unit,
    onOpenCustomWords: () -> Unit,
    onUpdateSettings: ((AppSettings) -> AppSettings) -> Unit,
) {
    BackHandler(onBack = onBack)

    fun updateScore(updater: (ScoringConfig) -> ScoringConfig) {
        onUpdateSettings { prev -> prev.copy(scoring = updater(prev.scoring)) }
    }

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = strings.settings,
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
                    text = strings.settingsSubtitle,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.MutedGrey,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                // Custom Words Manager Link
                LuxuryCard(
                    onClick = onOpenCustomWords,
                    backgroundColor = AppColors.BlueSurface,
                    borderColor = AppColors.BlueBorder,
                    modifier = Modifier.testTag("open_custom_words_card"),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(AppColors.BlueAccent),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Book,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(21.dp),
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.customWords,
                                fontSize = 15.5.sp,
                                fontWeight = FontWeight.Black,
                                color = AppColors.Charcoal,
                            )
                            Text(
                                text = strings.customWordsSubtitle,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.BlueDark,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.ChevronRight,
                            contentDescription = null,
                            tint = AppColors.BlueDark,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }

                // Language
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionLabel(text = strings.languageLabel)
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                SelectPill(
                                    text = lang.displayName,
                                    selected = settings.language == lang,
                                    accentColor = AppColors.Charcoal,
                                    onClick = { onUpdateSettings { it.copy(language = lang) } },
                                )
                            }
                        }
                    }
                }

                // Preferences
                LuxuryCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SettingSwitchRow(
                            title = strings.host.darkModeLabel,
                            description = strings.host.darkModeDesc,
                            checked = settings.darkModeEnabled,
                            accentColor = AppColors.PurpleAccent,
                            onCheckedChange = { enabled -> onUpdateSettings { it.copy(darkModeEnabled = enabled) } },
                        )
                        HorizontalDivider(color = AppColors.SoftBorder)
                        SettingSwitchRow(
                            title = strings.soundLabel,
                            checked = settings.soundEnabled,
                            onCheckedChange = { enabled -> onUpdateSettings { it.copy(soundEnabled = enabled) } },
                        )
                        HorizontalDivider(color = AppColors.SoftBorder)
                        SettingSwitchRow(
                            title = strings.vibrationLabel,
                            checked = settings.vibrationEnabled,
                            onCheckedChange = { enabled -> onUpdateSettings { it.copy(vibrationEnabled = enabled) } },
                        )
                        HorizontalDivider(color = AppColors.SoftBorder)
                        SettingSwitchRow(
                            title = strings.revealAnimLabel,
                            checked = settings.revealAnimationEnabled,
                            onCheckedChange = { enabled -> onUpdateSettings { it.copy(revealAnimationEnabled = enabled) } },
                        )
                        HorizontalDivider(color = AppColors.SoftBorder)
                        SettingSwitchRow(
                            title = strings.statsToggleLabel,
                            checked = settings.statisticsEnabled,
                            onCheckedChange = { enabled -> onUpdateSettings { it.copy(statisticsEnabled = enabled) } },
                        )
                        HorizontalDivider(color = AppColors.SoftBorder)
                        SettingSwitchRow(
                            title = strings.englishFallbackLabel,
                            description = strings.englishFallbackDesc,
                            checked = settings.englishFallbackForSerbian,
                            onCheckedChange = { enabled ->
                                onUpdateSettings { it.copy(englishFallbackForSerbian = enabled) }
                            },
                        )
                    }
                }

                // Scoring Rules
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionLabel(text = strings.scoringConfigTitle)
                        Spacer(modifier = Modifier.height(10.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            ScoreStepperRow(
                                label = strings.scoreCivilianWin,
                                value = settings.scoring.civilianWinPoints,
                                decreaseLabel = strings.decreaseLabel,
                                increaseLabel = strings.increaseLabel,
                                onDecrease = {
                                    updateScore { it.copy(civilianWinPoints = (it.civilianWinPoints - 1).coerceIn(0, 15)) }
                                },
                                onIncrease = {
                                    updateScore { it.copy(civilianWinPoints = (it.civilianWinPoints + 1).coerceIn(0, 15)) }
                                },
                            )
                            ScoreStepperRow(
                                label = strings.scoreImposterSurvive,
                                value = settings.scoring.imposterSurvivePoints,
                                decreaseLabel = strings.decreaseLabel,
                                increaseLabel = strings.increaseLabel,
                                onDecrease = {
                                    updateScore { it.copy(imposterSurvivePoints = (it.imposterSurvivePoints - 1).coerceIn(0, 15)) }
                                },
                                onIncrease = {
                                    updateScore { it.copy(imposterSurvivePoints = (it.imposterSurvivePoints + 1).coerceIn(0, 15)) }
                                },
                            )
                            ScoreStepperRow(
                                label = strings.scoreImposterGuess,
                                value = settings.scoring.imposterGuessWinPoints,
                                decreaseLabel = strings.decreaseLabel,
                                increaseLabel = strings.increaseLabel,
                                onDecrease = {
                                    updateScore { it.copy(imposterGuessWinPoints = (it.imposterGuessWinPoints - 1).coerceIn(0, 15)) }
                                },
                                onIncrease = {
                                    updateScore { it.copy(imposterGuessWinPoints = (it.imposterGuessWinPoints + 1).coerceIn(0, 15)) }
                                },
                            )
                            ScoreStepperRow(
                                label = strings.scoreUndercoverSurvive,
                                value = settings.scoring.undercoverSurvivePoints,
                                decreaseLabel = strings.decreaseLabel,
                                increaseLabel = strings.increaseLabel,
                                onDecrease = {
                                    updateScore { it.copy(undercoverSurvivePoints = (it.undercoverSurvivePoints - 1).coerceIn(0, 15)) }
                                },
                                onIncrease = {
                                    updateScore { it.copy(undercoverSurvivePoints = (it.undercoverSurvivePoints + 1).coerceIn(0, 15)) }
                                },
                            )
                            ScoreStepperRow(
                                label = strings.scoreMrWhiteGuess,
                                value = settings.scoring.mrWhiteGuessWinPoints,
                                decreaseLabel = strings.decreaseLabel,
                                increaseLabel = strings.increaseLabel,
                                onDecrease = {
                                    updateScore { it.copy(mrWhiteGuessWinPoints = (it.mrWhiteGuessWinPoints - 1).coerceIn(0, 15)) }
                                },
                                onIncrease = {
                                    updateScore { it.copy(mrWhiteGuessWinPoints = (it.mrWhiteGuessWinPoints + 1).coerceIn(0, 15)) }
                                },
                            )
                        }
                    }
                }

                // Privacy Policy & About
                LuxuryCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AppColors.MintSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VerifiedUser,
                                    contentDescription = null,
                                    tint = AppColors.MintText,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.privacyPolicyTitle,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AppColors.Charcoal,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.privacyPolicyBody,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = AppColors.MutedGrey,
                                )
                            }
                        }

                        HorizontalDivider(color = AppColors.SoftBorder)

                        Row(
                            verticalAlignment = Alignment.Top,
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AppColors.YellowSurface),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Info,
                                    contentDescription = null,
                                    tint = AppColors.YellowDark,
                                    modifier = Modifier.size(18.dp),
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.aboutTitle,
                                    fontSize = 14.5.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AppColors.Charcoal,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.aboutBody,
                                    fontSize = 12.5.sp,
                                    lineHeight = 18.sp,
                                    color = AppColors.MutedGrey,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ScoreStepperRow(
    label: String,
    value: Int,
    decreaseLabel: String,
    increaseLabel: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = label,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.Bold,
            color = AppColors.Charcoal,
            modifier = Modifier.weight(1f),
        )
        Row(
            modifier = Modifier
                .clip(CircleShape)
                .background(AppColors.WarmBg)
                .border(1.dp, AppColors.SoftBorder, CircleShape),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            IconButton(
                onClick = onDecrease,
                enabled = value > 0,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .alpha(if (value > 0) 1f else 0.4f)
                        .clip(CircleShape)
                        .background(AppColors.ChipSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Remove,
                        contentDescription = decreaseLabel,
                        tint = AppColors.Charcoal,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
            Text(
                text = value.toString(),
                fontSize = 14.5.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.Charcoal,
                textAlign = TextAlign.Center,
                modifier = Modifier.width(24.dp),
            )
            IconButton(
                onClick = onIncrease,
                enabled = value < 15,
            ) {
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .alpha(if (value < 15) 1f else 0.4f)
                        .clip(CircleShape)
                        .background(AppColors.ChipSurface),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = increaseLabel,
                        tint = AppColors.Charcoal,
                        modifier = Modifier.size(16.dp),
                    )
                }
            }
        }
    }
}
