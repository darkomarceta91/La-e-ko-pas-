package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.SwipeUp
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GameMode
import com.example.data.model.ScoringConfig
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.BlueSurface
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralSurface
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintSurface
import com.example.ui.theme.MintText
import com.example.ui.theme.MutedGreyText
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarmBackground
import com.example.ui.theme.YellowAccent
import com.example.ui.theme.YellowSurface

@Composable
fun HowToPlayScreen(
    strings: AppStrings,
    scoring: ScoringConfig = ScoringConfig(),
    onBack: () -> Unit,
    onPlayNow: () -> Unit = onBack
) {
    var selectedMode by remember { mutableStateOf(GameMode.CLASSIC_IMPOSTER) }

    TableBackdropBox(showImage = true) {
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
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Text(
                    text = strings.howToPlayIntro,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = CharcoalText,
                        fontWeight = FontWeight.SemiBold
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )

                // Interactive side-by-side Game Mode cards
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    SectionLabel(strings.gameModeLabel)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ModePreviewTile(
                            title = strings.modeTitle(GameMode.CLASSIC_IMPOSTER),
                            icon = Icons.Rounded.PersonOff,
                            accent = CoralAccent,
                            surfaceBg = CoralSurface,
                            selected = selectedMode == GameMode.CLASSIC_IMPOSTER,
                            onClick = { selectedMode = GameMode.CLASSIC_IMPOSTER },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("howto_mode_classic")
                        )
                        ModePreviewTile(
                            title = strings.modeTitle(GameMode.UNDERCOVER),
                            icon = Icons.Rounded.VisibilityOff,
                            accent = BlueAccent,
                            surfaceBg = BlueSurface,
                            selected = selectedMode == GameMode.UNDERCOVER,
                            onClick = { selectedMode = GameMode.UNDERCOVER },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("howto_mode_undercover")
                        )
                    }

                    AnimatedContent(
                        targetState = selectedMode,
                        transitionSpec = { fadeIn(tween(180)) togetherWith fadeOut(tween(140)) },
                        label = "howto_mode_desc"
                    ) { mode ->
                        val accent = if (mode == GameMode.CLASSIC_IMPOSTER) CoralAccent else BlueAccent
                        val bg = if (mode == GameMode.CLASSIC_IMPOSTER) CoralSurface else BlueSurface
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = bg,
                            border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = strings.modeDescription(mode),
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = CharcoalText,
                                    lineHeight = 20.sp
                                ),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                            )
                        }
                    }
                }

                // Step 1: Get Your Role (Swipe up!)
                RuleStepCard(
                    stepBadge = String.format(strings.howToStepBadgeFormat, "1"),
                    title = strings.howToStep1Title,
                    icon = Icons.Rounded.SwipeUp,
                    accent = BlueAccent,
                    iconBg = BlueSurface
                ) {
                    Text(
                        text = strings.howToStep1Body,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, lineHeight = 20.sp),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    RuleBulletRow(color = BlueAccent, text = strings.howToStep1CivilianLine)
                    RuleBulletRow(color = CoralAccent, text = strings.howToStep1ImposterLine)
                    RuleBulletRow(color = MintText, text = strings.howToStep1UndercoverLine)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.howToStep1SecretNote,
                        style = MaterialTheme.typography.labelMedium.copy(
                            color = CharcoalText,
                            fontWeight = FontWeight.Bold
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                // Step 2: Give Clues (with clear Banana example!)
                RuleStepCard(
                    stepBadge = String.format(strings.howToStepBadgeFormat, "2"),
                    title = strings.howToStep2Title,
                    icon = Icons.Rounded.RecordVoiceOver,
                    accent = MintText,
                    iconBg = MintSurface
                ) {
                    Text(
                        text = strings.howToStep2Body,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, lineHeight = 20.sp),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = YellowSurface,
                        border = BorderStroke(1.dp, YellowAccent.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = strings.howToStep2Example,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = CharcoalText,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 20.sp
                            ),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                        )
                    }
                }

                // Step 3: Pay Attention
                RuleStepCard(
                    stepBadge = String.format(strings.howToStepBadgeFormat, "3"),
                    title = strings.howToStep3Title,
                    icon = Icons.Rounded.Visibility,
                    accent = CharcoalText,
                    iconBg = YellowSurface
                ) {
                    Text(
                        text = strings.howToStep3Body,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, lineHeight = 20.sp),
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    RuleBulletRow(color = BlueAccent, text = strings.howToStep3CivilianLine)
                    RuleBulletRow(color = CoralAccent, text = strings.howToStep3ImposterLine)
                }

                // Step 4: Group Vote
                RuleStepCard(
                    stepBadge = String.format(strings.howToStepBadgeFormat, "4"),
                    title = strings.howToStep4Title,
                    icon = Icons.Rounded.HowToVote,
                    accent = CoralAccent,
                    iconBg = CoralSurface
                ) {
                    Text(
                        text = strings.howToStep4Body,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, lineHeight = 20.sp),
                        textAlign = TextAlign.Center
                    )
                }

                // Step 5: Winning
                RuleStepCard(
                    stepBadge = String.format(strings.howToStepBadgeFormat, "5"),
                    title = strings.howToStep5Title,
                    icon = Icons.Rounded.Groups,
                    accent = MintText,
                    iconBg = MintSurface
                ) {
                    RuleBulletRow(color = BlueAccent, text = strings.howToStep5CivilianLine)
                    RuleBulletRow(color = CoralAccent, text = strings.howToStep5ImposterLine)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.howToStep5Body,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary, lineHeight = 20.sp),
                        textAlign = TextAlign.Center
                    )
                }

                // Scoring card showing LIVE points from Settings
                RuleStepCard(
                    stepBadge = null,
                    title = strings.howToScoringTitle,
                    icon = Icons.Rounded.EmojiEvents,
                    accent = Color(0xFFB77900),
                    iconBg = YellowSurface
                ) {
                    Text(
                        text = strings.howToScoringSubtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(color = TextSecondary),
                        textAlign = TextAlign.Center
                    )
                    GoldDivider(modifier = Modifier.padding(vertical = 6.dp))
                    ScoreLineRow(label = strings.roleCivilian, points = scoring.civilianWinPoints, unit = strings.pointsShort, dotColor = BlueAccent)
                    ScoreLineRow(label = strings.scoreImposterSurvive, points = scoring.imposterSurvivePoints, unit = strings.pointsShort, dotColor = CoralAccent)
                    ScoreLineRow(label = strings.scoreImposterGuess, points = scoring.imposterGuessWinPoints, unit = strings.pointsShort, dotColor = CoralAccent)
                    ScoreLineRow(label = strings.roleUndercover, points = scoring.undercoverSurvivePoints, unit = strings.pointsShort, dotColor = MintText)
                    ScoreLineRow(label = strings.roleMrWhite, points = scoring.mrWhiteGuessWinPoints, unit = strings.pointsShort, dotColor = CharcoalText)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = strings.howToScoringNote,
                        style = MaterialTheme.typography.labelSmall.copy(color = MutedGreyText),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(4.dp))
            }

            // Sticky Play Now CTA at bottom
            Surface(
                color = WarmBackground.copy(alpha = 0.96f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    GoldPrimaryButton(
                        text = strings.howToPlayNowButton,
                        onClick = onPlayNow,
                        icon = Icons.Rounded.PlayArrow,
                        containerColor = MintAccent,
                        contentColor = CharcoalText,
                        testTag = "howto_play_now_button"
                    )
                }
            }
        }
    }
}

@Composable
private fun ModePreviewTile(
    title: String,
    icon: ImageVector,
    accent: Color,
    surfaceBg: Color,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    LuxuryCard(
        highlighted = selected,
        backgroundColor = if (selected) surfaceBg else CardWhite,
        borderColorOverride = if (selected) accent else SoftBorder,
        contentPadding = PaddingValues(14.dp),
        onClick = onClick,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier
                        .size(18.dp)
                        .align(Alignment.TopEnd)
                )
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(if (selected) accent else surfaceBg)
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = if (selected) Color.White else accent,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall.copy(
                        color = CharcoalText,
                        fontWeight = FontWeight.Bold
                    ),
                    textAlign = TextAlign.Center,
                    maxLines = 2
                )
            }
        }
    }
}

@Composable
private fun RuleStepCard(
    stepBadge: String?,
    title: String,
    icon: ImageVector,
    accent: Color,
    iconBg: Color,
    content: @Composable () -> Unit
) {
    LuxuryCard(
        highlighted = false,
        backgroundColor = CardWhite,
        borderColorOverride = SoftBorder,
        contentPadding = PaddingValues(20.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            if (stepBadge != null) {
                Text(
                    text = stepBadge,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = MutedGreyText,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 1.0.sp
                    )
                )
            }
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(iconBg)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accent,
                    modifier = Modifier.size(30.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.headlineSmall.copy(
                    color = CharcoalText,
                    fontWeight = FontWeight.Bold
                ),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(2.dp))
            content()
        }
    }
}

@Composable
private fun RuleBulletRow(color: Color, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.Top,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .padding(top = 6.dp)
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodyMedium.copy(
                color = TextPrimary,
                lineHeight = 20.sp
            ),
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun ScoreLineRow(
    label: String,
    points: Int,
    unit: String,
    dotColor: Color
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(dotColor)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
            modifier = Modifier.weight(1f)
        )
        Text(
            text = "+$points $unit",
            style = MaterialTheme.typography.labelLarge.copy(
                color = CharcoalText,
                fontWeight = FontWeight.Bold
            )
        )
    }
}
