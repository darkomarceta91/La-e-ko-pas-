package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.data.model.CustomWordCategory
import com.example.data.model.CustomWordPairItem
import com.example.data.model.Difficulty
import com.example.data.translations.AppStrings
import com.example.ui.components.GoldDivider
import com.example.ui.components.GoldPrimaryButton
import com.example.ui.components.LuxuryCard
import com.example.ui.components.ScreenTopBar
import com.example.ui.components.SectionLabel
import com.example.ui.components.TableBackdropBox
import com.example.ui.theme.Danger
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldBorderSubtle
import com.example.ui.theme.PrimarySurface
import com.example.ui.theme.SecondarySurface
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VoidBackground

@Composable
fun CustomWordsScreen(
    strings: AppStrings,
    categories: List<CustomWordCategory>,
    pairs: List<CustomWordPairItem>,
    onBack: () -> Unit,
    onAddCategory: (String) -> Unit,
    onToggleCategory: (CustomWordCategory) -> Unit,
    onDeleteCategory: (String) -> Unit,
    onSavePair: (existingId: String?, categoryId: String, wordA: String, wordB: String, difficulty: Difficulty) -> Unit,
    onDeletePair: (String) -> Unit
) {
    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var editingPair by remember { mutableStateOf<Pair<String, CustomWordPairItem?>?>(null) }

    TableBackdropBox(showImage = false) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .widthIn(max = 560.dp)
                .align(Alignment.TopCenter)
        ) {
            ScreenTopBar(
                title = strings.customWords,
                onBack = onBack,
                backContentDescription = strings.back
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(text = strings.customWordsSubtitle, style = MaterialTheme.typography.bodyMedium)

                GoldPrimaryButton(
                    text = strings.addCategory,
                    onClick = { showAddCategoryDialog = true },
                    icon = Icons.Rounded.Add,
                    testTag = "custom_add_category_button"
                )

                if (categories.isEmpty()) {
                    LuxuryCard(contentPadding = PaddingValues(24.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = strings.noCustomCategories,
                            style = MaterialTheme.typography.bodyLarge.copy(color = TextSecondary),
                            textAlign = TextAlign.Center,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                } else {
                    categories.forEach { category ->
                        val catPairs = pairs.filter { it.categoryId == category.id }
                        LuxuryCard(
                            highlighted = category.enabled,
                            contentPadding = PaddingValues(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = category.name, style = MaterialTheme.typography.titleLarge)
                                    Text(
                                        text = String.format(strings.pairCountFormat, catPairs.size),
                                        style = MaterialTheme.typography.labelSmall.copy(color = GoldAccent)
                                    )
                                }
                                Switch(
                                    checked = category.enabled,
                                    onCheckedChange = { onToggleCategory(category) },
                                    colors = SwitchDefaults.colors(
                                        checkedThumbColor = androidx.compose.ui.graphics.Color.White,
                                        checkedTrackColor = GoldAccent,
                                        uncheckedThumbColor = androidx.compose.ui.graphics.Color.White,
                                        uncheckedTrackColor = com.example.ui.theme.SoftBorder
                                    )
                                )
                                IconButton(onClick = { onDeleteCategory(category.id) }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Delete,
                                        contentDescription = strings.delete,
                                        tint = Danger,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }

                            GoldDivider(modifier = Modifier.padding(vertical = 10.dp))

                            if (catPairs.isEmpty()) {
                                Text(
                                    text = strings.noPairsInCategory,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = TextMuted)
                                )
                            } else {
                                catPairs.forEach { item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${item.wordA}  /  ${item.wordB}",
                                                style = MaterialTheme.typography.bodyLarge.copy(color = TextPrimary)
                                            )
                                            Text(
                                                text = strings.difficultyTitle(item.difficulty),
                                                style = MaterialTheme.typography.labelSmall.copy(color = TextMuted)
                                            )
                                        }
                                        IconButton(onClick = { editingPair = category.id to item }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Edit,
                                                contentDescription = strings.edit,
                                                tint = GoldAccent,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                        IconButton(onClick = { onDeletePair(item.id) }) {
                                            Icon(
                                                imageVector = Icons.Rounded.Delete,
                                                contentDescription = strings.delete,
                                                tint = Danger,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(8.dp))
                            Surface(
                                onClick = { editingPair = category.id to null },
                                shape = RoundedCornerShape(10.dp),
                                color = SecondarySurface,
                                border = BorderStroke(0.8.dp, GoldBorderSubtle),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(Icons.Rounded.Add, contentDescription = null, tint = GoldAccent, modifier = Modifier.size(18.dp))
                                    Text(
                                        text = "  ${strings.addWordPair}",
                                        style = MaterialTheme.typography.labelMedium.copy(color = GoldAccent)
                                    )
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }

    if (showAddCategoryDialog) {
        var name by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            containerColor = PrimarySurface,
            shape = RoundedCornerShape(20.dp),
            title = { Text(strings.addCategory, style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = name,
                        onValueChange = {
                            name = it.take(30)
                            error = null
                        },
                        label = { Text(strings.categoryNameHint, color = GoldAccent) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = GoldBorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = GoldAccent
                        )
                    )
                    if (error != null) {
                        Text(error!!, style = MaterialTheme.typography.bodyMedium.copy(color = Danger))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    if (name.trim().isEmpty()) {
                        error = strings.validationEmptyCategory
                    } else {
                        onAddCategory(name.trim())
                        showAddCategoryDialog = false
                    }
                }) {
                    Text(strings.save, color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) {
                    Text(strings.cancel, color = TextSecondary)
                }
            }
        )
    }

    editingPair?.let { (catId, existing) ->
        var wordA by remember(existing) { mutableStateOf(existing?.wordA ?: "") }
        var wordB by remember(existing) { mutableStateOf(existing?.wordB ?: "") }
        var diff by remember(existing) { mutableStateOf(existing?.difficulty ?: Difficulty.NORMAL) }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { editingPair = null },
            containerColor = PrimarySurface,
            shape = RoundedCornerShape(20.dp),
            title = { Text(if (existing == null) strings.addWordPair else strings.edit, style = MaterialTheme.typography.headlineMedium) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = wordA,
                        onValueChange = { wordA = it.take(30); error = null },
                        label = { Text(strings.wordAHint, color = GoldAccent) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = GoldBorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = GoldAccent
                        )
                    )
                    OutlinedTextField(
                        value = wordB,
                        onValueChange = { wordB = it.take(30); error = null },
                        label = { Text(strings.wordBHint, color = GoldAccent) },
                        singleLine = true,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = GoldAccent,
                            unfocusedBorderColor = GoldBorderSubtle,
                            focusedTextColor = TextPrimary,
                            unfocusedTextColor = TextPrimary,
                            cursorColor = GoldAccent
                        )
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(Difficulty.EASY, Difficulty.NORMAL, Difficulty.HARD).forEach { d ->
                            SelectPill(
                                label = strings.difficultyTitle(d),
                                selected = diff == d,
                                onClick = { diff = d },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                    if (wordA.isNotBlank() && wordB.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = SecondarySurface,
                            border = BorderStroke(0.8.dp, GoldBorderSubtle),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                SectionLabel(strings.previewPair)
                                Spacer(modifier = Modifier.height(4.dp))
                                Text("${wordA.trim()}  ↔  ${wordB.trim()}", style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                    }
                    if (error != null) {
                        Text(error!!, style = MaterialTheme.typography.bodyMedium.copy(color = Danger))
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val a = wordA.trim()
                    val b = wordB.trim()
                    when {
                        a.isEmpty() || b.isEmpty() -> error = strings.validationEmptyWords
                        a.equals(b, ignoreCase = true) -> error = strings.validationSameWords
                        else -> {
                            onSavePair(existing?.id, catId, a, b, diff)
                            editingPair = null
                        }
                    }
                }) {
                    Text(strings.save, color = GoldAccent)
                }
            },
            dismissButton = {
                TextButton(onClick = { editingPair = null }) {
                    Text(strings.cancel, color = TextSecondary)
                }
            }
        )
    }
}
