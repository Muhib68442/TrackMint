package com.muhib68442.trackmint.ui.screens

import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muhib68442.trackmint.core.filter.RecordFilter
import com.muhib68442.trackmint.core.filter.RecordSort
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.core.sound.rememberClickSound
import com.muhib68442.trackmint.domain.model.RecordSummary
import com.muhib68442.trackmint.ui.components.ConfirmDialog
import com.muhib68442.trackmint.ui.components.EmptyState
import com.muhib68442.trackmint.ui.components.PrimaryButton
import com.muhib68442.trackmint.ui.components.ScreenHeader
import com.muhib68442.trackmint.ui.components.SearchField
import com.muhib68442.trackmint.ui.components.TrackMintCard
import com.muhib68442.trackmint.ui.components.TrackMintTextField
import com.muhib68442.trackmint.ui.records.RecordsEvent
import com.muhib68442.trackmint.ui.records.RecordsUiState
import com.muhib68442.trackmint.ui.records.RecordsViewModel
import com.muhib68442.trackmint.ui.theme.trackMintColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(
    onRecordClick: (Long) -> Unit,
    startNewRecord: Boolean = false,
    onNewRecordHandled: () -> Unit = {},
    viewModel: RecordsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clickSound = rememberClickSound()

    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<RecordSummary?>(null) }
    var deleteTarget by remember { mutableStateOf<RecordSummary?>(null) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sort by rememberSaveable { mutableStateOf(RecordSort.UPDATED) }
    var sortMenuOpen by remember { mutableStateOf(false) }

    val visibleRecords = remember(state.records, searchQuery, sort) {
        RecordFilter.filterAndSort(state.records, searchQuery, sort)
    }

    LaunchedEffect(startNewRecord) {
        if (startNewRecord) {
            showAddSheet = true
            onNewRecordHandled()
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is RecordsEvent.Message -> snackbarHostState.showSnackbar(event.text)
                RecordsEvent.RecordCreated -> {
                    showAddSheet = false
                    snackbarHostState.showSnackbar("Record created")
                }
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            ScreenHeader(
                title = "Records",
                subtitle = when {
                    state.records.isEmpty() -> "Your money containers"
                    searchQuery.isNotBlank() -> "${visibleRecords.size} of ${state.records.size} records"
                    else -> {
                        val total = state.records.sumOf { it.remainingMinor }
                        "${state.records.size} records · ${Money.format(total, state.currency)} left"
                    }
                },
                action = {
                    if (state.records.isNotEmpty()) {
                        Box {
                            IconButton(
                                onClick = {
                                    clickSound()
                                    sortMenuOpen = true
                                },
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapVert,
                                    contentDescription = "Sort records",
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                            DropdownMenu(
                                expanded = sortMenuOpen,
                                onDismissRequest = { sortMenuOpen = false },
                            ) {
                                RecordSort.entries.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option.label) },
                                        trailingIcon = {
                                            if (option == sort) {
                                                Icon(
                                                    imageVector = Icons.Filled.Check,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.primary,
                                                )
                                            }
                                        },
                                        onClick = {
                                            sort = option
                                            sortMenuOpen = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    clickSound()
                    showAddSheet = true
                },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = RoundedCornerShape(14.dp),
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("New record") },
            )
        },
    ) { innerPadding ->
        if (state.records.isEmpty()) {
            EmptyState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                title = if (state.isLoading) "Loading…" else "No records yet",
                message = if (state.isLoading) {
                    "Fetching your records."
                } else {
                    "Create a record to start tracking deposits and expenses."
                },
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                action = {
                    if (!state.isLoading) {
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton(
                            text = "Create your first record",
                            onClick = { showAddSheet = true },
                            modifier = Modifier.fillMaxWidth(0.8f),
                        )
                    }
                },
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 4.dp, bottom = 104.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                item(key = "search") {
                    SearchField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = "Search records",
                    )
                }
                if (visibleRecords.isEmpty()) {
                    item(key = "no-matches") {
                        EmptyState(
                            title = "No matching records",
                            message = "Try a different name or note, or clear the search.",
                            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                            action = {
                                if (searchQuery.isNotEmpty()) {
                                    Spacer(Modifier.height(10.dp))
                                    PrimaryButton(
                                        text = "Clear search",
                                        onClick = { searchQuery = "" },
                                        modifier = Modifier.fillMaxWidth(0.7f),
                                    )
                                }
                            },
                        )
                    }
                } else {
                    items(visibleRecords, key = { it.id }) { record ->
                        RecordCard(
                            record = record,
                            state = state,
                            onClick = { onRecordClick(record.id) },
                            onRename = { renameTarget = record },
                            onDelete = { deleteTarget = record },
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        RecordSheet(
            title = "New record",
            subtitle = "Name the pot you want to track — a trip, project or monthly budget.",
            confirmLabel = "Create record",
            initialName = "",
            initialNote = "",
            onDismiss = { showAddSheet = false },
            onConfirm = { name, note -> viewModel.create(name, note) },
        )
    }

    renameTarget?.let { target ->
        RecordSheet(
            title = "Rename record",
            subtitle = "Update the name shown across the app.",
            confirmLabel = "Save changes",
            initialName = target.name,
            initialNote = target.note.orEmpty(),
            showNote = false,
            onDismiss = { renameTarget = null },
            onConfirm = { name, _ ->
                viewModel.rename(target.id, name, target.note)
                renameTarget = null
            },
        )
    }

    deleteTarget?.let { target ->
        ConfirmDialog(
            title = "Delete record?",
            message = "\"${target.name}\" and all of its entries will be deleted. You can undo right after.",
            onConfirm = {
                viewModel.delete(target.id)
                deleteTarget = null
            },
            onDismiss = { deleteTarget = null },
        )
    }
}

@Composable
private fun RecordCard(
    record: RecordSummary,
    state: RecordsUiState,
    onClick: () -> Unit,
    onRename: () -> Unit,
    onDelete: () -> Unit,
) {
    var menuOpen by remember { mutableStateOf(false) }
    val accent = MaterialTheme.trackMintColors.chart[
        (record.id.mod(MaterialTheme.trackMintColors.chart.size.toLong())).toInt()
    ]
    val spentFraction = if (record.depositMinor > 0) {
        (record.expenseMinor.toFloat() / record.depositMinor.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    TrackMintCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(accent.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Outlined.ReceiptLong,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(22.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = record.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = record.note?.takeIf { it.isNotBlank() } ?: "No note",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(
                        imageVector = Icons.Filled.MoreVert,
                        contentDescription = "Record actions",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    DropdownMenuItem(
                        text = { Text("Rename") },
                        onClick = {
                            menuOpen = false
                            onRename()
                        },
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = MaterialTheme.colorScheme.error) },
                        onClick = {
                            menuOpen = false
                            onDelete()
                        },
                    )
                }
            }
        }

        Spacer(Modifier.height(14.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom,
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "Remaining",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(
                    text = Money.format(record.remainingMinor, state.currency),
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = if (record.remainingMinor < 0) {
                        MaterialTheme.trackMintColors.danger
                    } else {
                        MaterialTheme.colorScheme.onSurface
                    },
                )
            }
            Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = "${Money.format(record.depositMinor, state.currency)} in",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.trackMintColors.success,
                )
                Text(
                    text = "${Money.format(record.expenseMinor, state.currency)} out",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.trackMintColors.danger,
                )
            }
        }

        Spacer(Modifier.height(10.dp))

        LinearProgressIndicator(
            progress = { spentFraction },
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(CircleShape),
            color = MaterialTheme.trackMintColors.danger,
            trackColor = MaterialTheme.trackMintColors.successSoft,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun RecordSheet(
    title: String,
    subtitle: String,
    confirmLabel: String,
    initialName: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, note: String?) -> Unit,
    showNote: Boolean = true,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var note by rememberSaveable(initialNote) { mutableStateOf(initialNote) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val nameError = submitted && name.isBlank()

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
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            TrackMintTextField(
                value = name,
                onValueChange = { name = it },
                label = "Name",
                isError = nameError,
                supportingText = "Name is required",
            )
            if (showNote) {
                TrackMintTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = "Note (optional)",
                    singleLine = false,
                    minLines = 2,
                )
            }
            Spacer(Modifier.height(2.dp))
            PrimaryButton(
                text = confirmLabel,
                onClick = {
                    submitted = true
                    if (name.isNotBlank()) {
                        onConfirm(name.trim(), note.trim().ifBlank { null })
                    }
                },
            )
        }
    }
}
