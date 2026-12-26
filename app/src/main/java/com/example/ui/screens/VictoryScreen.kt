package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.Icon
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import kotlin.random.Random
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.GameMode
import com.example.data.GamePhase
import com.example.data.GameSession
import com.example.data.PlayerRole
import com.example.data.WinnerTeam
import com.example.data.translations.AppStrings
import com.example.data.translations.fmt
import com.example.data.translations.roleTitle
import com.example.data.translations.winnerTitle
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySecondaryButton
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.AppColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VictoryScreen(
    strings: AppStrings,
    session: GameSession,
    animateEnabled: Boolean,
    onNextRound: () -> Unit,
    onPlayAgain: () -> Unit,
    onBackToHome: () -> Unit,
) {
    BackHandler(onBack = onBackToHome)

    val isFinalVictory = session.phase == GamePhase.VICTORY
    val winnerTeam = session.winnerTeam ?: WinnerTeam.CIVILIANS

    val sortedByMatchScore = remember(session.players, session.matchScores) {
        session.players.sortedByDescending { session.matchScores[it.id] ?: 0 }
    }
    val topScore = sortedByMatchScore.firstOrNull()?.let { session.matchScores[it.id] ?: 0 } ?: 0
    val champions = sortedByMatchScore.filter { (session.matchScores[it.id] ?: 0) == topScore }

    val (heroColor, heroBg) = when (winnerTeam) {
        WinnerTeam.CIVILIANS -> AppColors.MintStrong to AppColors.MintSurface
        WinnerTeam.IMPOSTER -> AppColors.Coral to AppColors.CoralSurface
        WinnerTeam.UNDERCOVER -> AppColors.BlueAccent to AppColors.BlueSurface
        WinnerTeam.MR_WHITE -> AppColors.YellowStrong to AppColors.YellowSurface
    }

    val guesser = session.players.find { it.id == session.guessingPlayerId }

    var popped by remember(session.sessionId, session.matchRound, session.phase) { mutableStateOf(!animateEnabled) }
    LaunchedEffect(session.sessionId, session.matchRound, session.phase) {
        popped = true
    }
    val heroScale by animateFloatAsState(
        targetValue = if (popped) 1f else 0.88f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "victoryPop",
    )

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = if (isFinalVictory) strings.victoryTitle else strings.roundSummaryTitle,
                onBack = onBackToHome,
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
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Trophy Hero Card
                LuxuryCard(
                    backgroundColor = heroBg,
                    borderColor = heroColor,
                    borderWidth = 2.dp,
                    cornerRadius = 28.dp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = heroScale
                        scaleY = heroScale
                    },
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Box(
                            modifier = Modifier
                                .size(80.dp)
                                .shadow(6.dp, RoundedCornerShape(24.dp))
                                .clip(RoundedCornerShape(24.dp))
                                .background(heroColor)
                                .border(4.dp, Color.White, RoundedCornerShape(24.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.EmojiEvents,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(40.dp),
                            )
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            text = strings.winnerTitle(winnerTeam),
                            fontSize = 25.sp,
                            fontWeight = FontWeight.Black,
                            color = AppColors.Charcoal,
                            textAlign = TextAlign.Center,
                        )

                        if (isFinalVictory && champions.isNotEmpty()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            SoftPillBadge(
                                text = "${strings.matchWinnerLabel}: ${champions.joinToString(", ") { it.name }}",
                                backgroundColor = AppColors.ChipSurface,
                                textColor = AppColors.YellowDark,
                                icon = Icons.Rounded.WorkspacePremium,
                            )
                        }

                        if (guesser != null && session.lastGuessCorrect != null) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(AppColors.ChipSurface.copy(alpha = 0.92f))
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                            ) {
                                Text(
                                    text = if (session.lastGuessCorrect) {
                                        fmt(strings.guessOutcomeCorrect, guesser.name, session.civilianWord)
                                    } else {
                                        fmt(
                                            strings.guessOutcomeWrong,
                                            guesser.name,
                                            session.lastGuessText?.takeIf { it.isNotBlank() } ?: "—",
                                        )
                                    },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.Charcoal,
                                    textAlign = TextAlign.Center,
                                )
                            }
                        }
                    }
                }

                // Secret Word Reveal
                LuxuryCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(AppColors.MintSurface)
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                Text(
                                    text = strings.secretWordRevealLabel.uppercase(),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    letterSpacing = 0.8.sp,
                                    color = AppColors.MintText,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = session.civilianWord,
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.Black,
                                    color = AppColors.Charcoal,
                                    textAlign = TextAlign.Center,
                                )
                            }

                            if (session.config.mode == GameMode.UNDERCOVER) {
                                Column(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(16.dp))
                                        .background(AppColors.BlueSurface)
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                ) {
                                    Text(
                                        text = strings.altWordRevealLabel.uppercase(),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        letterSpacing = 0.8.sp,
                                        color = AppColors.BlueDark,
                                        textAlign = TextAlign.Center,
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = session.altWord,
                                        fontSize = 20.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AppColors.Charcoal,
                                        textAlign = TextAlign.Center,
                                    )
                                }
                            }
                        }
                    }
                }

                // All Roles & Round Points
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SectionLabel(text = strings.allRolesTitle, modifier = Modifier.padding(horizontal = 4.dp))
                    session.players.forEach { p ->
                        val pts = session.playerScoreBreakdown[p.id]?.total ?: 0
                        val (roleColor, roleBg) = when (p.role) {
                            PlayerRole.IMPOSTER -> AppColors.CoralDark to AppColors.CoralSurface
                            PlayerRole.MR_WHITE -> AppColors.YellowDark to AppColors.YellowSurface
                            PlayerRole.UNDERCOVER -> AppColors.BlueDark to AppColors.BlueSurface
                            PlayerRole.CIVILIAN -> AppColors.MintText to AppColors.MintSurface
                        }

                        LuxuryCard {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                                ) {
                                    PlayerAvatarBadge(
                                        avatarIndex = p.avatarIndex,
                                        colorIndex = p.colorIndex,
                                        size = 42.dp,
                                        animatePulse = false,
                                        dimmed = !p.isAlive,
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        ) {
                                            Text(
                                                text = p.name,
                                                fontSize = 15.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = AppColors.Charcoal,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f, fill = false),
                                            )
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(AppColors.SoftNeutral)
                                                    .padding(horizontal = 8.dp, vertical = 2.dp),
                                            ) {
                                                Text(
                                                    text = if (p.isAlive) strings.survivedTag else strings.eliminatedTag,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = AppColors.MutedGrey,
                                                )
                                            }
                                        }
                                        Spacer(modifier = Modifier.height(4.dp))
                                        FlowRow(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp),
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .background(roleBg)
                                                    .padding(horizontal = 9.dp, vertical = 2.dp),
                                            ) {
                                                Text(
                                                    text = strings.roleTitle(p.role),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = roleColor,
                                                )
                                            }
                                            if (!p.secretWord.isNullOrBlank()) {
                                                Text(
                                                    text = "• ${p.secretWord}",
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = AppColors.MutedGrey,
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.width(8.dp))
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .background(if (pts > 0) AppColors.MintSurface else AppColors.SoftNeutral)
                                        .padding(horizontal = 10.dp, vertical = 5.dp),
                                ) {
                                    Text(
                                        text = "+$pts ${strings.pointsShort}",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Black,
                                        color = if (pts > 0) AppColors.MintText else AppColors.MutedGrey,
                                    )
                                }
                            }
                        }
                    }
                }

                // Cumulative Scoreboard
                LuxuryCard {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                    ) {
                        SectionLabel(text = strings.cumulativeScoreboardTitle)
                        Spacer(modifier = Modifier.height(12.dp))
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            sortedByMatchScore.forEachIndexed { idx, p ->
                                val total = session.matchScores[p.id] ?: 0
                                val isLeader = total == topScore && topScore > 0
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(if (isLeader) AppColors.YellowSurface else AppColors.WarmBg)
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.weight(1f),
                                    ) {
                                        Text(
                                            text = "${idx + 1}.",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Black,
                                            color = AppColors.MutedGrey,
                                            modifier = Modifier.size(width = 22.dp, height = 20.dp),
                                        )
                                        PlayerAvatarBadge(
                                            avatarIndex = p.avatarIndex,
                                            colorIndex = p.colorIndex,
                                            size = 30.dp,
                                            animatePulse = false,
                                        )
                                        Text(
                                            text = p.name,
                                            fontSize = 14.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = AppColors.Charcoal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                    }
                                    Text(
                                        text = "$total ${strings.pointsShort}",
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Black,
                                        color = AppColors.Charcoal,
                                    )
                                }
                            }
                        }
                    }
                }

                // Voting History
                if (session.history.isNotEmpty()) {
                    LuxuryCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        ) {
                            SectionLabel(text = strings.votingHistoryTitle)
                            Spacer(modifier = Modifier.height(10.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                session.history.forEach { entry ->
                                    val elim = session.players.find { it.id == entry.eliminatedPlayerId }
                                    val line = when {
                                        entry.wasTie && entry.isRunoff -> fmt(strings.noEliminationSummary, entry.round)
                                        entry.wasTie -> fmt(strings.tieRoundSummary, entry.round)
                                        elim != null && entry.eliminatedRole != null -> fmt(
                                            strings.eliminatedSummary,
                                            entry.round,
                                            elim.name,
                                            strings.roleTitle(entry.eliminatedRole),
                                        )
                                        else -> fmt(strings.noEliminationSummary, entry.round)
                                    }
                                    val display = if (entry.isRunoff && !entry.wasTie) {
                                        "$line (${strings.runoffSuffix})"
                                    } else {
                                        line
                                    }
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(AppColors.WarmBg)
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                    ) {
                                        Text(
                                            text = display,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.Charcoal.copy(alpha = 0.85f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom Actions
                Column(
                    modifier = Modifier.padding(top = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    if (isFinalVictory) {
                        GoldPrimaryButton(
                            text = strings.playAgain,
                            icon = Icons.Rounded.Refresh,
                            color = AppColors.Coral,
                            onClick = onPlayAgain,
                            height = 58.dp,
                            shimmer = true,
                            testTag = "play_again_button",
                        )
                    } else {
                        GoldPrimaryButton(
                            text = strings.nextMatchRoundButton,
                            icon = Icons.AutoMirrored.Rounded.ArrowForward,
                            color = AppColors.MintStrong,
                            onClick = onNextRound,
                            height = 58.dp,
                            shimmer = true,
                            testTag = "next_round_button",
                        )
                    }
                    LuxurySecondaryButton(
                        text = strings.backToHome,
                        icon = Icons.Rounded.Home,
                        onClick = onBackToHome,
                        height = 52.dp,
                        testTag = "victory_home_button",
                    )
                }
            }
        }

        if (animateEnabled) {
            ConfettiOverlay(
                seed = session.matchRound * 97 + session.players.size,
                accentColor = heroColor,
            )
        }
    }
}

private data class ConfettiParticle(
    val xFrac: Float,
    val startYFrac: Float,
    val speed: Float,
    val sway: Float,
    val sizeDp: Float,
    val rotationSpeed: Float,
    val colorIdx: Int,
)

@Composable
private fun ConfettiOverlay(
    seed: Int,
    accentColor: Color,
) {
    val particles = remember(seed) {
        val rng = Random(seed)
        List(38) {
            ConfettiParticle(
                xFrac = rng.nextFloat(),
                startYFrac = -rng.nextFloat() * 0.9f,
                speed = 0.45f + rng.nextFloat() * 0.55f,
                sway = 0.02f + rng.nextFloat() * 0.04f,
                sizeDp = 5f + rng.nextFloat() * 6f,
                rotationSpeed = (if (rng.nextBoolean()) 1f else -1f) * (120f + rng.nextFloat() * 220f),
                colorIdx = rng.nextInt(4),
            )
        }
    }
    val palette = listOf(accentColor, AppColors.YellowAccent, AppColors.BlueAccent, AppColors.Mint)
    val inf = rememberInfiniteTransition(label = "confetti")
    val progress by inf.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(5200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "confettiProg",
    )

    Canvas(modifier = Modifier.fillMaxSize()) {
        particles.forEach { p ->
            val yFrac = ((p.startYFrac + progress * p.speed * 2.2f) % 1.35f) - 0.15f
            if (yFrac in -0.1f..1.1f) {
                val x = (p.xFrac + kotlin.math.sin((progress * 6.28f + p.xFrac * 10f).toDouble()).toFloat() * p.sway) * size.width
                val y = yFrac * size.height
                val w = p.sizeDp.dp.toPx()
                val h = w * 0.55f
                val alpha = (1f - (yFrac.coerceIn(0f, 1f)) * 0.85f).coerceIn(0f, 0.85f)
                rotate(degrees = progress * p.rotationSpeed, pivot = Offset(x, y)) {
                    drawRect(
                        color = palette[p.colorIdx % palette.size].copy(alpha = alpha),
                        topLeft = Offset(x - w / 2f, y - h / 2f),
                        size = Size(w, h),
                    )
                }
            }
        }
    }
}
