package com.example.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HowToVote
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GamePhase
import com.example.data.model.GamePlayer
import com.example.data.model.GameSession
import com.example.data.model.PlayerRole
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryConfirmDialog
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.BlueAccent
import com.example.ui.theme.CardWhite
import com.example.ui.theme.CharcoalText
import com.example.ui.theme.CoralAccent
import com.example.ui.theme.CoralSurface
import com.example.ui.theme.Danger
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.MutedGreyText
import com.example.ui.theme.PrimarySurface
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.SoftBorder
import com.example.ui.theme.Success
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun VotingScreen(
    strings: AppStrings,
    session: GameSession,
    onBack: () -> Unit,
    onConfirmVoterIdentity: () -> Unit,
    onCastVote: (voterId: String, targetId: String) -> Unit,
    onCastGroupVote: (targetId: String) -> Unit,
    onAdvanceFromNeutralPass: () -> Unit,
    onProceedResult: () -> Unit
) {
    val alivePlayers = session.players.filter { it.isAlive }
    val candidates = if (session.isRunoffVote && session.tiedCandidateIds.isNotEmpty()) {
        alivePlayers.filter { it.id in session.tiedCandidateIds }
    } else {
        alivePlayers
    }
    var selectedTarget by remember(session.currentRound, session.phase) { mutableStateOf<GamePlayer?>(null) }
    var showConfirm by remember { mutableStateOf(false) }

    TableBackdropBox(showImage = true) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter)
        ) {
            val title = when (session.phase) {
                GamePhase.VOTE_RESULT -> strings.votingResultsTitle
                else -> if (session.isRunoffVote) strings.runoffVotingTitle else strings.votingTitle
            }
            ScreenTopBar(
                title = title,
                onBack = onBack,
                backContentDescription = strings.back,
                trailing = {
                    if (session.phase != GamePhase.VOTE_RESULT) {
                        SoftPillBadge(
                            text = String.format(strings.matchRoundFormat, session.matchRound, session.matchTotalRounds),
                            backgroundColor = CoralSurface,
                            textColor = CoralAccent,
                            modifier = Modifier.padding(end = 10.dp)
                        )
                    }
                }
            )

            if (session.phase == GamePhase.VOTE_RESULT) {
                VoteResultContent(
                    strings = strings,
                    session = session,
                    onProceed = onProceedResult
                )
            } else {
                // Single-screen open GROUP VOTING — no secret phone passing
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 20.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState()),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Friendly group vote header card
                        LuxuryCard(
                            highlighted = false,
                            backgroundColor = CardWhite,
                            borderColorOverride = CoralAccent.copy(alpha = 0.35f),
                            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 18.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(52.dp)
                                        .clip(CircleShape)
                                        .background(CoralSurface)
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Groups,
                                        contentDescription = strings.votingTitle,
                                        tint = CoralAccent,
                                        modifier = Modifier.size(28.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = strings.votingTitle,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            color = CharcoalText,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = if (session.isRunoffVote) strings.runoffCandidateHint else strings.groupVoteSubtitle,
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            color = MutedGreyText,
                                            lineHeight = 19.sp
                                        )
                                    )
                                }
                            }
                        }

                        // Responsive 2-column grid of suspect player cards
                        val rows = candidates.chunked(2)
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            rows.forEach { pair ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    pair.forEach { candidate ->
                                        val isSelected = selectedTarget?.id == candidate.id
                                        GroupVoteCandidateCard(
                                            player = candidate,
                                            selected = isSelected,
                                            onClick = { selectedTarget = candidate },
                                            modifier = Modifier
                                                .weight(1f)
                                                .testTag("vote_candidate_${candidate.id}")
                                        )
                                    }
                                    if (pair.size == 1) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(4.dp))
                    }

                    val ctaText = selectedTarget?.let {
                        String.format(strings.eliminatePlayerFormat, it.name.uppercase())
                    } ?: strings.lockVote

                    Box(modifier = Modifier.padding(top = 10.dp, bottom = 10.dp)) {
                        GoldPrimaryButton(
                            text = ctaText,
                            onClick = { if (selectedTarget != null) showConfirm = true },
                            enabled = selectedTarget != null,
                            icon = Icons.Rounded.Gavel,
                            containerColor = CoralAccent,
                            contentColor = Color.White,
                            testTag = "vote_submit_button"
                        )
                    }
                }

                if (showConfirm && selectedTarget != null) {
                    val target = selectedTarget!!
                    LuxuryConfirmDialog(
                        title = strings.confirmVoteTitle,
                        message = String.format(strings.confirmVoteMessage, target.name),
                        confirmText = strings.confirm,
                        dismissText = strings.cancel,
                        onConfirm = {
                            showConfirm = false
                            onCastGroupVote(target.id)
                            selectedTarget = null
                        },
                        onDismiss = { showConfirm = false }
                    )
                }
            }
        }
    }
}

@Composable
private fun GroupVoteCandidateCard(
    player: GamePlayer,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bg by animateColorAsState(
        targetValue = if (selected) CoralSurface else CardWhite,
        animationSpec = tween(180),
        label = "vote_card_bg"
    )
    val border by animateColorAsState(
        targetValue = if (selected) CoralAccent else SoftBorder,
        animationSpec = tween(180),
        label = "vote_card_border"
    )

    LuxuryCard(
        highlighted = selected,
        backgroundColor = bg,
        borderColorOverride = border,
        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 18.dp),
        onClick = onClick,
        modifier = modifier
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            if (selected) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = CoralAccent,
                    modifier = Modifier
                        .size(22.dp)
                        .align(Alignment.TopEnd)
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                PlayerAvatarBadge(
                    avatarIndex = player.avatarIndex,
                    colorIndex = player.colorIndex,
                    size = 64.dp,
                    highlighted = selected
                )
                Text(
                    text = player.name,
                    style = MaterialTheme.typography.titleMedium.copy(
                        color = if (selected) CoralAccent else CharcoalText,
                        fontWeight = FontWeight.Bold
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
private fun VoteResultContent(
    strings: AppStrings,
    session: GameSession,
    onProceed: () -> Unit
) {
    val eliminated = session.players.find { it.id == session.lastEliminatedPlayerId }
    val isFirstTie = session.lastVoteWasTie && session.tiedCandidateIds.isNotEmpty() && !session.isRunoffVote
    val isDeadlock = session.lastVoteWasTie && !isFirstTie

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            Spacer(modifier = Modifier.height(6.dp))

            if (isFirstTie) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(GoldAccent.copy(alpha = 0.14f))
                ) {
                    Icon(Icons.Rounded.Balance, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(34.dp))
                }
                Text(
                    text = strings.tieOccurredTitle,
                    style = MaterialTheme.typography.displayMedium.copy(color = GoldAccent),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.tieRunoffMessage,
                    style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                    textAlign = TextAlign.Center
                )
            } else if (isDeadlock) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(SecondarySurface)
                ) {
                    Icon(Icons.Rounded.Balance, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(34.dp))
                }
                Text(
                    text = strings.tieNoEliminationTitle,
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = strings.tieNoEliminationMessage,
                    style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                    textAlign = TextAlign.Center
                )
            } else if (eliminated != null) {
                val roleColor = when (eliminated.role) {
                    PlayerRole.CIVILIAN -> Success
                    PlayerRole.IMPOSTER -> Danger
                    PlayerRole.UNDERCOVER -> BlueAccent
                    PlayerRole.MR_WHITE -> TextPrimary
                }
                LuxuryCard(
                    highlighted = false,
                    backgroundColor = if (eliminated.role == PlayerRole.IMPOSTER) CoralSurface else PrimarySurface,
                    borderColorOverride = roleColor.copy(alpha = 0.55f),
                    contentPadding = PaddingValues(28.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        SoftPillBadge(
                            text = strings.eliminatedLabel,
                            backgroundColor = Danger.copy(alpha = 0.14f),
                            textColor = Danger,
                            icon = Icons.Rounded.HowToVote
                        )
                        Spacer(modifier = Modifier.height(18.dp))
                        PlayerAvatarBadge(
                            avatarIndex = eliminated.avatarIndex,
                            colorIndex = eliminated.colorIndex,
                            size = 86.dp,
                            dimmed = false
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = eliminated.name,
                            style = MaterialTheme.typography.displayMedium.copy(
                                color = CharcoalText,
                                fontWeight = FontWeight.Bold
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(20.dp))
                        GoldDivider(modifier = Modifier.width(120.dp))
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = strings.revealedRoleLabel,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = roleColor,
                            border = BorderStroke(1.dp, roleColor)
                        ) {
                            Text(
                                text = strings.roleTitle(eliminated.role),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.0.sp
                                ),
                                modifier = Modifier.padding(horizontal = 22.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
            }

            // Show individual ballot breakdown ONLY for legacy secret-vote sessions
            if (session.lastRevealedBallots.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    SectionLabel(strings.allBallotsLabel)
                    LuxuryCard(contentPadding = PaddingValues(16.dp), modifier = Modifier.fillMaxWidth()) {
                        val ballotEntries = session.lastRevealedBallots.entries.toList()
                        ballotEntries.forEachIndexed { idx, (voterId, targetId) ->
                            val voterName = session.players.find { it.id == voterId }?.name ?: voterId
                            val targetName = session.players.find { it.id == targetId }?.name ?: targetId
                            Text(
                                text = String.format(strings.votedForFormat, voterName, targetName),
                                style = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                modifier = Modifier.padding(vertical = 4.dp)
                            )
                            if (idx < ballotEntries.lastIndex) {
                                GoldDivider(modifier = Modifier.padding(vertical = 4.dp))
                            }
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(12.dp))
        val ctaLabel = when {
            isFirstTie -> strings.startTieDiscussion
            isDeadlock -> strings.continueNextRound
            eliminated?.role == PlayerRole.IMPOSTER || eliminated?.role == PlayerRole.MR_WHITE -> strings.proceedToGuess
            else -> strings.proceedButton
        }
        GoldPrimaryButton(
            text = ctaLabel,
            onClick = onProceed,
            icon = Icons.AutoMirrored.Rounded.ArrowForward,
            containerColor = CoralAccent,
            contentColor = Color.White,
            testTag = "vote_result_proceed_button"
        )
    }
}
