package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Gavel
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.VerifiedUser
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.GamePhase
import com.example.data.model.GamePlayer
import com.example.data.model.GameSession
import com.example.data.model.PlayerRole
import com.example.data.translations.AppStrings
import com.example.game.engine.GameEngine
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxuryConfirmDialog
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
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
fun VotingScreen(
    strings: AppStrings,
    session: GameSession,
    onBack: () -> Unit,
    onConfirmVoterIdentity: () -> Unit,
    onCastVote: (voterId: String, targetId: String) -> Unit,
    onAdvanceFromNeutralPass: () -> Unit,
    onProceedResult: () -> Unit
) {
    val alivePlayers = session.players.filter { it.isAlive }
    val currentVoter = GameEngine.getCurrentVoter(session)
    var pendingTarget by remember(session.currentVoterIndex, session.phase) { mutableStateOf<GamePlayer?>(null) }

    TableBackdropBox(showImage = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 540.dp)
                .align(Alignment.TopCenter)
        ) {
            val title = when (session.phase) {
                GamePhase.VOTE_RESULT -> strings.votingResultsTitle
                GamePhase.VOTE_NEUTRAL_PASS -> strings.neutralPassTitle
                else -> if (session.isRunoffVote) strings.runoffVotingTitle else strings.votingTitle
            }
            ScreenTopBar(
                title = title,
                onBack = onBack,
                backContentDescription = strings.back,
                trailing = {
                    if (session.phase != GamePhase.VOTE_RESULT && session.phase != GamePhase.VOTE_NEUTRAL_PASS) {
                        Text(
                            text = String.format(
                                strings.voteCountProgress,
                                (session.currentVoterIndex + 1).coerceAtMost(alivePlayers.size),
                                alivePlayers.size
                            ),
                            style = MaterialTheme.typography.labelMedium.copy(color = GoldAccent),
                            modifier = Modifier.padding(end = 16.dp)
                        )
                    }
                }
            )

            when (session.phase) {
                GamePhase.VOTE_HANDOFF -> {
                    if (currentVoter != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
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
                                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = Danger, modifier = Modifier.size(14.dp))
                                    Text(
                                        text = strings.privacyWarning,
                                        style = MaterialTheme.typography.labelSmall.copy(color = TextPrimary)
                                    )
                                }
                            }

                            LuxuryCard(
                                highlighted = true,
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
                                        )
                                    )
                                    Spacer(modifier = Modifier.height(20.dp))
                                    PlayerAvatarBadge(
                                        avatarIndex = currentVoter.avatarIndex,
                                        colorIndex = currentVoter.colorIndex,
                                        size = 86.dp,
                                        highlighted = true
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = currentVoter.name,
                                        style = MaterialTheme.typography.displayMedium
                                    )
                                    Spacer(modifier = Modifier.height(12.dp))
                                    Text(
                                        text = strings.confirmIdentityPrompt,
                                        style = MaterialTheme.typography.bodyMedium,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }

                            GoldPrimaryButton(
                                text = String.format(strings.iAmPlayer, currentVoter.name.uppercase()),
                                onClick = onConfirmVoterIdentity,
                                icon = Icons.Rounded.VerifiedUser,
                                testTag = "vote_confirm_identity_button"
                            )
                        }
                    }
                }

                GamePhase.VOTE_SELECT -> {
                    if (currentVoter != null) {
                        val candidates = GameEngine.getEligibleCandidatesForVoter(session, currentVoter.id)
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
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = if (session.isRunoffVote) strings.runoffCandidateHint else strings.selectSuspect,
                                    style = MaterialTheme.typography.titleMedium.copy(color = TextPrimary)
                                )
                                Text(
                                    text = strings.cannotVoteSelfHint,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                candidates.forEach { candidate ->
                                    val selected = pendingTarget?.id == candidate.id
                                    LuxuryCard(
                                        highlighted = selected,
                                        backgroundColor = if (selected) com.example.ui.theme.CoralSurface else PrimarySurface,
                                        contentPadding = PaddingValues(16.dp),
                                        onClick = { pendingTarget = candidate },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("vote_candidate_${candidate.id}")
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                                        ) {
                                            PlayerAvatarBadge(
                                                avatarIndex = candidate.avatarIndex,
                                                colorIndex = candidate.colorIndex,
                                                size = 48.dp,
                                                highlighted = selected
                                            )
                                            Text(
                                                text = candidate.name,
                                                style = MaterialTheme.typography.titleLarge.copy(
                                                    color = if (selected) GoldAccent else TextPrimary
                                                ),
                                                modifier = Modifier.weight(1f)
                                            )
                                            if (selected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Check,
                                                    contentDescription = null,
                                                    tint = GoldAccent,
                                                    modifier = Modifier.size(22.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            var showConfirm by remember { mutableStateOf(false) }
                            GoldPrimaryButton(
                                text = strings.lockVote,
                                onClick = { if (pendingTarget != null) showConfirm = true },
                                enabled = pendingTarget != null,
                                icon = Icons.Rounded.Gavel,
                                testTag = "vote_submit_button"
                            )

                            if (showConfirm && pendingTarget != null) {
                                val target = pendingTarget!!
                                LuxuryConfirmDialog(
                                    title = strings.confirmVoteTitle,
                                    message = String.format(strings.confirmVoteMessage, target.name),
                                    confirmText = strings.confirm,
                                    dismissText = strings.cancel,
                                    onConfirm = {
                                        showConfirm = false
                                        onCastVote(currentVoter.id, target.id)
                                        pendingTarget = null
                                    },
                                    onDismiss = { showConfirm = false }
                                )
                            }
                        }
                    }
                }

                GamePhase.VOTE_NEUTRAL_PASS -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Spacer(modifier = Modifier.height(8.dp))
                        LuxuryCard(
                            highlighted = false,
                            backgroundColor = PrimarySurface,
                            borderColorOverride = Success.copy(alpha = 0.4f),
                            contentPadding = PaddingValues(28.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier
                                        .size(72.dp)
                                        .clip(CircleShape)
                                        .background(Success.copy(alpha = 0.14f))
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = strings.neutralPassTitle,
                                        tint = Success,
                                        modifier = Modifier.size(38.dp)
                                    )
                                }
                                Text(
                                    text = strings.neutralPassTitle,
                                    style = MaterialTheme.typography.headlineLarge.copy(color = GoldAccent),
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = strings.neutralPassSubtitle,
                                    style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                        GoldPrimaryButton(
                            text = strings.neutralPassButton,
                            onClick = onAdvanceFromNeutralPass,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            testTag = "vote_neutral_pass_button"
                        )
                    }
                }

                GamePhase.VOTE_RESULT -> {
                    VoteResultContent(
                        strings = strings,
                        session = session,
                        onProceed = onProceedResult
                    )
                }

                else -> Unit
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
    val maxVotes = (session.lastVoteCounts.values.maxOrNull() ?: 1).coerceAtLeast(1)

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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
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
                    PlayerRole.UNDERCOVER -> com.example.ui.theme.BlueAccent
                    PlayerRole.MR_WHITE -> TextPrimary
                }
                LuxuryCard(
                    highlighted = false,
                    backgroundColor = PrimarySurface,
                    borderColorOverride = roleColor.copy(alpha = 0.45f),
                    contentPadding = PaddingValues(24.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = strings.eliminatedLabel,
                            style = MaterialTheme.typography.labelMedium.copy(
                                color = Danger,
                                letterSpacing = 0.8.sp
                            )
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        PlayerAvatarBadge(
                            avatarIndex = eliminated.avatarIndex,
                            colorIndex = eliminated.colorIndex,
                            size = 76.dp,
                            dimmed = false
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = eliminated.name,
                            style = MaterialTheme.typography.displayMedium
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        GoldDivider(modifier = Modifier.width(120.dp))
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = strings.revealedRoleLabel,
                            style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = roleColor.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, roleColor.copy(alpha = 0.45f))
                        ) {
                            Text(
                                text = strings.roleTitle(eliminated.role),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    color = roleColor,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.8.sp
                                ),
                                modifier = Modifier.padding(horizontal = 18.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            // Vote tally bars (anonymized totals)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                SectionLabel(strings.votingResultsTitle)
                session.lastVoteCounts.entries
                    .sortedByDescending { it.value }
                    .forEach { (playerId, count) ->
                        val p = session.players.find { it.id == playerId } ?: return@forEach
                        val isTied = session.tiedCandidateIds.contains(playerId)
                        val isOut = playerId == session.lastEliminatedPlayerId
                        val fillRatio = (count.toFloat() / maxVotes.toFloat()).coerceIn(0f, 1f)
                        LuxuryCard(
                            highlighted = isTied || isOut,
                            contentPadding = PaddingValues(14.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                PlayerAvatarBadge(p.avatarIndex, p.colorIndex, size = 38.dp)
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(p.name, style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            text = "$count",
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                color = if (isOut) Danger else GoldAccent,
                                                fontWeight = FontWeight.Bold
                                            )
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(RoundedCornerShape(50))
                                            .background(SecondarySurface)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth(fillRatio)
                                                .height(6.dp)
                                                .clip(RoundedCornerShape(50))
                                                .background(if (isOut) Danger else GoldAccent)
                                        )
                                    }
                                }
                            }
                        }
                    }
            }
            // Revealed ballots (shown ONLY after everyone has voted)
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
            testTag = "vote_result_proceed_button"
        )
    }
}
