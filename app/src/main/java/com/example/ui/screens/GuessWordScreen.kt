package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.SkipNext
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameSession
import com.example.data.translations.AppStrings
import com.example.data.translations.fmt
import com.example.data.translations.roleTitle
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySecondaryButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.AppColors
import com.example.ui.theme.InterFontFamily

@Composable
fun GuessWordScreen(
    strings: AppStrings,
    session: GameSession,
    animateEnabled: Boolean,
    onExitToHome: () -> Unit,
    onSubmitGuess: (String) -> Unit,
) {
    BackHandler(onBack = onExitToHome)

    var guess by remember(session.sessionId, session.guessingPlayerId) { mutableStateOf("") }
    val guesser = session.players.find { it.id == session.guessingPlayerId }
        ?: session.players.find { it.id == session.lastEliminatedPlayerId }
        ?: return

    val canSubmit = guess.trim().isNotEmpty()

    TableBackdropBox {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
        ) {
            ScreenTopBar(
                title = strings.guessWordTitle,
                onBack = onExitToHome,
                backLabel = strings.back,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.SpaceBetween,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    LuxuryCard(
                        backgroundColor = AppColors.YellowSurface,
                        borderColor = AppColors.YellowAccent,
                        borderWidth = 2.dp,
                        cornerRadius = 28.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            SoftPillBadge(
                                text = strings.roleTitle(guesser.role),
                                backgroundColor = AppColors.ChipSurface,
                                textColor = AppColors.YellowDark,
                                icon = Icons.Rounded.AutoAwesome,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            PlayerAvatarBadge(
                                avatarIndex = guesser.avatarIndex,
                                colorIndex = guesser.colorIndex,
                                size = 80.dp,
                                highlighted = true,
                                animatePulse = animateEnabled,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Text(
                                text = guesser.name,
                                fontSize = 26.sp,
                                fontWeight = FontWeight.Black,
                                color = AppColors.Charcoal,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = fmt(strings.guessWordSubtitle, guesser.name),
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 20.sp,
                                color = AppColors.Charcoal.copy(alpha = 0.8f),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 290.dp),
                            )
                        }
                    }

                    LuxuryCard {
                        Column(modifier = Modifier.padding(16.dp)) {
                            OutlinedTextField(
                                value = guess,
                                onValueChange = { guess = it.take(40) },
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = strings.guessWordInputHint,
                                        modifier = Modifier.fillMaxWidth(),
                                        textAlign = TextAlign.Center,
                                        fontWeight = FontWeight.Bold,
                                        color = AppColors.SubtleGrey,
                                    )
                                },
                                textStyle = TextStyle(
                                    fontFamily = InterFontFamily,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = AppColors.Charcoal,
                                    textAlign = TextAlign.Center,
                                ),
                                shape = RoundedCornerShape(16.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedContainerColor = AppColors.WarmBg,
                                    unfocusedContainerColor = AppColors.WarmBg,
                                    focusedBorderColor = AppColors.BlueAccent,
                                    unfocusedBorderColor = AppColors.SoftBorder,
                                    cursorColor = AppColors.BlueAccent,
                                ),
                                keyboardOptions = KeyboardOptions(
                                    capitalization = KeyboardCapitalization.Words,
                                    imeAction = ImeAction.Done,
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = { if (canSubmit) onSubmitGuess(guess) },
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("guess_word_input"),
                            )
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 24.dp, bottom = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    GoldPrimaryButton(
                        text = strings.submitGuess,
                        icon = Icons.AutoMirrored.Rounded.Send,
                        color = AppColors.MintStrong,
                        enabled = canSubmit,
                        onClick = { onSubmitGuess(guess) },
                        height = 56.dp,
                        testTag = "submit_guess_button",
                    )
                    LuxurySecondaryButton(
                        text = strings.skipGuess,
                        icon = Icons.Rounded.SkipNext,
                        accentColor = AppColors.MutedGrey,
                        onClick = { onSubmitGuess("") },
                        height = 50.dp,
                        testTag = "skip_guess_button",
                    )
                }
            }
        }
    }
}
