package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameMode
import com.example.data.model.GamePhase
import com.example.data.model.GameSession
import com.example.data.model.PlayerRole
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.Danger
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.PrimarySurface
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.Success
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBackground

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
                        Text(
                            text = String.format(
                                strings.playerProgressFormat,
                                (session.currentRevealIndex + 1).coerceAtMost(session.players.size),
                                session.players.size
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(color = GoldAccent),
                            modifier = Modifier.padding(end = 16.dp)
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
                val isShown = session.phase == GamePhase.ROLE_REVEAL_SHOWN
                var hasPeeked by remember(currentPlayer.id) { mutableStateOf(false) }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 14.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Privacy warning strip
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = Danger.copy(alpha = 0.14f),
                        border = BorderStroke(0.8.dp, Danger.copy(alpha = 0.55f))
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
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
                                    letterSpacing = 1.0.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }

                    // Center card with luxury 3D flip reveal — press & hold attached to outer Box
                    val flipTarget = if (isShown) 180f else 0f
                    val flipRotation by animateFloatAsState(
                        targetValue = flipTarget,
                        animationSpec = if (animateReveal) {
                            spring(
                                dampingRatio = Spring.DampingRatioLowBouncy,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        } else {
                            tween(0)
                        },
                        label = "role_card_flip"
                    )
                    val showBackFace = flipRotation >= 90f

                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 20.dp)
                            .pointerInput(currentPlayer.id) {
                                detectTapGestures(
                                    onPress = {
                                        hasPeeked = true
                                        onReveal()
                                        try {
                                            tryAwaitRelease()
                                        } finally {
                                            onHide()
                                        }
                                    }
                                )
                            }
                            .testTag(if (isShown) "reveal_card_shown" else "reveal_card_hidden")
                            .graphicsLayer {
                                rotationY = flipRotation
                                cameraDistance = 14f * density
                            }
                    ) {
                        if (!showBackFace) {
                            // Hidden handoff card
                            LuxuryCard(
                                highlighted = true,
                                backgroundColor = PrimarySurface.copy(alpha = 0.95f),
                                contentPadding = PaddingValues(28.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = strings.passPhoneTo,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = GoldAccent,
                                            letterSpacing = 0.8.sp
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                    PlayerAvatarBadge(
                                        avatarIndex = currentPlayer.avatarIndex,
                                        colorIndex = currentPlayer.colorIndex,
                                        size = 86.dp,
                                        highlighted = true
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = currentPlayer.name,
                                        style = MaterialTheme.typography.displayMedium.copy(
                                            color = TextPrimary
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(24.dp))
                                    GoldDivider(modifier = Modifier.width(120.dp))
                                    Spacer(modifier = Modifier.height(20.dp))
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(56.dp)
                                            .clip(CircleShape)
                                            .background(GoldAccent.copy(alpha = 0.14f))
                                            .border(1.dp, GoldBorderSubtle, CircleShape)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.TouchApp,
                                            contentDescription = strings.holdToReveal,
                                            tint = GoldAccent,
                                            modifier = Modifier.size(26.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = strings.holdToReveal,
                                        style = MaterialTheme.typography.labelMedium.copy(
                                            color = GoldAccent,
                                            letterSpacing = 1.4.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = strings.releaseAutoHideHint,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = TextMuted
                                        ),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        } else {
                            // CRITICAL: In Undercover mode, NEITHER Civilian NOR Undercover sees their role name.
                            // Both must see an identical neutral SECRET WORD card so Undercover never knows.
                            val isNeutralUndercoverCard =
                                session.config.mode == GameMode.UNDERCOVER &&
                                    (currentPlayer.role == PlayerRole.CIVILIAN || currentPlayer.role == PlayerRole.UNDERCOVER)

                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .graphicsLayer { rotationY = 180f }
                            ) {
                                LuxuryCard(
                                    highlighted = true,
                                    backgroundColor = PrimarySurface,
                                    contentPadding = PaddingValues(28.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = Alignment.CenterHorizontally
                                    ) {
                                        Text(
                                            text = currentPlayer.name.uppercase(),
                                            style = MaterialTheme.typography.labelMedium.copy(
                                                color = TextSecondary,
                                                letterSpacing = 0.8.sp
                                            )
                                        )
                                        Spacer(modifier = Modifier.height(18.dp))

                                        if (isNeutralUndercoverCard) {
                                            // Identical neutral card for both Civilian and Undercover
                                            Text(
                                                text = strings.neutralWordCardLabel,
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = TextMuted,
                                                    letterSpacing = 0.8.sp
                                                )
                                            )
                                            Spacer(modifier = Modifier.height(16.dp))
                                            GoldDivider(modifier = Modifier.width(120.dp))
                                            Spacer(modifier = Modifier.height(22.dp))
                                            Text(
                                                text = (currentPlayer.secretWord ?: "").uppercase(),
                                                style = MaterialTheme.typography.displayMedium.copy(
                                                    color = com.example.ui.theme.BlueAccent,
                                                    fontWeight = FontWeight.Bold,
                                                    letterSpacing = 0.6.sp
                                                ),
                                                textAlign = TextAlign.Center
                                            )
                                            Spacer(modifier = Modifier.height(22.dp))
                                            Text(
                                                text = strings.neutralWordPrompt,
                                                style = MaterialTheme.typography.bodyMedium.copy(
                                                    color = TextSecondary,
                                                    lineHeight = 20.sp
                                                ),
                                                textAlign = TextAlign.Center
                                            )
                                        } else {
                                            val roleAccent = when (currentPlayer.role) {
                                                PlayerRole.CIVILIAN -> Success
                                                PlayerRole.IMPOSTER -> Danger
                                                PlayerRole.UNDERCOVER -> com.example.ui.theme.BlueAccent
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

                                            Spacer(modifier = Modifier.height(26.dp))
                                            GoldDivider(modifier = Modifier.width(140.dp))
                                            Spacer(modifier = Modifier.height(22.dp))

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
                                                        color = com.example.ui.theme.BlueAccent,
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
                        }
                    }

                    // Bottom controls: hold-to-reveal bar + pass-to-next button
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = if (isShown) com.example.ui.theme.BlueSurface else com.example.ui.theme.BlueAccent,
                            border = BorderStroke(1.5.dp, com.example.ui.theme.BlueAccent),
                            shadowElevation = if (isShown) 0.dp else 3.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .pointerInput(currentPlayer.id) {
                                    detectTapGestures(
                                        onPress = {
                                            hasPeeked = true
                                            onReveal()
                                            try {
                                                tryAwaitRelease()
                                            } finally {
                                                onHide()
                                            }
                                        }
                                    )
                                }
                                .testTag("reveal_role_button")
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.fillMaxSize()
                            ) {
                                Icon(
                                    imageVector = if (isShown) Icons.Rounded.Visibility else Icons.Rounded.TouchApp,
                                    contentDescription = strings.holdToReveal,
                                    tint = if (isShown) com.example.ui.theme.BlueAccent else androidx.compose.ui.graphics.Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = if (isShown) strings.releaseAutoHideHint else strings.holdToReveal,
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        color = if (isShown) com.example.ui.theme.BlueAccent else androidx.compose.ui.graphics.Color.White,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }

                        GoldPrimaryButton(
                            text = strings.gotItHide,
                            onClick = onAcknowledgeAndHide,
                            enabled = hasPeeked,
                            icon = Icons.Rounded.VisibilityOff,
                            testTag = "hide_and_pass_button"
                        )
                    }
                }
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
