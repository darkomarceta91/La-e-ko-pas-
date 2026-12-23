package com.example.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.AppLanguage
import com.example.data.model.AppSettings
import com.example.data.model.ScoringConfig
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldDivider
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SettingsScreen(
    strings: AppStrings,
    settings: AppSettings,
    onBack: () -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onSoundChange: (Boolean) -> Unit,
    onVibrationChange: (Boolean) -> Unit,
    onRevealAnimChange: (Boolean) -> Unit,
    onEnglishFallbackChange: (Boolean) -> Unit,
    onStatsEnabledChange: (Boolean) -> Unit,
    onScoringChange: (ScoringConfig) -> Unit,
    onOpenCustomWords: () -> Unit
) {
    TableBackdropBox(showImage = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            ScreenTopBar(
                title = strings.settings,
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
                Text(text = strings.settingsSubtitle, style = MaterialTheme.typography.bodyMedium)

                // Custom words deck link
                LuxuryCard(
                    highlighted = false,
                    backgroundColor = com.example.ui.theme.BlueSurface,
                    borderColorOverride = com.example.ui.theme.BlueAccent.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(16.dp),
                    onClick = onOpenCustomWords,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("settings_custom_words_card")
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(Icons.Rounded.EditNote, contentDescription = null, tint = com.example.ui.theme.BlueAccent, modifier = Modifier.size(24.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(strings.customWords, style = MaterialTheme.typography.titleMedium.copy(color = com.example.ui.theme.BlueAccent))
                            Text(strings.customWordsSubtitle, style = MaterialTheme.typography.bodyMedium)
                        }
                        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = com.example.ui.theme.BlueAccent)
                    }
                }

                // Language
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel(strings.languageLabel)
                    AppLanguage.entries.forEach { lang ->
                        SelectPill(
                            label = lang.displayName,
                            selected = settings.language == lang,
                            onClick = { onLanguageChange(lang) },
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "settings_lang_${lang.code}"
                        )
                    }
                }

                // Feedback & Privacy toggles
                LuxuryCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp)) {
                    SettingSwitchRow(strings.soundLabel, "", settings.soundEnabled, onSoundChange, "settings_sound")
                    GoldDivider()
                    SettingSwitchRow(strings.vibrationLabel, "", settings.vibrationEnabled, onVibrationChange, "settings_vibration")
                    GoldDivider()
                    SettingSwitchRow(strings.revealAnimLabel, "", settings.revealAnimationEnabled, onRevealAnimChange, "settings_anim")
                    GoldDivider()
                    SettingSwitchRow(strings.statsToggleLabel, "", settings.statisticsEnabled, onStatsEnabledChange, "settings_stats")
                    GoldDivider()
                    SettingSwitchRow(
                        strings.englishFallbackLabel,
                        strings.englishFallbackDesc,
                        settings.englishFallbackForSerbian,
                        onEnglishFallbackChange,
                        "settings_fallback"
                    )
                }

                // Configurable scoring rules
                SectionLabel(strings.scoringConfigTitle)
                LuxuryCard(contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp)) {
                    val s = settings.scoring
                    ScoreStepperRow(strings.scoreCivilianWin, s.civilianWinPoints, strings.decreaseLabel, strings.increaseLabel) {
                        onScoringChange(s.copy(civilianWinPoints = it))
                    }
                    GoldDivider()
                    ScoreStepperRow(strings.scoreImposterSurvive, s.imposterSurvivePoints, strings.decreaseLabel, strings.increaseLabel) {
                        onScoringChange(s.copy(imposterSurvivePoints = it))
                    }
                    GoldDivider()
                    ScoreStepperRow(strings.scoreImposterGuess, s.imposterGuessWinPoints, strings.decreaseLabel, strings.increaseLabel) {
                        onScoringChange(s.copy(imposterGuessWinPoints = it))
                    }
                    GoldDivider()
                    ScoreStepperRow(strings.scoreUndercoverSurvive, s.undercoverSurvivePoints, strings.decreaseLabel, strings.increaseLabel) {
                        onScoringChange(s.copy(undercoverSurvivePoints = it))
                    }
                    GoldDivider()
                    ScoreStepperRow(strings.scoreMrWhiteGuess, s.mrWhiteGuessWinPoints, strings.decreaseLabel, strings.increaseLabel) {
                        onScoringChange(s.copy(mrWhiteGuessWinPoints = it))
                    }
                }

                // Privacy & About
                LuxuryCard(contentPadding = PaddingValues(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Rounded.Policy, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                        Text(strings.privacyPolicyTitle, style = MaterialTheme.typography.titleMedium.copy(color = GoldAccent))
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(strings.privacyPolicyBody, style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                    GoldDivider(modifier = Modifier.padding(vertical = 12.dp))
                    Text(strings.aboutTitle, style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary))
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.aboutBody, style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary))
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ScoreStepperRow(
    label: String,
    value: Int,
    decreaseDesc: String,
    increaseDesc: String,
    onChange: (Int) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = label, style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary), modifier = Modifier.weight(1f))
        IconButton(onClick = { onChange((value - 1).coerceAtLeast(0)) }) {
            Icon(Icons.Rounded.Remove, contentDescription = decreaseDesc, tint = GoldAccent, modifier = Modifier.size(18.dp))
        }
        Text(
            text = "$value",
            style = MaterialTheme.typography.titleMedium.copy(color = GoldAccent, fontWeight = FontWeight.Bold)
        )
        IconButton(onClick = { onChange((value + 1).coerceAtMost(15)) }) {
            Icon(Icons.Rounded.Add, contentDescription = increaseDesc, tint = GoldAccent, modifier = Modifier.size(18.dp))
        }
    }
}
