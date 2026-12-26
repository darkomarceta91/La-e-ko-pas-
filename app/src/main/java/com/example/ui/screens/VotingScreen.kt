package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.HowToVote
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PersonOff
import androidx.compose.material.icons.rounded.VisibilityOff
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GamePhase
import com.example.data.GameSession
import com.example.data.PlayerRole
import com.example.data.translations.AppStrings
import com.example.data.translations.fmt
import com.example.data.translations.roleTitle
import com.example.game.GameEngine
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.components.playerColorAt
import com.example.ui.theme.AppColors

@Composable
fun VotingScreen(
    strings: AppStrings,
    session: GameSession,
    animateEnabled: Boolean,
    onExitToHome: () -> Unit,
    onOpenBallot: () -> Unit,
    onCastSecretVote: (String) -> Unit,
    onNextVoter: () -> Unit,
    onProceedAfterResult: () -> Unit,
) {
    BackHandler(onBack = onExitToHome)

    val alivePlayers = remember(session.players) { session.players.filter { it.isAlive } }
    val isRunoff = session.isRunoffVote && session.tiedCandidateIds.isNotEmpty()
    val voterIndex = session.currentVoterIndex.coerceIn(0, (alivePlayers.size - 1).coerceAtLeast(0))
    val currentVoter = GameEngine.getCurrentVoter(session)

    when (session.phase) {
        GamePhase.VOTE_HANDOFF -> {
            TableBackdropBox {
                Column(modifier = Modifier.fillMaxSize()) {
                    ScreenTopBar(
                        title = if (isRunoff) strings.runoffVotingTitle else strings.host.secretVoteTitle,
                        onBack = onExitToHome,
                        backLabel = strings.back,
                        trailing = {
                            SoftPillBadge(
                                text = fmt(strings.host.voterProgressFormat, voterIndex + 1, alivePlayers.size),
                                backgroundColor = AppColors.CoralSurface,
                                textColor = AppColors.CoralDark,
                            )
                        },
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        // Progress dots
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            repeat(alivePlayers.size) { idx ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(6.dp)
                                        .clip(CircleShape)
                                        .background(
                                            when {
                                                idx < voterIndex -> AppColors.MintStrong
                                                idx == voterIndex -> AppColors.Coral
                                                else -> AppColors.SoftBorder
                                            },
                                        ),
                                )
                            }
                        }

                        if (currentVoter != null) {
                            LuxuryCard(
                                backgroundColor = AppColors.CardWhite,
                                borderColor = playerColorAt(currentVoter.colorIndex).copy(alpha = 0.65f),
                                borderWidth = 2.dp,
                                cornerRadius = 30.dp,
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 24.dp, vertical = 34.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    SoftPillBadge(
                                        text = strings.passPhoneTo,
                                        backgroundColor = AppColors.BlueSurface,
                                        textColor = AppColors.BlueDark,
                                        icon = Icons.Rounded.Lock,
                                    )
                                    Spacer(modifier = Modifier.height(22.dp))
                                    PlayerAvatarBadge(
                                        avatarIndex = currentVoter.avatarIndex,
                                        colorIndex = currentVoter.colorIndex,
                                        size = 98.dp,
                                        highlighted = true,
                                        animatePulse = animateEnabled,
                                    )
                                    Spacer(modifier = Modifier.height(18.dp))
                                    Text(
                                        text = currentVoter.name,
                                        fontSize = 34.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AppColors.Charcoal,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(14.dp))
                                    Row(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(AppColors.CoralSurface)
                                            .padding(horizontal = 14.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.VisibilityOff,
                                            contentDescription = null,
                                            tint = AppColors.CoralDark,
                                            modifier = Modifier.size(15.dp),
                                        )
                                        Text(
                                            text = strings.host.secretVoteHandoffSubtitle,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.CoralDark,
                                            textAlign = TextAlign.Center,
                                        )
                                    }
                                }
                            }
                        }

                        GoldPrimaryButton(
                            text = strings.host.secretVoteReadyButton,
                            icon = Icons.Rounded.HowToVote,
                            color = AppColors.Coral,
                            onClick = onOpenBallot,
                            height = 60.dp,
                            shimmer = true,
                            testTag = "open_secret_ballot_button",
                        )
                    }
                }
            }
        }

        GamePhase.VOTE_NEUTRAL_PASS -> {
            val nextVoter = alivePlayers.getOrNull(voterIndex + 1)
            TableBackdropBox {
                Column(modifier = Modifier.fillMaxSize()) {
                    ScreenTopBar(
                        title = strings.host.secretVoteTitle,
                        onBack = onExitToHome,
                        backLabel = strings.back,
                    )
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(horizontal = 24.dp, vertical = 20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.SpaceBetween,
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(
                                modifier = Modifier
                                    .size(96.dp)
                                    .shadow(
                                        elevation = 18.dp,
                                        shape = CircleShape,
                                        ambientColor = AppColors.MintStrong.copy(alpha = 0.55f),
                                        spotColor = AppColors.MintStrong.copy(alpha = 0.55f),
                                    )
                                    .clip(CircleShape)
                                    .background(
                                        Brush.linearGradient(listOf(AppColors.Mint, AppColors.MintStrong)),
                                    ),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(48.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(22.dp))
                            Text(
                                text = strings.host.voteSavedTitle,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = AppColors.Charcoal,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(10.dp))
                            Text(
                                text = strings.host.voteSavedSubtitle,
                                fontSize = 14.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 21.sp,
                                color = AppColors.MutedGrey,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.widthIn(max = 300.dp),
                            )
                        }

                        GoldPrimaryButton(
                            text = if (nextVoter != null) {
                                fmt(strings.host.voteNextVoterButton, nextVoter.name).uppercase()
                            } else {
                                strings.proceedButton
                            },
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            color = AppColors.BlueAccent,
                            onClick = onNextVoter,
                            height = 58.dp,
                            testTag = "next_voter_button",
                        )
                    }
                }
            }
        }

        GamePhase.VOTE_RESULT -> {
            VoteResultView(
                strings = strings,
                session = session,
                animateEnabled = animateEnabled,
                onExitToHome = onExitToHome,
                onProceedAfterResult = onProceedAfterResult,
            )
        }

        else -> {
            // VOTE_SELECT
            val candidates = remember(alivePlayers, isRunoff, session.tiedCandidateIds, currentVoter?.id) {
                val base = if (isRunoff) alivePlayers.filter { it.id in session.tiedCandidateIds } else alivePlayers
                base.filter { it.id != currentVoter?.id }
            }
            var selectedId by remember(voterIndex, isRunoff) { mutableStateOf<String?>(null) }

            TableBackdropBox {
                Column(modifier = Modifier.fillMaxSize()) {
                    ScreenTopBar(
                        title = if (isRunoff) strings.runoffVotingTitle else strings.host.secretVoteTitle,
                        onBack = onExitToHome,
                        backLabel = strings.back,
                        trailing = {
                            SoftPillBadge(
                                text = fmt(strings.host.voterProgressFormat, voterIndex + 1, alivePlayers.size),
                                backgroundColor = AppColors.CoralSurface,
                                textColor = AppColors.CoralDark,
                            )
                        },
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 20.dp, vertical = 10.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp),
                    ) {
                        if (currentVoter != null) {
                            LuxuryCard(
                                backgroundColor = if (isRunoff) AppColors.YellowSurface else AppColors.CoralSurface,
                                borderColor = if (isRunoff) AppColors.YellowAccent else AppColors.Coral.copy(alpha = 0.5f),
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    PlayerAvatarBadge(
                                        avatarIndex = currentVoter.avatarIndex,
                                        colorIndex = currentVoter.colorIndex,
                                        size = 44.dp,
                                        animatePulse = false,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = currentVoter.name,
                                            fontSize = 16.sp,
                                            fontWeight = FontWeight.Black,
                                            color = AppColors.Charcoal,
                                        )
                                        Text(
                                            text = if (isRunoff) strings.runoffCandidateHint else strings.host.secretVoteSelectSubtitle,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            lineHeight = 16.sp,
                                            color = if (isRunoff) AppColors.YellowDark else AppColors.CoralDark,
                                        )
                                    }
                                }
                            }
                        }

                        candidates.chunked(2).forEach { rowItems ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                            ) {
                                rowItems.forEach { candidate ->
                                    val accent = playerColorAt(candidate.colorIndex)
                                    val isSelected = selectedId == candidate.id
                                    val cardScale by animateFloatAsState(
                                        targetValue = if (isSelected) 1.03f else 1f,
                                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                                        label = "voteCardScale",
                                    )
                                    Surface(
                                        onClick = { selectedId = candidate.id },
                                        shape = RoundedCornerShape(24.dp),
                                        color = if (isSelected) accent.copy(alpha = if (AppColors.isDark) 0.2f else 0.12f) else AppColors.CardWhite,
                                        border = BorderStroke(
                                            width = if (isSelected) 2.5.dp else 1.4.dp,
                                            color = if (isSelected) accent else AppColors.SoftBorder,
                                        ),
                                        shadowElevation = if (isSelected) 12.dp else 2.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .graphicsLayer {
                                                scaleX = cardScale
                                                scaleY = cardScale
                                            },
                                    ) {
                                        Box(modifier = Modifier.fillMaxWidth()) {
                                            if (isSelected) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CheckCircle,
                                                    contentDescription = null,
                                                    tint = accent,
                                                    modifier = Modifier
                                                        .align(Alignment.TopEnd)
                                                        .padding(10.dp)
                                                        .size(22.dp),
                                                )
                                            }
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 22.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                PlayerAvatarBadge(
                                                    avatarIndex = candidate.avatarIndex,
                                                    colorIndex = candidate.colorIndex,
                                                    size = 66.dp,
                                                    highlighted = isSelected,
                                                    animatePulse = isSelected && animateEnabled,
                                                )
                                                Text(
                                                    text = candidate.name,
                                                    fontSize = 17.sp,
                                                    fontWeight = FontWeight.Black,
                                                    color = AppColors.Charcoal,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                )
                                            }
                                        }
                                    }
                                }
                                if (rowItems.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                        GoldPrimaryButton(
                            text = strings.host.secretVoteConfirmButton,
                            icon = Icons.Rounded.Lock,
                            color = AppColors.Coral,
                            enabled = selectedId != null,
                            onClick = { selectedId?.let(onCastSecretVote) },
                            height = 58.dp,
                            testTag = "confirm_secret_vote_button",
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun VoteResultView(
    strings: AppStrings,
    session: GameSession,
    animateEnabled: Boolean,
    onExitToHome: () -> Unit,
    onProceedAfterResult: () -> Unit,
) {
    val eliminated = session.players.firstOrNull { it.id == session.lastEliminatedPlayerId }
    val isFirstTie = session.lastVoteWasTie && session.tiedCandidateIds.isNotEmpty() && !session.isRunoffVote
    val isDeadlock = session.lastVoteWasTie && !isFirstTie
    val canGuess = eliminated != null &&
        (eliminated.role == PlayerRole.IMPOSTER || eliminated.role == PlayerRole.MR_WHITE)
    val buttonText = when {
        isFirstTie -> strings.startTieDiscussion
        isDeadlock -> strings.continueNextRound
        canGuess -> strings.proceedToGuess
        else -> strings.proceedButton
    }

    var revealBars by remember(session.history.size, session.lastVoteWasTie) { mutableStateOf(!animateEnabled) }
    LaunchedEffect(session.history.size, session.lastVoteWasTie) {
        revealBars = true
    }

    val maxVotes = session.lastVoteCounts.values.maxOrNull()?.coerceAtLeast(1) ?: 1
    val sortedCounts = remember(session.lastVoteCounts, session.players) {
        session.lastVoteCounts.entries
            .mapNotNull { (pid, count) -> session.players.find { it.id == pid }?.let { it to count } }
            .sortedByDescending { it.second }
    }

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = strings.votingResultsTitle,
                onBack = onExitToHome,
                backLabel = strings.back,
            )
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (session.lastVoteWasTie) {
                    LuxuryCard(
                        backgroundColor = AppColors.YellowSurface,
                        borderColor = AppColors.YellowAccent,
                        borderWidth = 2.dp,
                        cornerRadius = 28.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(76.dp)
                                    .clip(CircleShape)
                                    .background(AppColors.YellowAccent),
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Balance,
                                    contentDescription = null,
                                    tint = AppColors.YellowDeep,
                                    modifier = Modifier.size(36.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = if (isFirstTie) strings.tieOccurredTitle else strings.tieNoEliminationTitle,
                                fontSize = 24.sp,
                                fontWeight = FontWeight.Black,
                                color = AppColors.Charcoal,
                                textAlign = TextAlign.Center,
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = if (isFirstTie) strings.tieRunoffMessage else strings.tieNoEliminationMessage,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 19.sp,
                                color = AppColors.Charcoal.copy(alpha = 0.85f),
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else if (eliminated != null) {
                    val roleColor = when (eliminated.role) {
                        PlayerRole.IMPOSTER -> AppColors.CoralDark
                        PlayerRole.MR_WHITE -> AppColors.YellowDark
                        PlayerRole.UNDERCOVER -> AppColors.BlueDark
                        PlayerRole.CIVILIAN -> AppColors.MintText
                    }
                    val borderColor = when (eliminated.role) {
                        PlayerRole.IMPOSTER -> AppColors.Coral
                        PlayerRole.MR_WHITE -> AppColors.YellowAccent
                        PlayerRole.UNDERCOVER -> AppColors.BlueAccent
                        PlayerRole.CIVILIAN -> AppColors.Mint
                    }
                    LuxuryCard(
                        backgroundColor = AppColors.CardWhite,
                        borderColor = borderColor,
                        borderWidth = 2.dp,
                        cornerRadius = 28.dp,
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(26.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            SoftPillBadge(
                                text = strings.eliminatedLabel,
                                backgroundColor = AppColors.CoralSurface,
                                textColor = AppColors.CoralDark,
                                icon = Icons.Rounded.PersonOff,
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            PlayerAvatarBadge(
                                avatarIndex = eliminated.avatarIndex,
                                colorIndex = eliminated.colorIndex,
                                size = 84.dp,
                                highlighted = true,
                                animatePulse = animateEnabled,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Text(
                                text = eliminated.name,
                                fontSize = 30.sp,
                                fontWeight = FontWeight.Black,
                                color = AppColors.Charcoal,
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(AppColors.SoftNeutral)
                                    .border(1.dp, borderColor.copy(alpha = 0.4f), RoundedCornerShape(16.dp))
                                    .padding(horizontal = 24.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = strings.revealedRoleLabel.uppercase(),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 1.sp,
                                    color = AppColors.MutedGrey,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = strings.roleTitle(eliminated.role),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Black,
                                    color = roleColor,
                                )
                            }
                        }
                    }
                }

                // Animated Vote Tally Bars
                if (sortedCounts.isNotEmpty()) {
                    LuxuryCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            SectionLabel(text = strings.host.voteTallyTitle)
                            sortedCounts.forEach { (player, count) ->
                                val targetFrac = count.toFloat() / maxVotes.toFloat()
                                val barFrac by animateFloatAsState(
                                    targetValue = if (revealBars) targetFrac else 0f,
                                    animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing),
                                    label = "voteBar",
                                )
                                val barColor = playerColorAt(player.colorIndex)
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        ) {
                                            PlayerAvatarBadge(player.avatarIndex, player.colorIndex, size = 26.dp, animatePulse = false)
                                            Text(
                                                text = player.name,
                                                fontSize = 14.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AppColors.Charcoal,
                                            )
                                        }
                                        Text(
                                            text = fmt(strings.host.votesCountFormat, count),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = if (count > 0) barColor else AppColors.MutedGrey,
                                        )
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(10.dp)
                                            .clip(CircleShape)
                                            .background(AppColors.SoftNeutral),
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxHeight()
                                                .fillMaxWidth(barFrac.coerceIn(0f, 1f))
                                                .clip(CircleShape)
                                                .background(
                                                    Brush.horizontalGradient(
                                                        listOf(barColor.copy(alpha = 0.7f), barColor),
                                                    ),
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Revealed Ballots
                if (session.lastRevealedBallots.isNotEmpty()) {
                    LuxuryCard {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            SectionLabel(text = strings.allBallotsLabel)
                            session.lastRevealedBallots.entries.forEach { (voterId, targetId) ->
                                val v = session.players.find { it.id == voterId }
                                val t = session.players.find { it.id == targetId }
                                if (v != null && t != null) {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(AppColors.SoftNeutral)
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                    ) {
                                        Text(
                                            text = fmt(strings.votedForFormat, v.name, t.name),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.Charcoal,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
                GoldPrimaryButton(
                    text = buttonText,
                    icon = Icons.AutoMirrored.Rounded.ArrowForward,
                    color = if (canGuess) AppColors.YellowStrong else AppColors.Coral,
                    onClick = onProceedAfterResult,
                    height = 58.dp,
                    shimmer = true,
                    testTag = "vote_result_proceed_button",
                )
            }
        }
    }
}
