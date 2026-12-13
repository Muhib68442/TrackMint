package com.muhib68442.trackmint.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muhib68442.trackmint.core.category.CategoryRules
import com.muhib68442.trackmint.core.sound.rememberClickSound
import com.muhib68442.trackmint.domain.model.Category
import com.muhib68442.trackmint.domain.model.CategoryType
import com.muhib68442.trackmint.ui.categories.CategoriesViewModel
import com.muhib68442.trackmint.ui.components.ConfirmDialog
import com.muhib68442.trackmint.ui.components.EmptyState
import com.muhib68442.trackmint.ui.components.PrimaryButton
import com.muhib68442.trackmint.ui.components.ScreenHeader
import com.muhib68442.trackmint.ui.components.SectionHeader
import com.muhib68442.trackmint.ui.components.TrackMintCard
import com.muhib68442.trackmint.ui.components.TrackMintTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoriesScreen(
    onBack: () -> Unit,
    viewModel: CategoriesViewModel = hiltViewModel(),
) {
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clickSound = rememberClickSound()

    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Category?>(null) }
    var deleteTarget by remember { mutableStateOf<Category?>(null) }

    LaunchedEffect(Unit) {
        viewModel.messages.collect { snackbarHostState.showSnackbar(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(
                title = "Categories",
                subtitle = "Group where money goes",
                onBack = onBack,
                action = {
                    IconButton(
                        onClick = {
                            clickSound()
                            showAddSheet = true
                        },
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Add,
                            contentDescription = "Add category",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
    ) { innerPadding ->
        if (categories.isEmpty()) {
            EmptyState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                title = "No categories yet",
                message = "Create categories to group your expenses and deposits.",
                icon = Icons.Outlined.Category,
                action = {
                    Spacer(Modifier.height(10.dp))
                    PrimaryButton(
                        text = "Create a category",
                        onClick = { showAddSheet = true },
                        modifier = Modifier.fillMaxWidth(0.8f),
                    )
                },
            )
        } else {
            val groups = listOf(
                "Expenses" to categories.filter { it.type == CategoryType.EXPENSE },
                "Deposits" to categories.filter { it.type == CategoryType.DEPOSIT },
                "Any type" to categories.filter { it.type == CategoryType.BOTH },
            ).filter { it.second.isNotEmpty() }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
            ) {
                groups.forEach { (label, items) ->
                    item(key = "group-$label") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            SectionHeader(label)
                            TrackMintCard(contentPadding = PaddingValues(vertical = 4.dp)) {
                                items.forEachIndexed { index, category ->
                                    CategoryRow(
                                        category = category,
                                        onEdit = { editTarget = category },
                                        onDelete = { deleteTarget = category },
                                    )
                                    if (index != items.lastIndex) {
                                        HorizontalDivider(
                                            modifier = Modifier.padding(horizontal = 18.dp),
                                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f),
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        CategorySheet(
            title = "New category",
            initialName = "",
            initialType = CategoryType.EXPENSE,
            existingNames = categories.map { it.name },
            ignoredName = null,
            confirmLabel = "Create category",
            onDismiss = { showAddSheet = false },
            onConfirm = { name, type ->
                viewModel.add(name, type)
                showAddSheet = false
            },
        )
    }

    editTarget?.let { category ->
        CategorySheet(
            title = "Edit category",
            initialName = category.name,
            initialType = category.type,
            existingNames = categories.map { it.name },
            ignoredName = category.name,
            confirmLabel = "Save changes",
            onDismiss = { editTarget = null },
            onConfirm = { name, type ->
                viewModel.update(category.id, name, type)
                editTarget = null
            },
        )
    }

    deleteTarget?.let { category ->
        ConfirmDialog(
            title = "Delete \"${category.name}\"?",
            message = "Entries using this category stay, but they become uncategorised.",
            onConfirm = {
                viewModel.delete(category.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun CategoryRow(
    category: Category,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
) {
    val clickSound = rememberClickSound()
    val accent = categoryColor(category.colorHex) ?: MaterialTheme.colorScheme.primary

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                clickSound()
                onEdit()
            }
            .padding(start = 18.dp, end = 6.dp, top = 10.dp, bottom = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(CircleShape)
                .background(accent.copy(alpha = 0.16f)),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = category.name.take(1).uppercase(),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = accent,
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = category.name,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = if (category.isDefault) {
                    "Default · ${category.type.label}"
                } else {
                    category.type.label
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = "Delete ${category.name}",
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CategorySheet(
    title: String,
    initialName: String,
    initialType: CategoryType,
    existingNames: List<String>,
    ignoredName: String?,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, type: CategoryType) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var type by rememberSaveable(initialType) { mutableStateOf(initialType) }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val error = CategoryRules.validateName(name, existingNames, ignoredName)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 18.dp, topEnd = 18.dp),
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        dragHandle = { BottomSheetDefaults.DragHandle() },
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Categories help you see where money goes.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            TrackMintTextField(
                value = name,
                onValueChange = { name = it.take(CategoryRules.MAX_NAME_LENGTH) },
                label = "Category name",
                isError = submitted && error != null,
                supportingText = error,
            )

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Used for",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    CategoryType.entries.forEachIndexed { index, option ->
                        SegmentedButton(
                            selected = type == option,
                            onClick = { type = option },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = CategoryType.entries.size,
                            ),
                            label = { Text(option.label) },
                        )
                    }
                }
            }

            Spacer(Modifier.height(2.dp))
            PrimaryButton(
                text = confirmLabel,
                onClick = {
                    submitted = true
                    if (error == null) {
                        onConfirm(CategoryRules.normalizeName(name), type)
                    }
                },
            )
        }
    }
}

/** Parses a stored `#RRGGBB` color, falling back when the value is malformed. */
private fun categoryColor(hex: String?): Color? =
    hex?.let { value ->
        runCatching { Color(android.graphics.Color.parseColor(value)) }.getOrNull()
    }
