package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.Difficulty
import com.example.data.GameConfig
import com.example.data.GameLength
import com.example.data.GameMode
import com.example.data.QuestionsPerRound
import com.example.data.WordCategory
import com.example.data.translations.AppStrings
import com.example.data.translations.difficultyTitle
import com.example.data.translations.fmt
import com.example.data.translations.lengthTitle
import com.example.data.translations.modeDescription
import com.example.data.translations.modeTitle
import com.example.data.translations.questionsOptionLabel
import com.example.data.words.WordDatabase
import com.example.game.GameEngine
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.SelectPill
import com.example.ui.components.SettingSwitchRow
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.AppColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GameSetupScreen(
    strings: AppStrings,
    config: GameConfig,
    language: AppLanguage,
    statisticsEnabled: Boolean,
    hasCustomWordPairs: Boolean,
    onBack: () -> Unit,
    onUpdateConfig: ((GameConfig) -> GameConfig) -> Unit,
    onChangeLanguage: (AppLanguage) -> Unit,
    onToggleStats: (Boolean) -> Unit,
    onContinueToPlayers: () -> Unit,
) {
    BackHandler(onBack = onBack)

    val dist = GameEngine.calculateRoleDistribution(config)
    val categories = WordDatabase.selectableCategories.filter {
        it != WordCategory.CUSTOM || hasCustomWordPairs
    }
    val mrWhiteAllowed = config.playerCount >= 5

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = strings.gameSetupTitle,
                onBack = onBack,
                backLabel = strings.back,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Player Count
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionLabel(strings.playersCountLabel)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            listOf(4, 5, 6).forEach { count ->
                                val selected = config.playerCount == count
                                Surface(
                                    onClick = {
                                        onUpdateConfig { prev ->
                                            prev.copy(
                                                playerCount = count,
                                                includeMrWhite = if (count < 5) false else prev.includeMrWhite,
                                            )
                                        }
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (selected) AppColors.Coral else AppColors.WarmBg,
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (selected) AppColors.Coral else AppColors.SoftBorder,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(vertical = 12.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = "$count",
                                            fontSize = 24.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (selected) Color.White else AppColors.Charcoal,
                                        )
                                        Text(
                                            text = strings.playersUnit,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) Color.White.copy(alpha = 0.9f) else AppColors.MutedGrey,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Game Mode
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    SectionLabel(strings.gameModeLabel, modifier = Modifier.padding(horizontal = 4.dp))
                    GameMode.entries.forEach { mode ->
                        val selected = config.mode == mode
                        val isClassic = mode == GameMode.CLASSIC_IMPOSTER
                        val accent = if (isClassic) AppColors.Coral else AppColors.BlueAccent
                        val surface = if (isClassic) AppColors.CoralSurface else AppColors.BlueSurface
                        val icon = if (isClassic) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility
                        LuxuryCard(
                            backgroundColor = if (selected) surface else AppColors.CardWhite,
                            borderColor = if (selected) accent else AppColors.SoftBorder,
                            borderWidth = if (selected) 2.dp else 1.5.dp,
                            onClick = { onUpdateConfig { it.copy(mode = mode) } },
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.Top,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (selected) accent else AppColors.SoftNeutral),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = icon,
                                        contentDescription = null,
                                        tint = if (selected) Color.White else AppColors.MutedGrey,
                                        modifier = Modifier.size(20.dp),
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Text(
                                            text = strings.modeTitle(mode),
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AppColors.Charcoal,
                                        )
                                        if (selected) {
                                            Box(
                                                modifier = Modifier
                                                    .size(24.dp)
                                                    .clip(CircleShape)
                                                    .background(accent),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = Color.White,
                                                    modifier = Modifier.size(14.dp),
                                                )
                                            }
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = strings.modeDescription(mode),
                                        fontSize = 12.5.sp,
                                        lineHeight = 17.sp,
                                        color = AppColors.MutedGrey,
                                    )
                                }
                            }
                        }
                    }
                }

                // Role Distribution Preview
                LuxuryCard(
                    backgroundColor = AppColors.BlueSurface,
                    borderColor = AppColors.BlueBorder,
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Group,
                                contentDescription = null,
                                tint = AppColors.BlueDark,
                                modifier = Modifier.size(16.dp),
                            )
                            Text(
                                text = strings.rolePreviewTitle,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                letterSpacing = 1.sp,
                                color = AppColors.BlueDark,
                            )
                        }
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            RoleChip(dist.civilians, strings.roleCivilian, AppColors.ChipSurface, AppColors.MintText)
                            if (dist.imposters > 0) {
                                RoleChip(dist.imposters, strings.roleImposter, AppColors.CoralSurface, AppColors.CoralDark)
                            }
                            if (dist.undercover > 0) {
                                RoleChip(dist.undercover, strings.roleUndercover, AppColors.ChipSurface, AppColors.BlueDark)
                            }
                            if (dist.mrWhite > 0) {
                                RoleChip(dist.mrWhite, strings.roleMrWhite, AppColors.YellowSurface, AppColors.YellowDark)
                            }
                        }
                    }
                }

                // Category
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionLabel(strings.categoryLabel)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            categories.forEach { cat ->
                                SelectPill(
                                    text = strings.categories[cat] ?: cat.name,
                                    selected = config.category == cat,
                                    accentColor = AppColors.Coral,
                                    onClick = { onUpdateConfig { it.copy(category = cat) } },
                                )
                            }
                        }
                    }
                }

                // Difficulty
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionLabel(strings.difficultyLabel)
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            Difficulty.entries.forEach { diff ->
                                SelectPill(
                                    text = strings.difficultyTitle(diff),
                                    selected = config.difficulty == diff,
                                    accentColor = AppColors.BlueAccent,
                                    onClick = { onUpdateConfig { it.copy(difficulty = diff) } },
                                )
                            }
                        }
                    }
                }

                // Discussion Timer duration (default 3 min = 180s)
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionLabel(strings.host.timerSettingLabel)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            listOf(120 to 2, 180 to 3, 240 to 4).forEach { (secs, mins) ->
                                SelectPill(
                                    text = fmt(strings.host.timerMinutesFormat, mins),
                                    selected = config.discussionSeconds == secs,
                                    accentColor = AppColors.MintStrong,
                                    onClick = { onUpdateConfig { it.copy(discussionSeconds = secs) } },
                                    modifier = Modifier.weight(1f),
                                )
                            }
                        }
                    }
                }

                // Match Length
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionLabel(strings.gameLengthLabel)
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            GameLength.entries.forEach { len ->
                                val selected = config.gameLength == len
                                Surface(
                                    onClick = { onUpdateConfig { it.copy(gameLength = len) } },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) AppColors.YellowAccent else AppColors.CardWhite,
                                    border = BorderStroke(
                                        1.5.dp,
                                        if (selected) AppColors.YellowAccent else AppColors.SoftBorder,
                                    ),
                                    modifier = Modifier.weight(1f),
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 10.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Text(
                                            text = strings.lengthTitle(len),
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (selected) AppColors.YellowDeep else AppColors.Charcoal,
                                            textAlign = TextAlign.Center,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Text(
                                            text = fmt(strings.roundsShortFormat, len.rounds),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (selected) AppColors.YellowDeep else AppColors.MutedGrey,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Language
                LuxuryCard {
                    Column(modifier = Modifier.padding(16.dp)) {
                        SectionLabel(strings.languageLabel)
                        Spacer(modifier = Modifier.height(10.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            AppLanguage.entries.forEach { lang ->
                                SelectPill(
                                    text = lang.displayName,
                                    selected = language == lang,
                                    accentColor = AppColors.Charcoal,
                                    onClick = { onChangeLanguage(lang) },
                                )
                            }
                        }
                    }
                }

                // Switches
                LuxuryCard {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                    ) {
                        SettingSwitchRow(
                            title = strings.mrWhiteToggle,
                            description = if (mrWhiteAllowed) strings.mrWhiteDesc else strings.mrWhiteRequiresFive,
                            checked = mrWhiteAllowed && config.includeMrWhite,
                            enabled = mrWhiteAllowed,
                            accentColor = AppColors.YellowStrong,
                            onCheckedChange = { checked ->
                                onUpdateConfig { it.copy(includeMrWhite = mrWhiteAllowed && checked) }
                            },
                        )
                        HorizontalDivider(color = AppColors.SoftBorder)
                        SettingSwitchRow(
                            title = strings.mixCustomWordsLabel,
                            description = strings.mixCustomWordsDesc,
                            checked = config.mixCustomWords,
                            accentColor = AppColors.BlueAccent,
                            onCheckedChange = { checked ->
                                onUpdateConfig { it.copy(mixCustomWords = checked) }
                            },
                        )
                        HorizontalDivider(color = AppColors.SoftBorder)
                        SettingSwitchRow(
                            title = strings.statsToggleLabel,
                            checked = statisticsEnabled,
                            accentColor = AppColors.MintStrong,
                            onCheckedChange = onToggleStats,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            // Bottom Sticky CTA
            Surface(
                color = AppColors.WarmBg.copy(alpha = 0.96f),
                shadowElevation = 6.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = AppColors.SoftBorder)
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                        GoldPrimaryButton(
                            text = strings.configurePlayers,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            color = AppColors.Coral,
                            onClick = onContinueToPlayers,
                            testTag = "configure_players_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun RoleChip(count: Int, label: String, bg: Color, color: Color) {
    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(bg)
            .padding(horizontal = 12.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(text = "${count}×", fontSize = 12.5.sp, fontWeight = FontWeight.Black, color = color)
        Spacer(modifier = Modifier.width(5.dp))
        Text(text = label, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, color = color)
    }
}
