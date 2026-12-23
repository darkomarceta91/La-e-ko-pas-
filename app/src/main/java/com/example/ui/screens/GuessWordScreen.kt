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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.GameSession
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySecondaryButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBackground

@Composable
fun GuessWordScreen(
    strings: AppStrings,
    session: GameSession,
    onBack: () -> Unit,
    onSubmitGuess: (String) -> Unit
) {
    val guesser = session.players.find { it.id == session.guessingPlayerId }
    var guessText by remember { mutableStateOf("") }

    TableBackdropBox(showImage = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
        ) {
            ScreenTopBar(
                title = strings.guessWordTitle,
                onBack = onBack,
                backContentDescription = strings.back
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Spacer(modifier = Modifier.height(6.dp))

                LuxuryCard(
                    highlighted = false,
                    backgroundColor = com.example.ui.theme.CardWhite,
                    borderColorOverride = com.example.ui.theme.SoftBorder,
                    contentPadding = PaddingValues(26.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (guesser != null) {
                            PlayerAvatarBadge(guesser.avatarIndex, guesser.colorIndex, size = 72.dp, highlighted = true)
                            Text(
                                text = strings.roleTitle(guesser.role),
                                style = MaterialTheme.typography.labelLarge.copy(color = GoldAccent)
                            )
                        }
                        Text(
                            text = String.format(strings.guessWordSubtitle, guesser?.name ?: ""),
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                            textAlign = TextAlign.Center
                        )
                        OutlinedTextField(
                            value = guessText,
                            onValueChange = { guessText = it.take(40) },
                            label = { Text(strings.guessWordInputHint, color = GoldAccent) },
                            placeholder = { Text(strings.guessWordInputHint, color = TextMuted) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = GoldAccent,
                                unfocusedBorderColor = GoldBorderSubtle,
                                focusedTextColor = TextPrimary,
                                unfocusedTextColor = TextPrimary,
                                cursorColor = GoldAccent,
                                focusedContainerColor = SecondarySurface,
                                unfocusedContainerColor = VoidBackground
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("guess_word_input")
                        )
                    }
                }

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    GoldPrimaryButton(
                        text = strings.submitGuess,
                        onClick = { onSubmitGuess(guessText) },
                        enabled = guessText.trim().isNotEmpty(),
                        icon = Icons.Rounded.AutoAwesome,
                        testTag = "guess_word_submit_button"
                    )
                    LuxurySecondaryButton(
                        text = strings.skipGuess,
                        onClick = { onSubmitGuess("") },
                        testTag = "guess_word_skip_button"
                    )
                }
            }
        }
    }
}
