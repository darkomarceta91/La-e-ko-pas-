package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CreateNewFolder
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.CustomWordCategory
import com.example.data.CustomWordPairItem
import com.example.data.Difficulty
import com.example.data.translations.AppStrings
import com.example.data.translations.difficultyTitle
import com.example.data.translations.fmt
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.LuxurySecondaryButton
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SelectPill
import com.example.ui.components.SettingSwitchRow
import com.example.ui.components.SoftPillBadge
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.AppColors
import com.example.ui.theme.InterFontFamily

private val PAIR_DIFFICULTIES = listOf(Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD)

private data class PairModalState(
    val categoryId: String,
    val editId: String? = null,
    val wordA: String = "",
    val wordB: String = "",
    val difficulty: Difficulty = Difficulty.NORMAL,
)

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CustomWordsScreen(
    strings: AppStrings,
    categories: List<CustomWordCategory>,
    pairs: List<CustomWordPairItem>,
    onBack: () -> Unit,
    onAddCategory: (String) -> Unit,
    onToggleCategory: (String, Boolean) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSavePair: (categoryId: String, wordA: String, wordB: String, difficulty: Difficulty, editId: String?) -> Unit,
    onDeletePair: (String) -> Unit,
) {
    BackHandler(onBack = onBack)

    var catModalOpen by remember { mutableStateOf(false) }
    var catName by remember { mutableStateOf("") }
    var catError by remember { mutableStateOf<String?>(null) }

    var pairModal by remember { mutableStateOf<PairModalState?>(null) }
    var pairError by remember { mutableStateOf<String?>(null) }

    fun handleSaveCategory() {
        val trimmed = catName.trim()
        if (trimmed.isEmpty()) {
            catError = strings.validationEmptyCategory
            return
        }
        onAddCategory(trimmed)
        catName = ""
        catError = null
        catModalOpen = false
    }

    fun handleSavePair() {
        val m = pairModal ?: return
        val a = m.wordA.trim()
        val b = m.wordB.trim()
        if (a.isEmpty() || b.isEmpty()) {
            pairError = strings.validationEmptyWords
            return
        }
        if (a.equals(b, ignoreCase = true)) {
            pairError = strings.validationSameWords
            return
        }
        onSavePair(m.categoryId, a, b, m.difficulty, m.editId)
        pairError = null
        pairModal = null
    }

    TableBackdropBox {
        Column(modifier = Modifier.fillMaxSize()) {
            ScreenTopBar(
                title = strings.customWords,
                onBack = onBack,
                backLabel = strings.back,
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 36.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Text(
                    text = strings.customWordsSubtitle,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.Medium,
                    color = AppColors.MutedGrey,
                    modifier = Modifier.padding(horizontal = 4.dp),
                )

                GoldPrimaryButton(
                    text = strings.addCategory,
                    icon = Icons.Rounded.CreateNewFolder,
                    color = AppColors.BlueAccent,
                    onClick = {
                        catName = ""
                        catError = null
                        catModalOpen = true
                    },
                    height = 52.dp,
                    testTag = "add_category_button",
                )

                if (categories.isEmpty()) {
                    LuxuryCard {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(32.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = strings.noCustomCategories,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = AppColors.MutedGrey,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                } else {
                    categories.forEach { cat ->
                        val catPairs = pairs.filter { it.categoryId == cat.id }
                        LuxuryCard {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = cat.name,
                                            fontSize = 17.sp,
                                            fontWeight = FontWeight.Black,
                                            color = AppColors.Charcoal,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        SoftPillBadge(
                                            text = fmt(strings.pairCountFormat, catPairs.size),
                                            backgroundColor = AppColors.BlueSurface,
                                            textColor = AppColors.BlueDark,
                                        )
                                    }
                                    IconButton(onClick = { onDeleteCategory(cat.id) }) {
                                        Box(
                                            modifier = Modifier
                                                .size(36.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(AppColors.CoralSurface),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.DeleteOutline,
                                                contentDescription = strings.delete,
                                                tint = AppColors.CoralDark,
                                                modifier = Modifier.size(18.dp),
                                            )
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    color = AppColors.SoftBorder,
                                    modifier = Modifier.padding(vertical = 10.dp),
                                )

                                SettingSwitchRow(
                                    title = cat.name,
                                    checked = cat.enabled,
                                    onCheckedChange = { enabled -> onToggleCategory(cat.id, enabled) },
                                )

                                Spacer(modifier = Modifier.height(10.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    if (catPairs.isEmpty()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(AppColors.WarmBg)
                                                .padding(horizontal = 12.dp, vertical = 10.dp),
                                        ) {
                                            Text(
                                                text = strings.noPairsInCategory,
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Medium,
                                                color = AppColors.MutedGrey,
                                            )
                                        }
                                    } else {
                                        catPairs.forEach { pair ->
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clip(RoundedCornerShape(14.dp))
                                                    .background(AppColors.WarmBg)
                                                    .padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = "${pair.wordA} / ${pair.wordB}",
                                                        fontSize = 14.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = AppColors.Charcoal,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Text(
                                                        text = strings.difficultyTitle(pair.difficulty),
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = AppColors.MutedGrey,
                                                    )
                                                }
                                                Row(verticalAlignment = Alignment.CenterVertically) {
                                                    IconButton(
                                                        onClick = {
                                                            pairError = null
                                                            pairModal = PairModalState(
                                                                categoryId = cat.id,
                                                                editId = pair.id,
                                                                wordA = pair.wordA,
                                                                wordB = pair.wordB,
                                                                difficulty = pair.difficulty,
                                                            )
                                                        },
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(32.dp)
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .background(AppColors.ChipSurface),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.Edit,
                                                                contentDescription = strings.edit,
                                                                tint = AppColors.Charcoal,
                                                                modifier = Modifier.size(15.dp),
                                                            )
                                                        }
                                                    }
                                                    IconButton(onClick = { onDeletePair(pair.id) }) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(32.dp)
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .background(AppColors.CoralSurface),
                                                            contentAlignment = Alignment.Center,
                                                        ) {
                                                            Icon(
                                                                imageVector = Icons.Rounded.DeleteOutline,
                                                                contentDescription = strings.delete,
                                                                tint = AppColors.CoralDark,
                                                                modifier = Modifier.size(16.dp),
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(12.dp))
                                LuxurySecondaryButton(
                                    text = strings.addWordPair,
                                    icon = Icons.Rounded.Add,
                                    accentColor = AppColors.BlueDark,
                                    height = 48.dp,
                                    onClick = {
                                        pairError = null
                                        pairModal = PairModalState(categoryId = cat.id)
                                    },
                                )
                            }
                        }
                    }
                }
            }
        }

        // Add Category Dialog
        if (catModalOpen) {
            Dialog(
                onDismissRequest = { catModalOpen = false },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .widthIn(max = 380.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = AppColors.CardWhite,
                    border = BorderStroke(1.5.dp, AppColors.SoftBorder),
                    shadowElevation = 12.dp,
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = strings.addCategory,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AppColors.Charcoal,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = catName,
                            onValueChange = {
                                catName = it.take(28)
                                catError = null
                            },
                            singleLine = true,
                            placeholder = {
                                Text(
                                    text = strings.categoryNameHint,
                                    fontWeight = FontWeight.SemiBold,
                                    color = AppColors.SubtleGrey,
                                )
                            },
                            textStyle = TextStyle(
                                fontFamily = InterFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Charcoal,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = AppColors.WarmBg,
                                unfocusedContainerColor = AppColors.WarmBg,
                                focusedBorderColor = AppColors.BlueAccent,
                                unfocusedBorderColor = AppColors.SoftBorder,
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(onDone = { handleSaveCategory() }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        if (catError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = catError!!,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.CoralDark,
                            )
                        }
                        Spacer(modifier = Modifier.height(20.dp))
                        GoldPrimaryButton(
                            text = strings.save,
                            color = AppColors.BlueAccent,
                            onClick = ::handleSaveCategory,
                            height = 48.dp,
                            testTag = "save_category_button",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LuxurySecondaryButton(
                            text = strings.cancel,
                            onClick = { catModalOpen = false },
                            height = 48.dp,
                        )
                    }
                }
            }
        }

        // Add / Edit Word Pair Dialog
        val activePair = pairModal
        if (activePair != null) {
            Dialog(
                onDismissRequest = { pairModal = null },
                properties = DialogProperties(usePlatformDefaultWidth = false),
            ) {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp)
                        .widthIn(max = 400.dp),
                    shape = RoundedCornerShape(26.dp),
                    color = AppColors.CardWhite,
                    border = BorderStroke(1.5.dp, AppColors.SoftBorder),
                    shadowElevation = 12.dp,
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = if (activePair.editId != null) strings.edit else strings.addWordPair,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AppColors.Charcoal,
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        OutlinedTextField(
                            value = activePair.wordA,
                            onValueChange = {
                                pairModal = activePair.copy(wordA = it.take(32))
                                pairError = null
                            },
                            singleLine = true,
                            placeholder = {
                                Text(strings.wordAHint, fontWeight = FontWeight.SemiBold, color = AppColors.SubtleGrey)
                            },
                            textStyle = TextStyle(
                                fontFamily = InterFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Charcoal,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = AppColors.WarmBg,
                                unfocusedContainerColor = AppColors.WarmBg,
                                focusedBorderColor = AppColors.BlueAccent,
                                unfocusedBorderColor = AppColors.SoftBorder,
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Next,
                            ),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = activePair.wordB,
                            onValueChange = {
                                pairModal = activePair.copy(wordB = it.take(32))
                                pairError = null
                            },
                            singleLine = true,
                            placeholder = {
                                Text(strings.wordBHint, fontWeight = FontWeight.SemiBold, color = AppColors.SubtleGrey)
                            },
                            textStyle = TextStyle(
                                fontFamily = InterFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.Charcoal,
                            ),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = AppColors.WarmBg,
                                unfocusedContainerColor = AppColors.WarmBg,
                                focusedBorderColor = AppColors.BlueAccent,
                                unfocusedBorderColor = AppColors.SoftBorder,
                            ),
                            keyboardOptions = KeyboardOptions(
                                capitalization = KeyboardCapitalization.Words,
                                imeAction = ImeAction.Done,
                            ),
                            keyboardActions = KeyboardActions(onDone = { handleSavePair() }),
                            modifier = Modifier.fillMaxWidth(),
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            PAIR_DIFFICULTIES.forEach { diff ->
                                SelectPill(
                                    text = strings.difficultyTitle(diff),
                                    selected = activePair.difficulty == diff,
                                    accentColor = AppColors.BlueAccent,
                                    onClick = { pairModal = activePair.copy(difficulty = diff) },
                                )
                            }
                        }

                        if (activePair.wordA.isNotBlank() || activePair.wordB.isNotBlank()) {
                            Spacer(modifier = Modifier.height(12.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(AppColors.BlueSurface)
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                            ) {
                                Text(
                                    text = "${strings.previewPair}: ${activePair.wordA.trim().ifEmpty { "—" }} / ${activePair.wordB.trim().ifEmpty { "—" }}",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = AppColors.BlueDark,
                                )
                            }
                        }

                        if (pairError != null) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = pairError!!,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = AppColors.CoralDark,
                            )
                        }

                        Spacer(modifier = Modifier.height(20.dp))
                        GoldPrimaryButton(
                            text = strings.save,
                            color = AppColors.MintStrong,
                            onClick = ::handleSavePair,
                            height = 48.dp,
                            testTag = "save_pair_button",
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        LuxurySecondaryButton(
                            text = strings.cancel,
                            onClick = { pairModal = null },
                            height = 48.dp,
                        )
                    }
                }
            }
        }
    }
}
