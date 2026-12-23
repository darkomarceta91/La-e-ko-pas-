package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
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
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Loop
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GamePhase
import com.example.data.model.GameSession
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
import com.example.ui.theme.MintAccent
import com.example.ui.theme.MintSurface
import com.example.ui.theme.MintText
import com.example.ui.theme.MutedGreyText
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.SoftNeutral
import com.example.ui.theme.YellowAccent
import com.example.ui.theme.YellowSurface

@Composable
fun GuidedQuestionScreen(
    strings: AppStrings,
    session: GameSession,
    onBack: () -> Unit,
    onAllAnswered: () -> Unit,
    onStartVoting: () -> Unit
) {
    val totalQuestions = session.guidedQuestionTexts.size.coerceAtLeast(1)
    val qIndex = session.currentQuestionIndex.coerceIn(0, totalQuestions - 1)

    TableBackdropBox(showImage = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter)
        ) {
            ScreenTopBar(
                title = strings.host.hostBadge,
                onBack = onBack,
                backContentDescription = strings.back,
                trailing = {
                    val pillText = if (session.phase == GamePhase.READY_TO_VOTE) {
                        String.format(strings.matchRoundFormat, session.matchRound, session.matchTotalRounds)
                    } else {
                        String.format(strings.host.questionProgressFormat, qIndex + 1, totalQuestions)
                    }
                    SoftPillBadge(
                        text = pillText,
                        backgroundColor = if (session.phase == GamePhase.READY_TO_VOTE) CoralSurface else BlueSurface,
                        textColor = if (session.phase == GamePhase.READY_TO_VOTE) CoralAccent else BlueAccent,
                        modifier = Modifier.padding(end = 10.dp)
                    )
                }
            )

            AnimatedContent(
                targetState = Pair(session.phase, qIndex),
                transitionSpec = {
                    (fadeIn(tween(260)) + slideInHorizontally(tween(280)) { it / 8 })
                        .togetherWith(fadeOut(tween(180)) + slideOutHorizontally(tween(220)) { -it / 8 })
                },
                label = "guided_shared_question_transition",
                modifier = Modifier.weight(1f)
            ) { (phase, activeQIdx) ->
                if (phase == GamePhase.READY_TO_VOTE) {
                    val isRunoff = session.isRunoffVote && session.tiedCandidateIds.isNotEmpty()
                    val alivePlayers = session.players.filter { it.isAlive }
                    val shownPlayers = if (isRunoff) {
                        alivePlayers.filter { it.id in session.tiedCandidateIds }
                    } else {
                        alivePlayers
                    }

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
                            borderColorOverride = CoralAccent.copy(alpha = 0.4f),
                            backgroundColor = CardWhite,
                            contentPadding = PaddingValues(28.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(16.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(CoralSurface)
                                ) {
                                    Icon(
                                        imageVector = if (isRunoff) Icons.Rounded.Balance else Icons.Rounded.HowToVote,
                                        contentDescription = null,
                                        tint = CoralAccent,
                                        modifier = Modifier.size(36.dp)
                                    )
                                }
                                Text(
                                    text = if (isRunoff) strings.host.tieRevoteTitle else strings.host.allAnsweredTitle,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        color = CharcoalText
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (isRunoff) strings.host.tieRevoteSubtitle else strings.host.allAnsweredSubtitle,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        color = MutedGreyText
                                    ),
                                    textAlign = TextAlign.Center
                                )
                                GoldDivider(modifier = Modifier.width(100.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    shownPlayers.forEach { p ->
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            PlayerAvatarBadge(p.avatarIndex, p.colorIndex, size = 44.dp)
                                            Spacer(modifier = Modifier.height(6.dp))
                                            Text(
                                                text = p.name.take(8),
                                                style = MaterialTheme.typography.labelSmall.copy(
                                                    color = CharcoalText,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                maxLines = 1
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        GoldPrimaryButton(
                            text = if (isRunoff) strings.host.startRevoteButton else strings.host.startVotingButton,
                            onClick = onStartVoting,
                            icon = Icons.Rounded.HowToVote,
                            testTag = "ready_to_vote_start_button"
                        )
                    }
                } else {
                    val questionText = session.guidedQuestionTexts.getOrElse(activeQIdx) { "" }
                    val accentColor = when (activeQIdx % 3) {
                        0 -> BlueAccent
                        1 -> CoralAccent
                        else -> MintText
                    }
                    val accentBg = when (activeQIdx % 3) {
                        0 -> BlueSurface
                        1 -> CoralSurface
                        else -> MintSurface
                    }

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 22.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .verticalScroll(rememberScrollState()),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            // Round progress indicator bar
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                repeat(totalQuestions) { idx ->
                                    val isCurrent = idx == activeQIdx
                                    val isDone = idx < activeQIdx
                                    Box(
                                        modifier = Modifier
                                            .height(8.dp)
                                            .width(if (isCurrent) 38.dp else 14.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(
                                                when {
                                                    isCurrent -> CoralAccent
                                                    isDone -> MintAccent
                                                    else -> SoftBorder
                                                }
                                            )
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(22.dp))

                            // Shared Table Question Card — visible to everyone at once
                            LuxuryCard(
                                highlighted = false,
                                backgroundColor = CardWhite,
                                borderColorOverride = SoftBorder,
                                contentPadding = PaddingValues(horizontal = 26.dp, vertical = 32.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(62.dp)
                                            .clip(CircleShape)
                                            .background(accentBg)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.RecordVoiceOver,
                                            contentDescription = null,
                                            tint = accentColor,
                                            modifier = Modifier.size(30.dp)
                                        )
                                    }

                                    Spacer(modifier = Modifier.height(20.dp))

                                    Text(
                                        text = questionText,
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            color = CharcoalText,
                                            fontSize = 25.sp,
                                            lineHeight = 34.sp,
                                            fontWeight = FontWeight.Bold
                                        ),
                                        textAlign = TextAlign.Center,
                                        modifier = Modifier.testTag("guided_question_text")
                                    )

                                    Spacer(modifier = Modifier.height(24.dp))

                                    // Friendly circular turn reminder
                                    Surface(
                                        shape = RoundedCornerShape(16.dp),
                                        color = YellowSurface,
                                        border = BorderStroke(1.dp, YellowAccent.copy(alpha = 0.65f))
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Loop,
                                                contentDescription = null,
                                                tint = CharcoalText,
                                                modifier = Modifier.size(20.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = strings.host.answerAloudInstruction,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    color = CharcoalText,
                                                    fontSize = 15.sp,
                                                    fontWeight = FontWeight.SemiBold
                                                ),
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(16.dp))

                            // Subtle phone-on-table social hint
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center,
                                modifier = Modifier.padding(horizontal = 12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Groups,
                                    contentDescription = null,
                                    tint = MutedGreyText,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = strings.host.noTypingHint,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        color = MutedGreyText
                                    ),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Single prominent group button at bottom
                        Box(modifier = Modifier.padding(top = 12.dp, bottom = 10.dp)) {
                            GoldPrimaryButton(
                                text = strings.host.confirmAnsweredButton,
                                onClick = onAllAnswered,
                                icon = Icons.Rounded.CheckCircle,
                                containerColor = CoralAccent,
                                contentColor = Color.White,
                                testTag = "guided_all_answered_button"
                            )
                        }
                    }
                }
            }
        }
    }
}
