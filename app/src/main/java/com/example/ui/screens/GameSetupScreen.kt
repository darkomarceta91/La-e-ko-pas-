package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.Difficulty
import com.example.data.model.GameConfig
import com.example.data.model.GameLength
import com.example.data.model.GameMode
import com.example.data.model.QuestionsPerRound
import com.example.data.model.WordCategory
import com.example.data.translations.AppStrings
import com.example.data.words.WordDatabase
import com.example.game.engine.GameEngine
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralSurface
import com.example.ui.theme.MintText
import com.example.ui.theme.MutedGreyText
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftNeutral
import com.example.ui.theme.WarmBackground

@Composable
fun GameSetupScreen(
    strings: AppStrings,
    config: GameConfig,
    settings: AppSettings,
    hasEnabledCustomPairs: Boolean,
    onBack: () -> Unit,
    onPlayerCountChange: (Int) -> Unit,
    onModeChange: (GameMode) -> Unit,
    onCategoryChange: (WordCategory) -> Unit,
    onDifficultyChange: (Difficulty) -> Unit,
    onQuestionsPerRoundChange: (QuestionsPerRound) -> Unit,
    onGameLengthChange: (GameLength) -> Unit,
    onMrWhiteChange: (Boolean) -> Unit,
    onMixCustomChange: (Boolean) -> Unit,
    onStatsToggleChange: (Boolean) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onNext: () -> Unit
) {
    val distribution = GameEngine.calculateRoleDistribution(config)
    val mrWhiteSupported = config.playerCount >= 5

    TableBackdropBox(showImage = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            ScreenTopBar(
                title = strings.gameSetupTitle,
                onBack = onBack,
                backContentDescription = strings.back
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Player count selector
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel(strings.playersCountLabel)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(4, 5, 6).forEach { count ->
                            val selected = config.playerCount == count
                            SelectPill(
                                label = "$count ${strings.playersUnit}",
                                selected = selected,
                                onClick = { onPlayerCountChange(count) },
                                modifier = Modifier.weight(1f),
                                testTag = "setup_players_$count"
                            )
                        }
                    }
                }

                // Game mode cards with preview
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel(strings.gameModeLabel)
                    GameMode.entries.forEach { mode ->
                        val icon = when (mode) {
                            GameMode.CLASSIC_IMPOSTER -> Icons.Rounded.PersonOff
                            GameMode.UNDERCOVER -> Icons.Rounded.VisibilityOff
                            GameMode.QUESTION_MODE -> Icons.AutoMirrored.Rounded.HelpOutline
                        }
                        ModeOptionCard(
                            title = strings.modeTitle(mode),
                            description = strings.modeDescription(mode),
                            icon = icon,
                            selected = config.mode == mode,
                            onClick = { onModeChange(mode) },
                            testTag = "setup_mode_${mode.name.lowercase()}"
                        )
                    }
                }

                // Visual role distribution preview
                LuxuryCard(
                    highlighted = false,
                    contentPadding = PaddingValues(16.dp)
                ) {
                    SectionLabel(strings.rolePreviewTitle)
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        RoleCountBadge(strings.roleCivilian, distribution.civilians, MintText)
                        if (distribution.imposters > 0) {
                            RoleCountBadge(strings.roleImposter, distribution.imposters, CoralAccent)
                        }
                        if (distribution.undercover > 0) {
                            RoleCountBadge(strings.roleUndercover, distribution.undercover, BlueAccent)
                        }
                        if (distribution.mrWhite > 0) {
                            RoleCountBadge(strings.roleMrWhite, distribution.mrWhite, CharcoalText)
                        }
                    }
                }

                // Word category horizontal chips
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel(strings.categoryLabel)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        WordDatabase.selectableCategories.forEach { cat ->
                            if (cat == WordCategory.CUSTOM && !hasEnabledCustomPairs) return@forEach
                            SelectPill(
                                label = strings.categoryTitle(cat),
                                selected = config.category == cat,
                                onClick = { onCategoryChange(cat) },
                                testTag = "setup_cat_${cat.name.lowercase()}"
                            )
                        }
                    }
                }

                // Difficulty selector
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel(strings.difficultyLabel)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD, Difficulty.ALL).forEach { diff ->
                            SelectPill(
                                label = strings.difficultyTitle(diff),
                                selected = config.difficulty == diff,
                                onClick = { onDifficultyChange(diff) },
                                modifier = Modifier.weight(1f),
                                testTag = "setup_diff_${diff.name.lowercase()}"
                            )
                        }
                    }
                }

                // Guided Questions per Round (Short 2 / Standard 3 / Long 4)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel(strings.host.questionsPerRoundLabel)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        QuestionsPerRound.entries.forEach { option ->
                            SelectPill(
                                label = strings.host.questionsOptionLabel(option),
                                selected = config.questionsPerRound == option,
                                onClick = { onQuestionsPerRoundChange(option) },
                                modifier = Modifier.weight(1f),
                                testTag = "setup_questions_${option.count}"
                            )
                        }
                    }
                }

                // Match length (Quick 3 / Standard 5 / Long 10)
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel(strings.gameLengthLabel)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        GameLength.entries.forEach { length ->
                            SelectPill(
                                label = strings.lengthTitle(length),
                                selected = config.gameLength == length,
                                onClick = { onGameLengthChange(length) },
                                modifier = Modifier.weight(1f),
                                testTag = "setup_length_${length.name.lowercase()}"
                            )
                        }
                    }
                }

                // Language quick switch
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel(strings.languageLabel)
                    AppLanguage.entries.forEach { lang ->
                        SelectPill(
                            label = lang.displayName,
                            selected = settings.language == lang,
                            onClick = { onLanguageChange(lang) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "setup_lang_${lang.code}"
                        )
                    }
                }

                // Additional Toggles
                LuxuryCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                    if (mrWhiteSupported) {
                        SettingSwitchRow(
                            title = strings.mrWhiteToggle,
                            subtitle = strings.mrWhiteDesc,
                            checked = config.includeMrWhite,
                            onCheckedChange = onMrWhiteChange,
                            testTag = "setup_mr_white_switch"
                        )
                    } else {
                        Text(
                            text = strings.mrWhiteRequiresFive,
                            style = MaterialTheme.typography.bodyMedium.copy(color = MutedGreyText),
                            modifier = Modifier.padding(vertical = 6.dp)
                        )
                    }
                    SettingSwitchRow(
                        title = strings.mixCustomWordsLabel,
                        subtitle = strings.mixCustomWordsDesc,
                        checked = config.mixCustomWords,
                        onCheckedChange = onMixCustomChange,
                        testTag = "setup_mix_custom_switch"
                    )
                    SettingSwitchRow(
                        title = strings.statsToggleLabel,
                        subtitle = "",
                        checked = settings.statisticsEnabled,
                        onCheckedChange = onStatsToggleChange,
                        testTag = "setup_stats_switch"
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))
            }

            // Bottom CTA
            Surface(
                color = WarmBackground.copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    GoldPrimaryButton(
                        text = strings.configurePlayers,
                        onClick = onNext,
                        icon = Icons.Rounded.Group,
                        testTag = "setup_next_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ModeOptionCard(
    title: String,
    description: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    LuxuryCard(
        highlighted = selected,
        backgroundColor = if (selected) CoralSurface else CardWhite,
        borderColorOverride = if (selected) CoralAccent else SoftBorder,
        contentPadding = PaddingValues(16.dp),
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(if (selected) CoralAccent else SoftNeutral)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = if (selected) Color.White else MutedGreyText,
                    modifier = Modifier.size(22.dp)
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (selected) CharcoalText else CharcoalText,
                        fontWeight = FontWeight.Bold
                    )
                )
                Spacer(modifier = Modifier.height(3.dp))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = MutedGreyText
                    )
                )
            }
        }
    }
}

@Composable
private fun RoleCountBadge(label: String, count: Int, accent: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.15f))
        ) {
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineMedium.copy(color = accent, fontWeight = FontWeight.Bold)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall.copy(color = MutedGreyText, fontSize = 10.sp),
            textAlign = TextAlign.Center,
            maxLines = 1
        )
    }
}

@Composable
fun SelectPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) BlueAccent else CardWhite,
        border = BorderStroke(if (selected) 0.dp else 1.dp, if (selected) BlueAccent else SoftBorder),
        shadowElevation = if (selected) 2.dp else 0.dp,
        modifier = modifier
            .height(48.dp)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium.copy(
                    color = if (selected) Color.White else CharcoalText,
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                    letterSpacing = 0.1.sp
                ),
                maxLines = 1
            )
        }
    }
}

@Composable
fun SettingSwitchRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            if (subtitle.isNotBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(text = subtitle, style = MaterialTheme.typography.bodyMedium)
            }
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier,
            colors = SwitchDefaults.colors(
                checkedThumbColor = Color.White,
                checkedTrackColor = CoralAccent,
                uncheckedThumbColor = Color.White,
                uncheckedTrackColor = SoftBorder,
                uncheckedBorderColor = SoftBorder
            )
        )
    }
}
