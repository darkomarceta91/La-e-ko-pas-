package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.PlayerSetupEntry
import com.example.data.PlayerValidationResult
import com.example.data.translations.AppStrings
import com.example.data.translations.fmt
import com.example.game.GameEngine
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PLAYER_AVATAR_ICONS
import com.example.ui.components.PLAYER_AVATAR_LABELS
import com.example.ui.components.PLAYER_COLORS
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.TableBackdropBox
import com.example.ui.components.playerColorAt
import com.example.ui.theme.AppColors

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerSetupScreen(
    strings: AppStrings,
    players: List<PlayerSetupEntry>,
    recentPlayers: List<PlayerSetupEntry>,
    onBack: () -> Unit,
    onUpdatePlayer: (Int, (PlayerSetupEntry) -> PlayerSetupEntry) -> Unit,
    onMovePlayer: (Int, Int) -> Unit,
    onStartGame: () -> Unit,
) {
    BackHandler(onBack = onBack)

    var expandedIndex by remember { mutableStateOf<Int?>(0) }
    val validation = GameEngine.validatePlayers(players)
    val errorMessage = when (validation) {
        PlayerValidationResult.EMPTY_NAME -> strings.emptyNameError
        PlayerValidationResult.DUPLICATE_NAME -> strings.duplicateNameError
        else -> null
    }

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = strings.playerSetupTitle,
                onBack = onBack,
                backLabel = strings.back,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text(
                    text = strings.playerSetupSubtitle,
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    color = AppColors.MutedGrey,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                if (errorMessage != null) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = AppColors.CoralSurface,
                        border = BorderStroke(1.dp, AppColors.Coral.copy(alpha = 0.4f)),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ErrorOutline,
                                contentDescription = null,
                                tint = AppColors.CoralDark,
                                modifier = Modifier.size(18.dp),
                            )
                            Text(
                                text = errorMessage,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.CoralDark,
                            )
                        }
                    }
                }

                if (recentPlayers.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        SectionLabel(strings.recentPlayersLabel, modifier = Modifier.padding(horizontal = 4.dp))
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            recentPlayers.forEach { recent ->
                                Surface(
                                    onClick = {
                                        val targetIdx = expandedIndex ?: 0
                                        onUpdatePlayer(targetIdx) { prev ->
                                            prev.copy(
                                                name = recent.name,
                                                avatarIndex = recent.avatarIndex,
                                                colorIndex = recent.colorIndex,
                                            )
                                        }
                                    },
                                    shape = CircleShape,
                                    color = AppColors.CardWhite,
                                    border = BorderStroke(1.5.dp, AppColors.SoftBorder),
                                ) {
                                    Row(
                                        modifier = Modifier.padding(start = 6.dp, end = 12.dp, top = 6.dp, bottom = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    ) {
                                        PlayerAvatarBadge(
                                            avatarIndex = recent.avatarIndex,
                                            colorIndex = recent.colorIndex,
                                            size = 26.dp,
                                            animatePulse = false,
                                        )
                                        Text(
                                            text = recent.name,
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.Charcoal,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                players.forEachIndexed { index, player ->
                    val isExpanded = expandedIndex == index
                    val accent = playerColorAt(player.colorIndex)

                    LuxuryCard(
                        borderColor = if (isExpanded) accent else AppColors.SoftBorder,
                        borderWidth = if (isExpanded) 2.dp else 1.5.dp,
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                            ) {
                                Box(
                                    modifier = Modifier
                                        .clip(CircleShape)
                                        .clickable { expandedIndex = if (isExpanded) null else index },
                                ) {
                                    PlayerAvatarBadge(
                                        avatarIndex = player.avatarIndex,
                                        colorIndex = player.colorIndex,
                                        size = 48.dp,
                                        highlighted = isExpanded,
                                        animatePulse = false,
                                    )
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Box(
                                        modifier = Modifier
                                            .clip(CircleShape)
                                            .background(accent.copy(alpha = 0.14f))
                                            .padding(horizontal = 8.dp, vertical = 2.dp),
                                    ) {
                                        Text(
                                            text = fmt(strings.seatOrderLabel, index + 1).uppercase(),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Black,
                                            color = accent,
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    OutlinedTextField(
                                        value = player.name,
                                        onValueChange = { text ->
                                            val clamped = text.take(18)
                                            onUpdatePlayer(index) { it.copy(name = clamped) }
                                        },
                                        placeholder = { Text(strings.playerNameHint, fontSize = 14.sp) },
                                        singleLine = true,
                                        textStyle = TextStyle(
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = AppColors.Charcoal,
                                        ),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = OutlinedTextFieldDefaults.colors(
                                            focusedContainerColor = AppColors.WarmBg,
                                            unfocusedContainerColor = AppColors.WarmBg,
                                            focusedBorderColor = AppColors.BlueAccent,
                                            unfocusedBorderColor = AppColors.SoftBorder,
                                        ),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    IconButton(
                                        onClick = { onMovePlayer(index, index - 1) },
                                        enabled = index > 0,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowUpward,
                                            contentDescription = strings.moveUp,
                                            tint = if (index > 0) AppColors.Charcoal else AppColors.SubtleGrey.copy(alpha = 0.4f),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    IconButton(
                                        onClick = { onMovePlayer(index, index + 1) },
                                        enabled = index < players.lastIndex,
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.ArrowDownward,
                                            contentDescription = strings.moveDown,
                                            tint = if (index < players.lastIndex) AppColors.Charcoal else AppColors.SubtleGrey.copy(alpha = 0.4f),
                                            modifier = Modifier.size(18.dp),
                                        )
                                    }
                                    IconButton(onClick = { expandedIndex = if (isExpanded) null else index }) {
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                            contentDescription = strings.chooseAvatar,
                                            tint = AppColors.MutedGrey,
                                            modifier = Modifier.size(20.dp),
                                        )
                                    }
                                }
                            }

                            if (isExpanded) {
                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = AppColors.SoftBorder)
                                Spacer(modifier = Modifier.height(12.dp))
                                SectionLabel(strings.chooseAvatar)
                                Spacer(modifier = Modifier.height(8.dp))
                                FlowRow(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    PLAYER_AVATAR_ICONS.forEachIndexed { avatarIdx, icon ->
                                        val chosen = player.avatarIndex == avatarIdx
                                        Surface(
                                            onClick = {
                                                onUpdatePlayer(index) { it.copy(avatarIndex = avatarIdx) }
                                            },
                                            shape = RoundedCornerShape(12.dp),
                                            color = if (chosen) accent.copy(alpha = 0.16f) else AppColors.WarmBg,
                                            border = BorderStroke(1.5.dp, if (chosen) accent else AppColors.SoftBorder),
                                            modifier = Modifier.minimumInteractiveComponentSize().size(48.dp),
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = icon,
                                                    contentDescription = PLAYER_AVATAR_LABELS[avatarIdx],
                                                    tint = if (chosen) accent else AppColors.MutedGrey,
                                                    modifier = Modifier.size(20.dp),
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(14.dp))
                                SectionLabel(strings.chooseColor)
                                Spacer(modifier = Modifier.height(10.dp))
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp),
                                ) {
                                    PLAYER_COLORS.forEachIndexed { colorIdx, color ->
                                        val chosen = player.colorIndex == colorIdx
                                        Box(
                                            modifier = Modifier
                                                .minimumInteractiveComponentSize()
                                                .size(38.dp)
                                                .clip(CircleShape)
                                                .clickable {
                                                    onUpdatePlayer(index) { it.copy(colorIndex = colorIdx) }
                                                }
                                                .background(color)
                                                .border(
                                                    width = if (chosen) 3.dp else 2.dp,
                                                    color = if (chosen) AppColors.Charcoal else AppColors.SoftBorder,
                                                    shape = CircleShape,
                                                ),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))
            }

            Surface(
                color = AppColors.WarmBg.copy(alpha = 0.96f),
                shadowElevation = 6.dp,
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HorizontalDivider(color = AppColors.SoftBorder)
                    Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                        GoldPrimaryButton(
                            text = strings.startGame,
                            icon = Icons.Rounded.PlayArrow,
                            color = AppColors.Coral,
                            enabled = validation == PlayerValidationResult.VALID,
                            onClick = onStartGame,
                            testTag = "start_game_button",
                        )
                    }
                }
            }
        }
    }
}
