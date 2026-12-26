package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.MenuBook
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.Icon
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.animation.core.animateFloatAsState
import com.example.R
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryConfirmDialog
import com.example.ui.components.LuxurySecondaryButton
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.AppColors
import kotlinx.coroutines.delay

@Composable
fun HomeScreen(
    strings: AppStrings,
    hasActiveSession: Boolean,
    showResumePrompt: Boolean,
    onNewGame: () -> Unit,
    onResumeGame: () -> Unit,
    onDismissResume: () -> Unit,
    onDiscardSavedGame: () -> Unit,
    onOpenHowToPlay: () -> Unit,
    onOpenStatistics: () -> Unit,
    onOpenSettings: () -> Unit,
) {
    var visibleHero by remember { mutableStateOf(false) }
    var visibleActions by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        visibleHero = true
        delay(120)
        visibleActions = true
    }

    val inf = rememberInfiniteTransition(label = "homeHero")
    val floatY by inf.animateFloat(
        initialValue = -5f,
        targetValue = 5f,
        animationSpec = infiniteRepeatable(
            animation = tween(2800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "floatY",
    )
    val haloPulse by inf.animateFloat(
        initialValue = 0.92f,
        targetValue = 1.09f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "haloPulse",
    )
    val ringRotation by inf.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(14000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ringRot",
    )

    TableBackdropBox {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            SoftPillBadge(
                text = strings.offlineBadge,
                backgroundColor = AppColors.MintSurface,
                textColor = AppColors.MintText,
                icon = Icons.Rounded.WifiOff,
            )

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 24.dp),
            )

            AnimatedVisibility(
                visible = visibleHero,
                enter = fadeIn(tween(420)) + slideInVertically(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
                    initialOffsetY = { -40 },
                ),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    // Animated Glowing Hero Medallion
                    Box(
                        modifier = Modifier.size(200.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        // Outer soft ambient glow
                        Box(
                            modifier = Modifier
                                .size(190.dp)
                                .graphicsLayer {
                                    scaleX = haloPulse
                                    scaleY = haloPulse
                                }
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        listOf(
                                            AppColors.Coral.copy(alpha = if (AppColors.isDark) 0.34f else 0.22f),
                                            AppColors.BlueAccent.copy(alpha = if (AppColors.isDark) 0.14f else 0.08f),
                                            Color.Transparent,
                                        ),
                                    ),
                                ),
                        )
                        // Rotating luminous arc ring
                        Canvas(
                            modifier = Modifier
                                .size(164.dp)
                                .graphicsLayer { rotationZ = ringRotation },
                        ) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(
                                        AppColors.Coral.copy(alpha = 0.0f),
                                        AppColors.Coral.copy(alpha = 0.8f),
                                        AppColors.YellowAccent.copy(alpha = 0.85f),
                                        AppColors.BlueAccent.copy(alpha = 0.0f),
                                    ),
                                ),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                style = Stroke(width = 2.6.dp.toPx()),
                            )
                        }
                        // Floating Icon Box
                        Box(
                            modifier = Modifier
                                .graphicsLayer { translationY = floatY }
                                .size(134.dp)
                                .shadow(
                                    elevation = 24.dp,
                                    shape = RoundedCornerShape(34.dp),
                                    ambientColor = AppColors.CoralBrand.copy(alpha = 0.65f),
                                    spotColor = AppColors.CoralBrand.copy(alpha = 0.65f),
                                )
                                .clip(RoundedCornerShape(34.dp))
                                .background(AppColors.CoralBrand)
                                .border(
                                    width = 3.dp,
                                    brush = Brush.verticalGradient(
                                        listOf(
                                            Color.White.copy(alpha = 0.85f),
                                            AppColors.YellowAccent.copy(alpha = 0.5f),
                                        ),
                                    ),
                                    shape = RoundedCornerShape(34.dp),
                                ),
                            contentAlignment = Alignment.Center,
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_liars_table_icon),
                                contentDescription = strings.appTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text(
                        text = strings.appTitle,
                        fontSize = 38.sp,
                        fontWeight = FontWeight.Black,
                        lineHeight = 42.sp,
                        letterSpacing = (-1.0).sp,
                        color = AppColors.Charcoal,
                        textAlign = TextAlign.Center,
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Surface(
                        shape = CircleShape,
                        color = AppColors.CardWhite.copy(alpha = if (AppColors.isDark) 0.9f else 1f),
                        border = BorderStroke(1.2.dp, AppColors.SoftBorder),
                        modifier = Modifier.widthIn(max = 340.dp),
                    ) {
                        Text(
                            text = strings.appSubtitle,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.2.sp,
                            color = AppColors.MutedGrey,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 18.dp, vertical = 9.dp),
                        )
                    }
                }
            }

            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = 28.dp),
            )

            AnimatedVisibility(
                visible = visibleActions,
                enter = fadeIn(tween(380)) + slideInVertically(
                    animationSpec = spring(dampingRatio = Spring.DampingRatioLowBouncy, stiffness = Spring.StiffnessMediumLow),
                    initialOffsetY = { 48 },
                ),
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    if (hasActiveSession) {
                        LuxurySecondaryButton(
                            text = strings.resumeGame,
                            icon = Icons.Rounded.Replay,
                            accentColor = AppColors.BlueDark,
                            onClick = onResumeGame,
                            height = 54.dp,
                            testTag = "resume_game_button",
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    GoldPrimaryButton(
                        text = strings.newGame,
                        icon = Icons.Rounded.PlayArrow,
                        color = AppColors.Coral,
                        onClick = onNewGame,
                        height = 60.dp,
                        shimmer = true,
                        testTag = "new_game_button",
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        UtilityTile(
                            label = strings.howToPlay,
                            icon = Icons.AutoMirrored.Rounded.MenuBook,
                            iconBg = AppColors.BlueSurface,
                            iconColor = AppColors.BlueDark,
                            onClick = onOpenHowToPlay,
                            testTag = "how_to_play_tile",
                            modifier = Modifier.weight(1f),
                        )
                        UtilityTile(
                            label = strings.statistics,
                            icon = Icons.Rounded.BarChart,
                            iconBg = AppColors.YellowSurface,
                            iconColor = AppColors.YellowDark,
                            onClick = onOpenStatistics,
                            testTag = "statistics_tile",
                            modifier = Modifier.weight(1f),
                        )
                        UtilityTile(
                            label = strings.settings,
                            icon = Icons.Rounded.Settings,
                            iconBg = AppColors.MintSurface,
                            iconColor = AppColors.MintText,
                            onClick = onOpenSettings,
                            testTag = "settings_tile",
                            modifier = Modifier.weight(1f),
                        )
                    }

                    Spacer(modifier = Modifier.height(18.dp))

                    Text(
                        text = strings.versionLabel,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.sp,
                        color = AppColors.SubtleGrey,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }

        LuxuryConfirmDialog(
            open = showResumePrompt,
            title = strings.resumePromptTitle,
            body = strings.resumePromptBody,
            confirmText = strings.resumeConfirm,
            cancelText = strings.discardGame,
            onConfirm = {
                onDismissResume()
                onResumeGame()
            },
            onCancel = onDiscardSavedGame,
        )
    }
}

@Composable
private fun UtilityTile(
    label: String,
    icon: ImageVector,
    iconBg: Color,
    iconColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.94f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "tilePress",
    )
    Surface(
        onClick = onClick,
        interactionSource = interaction,
        shape = RoundedCornerShape(20.dp),
        color = AppColors.CardWhite,
        border = BorderStroke(1.3.dp, AppColors.SoftBorder),
        shadowElevation = if (AppColors.isDark) 6.dp else 1.dp,
        modifier = modifier
            .heightIn(min = 90.dp)
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag(testTag),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 13.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(iconBg)
                    .border(1.dp, iconColor.copy(alpha = 0.25f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = iconColor,
                    modifier = Modifier.size(20.dp),
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = label,
                fontSize = 11.sp,
                fontWeight = FontWeight.ExtraBold,
                lineHeight = 13.sp,
                color = AppColors.Charcoal,
                textAlign = TextAlign.Center,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
