package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.data.model.GameMode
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
fun HowToPlayScreen(
    strings: AppStrings,
    onBack: () -> Unit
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
                title = strings.howToPlay,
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
                Text(
                    text = strings.howToPlayIntro,
                    style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary)
                )

                listOf(
                    strings.howToStep1Title to strings.howToStep1Body,
                    strings.howToStep2Title to strings.howToStep2Body,
                    strings.howToStep3Title to strings.howToStep3Body,
                    strings.howToStep4Title to strings.howToStep4Body
                ).forEach { (title, body) ->
                    LuxuryCard(contentPadding = PaddingValues(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium.copy(color = GoldAccent)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = body,
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                SectionLabel(strings.gameModeLabel)

                GameMode.entries.forEach { mode ->
                    val modeAccent = when (mode) {
                        GameMode.CLASSIC_IMPOSTER -> com.example.ui.theme.CoralAccent
                        GameMode.UNDERCOVER -> com.example.ui.theme.BlueAccent
                        GameMode.QUESTION_MODE -> com.example.ui.theme.MintText
                    }
                    LuxuryCard(
                        highlighted = false,
                        borderColorOverride = modeAccent.copy(alpha = 0.45f),
                        contentPadding = PaddingValues(18.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.modeTitle(mode),
                            style = MaterialTheme.typography.headlineMedium.copy(color = modeAccent)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = strings.modeDescription(mode),
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary)
                        )
                        GoldDivider(modifier = Modifier.padding(vertical = 10.dp))
                        Text(
                            text = strings.winConditionLabel.uppercase(),
                            style = MaterialTheme.typography.labelSmall.copy(color = modeAccent)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = strings.modeWinCondition(mode),
                            style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}
