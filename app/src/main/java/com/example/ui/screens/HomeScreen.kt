package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restore
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryConfirmDialog
import com.example.ui.components.LuxurySecondaryButton
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralSurface
import com.example.ui.theme.MintSurface
import com.example.ui.theme.MintText
import com.example.ui.theme.MutedGreyText
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SubtleGreyText
import com.example.ui.theme.YellowSurface

@Composable
fun HomeScreen(
    strings: AppStrings,
    hasActiveResume: Boolean,
    showResumeDialog: Boolean,
    onNewGame: () -> Unit,
    onResumeGame: () -> Unit,
    onDiscardResume: () -> Unit,
    onHowToPlay: () -> Unit,
    onStatistics: () -> Unit,
    onSettings: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { visible = true }

    TableBackdropBox(showImage = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(horizontal = 24.dp, vertical = 20.dp)
                .widthIn(max = 520.dp)
                .align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Top friendly offline pill
            SoftPillBadge(
                text = strings.offlineBadge,
                backgroundColor = MintSurface,
                textColor = MintText,
                icon = Icons.Rounded.WifiOff
            )

            // Cheerful centered hero
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(450)) + slideInVertically(tween(450)) { -18 }
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(
                        shape = RoundedCornerShape(32.dp),
                        color = Color(0xFFFF625B),
                        shadowElevation = 10.dp,
                        border = BorderStroke(4.dp, CardWhite),
                        modifier = Modifier.size(124.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.ic_liars_table_icon),
                            contentDescription = strings.appTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    Spacer(modifier = Modifier.height(26.dp))

                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.displayLarge.copy(
                            color = CharcoalText,
                            fontSize = 38.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = (-0.8).sp
                        ),
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    SoftPillBadge(
                        text = strings.appSubtitle,
                        backgroundColor = CoralSurface,
                        textColor = CoralAccent
                    )
                }
            }

            // Friendly bottom action panel
            AnimatedVisibility(
                visible = visible,
                enter = fadeIn(tween(520)) + slideInVertically(tween(520)) { 28 }
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (hasActiveResume) {
                        LuxurySecondaryButton(
                            text = strings.resumeGame,
                            onClick = onResumeGame,
                            icon = Icons.Rounded.Restore,
                            accentColor = BlueAccent,
                            testTag = "home_resume_button"
                        )
                    }
                    GoldPrimaryButton(
                        text = strings.newGame,
                        onClick = onNewGame,
                        icon = Icons.Rounded.PlayArrow,
                        containerColor = CoralAccent,
                        contentColor = Color.White,
                        testTag = "home_new_game_button"
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        HomeUtilityButton(
                            text = strings.howToPlay,
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            tint = BlueAccent,
                            iconBg = BlueSurface,
                            onClick = onHowToPlay,
                            modifier = Modifier.weight(1f),
                            testTag = "home_how_to_play_button"
                        )
                        HomeUtilityButton(
                            text = strings.statistics,
                            icon = Icons.Rounded.BarChart,
                            tint = MintText,
                            iconBg = MintSurface,
                            onClick = onStatistics,
                            modifier = Modifier.weight(1f),
                            testTag = "home_stats_button"
                        )
                        HomeUtilityButton(
                            text = strings.settings,
                            icon = Icons.Rounded.Settings,
                            tint = CoralAccent,
                            iconBg = CoralSurface,
                            onClick = onSettings,
                            modifier = Modifier.weight(1f),
                            testTag = "home_settings_button"
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Text(
                        text = strings.versionLabel,
                        style = MaterialTheme.typography.labelSmall.copy(color = SubtleGreyText),
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }

    if (showResumeDialog) {
        LuxuryConfirmDialog(
            title = strings.resumePromptTitle,
            message = strings.resumePromptBody,
            confirmText = strings.resumeConfirm,
            dismissText = strings.discardGame,
            onConfirm = onResumeGame,
            onDismiss = onDiscardResume
        )
    }
}

@Composable
private fun HomeUtilityButton(
    text: String,
    icon: ImageVector,
    tint: Color,
    iconBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(20.dp),
        color = CardWhite,
        border = BorderStroke(1.dp, SoftBorder),
        shadowElevation = 2.dp,
        modifier = modifier
            .height(82.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(iconBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = text,
                    tint = tint,
                    modifier = Modifier.size(19.dp)
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    color = MutedGreyText,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 10.sp
                ),
                textAlign = TextAlign.Center,
                maxLines = 1
            )
        }
    }
}
