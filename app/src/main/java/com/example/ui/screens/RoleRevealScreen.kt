package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.KeyboardDoubleArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameMode
import com.example.data.model.GamePhase
import com.example.data.model.GamePlayer
import com.example.data.model.GameSession
import com.example.data.model.PlayerRole
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralSurface
import com.example.ui.theme.Danger
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintSurface
import com.example.ui.theme.MintText
import com.example.ui.theme.MutedGreyText
import com.example.ui.theme.PrimarySurface
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.Success
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBackground
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun RoleRevealScreen(
    strings: AppStrings,
    session: GameSession,
    animateReveal: Boolean,
    onReveal: () -> Unit,
    onHide: () -> Unit,
    onAcknowledgeAndHide: () -> Unit,
    onBeginActionRound: () -> Unit,
    onExitHome: () -> Unit
) {
    val isReady = session.phase == GamePhase.READY_TO_PLAY
    val currentPlayer = session.players.getOrNull(session.currentRevealIndex)

    TableBackdropBox(showImage = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 520.dp)
                .align(Alignment.TopCenter)
        ) {
            ScreenTopBar(
                title = strings.modeTitle(session.config.mode),
                onBack = onExitHome,
                backContentDescription = strings.back,
                trailing = {
                    if (!isReady) {
                        SoftPillBadge(
                            text = String.format(
                                strings.playerProgressFormat,
                                (session.currentRevealIndex + 1).coerceAtMost(session.players.size),
                                session.players.size
                            ),
                            backgroundColor = BlueSurface,
                            textColor = BlueAccent,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    }
                }
            )

            if (isReady) {
                ReadyToPlayContent(
                    strings = strings,
                    session = session,
                    onBeginActionRound = onBeginActionRound
                )
            } else if (currentPlayer != null) {
                val scope = rememberCoroutineScope()
                val curtainOffsetY = remember(currentPlayer.id) { Animatable(0f) }
                var hasPeeked by remember(currentPlayer.id) { mutableStateOf(false) }
                var triggeredRevealForDrag by remember(currentPlayer.id) { mutableStateOf(false) }

                // Ensure the curtain always snaps closed when returning to handoff state
                LaunchedEffect(currentPlayer.id, session.phase) {
                    if (session.phase == GamePhase.ROLE_REVEAL_HANDOFF && curtainOffsetY.value != 0f) {
                        curtainOffsetY.snapTo(0f)
                    }
                }

                // Gentle bouncing arrow prompt inviting the swipe-up gesture
                val bounceTransition = rememberInfiniteTransition(label = "curtain_hint_bounce")
                val hintBounceDp by bounceTransition.animateFloat(
                    initialValue = 0f,
                    targetValue = -10f,
                    animationSpec = infiniteRepeatable(
                        animation = tween(780, easing = FastOutSlowInEasing),
                        repeatMode = RepeatMode.Reverse
                    ),
                    label = "hint_bounce_y"
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 22.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Player progress dot strip so the whole table tracks turns
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            session.players.forEachIndexed { idx, p ->
                                val isCurrent = idx == session.currentRevealIndex
                                val isDone = p.hasViewedRole
                                Box(
                                    modifier = Modifier.padding(horizontal = 5.dp),
                                    contentAlignment = Alignment.BottomEnd
                                ) {
                                    PlayerAvatarBadge(
                                        avatarIndex = p.avatarIndex,
                                        colorIndex = p.colorIndex,
                                        size = if (isCurrent) 42.dp else 32.dp,
                                        highlighted = isCurrent,
                                        dimmed = !isCurrent && !isDone
                                    )
                                    if (isDone) {
                                        Box(
                                            contentAlignment = Alignment.Center,
                                            modifier = Modifier
                                                .size(16.dp)
                                                .clip(CircleShape)
                                                .background(MintAccent)
                                                .border(1.5.dp, CardWhite, CircleShape)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Check,
                                                contentDescription = null,
                                                tint = Color.White,
                                                modifier = Modifier.size(10.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Privacy warning strip
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = Danger.copy(alpha = 0.12f),
                            border = BorderStroke(1.dp, Danger.copy(alpha = 0.45f))
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Lock,
                                    contentDescription = null,
                                    tint = Danger,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = strings.privacyWarning,
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = TextPrimary,
                                        fontWeight = FontWeight.SemiBold,
                                        letterSpacing = 0.6.sp
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Interactive Stacked Swipe-Up Curtain Card
                    BoxWithConstraints(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 16.dp)
                    ) {
                        val density = LocalDensity.current
                        val maxLiftPx = with(density) { (maxHeight * 0.90f).toPx() }.coerceAtLeast(240f)
                        val revealThresholdPx = maxLiftPx * 0.25f
                        val liftProgress = (abs(curtainOffsetY.value) / maxLiftPx).coerceIn(0f, 1f)

                        // LAYER 1 (Underneath): Secret Role / Word Card
                        SecretRoleUnderCard(
                            strings = strings,
                            session = session,
                            currentPlayer = currentPlayer,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    val s = 0.96f + (0.04f * liftProgress)
                                    scaleX = s
                                    scaleY = s
                                }
                                .testTag("reveal_card_shown")
                        )

                        // LAYER 2 (On Top): Draggable Curtain Card — drag UP to reveal, release to snap back!
                        Surface(
                            shape = RoundedCornerShape(28.dp),
                            color = CardWhite,
                            border = BorderStroke(
                                width = 2.dp,
                                color = if (hasPeeked) MintAccent else BlueAccent
                            ),
                            shadowElevation = (6f + 10f * liftProgress).dp,
                            modifier = Modifier
                                .fillMaxSize()
                                .offset { IntOffset(0, curtainOffsetY.value.roundToInt()) }
                                .graphicsLayer {
                                    // Subtle physical tilt when pulling the curtain up
                                    rotationX = -liftProgress * 4f
                                    cameraDistance = 16f * density.density
                                }
                                .pointerInput(currentPlayer.id, maxLiftPx) {
                                    detectVerticalDragGestures(
                                        onDragStart = {
                                            triggeredRevealForDrag = false
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            change.consume()
                                            val next = (curtainOffsetY.value + dragAmount)
                                                .coerceIn(-maxLiftPx, 0f)
                                            scope.launch {
                                                curtainOffsetY.snapTo(next)
                                            }
                                            if (!triggeredRevealForDrag && abs(next) >= revealThresholdPx) {
                                                triggeredRevealForDrag = true
                                                hasPeeked = true
                                                onReveal()
                                            }
                                        },
                                        onDragEnd = {
                                            triggeredRevealForDrag = false
                                            onHide()
                                            scope.launch {
                                                if (animateReveal) {
                                                    curtainOffsetY.animateTo(
                                                        targetValue = 0f,
                                                        animationSpec = spring(
                                                            dampingRatio = Spring.DampingRatioMediumBouncy,
                                                            stiffness = Spring.StiffnessMedium
                                                        )
                                                    )
                                                } else {
                                                    curtainOffsetY.snapTo(0f)
                                                }
                                            }
                                        },
                                        onDragCancel = {
                                            triggeredRevealForDrag = false
                                            onHide()
                                            scope.launch {
                                                curtainOffsetY.animateTo(
                                                    targetValue = 0f,
                                                    animationSpec = spring(
                                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                                        stiffness = Spring.StiffnessMedium
                                                    )
                                                )
                                            }
                                        }
                                    )
                                }
                                .testTag("reveal_card_curtain")
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(horizontal = 26.dp, vertical = 28.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                // Top badge showing status
                                if (hasPeeked) {
                                    SoftPillBadge(
                                        text = strings.peekedReadyBadge,
                                        backgroundColor = MintSurface,
                                        textColor = MintText,
                                        icon = Icons.Rounded.CheckCircle
                                    )
                                } else {
                                    SoftPillBadge(
                                        text = strings.passPhoneTo,
                                        backgroundColor = BlueSurface,
                                        textColor = BlueAccent
                                    )
                                }

                                // Player identity center
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    PlayerAvatarBadge(
                                        avatarIndex = currentPlayer.avatarIndex,
                                        colorIndex = currentPlayer.colorIndex,
                                        size = 92.dp,
                                        highlighted = !hasPeeked
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = currentPlayer.name,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            color = CharcoalText,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = strings.swipeUpReleaseHint,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MutedGreyText
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                }

                                // Bottom tactile pull-up handle
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.alpha((1f - liftProgress * 0.65f).coerceIn(0.35f, 1f))
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .offset(y = hintBounceDp.dp)
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(if (hasPeeked) MintSurface else BlueSurface)
                                            .border(
                                                1.5.dp,
                                                if (hasPeeked) MintAccent else BlueAccent,
                                                CircleShape
                                            )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardDoubleArrowUp,
                                            contentDescription = strings.swipeUpToReveal,
                                            tint = if (hasPeeked) MintText else BlueAccent,
                                            modifier = Modifier.size(28.dp)
                                        )
                                    }
                                    Text(
                                        text = strings.swipeUpToReveal,
                                        style = MaterialTheme.typography.labelLarge.copy(
                                            color = if (hasPeeked) MintText else BlueAccent,
                                            fontWeight = FontWeight.ExtraBold,
                                            letterSpacing = 1.0.sp
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                    // Subtle physical grab bar
                                    Box(
                                        modifier = Modifier
                                            .width(48.dp)
                                            .height(5.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(SoftBorder)
                                    )
                                }
                            }
                        }
                    }

                    // Bottom Next Player button — unlocks once player peeks under the curtain
                    GoldPrimaryButton(
                        text = strings.gotItHide,
                        onClick = onAcknowledgeAndHide,
                        enabled = hasPeeked,
                        icon = Icons.Rounded.VisibilityOff,
                        containerColor = if (hasPeeked) CoralAccent else SoftBorder,
                        contentColor = Color.White,
                        testTag = "hide_and_pass_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun SecretRoleUnderCard(
    strings: AppStrings,
    session: GameSession,
    currentPlayer: GamePlayer,
    modifier: Modifier = Modifier
) {
    // CRITICAL: In Undercover mode, NEITHER Civilian NOR Undercover sees their role name.
    // Both must see an identical neutral SECRET WORD card so Undercover never knows.
    val isNeutralUndercoverCard =
        session.config.mode == GameMode.UNDERCOVER &&
            (currentPlayer.role == PlayerRole.CIVILIAN || currentPlayer.role == PlayerRole.UNDERCOVER)
    val isImposterCard = currentPlayer.role == PlayerRole.IMPOSTER

    LuxuryCard(
        highlighted = true,
        backgroundColor = if (isImposterCard) CoralSurface else PrimarySurface,
        borderColorOverride = if (isImposterCard) CoralAccent else BlueAccent.copy(alpha = 0.55f),
        contentPadding = PaddingValues(horizontal = 24.dp, vertical = 28.dp),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = currentPlayer.name.uppercase(),
                style = MaterialTheme.typography.labelMedium.copy(
                    color = TextSecondary,
                    letterSpacing = 0.8.sp
                )
            )
            Spacer(modifier = Modifier.height(16.dp))

            if (isNeutralUndercoverCard) {
                Text(
                    text = strings.neutralWordCardLabel,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(14.dp))
                GoldDivider(modifier = Modifier.width(120.dp))
                Spacer(modifier = Modifier.height(22.dp))
                Text(
                    text = (currentPlayer.secretWord ?: "").uppercase(),
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = BlueAccent,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.6.sp
                    ),
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(20.dp))
                Text(
                    text = strings.neutralWordPrompt,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        lineHeight = 20.sp
                    ),
                    textAlign = TextAlign.Center
                )
            } else if (isImposterCard) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(CoralAccent)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PersonOff,
                        contentDescription = strings.youAreImposterBanner,
                        tint = Color.White,
                        modifier = Modifier.size(36.dp)
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.youAreImposterBanner,
                    style = MaterialTheme.typography.displayMedium.copy(
                        color = CoralAccent,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 0.8.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.testTag("imposter_reveal_banner")
                )
                Spacer(modifier = Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CoralAccent,
                    border = BorderStroke(1.dp, CoralAccent)
                ) {
                    Text(
                        text = strings.noWordLabel,
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.0.sp
                        ),
                        modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(20.dp))
                GoldDivider(modifier = Modifier.width(140.dp))
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = strings.imposterPrompt,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = TextPrimary,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 22.sp
                    ),
                    textAlign = TextAlign.Center
                )
            } else {
                val roleAccent = when (currentPlayer.role) {
                    PlayerRole.CIVILIAN -> Success
                    PlayerRole.IMPOSTER -> Danger
                    PlayerRole.UNDERCOVER -> BlueAccent
                    PlayerRole.MR_WHITE -> TextPrimary
                }
                Text(
                    text = strings.yourSecretRole,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = roleAccent.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, roleAccent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = strings.roleTitle(currentPlayer.role),
                        style = MaterialTheme.typography.titleMedium.copy(
                            color = roleAccent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))
                GoldDivider(modifier = Modifier.width(140.dp))
                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = strings.yourSecretWord,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = TextMuted,
                        letterSpacing = 0.8.sp
                    )
                )
                Spacer(modifier = Modifier.height(10.dp))
                if (currentPlayer.secretWord != null) {
                    Text(
                        text = currentPlayer.secretWord.uppercase(),
                        style = MaterialTheme.typography.displayMedium.copy(
                            color = BlueAccent,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.6.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                } else {
                    Text(
                        text = strings.noWordLabel,
                        style = MaterialTheme.typography.headlineLarge.copy(
                            color = Danger,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        ),
                        textAlign = TextAlign.Center
                    )
                }
                Spacer(modifier = Modifier.height(18.dp))
                Text(
                    text = strings.rolePrompt(currentPlayer.role),
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = TextSecondary,
                        lineHeight = 20.sp
                    ),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun ReadyToPlayContent(
    strings: AppStrings,
    session: GameSession,
    onBeginActionRound: () -> Unit
) {
    val startLabel = strings.host.startGuidedQuestionsButton

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(84.dp)
                    .clip(CircleShape)
                    .background(GoldAccent.copy(alpha = 0.14f))
                    .border(1.5.dp, GoldAccent, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = strings.allRolesViewed,
                    tint = GoldAccent,
                    modifier = Modifier.size(40.dp)
                )
            }
            Text(
                text = strings.readyToPlayTitle,
                style = MaterialTheme.typography.displayMedium,
                textAlign = TextAlign.Center
            )
            Text(
                text = strings.readyToPlaySubtitle,
                style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(4.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = SecondarySurface,
                border = BorderStroke(0.8.dp, GoldBorderSubtle)
            ) {
                Text(
                    text = String.format(strings.matchRoundFormat, session.matchRound, session.matchTotalRounds),
                    style = MaterialTheme.typography.labelMedium.copy(color = GoldAccent),
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))
            LuxuryCard(
                contentPadding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    session.players.forEach { p ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            PlayerAvatarBadge(
                                avatarIndex = p.avatarIndex,
                                colorIndex = p.colorIndex,
                                size = 40.dp
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = p.name.take(7),
                                style = MaterialTheme.typography.labelSmall.copy(color = TextSecondary),
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }

        GoldPrimaryButton(
            text = startLabel,
            onClick = onBeginActionRound,
            icon = Icons.Rounded.PlayArrow,
            testTag = "begin_action_round_button"
        )
    }
}

@Composable
fun PrivacyShieldOverlay(
    strings: AppStrings,
    onDismiss: () -> Unit
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(VoidBackground)
            .padding(28.dp)
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp),
            modifier = Modifier.widthIn(max = 420.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(76.dp)
                    .clip(CircleShape)
                    .background(GoldAccent.copy(alpha = 0.14f))
                    .border(1.2.dp, GoldAccent, CircleShape)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Shield,
                    contentDescription = strings.privacyMaskTitle,
                    tint = GoldAccent,
                    modifier = Modifier.size(34.dp)
                )
            }
            Text(
                text = strings.privacyMaskTitle,
                style = MaterialTheme.typography.headlineLarge,
                textAlign = TextAlign.Center
            )
            Text(
                text = strings.privacyMaskSubtitle,
                style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            GoldPrimaryButton(
                text = strings.privacyMaskButton,
                onClick = onDismiss,
                icon = Icons.Rounded.Visibility,
                testTag = "privacy_shield_dismiss_button"
            )
        }
    }
}
