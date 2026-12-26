package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectVerticalDragGestures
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
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.data.GameMode
import com.example.data.GamePhase
import com.example.data.GamePlayer
import com.example.data.GameSession
import com.example.data.PlayerRole
import com.example.data.translations.AppStrings
import com.example.data.translations.fmt
import com.example.data.translations.rolePrompt
import com.example.data.translations.roleTitle
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.components.playerColorAt
import com.example.ui.theme.AppColors
import kotlin.math.roundToInt

@Composable
fun RoleRevealScreen(
    strings: AppStrings,
    session: GameSession,
    animateEnabled: Boolean,
    onExitToHome: () -> Unit,
    onReveal: () -> Unit,
    onHide: () -> Unit,
    onAcknowledge: () -> Unit,
    onStartRound: () -> Unit,
) {
    BackHandler(onBack = onExitToHome)

    if (session.phase == GamePhase.READY_TO_PLAY) {
        TableBackdropBox {
            Column(modifier = Modifier.fillMaxSize()) {
                ScreenTopBar(
                    title = strings.readyToPlayTitle,
                    onBack = onExitToHome,
                    backLabel = strings.back,
                )
                ReadyToPlayContent(
                    strings = strings,
                    session = session,
                    onStartRound = onStartRound,
                )
            }
        }
        return
    }

    val safeIndex = session.currentRevealIndex.coerceIn(0, (session.players.size - 1).coerceAtLeast(0))
    val player = session.players[safeIndex]
    val playerAccent = playerColorAt(player.colorIndex)
    val density = LocalDensity.current
    val maxLiftPx = with(density) { 260.dp.toPx() }
    val peekThreshold = maxLiftPx * 0.25f

    var dragLiftPx by remember { mutableFloatStateOf(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var hasPeeked by remember { mutableStateOf(false) }
    var triggeredReveal by remember { mutableStateOf(false) }

    LaunchedEffect(session.currentRevealIndex, session.sessionId, session.matchRound) {
        dragLiftPx = 0f
        isDragging = false
        hasPeeked = false
        triggeredReveal = false
    }

    val animatedLift by animateFloatAsState(
        targetValue = dragLiftPx,
        animationSpec = if (isDragging || !animateEnabled) {
            spring(stiffness = Spring.StiffnessHigh)
        } else {
            spring(dampingRatio = 0.78f, stiffness = Spring.StiffnessMediumLow)
        },
        label = "curtainLift",
    )

    val bounceOffset = if (animateEnabled && !isDragging) {
        val t = rememberInfiniteTransition(label = "swipeHint")
        val y by t.animateFloat(
            initialValue = 0f,
            targetValue = -10f,
            animationSpec = infiniteRepeatable(
                animation = tween(780, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse,
            ),
            label = "bounceY",
        )
        y
    } else 0f

    val progressText = fmt(strings.playerProgressFormat, safeIndex + 1, session.players.size)

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = progressText,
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
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 24.dp, top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                // Progress avatar strip
                Row(
                    modifier = Modifier
                        .horizontalScroll(rememberScrollState())
                        .padding(vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    session.players.forEachIndexed { idx, p ->
                        val isCurrent = idx == safeIndex
                        val isDone = p.hasViewedRole || idx < safeIndex
                        Box {
                            PlayerAvatarBadge(
                                avatarIndex = p.avatarIndex,
                                colorIndex = p.colorIndex,
                                size = if (isCurrent) 44.dp else 36.dp,
                                highlighted = isCurrent,
                                dimmed = !isCurrent && !isDone,
                                animatePulse = animateEnabled,
                            )
                            if (isDone) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .align(Alignment.BottomEnd)
                                        .clip(CircleShape)
                                        .background(AppColors.MintText)
                                        .border(2.dp, AppColors.WarmBg, CircleShape),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Check,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(9.dp),
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                SoftPillBadge(
                    text = strings.privacyWarning,
                    backgroundColor = AppColors.YellowSurface,
                    textColor = AppColors.YellowDark,
                    icon = Icons.Rounded.Security,
                )

                // Interactive Swipe-Up Curtain Card
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(vertical = 20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(380.dp)
                            .shadow(10.dp, RoundedCornerShape(28.dp), ambientColor = AppColors.Charcoal.copy(alpha = 0.12f))
                            .clip(RoundedCornerShape(28.dp))
                            .background(AppColors.CardWhite)
                            .border(1.5.dp, AppColors.SoftBorder, RoundedCornerShape(28.dp)),
                    ) {
                        // Secret under-card
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(18.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            SecretRoleUnderCard(
                                strings = strings,
                                mode = session.config.mode,
                                player = player,
                                categoryName = session.categoryName,
                            )
                        }

                        // Draggable curtain cover
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .offset { IntOffset(0, -animatedLift.roundToInt()) }
                                .background(AppColors.CardWhite)
                                .border(
                                    width = 2.dp,
                                    color = if (dragLiftPx > 4f) playerAccent else Color.Transparent,
                                    shape = RoundedCornerShape(28.dp),
                                )
                                .pointerInput(session.currentRevealIndex) {
                                    detectVerticalDragGestures(
                                        onDragStart = { isDragging = true },
                                        onDragEnd = {
                                            isDragging = false
                                            dragLiftPx = 0f
                                            if (triggeredReveal) onHide()
                                        },
                                        onDragCancel = {
                                            isDragging = false
                                            dragLiftPx = 0f
                                            if (triggeredReveal) onHide()
                                        },
                                        onVerticalDrag = { change, dragAmount ->
                                            change.consume()
                                            val next = (dragLiftPx - dragAmount).coerceIn(0f, maxLiftPx)
                                            dragLiftPx = next
                                            if (next >= peekThreshold && !triggeredReveal) {
                                                triggeredReveal = true
                                                hasPeeked = true
                                                onReveal()
                                            }
                                        },
                                    )
                                }
                                .padding(24.dp),
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = strings.passPhoneTo,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 1.4.sp,
                                        color = playerAccent,
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    PlayerAvatarBadge(
                                        avatarIndex = player.avatarIndex,
                                        colorIndex = player.colorIndex,
                                        size = 86.dp,
                                        highlighted = true,
                                        animatePulse = animateEnabled,
                                    )
                                    Spacer(modifier = Modifier.height(16.dp))
                                    Text(
                                        text = player.name,
                                        fontSize = 30.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AppColors.Charcoal,
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Column(
                                        modifier = Modifier.offset { IntOffset(0, bounceOffset.roundToInt()) },
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowUp,
                                            contentDescription = null,
                                            tint = playerAccent,
                                            modifier = Modifier.size(28.dp),
                                        )
                                        Icon(
                                            imageVector = Icons.Rounded.KeyboardArrowUp,
                                            contentDescription = null,
                                            tint = playerAccent.copy(alpha = 0.45f),
                                            modifier = Modifier
                                                .offset(y = (-14).dp)
                                                .size(28.dp),
                                        )
                                    }

                                    if (hasPeeked) {
                                        SoftPillBadge(
                                            text = strings.peekedReadyBadge,
                                            backgroundColor = AppColors.MintSurface,
                                            textColor = AppColors.MintText,
                                            icon = Icons.Rounded.Check,
                                        )
                                    } else {
                                        Box(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .background(playerAccent.copy(alpha = 0.14f))
                                                .padding(horizontal = 16.dp, vertical = 7.dp),
                                        ) {
                                            Text(
                                                text = strings.swipeUpToReveal,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                letterSpacing = 0.8.sp,
                                                color = playerAccent,
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = strings.swipeUpReleaseHint,
                                        fontSize = 12.sp,
                                        color = AppColors.MutedGrey,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Box(
                                        modifier = Modifier
                                            .width(56.dp)
                                            .height(6.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.SoftBorder),
                                    )
                                }
                            }
                        }
                    }
                }

                GoldPrimaryButton(
                    text = strings.gotItHide,
                    icon = Icons.Rounded.Check,
                    color = AppColors.MintStrong,
                    enabled = hasPeeked,
                    onClick = onAcknowledge,
                    height = 56.dp,
                    testTag = "role_seen_button",
                )
            }
        }
    }
}

@Composable
private fun SecretRoleUnderCard(
    strings: AppStrings,
    mode: GameMode,
    player: GamePlayer,
    categoryName: String,
) {
    // CRITICAL: In Undercover mode, Civilian & Undercover see the exact same neutral card
    val isNeutralWordCard = mode == GameMode.UNDERCOVER &&
        (player.role == PlayerRole.CIVILIAN || player.role == PlayerRole.UNDERCOVER)

    if (isNeutralWordCard) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(AppColors.BlueSurface)
                .border(1.5.dp, AppColors.BlueAccent.copy(alpha = 0.3f), RoundedCornerShape(20.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            SoftPillBadge(text = categoryName, backgroundColor = AppColors.ChipSurface, textColor = AppColors.BlueDark)
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = strings.neutralWordCardLabel,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 1.4.sp,
                color = AppColors.BlueDark,
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = player.secretWord.orEmpty(),
                fontSize = 34.sp,
                fontWeight = FontWeight.Black,
                lineHeight = 38.sp,
                color = AppColors.Charcoal,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = strings.neutralWordPrompt,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 18.sp,
                color = AppColors.MutedGrey,
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    if (player.role == PlayerRole.IMPOSTER) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(AppColors.CoralSurface)
                .border(2.dp, AppColors.Coral, RoundedCornerShape(20.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(CircleShape)
                    .background(AppColors.Coral),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PersonOff,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(28.dp),
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AppColors.Coral)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Text(
                    text = strings.youAreImposterBanner,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 0.8.sp,
                    color = Color.White,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = strings.noWordLabel,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.CoralDark,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = strings.imposterPrompt,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 18.sp,
                color = AppColors.Charcoal.copy(alpha = 0.82f),
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    if (player.role == PlayerRole.MR_WHITE) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .clip(RoundedCornerShape(20.dp))
                .background(AppColors.YellowSurface)
                .border(2.dp, AppColors.YellowAccent, RoundedCornerShape(20.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            SoftPillBadge(
                text = strings.yourSecretRole,
                backgroundColor = AppColors.ChipSurface,
                textColor = AppColors.YellowDark,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = strings.roleTitle(player.role),
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.YellowDark,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(AppColors.ChipSurface)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
            ) {
                Text(
                    text = strings.noWordLabel,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Black,
                    color = AppColors.Charcoal,
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = strings.rolePrompt(player.role),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                lineHeight = 18.sp,
                color = AppColors.Charcoal.copy(alpha = 0.82f),
                textAlign = TextAlign.Center,
            )
        }
        return
    }

    // Classic Civilian card
    Column(
        modifier = Modifier
            .fillMaxSize()
            .clip(RoundedCornerShape(20.dp))
            .background(AppColors.MintSurface)
            .border(1.5.dp, AppColors.Mint.copy(alpha = 0.55f), RoundedCornerShape(20.dp))
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        SoftPillBadge(text = categoryName, backgroundColor = AppColors.ChipSurface, textColor = AppColors.MintText)
        Spacer(modifier = Modifier.height(14.dp))
        Text(
            text = "${strings.roleTitle(player.role)} • ${strings.yourSecretWord}",
            fontSize = 11.5.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 1.sp,
            color = AppColors.MintText,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = player.secretWord.orEmpty(),
            fontSize = 34.sp,
            fontWeight = FontWeight.Black,
            lineHeight = 38.sp,
            color = AppColors.Charcoal,
            textAlign = TextAlign.Center,
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = strings.civilianPrompt,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            lineHeight = 18.sp,
            color = AppColors.Charcoal.copy(alpha = 0.82f),
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ReadyToPlayContent(
    strings: AppStrings,
    session: GameSession,
    onStartRound: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .shadow(12.dp, RoundedCornerShape(28.dp))
                    .clip(RoundedCornerShape(28.dp))
                    .background(AppColors.Mint)
                    .border(4.dp, Color.White, RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(44.dp),
                )
            }
            Spacer(modifier = Modifier.height(20.dp))
            SoftPillBadge(
                text = strings.allRolesViewed,
                backgroundColor = AppColors.MintSurface,
                textColor = AppColors.MintText,
                icon = Icons.Rounded.Check,
            )
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = strings.readyToPlayTitle,
                fontSize = 28.sp,
                fontWeight = FontWeight.Black,
                color = AppColors.Charcoal,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.readyToPlaySubtitle,
                fontSize = 14.5.sp,
                lineHeight = 21.sp,
                color = AppColors.MutedGrey,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 320.dp),
            )
            Spacer(modifier = Modifier.height(22.dp))
            LuxuryCard {
                FlowRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    session.players.forEach { p ->
                        Row(
                            modifier = Modifier
                                .clip(CircleShape)
                                .background(AppColors.WarmBg)
                                .padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PlayerAvatarBadge(
                                avatarIndex = p.avatarIndex,
                                colorIndex = p.colorIndex,
                                size = 28.dp,
                                animatePulse = false,
                            )
                            Text(
                                text = p.name,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Charcoal,
                            )
                        }
                    }
                }
            }
        }

        GoldPrimaryButton(
            text = strings.host.startGuidedQuestionsButton,
            icon = Icons.Rounded.ChatBubbleOutline,
            color = AppColors.BlueAccent,
            onClick = onStartRound,
            height = 58.dp,
            shimmer = true,
            testTag = "start_questions_button",
        )
    }
}

@Composable
fun PrivacyShieldOverlay(
    strings: AppStrings,
    onDismiss: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .zIndex(100f)
            .background(Color(0xFF070A10))
            .padding(28.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.widthIn(max = 320.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(AppColors.Coral.copy(alpha = 0.2f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = AppColors.Coral,
                    modifier = Modifier.size(38.dp),
                )
            }
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = strings.privacyMaskTitle,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black,
                color = Color.White,
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = strings.privacyMaskSubtitle,
                fontSize = 14.sp,
                lineHeight = 20.sp,
                color = Color.White.copy(alpha = 0.78f),
                textAlign = TextAlign.Center,
            )
            Spacer(modifier = Modifier.height(30.dp))
            GoldPrimaryButton(
                text = strings.privacyMaskButton,
                icon = Icons.Rounded.VisibilityOff,
                color = AppColors.Coral,
                onClick = onDismiss,
                testTag = "dismiss_privacy_shield_button",
            )
        }
    }
}
