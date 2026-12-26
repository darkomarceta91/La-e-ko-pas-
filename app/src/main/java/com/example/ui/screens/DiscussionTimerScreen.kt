package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameSession
import com.example.data.translations.AppStrings
import com.example.data.translations.fmt
import com.example.game.GameEngine
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySecondaryButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.AppColors
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DiscussionTimerScreen(
    strings: AppStrings,
    session: GameSession,
    animateEnabled: Boolean,
    onExitToHome: () -> Unit,
    onTimerTickCue: () -> Unit,
    onStopAndVote: (expired: Boolean) -> Unit,
) {
    BackHandler(onBack = onExitToHome)

    val totalSeconds = remember(session.sessionId, session.currentRound) {
        session.config.discussionSeconds.coerceAtLeast(30)
    }
    var remainingSeconds by remember(session.sessionId, session.currentRound) {
        mutableIntStateOf(session.remainingSeconds.coerceIn(1, totalSeconds))
    }
    var isRunning by remember(session.sessionId, session.currentRound) { mutableStateOf(true) }
    var timeExpired by remember(session.sessionId, session.currentRound) { mutableStateOf(false) }

    LaunchedEffect(session.sessionId, session.currentRound, isRunning, timeExpired) {
        if (!isRunning || timeExpired) return@LaunchedEffect
        while (remainingSeconds > 0 && isRunning) {
            delay(1000L)
            remainingSeconds = (remainingSeconds - 1).coerceAtLeast(0)
            if (remainingSeconds in 1..10) {
                onTimerTickCue()
            }
            if (remainingSeconds == 0) {
                timeExpired = true
                delay(650L)
                onStopAndVote(true)
            }
        }
    }

    val speakerOrder = remember(session.players, session.speakerSequenceIds) {
        GameEngine.getGuidedSpeakerOrder(session)
    }
    val firstSpeaker = speakerOrder.firstOrNull()

    val fraction = (remainingSeconds.toFloat() / totalSeconds.toFloat()).coerceIn(0f, 1f)
    val animatedSweep by animateFloatAsState(
        targetValue = fraction * 360f,
        animationSpec = tween(durationMillis = 900, easing = LinearEasing),
        label = "timerSweep",
    )

    val isUrgent = remainingSeconds <= 30
    val isCritical = remainingSeconds <= 10
    val ringColor by animateColorAsState(
        targetValue = when {
            isUrgent -> AppColors.Coral
            remainingSeconds <= 75 -> AppColors.YellowAccent
            else -> AppColors.Mint
        },
        animationSpec = tween(450),
        label = "timerColor",
    )

    val inf = rememberInfiniteTransition(label = "timerPulse")
    val ringGlow by inf.animateFloat(
        initialValue = 0.25f,
        targetValue = if (isCritical) 0.72f else 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(if (isCritical) 480 else 1400, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "ringGlow",
    )
    val digitScale by animateFloatAsState(
        targetValue = if (isCritical && remainingSeconds % 2 == 1 && animateEnabled) 1.07f else 1f,
        animationSpec = tween(220),
        label = "digitScale",
    )

    val mins = remainingSeconds / 60
    val secs = remainingSeconds % 60
    val formattedTime = "%d:%02d".format(mins, secs)

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = strings.host.discussionTitle,
                onBack = onExitToHome,
                backLabel = strings.back,
                trailing = {
                    SoftPillBadge(
                        text = fmt(strings.matchRoundFormat, session.matchRound, session.matchTotalRounds),
                        backgroundColor = AppColors.BlueSurface,
                        textColor = AppColors.BlueDark,
                    )
                },
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Status Pill
                SoftPillBadge(
                    text = if (timeExpired) strings.host.discussionTimeUp else strings.host.hostBadge,
                    backgroundColor = if (isUrgent) AppColors.CoralSurface else AppColors.MintSurface,
                    textColor = if (isUrgent) AppColors.CoralDark else AppColors.MintText,
                    icon = Icons.Rounded.Timer,
                )

                // Giant Glowing Circular Countdown Gauge
                Box(
                    modifier = Modifier.size(258.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    // Ambient radial glow behind ring
                    Box(
                        modifier = Modifier
                            .size(246.dp)
                            .clip(CircleShape)
                            .background(
                                Brush.radialGradient(
                                    listOf(
                                        ringColor.copy(alpha = (if (AppColors.isDark) 0.36f else 0.22f) * ringGlow),
                                        Color.Transparent,
                                    ),
                                ),
                            ),
                    )

                    Canvas(modifier = Modifier.size(226.dp)) {
                        val strokeWidth = 14.dp.toPx()
                        val inset = strokeWidth / 2f
                        val arcSize = Size(size.width - strokeWidth, size.height - strokeWidth)
                        val topLeft = Offset(inset, inset)
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val radius = (size.width - strokeWidth) / 2f

                        // Track background
                        drawArc(
                            color = if (AppColors.isDark) Color.White.copy(alpha = 0.08f) else AppColors.SoftBorder,
                            startAngle = -90f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                        )

                        // Progress glow arc
                        if (animatedSweep > 0.5f) {
                            drawArc(
                                color = ringColor.copy(alpha = 0.28f),
                                startAngle = -90f,
                                sweepAngle = animatedSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth + 10.dp.toPx(), cap = StrokeCap.Round),
                            )

                            drawArc(
                                brush = Brush.sweepGradient(
                                    listOf(ringColor, ringColor.copy(alpha = 0.78f), ringColor),
                                    center = center,
                                ),
                                startAngle = -90f,
                                sweepAngle = animatedSweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(width = strokeWidth, cap = StrokeCap.Round),
                            )

                            // Luminous tip indicator dot
                            val endRad = ((-90f + animatedSweep) * PI / 180.0)
                            val dotCenter = Offset(
                                x = center.x + (radius * cos(endRad)).toFloat(),
                                y = center.y + (radius * sin(endRad)).toFloat(),
                            )
                            drawCircle(
                                color = ringColor.copy(alpha = 0.5f),
                                radius = 12.dp.toPx(),
                                center = dotCenter,
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 5.dp.toPx(),
                                center = dotCenter,
                            )
                        }
                    }

                    // Center Timer Readout
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.graphicsLayer {
                            scaleX = digitScale
                            scaleY = digitScale
                        },
                    ) {
                        Text(
                            text = formattedTime,
                            fontSize = 56.sp,
                            fontWeight = FontWeight.Black,
                            letterSpacing = (-1.5).sp,
                            color = if (isUrgent) ringColor else AppColors.Charcoal,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = strings.host.discussionTimerLabel.uppercase(),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            letterSpacing = 1.4.sp,
                            color = AppColors.MutedGrey,
                        )
                    }
                }

                // Starting Speaker Spotlight Card
                if (firstSpeaker != null) {
                    LuxuryCard(
                        backgroundColor = AppColors.CardWhite,
                        borderColor = AppColors.BlueAccent.copy(alpha = 0.55f),
                        borderWidth = 1.6.dp,
                        cornerRadius = 26.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp),
                            ) {
                                PlayerAvatarBadge(
                                    avatarIndex = firstSpeaker.avatarIndex,
                                    colorIndex = firstSpeaker.colorIndex,
                                    size = 58.dp,
                                    highlighted = true,
                                    animatePulse = animateEnabled,
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = AppColors.BlueDark,
                                            modifier = Modifier.size(14.dp),
                                        )
                                        Text(
                                            text = strings.host.firstSpeakerLabel,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.1.sp,
                                            color = AppColors.BlueDark,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = firstSpeaker.name,
                                        fontSize = 23.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AppColors.Charcoal,
                                    )
                                    Text(
                                        text = strings.host.circleOrderHint,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = AppColors.MutedGrey,
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Circle order chips
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                speakerOrder.forEachIndexed { idx, p ->
                                    Row(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(if (idx == 0) AppColors.BlueSurface else AppColors.SoftNeutral)
                                            .border(
                                                1.dp,
                                                if (idx == 0) AppColors.BlueAccent.copy(alpha = 0.6f) else Color.Transparent,
                                                CircleShape,
                                            )
                                            .padding(start = 4.dp, end = 10.dp, top = 4.dp, bottom = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        PlayerAvatarBadge(p.avatarIndex, p.colorIndex, size = 22.dp, animatePulse = false)
                                        Text(
                                            text = p.name,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (idx == 0) AppColors.BlueDark else AppColors.MutedGrey,
                                        )
                                    }
                                    if (idx < speakerOrder.lastIndex) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                            contentDescription = null,
                                            tint = AppColors.SubtleGrey,
                                            modifier = Modifier.size(13.dp),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Short Circle Rule Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(AppColors.YellowSurface)
                        .border(1.dp, AppColors.YellowAccent.copy(alpha = 0.4f), RoundedCornerShape(18.dp))
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                ) {
                    Text(
                        text = strings.host.discussionCircleRule,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        lineHeight = 18.sp,
                        color = AppColors.YellowDark,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }

            // Bottom Action Controls
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                LuxurySecondaryButton(
                    text = if (isRunning) strings.host.pauseTimer else strings.host.resumeTimer,
                    icon = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    accentColor = AppColors.Charcoal,
                    enabled = !timeExpired,
                    onClick = { isRunning = !isRunning },
                    height = 58.dp,
                    modifier = Modifier.weight(0.42f),
                    testTag = "pause_timer_button",
                )
                GoldPrimaryButton(
                    text = strings.host.stopTimerAndVote,
                    icon = Icons.Rounded.HowToVote,
                    color = AppColors.Coral,
                    enabled = !timeExpired,
                    onClick = { onStopAndVote(false) },
                    height = 58.dp,
                    shimmer = true,
                    modifier = Modifier.weight(0.58f),
                    testTag = "stop_timer_vote_button",
                )
            }
        }
    }
}
