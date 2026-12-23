package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.material.icons.rounded.Style
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.PlayerSetupEntry
import com.example.data.translations.AppStrings
import com.example.game.engine.PlayerValidationResult
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.PlayerAvatarBadge
import com.example.ui.components.PlayerAvatarIcons
import com.example.ui.components.PlayerAvatarLabels
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.Danger
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.PlayerColors
import com.example.ui.theme.PrimarySurface
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBackground

@Composable
fun PlayerSetupScreen(
    strings: AppStrings,
    players: List<PlayerSetupEntry>,
    recentPlayers: List<PlayerSetupEntry>,
    validationError: PlayerValidationResult?,
    onBack: () -> Unit,
    onNameChange: (Int, String) -> Unit,
    onAvatarChange: (Int, Int) -> Unit,
    onColorChange: (Int, Int) -> Unit,
    onMovePlayer: (Int, Int) -> Unit,
    onApplyRecent: (Int, PlayerSetupEntry) -> Unit,
    onStartGame: () -> Unit
) {
    var expandedIndex by remember { mutableIntStateOf(0) }

    TableBackdropBox(showImage = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            ScreenTopBar(
                title = strings.playerSetupTitle,
                onBack = onBack,
                backContentDescription = strings.back
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = strings.playerSetupSubtitle,
                    style = MaterialTheme.typography.bodyMedium
                )

                if (validationError != null && validationError != PlayerValidationResult.Valid) {
                    val errorMsg = when (validationError) {
                        PlayerValidationResult.DuplicateName -> strings.duplicateNameError
                        PlayerValidationResult.EmptyName -> strings.emptyNameError
                        else -> strings.emptyNameError
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Danger.copy(alpha = 0.16f),
                        border = BorderStroke(1.dp, Danger.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = errorMsg,
                            style = MaterialTheme.typography.bodyMedium.copy(color = Danger),
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }

                players.forEachIndexed { index, player ->
                    val isExpanded = expandedIndex == index
                    LuxuryCard(
                        highlighted = isExpanded,
                        backgroundColor = PrimarySurface,
                        contentPadding = PaddingValues(14.dp),
                        onClick = { expandedIndex = index },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_slot_card_$index")
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PlayerAvatarBadge(
                                avatarIndex = player.avatarIndex,
                                colorIndex = player.colorIndex,
                                size = 46.dp,
                                highlighted = isExpanded
                            )
                            OutlinedTextField(
                                value = player.name,
                                onValueChange = { onNameChange(index, it.take(18)) },
                                label = {
                                    Text(
                                        text = String.format(strings.seatOrderLabel, index + 1),
                                        style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent)
                                    )
                                },
                                placeholder = { Text(strings.playerNameHint, color = TextMuted) },
                                singleLine = true,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_name_input_$index"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = GoldAccent,
                                    unfocusedBorderColor = GoldBorderSubtle,
                                    focusedTextColor = TextPrimary,
                                    unfocusedTextColor = TextPrimary,
                                    cursorColor = GoldAccent,
                                    focusedContainerColor = SecondarySurface,
                                    unfocusedContainerColor = VoidBackground
                                ),
                                shape = RoundedCornerShape(12.dp)
                            )
                            Column {
                                IconButton(
                                    onClick = { onMovePlayer(index, -1) },
                                    enabled = index > 0
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowUp,
                                        contentDescription = strings.moveUp,
                                        tint = if (index > 0) GoldAccent else TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                IconButton(
                                    onClick = { onMovePlayer(index, 1) },
                                    enabled = index < players.lastIndex
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.KeyboardArrowDown,
                                        contentDescription = strings.moveDown,
                                        tint = if (index < players.lastIndex) GoldAccent else TextMuted,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }

                        if (isExpanded) {
                            Spacer(modifier = Modifier.height(14.dp))
                            SectionLabel(strings.chooseAvatar)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlayerAvatarIcons.forEachIndexed { avatarIdx, icon ->
                                    val selected = player.avatarIndex == avatarIdx
                                    val tint = PlayerColors[player.colorIndex.coerceIn(0, PlayerColors.lastIndex)]
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .background(if (selected) tint.copy(alpha = 0.24f) else VoidBackground)
                                            .border(
                                                width = if (selected) 1.5.dp else 0.8.dp,
                                                color = if (selected) GoldAccent else GoldBorderSubtle,
                                                shape = CircleShape
                                            )
                                            .clickable { onAvatarChange(index, avatarIdx) }
                                    ) {
                                        Icon(
                                            imageVector = icon,
                                            contentDescription = PlayerAvatarLabels[avatarIdx],
                                            tint = if (selected) tint else TextSecondary,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(14.dp))
                            SectionLabel(strings.chooseColor)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PlayerColors.forEachIndexed { colorIdx, color ->
                                    val selected = player.colorIndex == colorIdx
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(48.dp)
                                            .clip(CircleShape)
                                            .clickable { onColorChange(index, colorIdx) }
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(if (selected) 36.dp else 28.dp)
                                                .clip(CircleShape)
                                                .background(color)
                                                .border(
                                                    width = if (selected) 3.dp else 0.dp,
                                                    color = if (selected) TextPrimary else androidx.compose.ui.graphics.Color.Transparent,
                                                    shape = CircleShape
                                                )
                                        )
                                    }
                                }
                            }

                            if (recentPlayers.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                SectionLabel(strings.recentPlayersLabel)
                                Spacer(modifier = Modifier.height(8.dp))
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    recentPlayers.forEach { recent ->
                                        Surface(
                                            onClick = { onApplyRecent(index, recent) },
                                            shape = RoundedCornerShape(50),
                                            color = VoidBackground,
                                            border = BorderStroke(0.8.dp, GoldBorderSubtle),
                                            modifier = Modifier.height(48.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.padding(horizontal = 12.dp)
                                            ) {
                                                Text(
                                                    text = recent.name,
                                                    style = MaterialTheme.typography.labelMedium.copy(
                                                        color = TextPrimary,
                                                        letterSpacing = 0.4.sp
                                                    )
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
            }

            Surface(
                color = VoidBackground.copy(alpha = 0.94f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Box(modifier = Modifier.padding(horizontal = 20.dp, vertical = 14.dp)) {
                    GoldPrimaryButton(
                        text = strings.startGame,
                        onClick = onStartGame,
                        icon = Icons.Rounded.Style,
                        testTag = "player_setup_deal_button"
                    )
                }
            }
        }
    }
}
