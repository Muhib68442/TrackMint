package com.muhib68442.trackmint.ui.screens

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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.domain.model.RecordSummary
import com.muhib68442.trackmint.ui.records.RecordsEvent
import com.muhib68442.trackmint.ui.records.RecordsUiState
import com.muhib68442.trackmint.ui.records.RecordsViewModel
import com.muhib68442.trackmint.ui.theme.trackMintColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordsScreen(
    onRecordClick: (Long) -> Unit,
    viewModel: RecordsViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<RecordSummary?>(null) }
    var deleteTarget by remember { mutableStateOf<RecordSummary?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is RecordsEvent.Message -> snackbarHostState.showSnackbar(event.text)
                RecordsEvent.RecordCreated -> {
                    showAddDialog = false
                    snackbarHostState.showSnackbar("Record created")
                }
            }
        }
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Records") }) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("New record") },
            )
        },
    ) { innerPadding ->
        if (state.records.isEmpty()) {
            EmptyRecords(
                isLoaded = !state.isLoading,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                items(state.records, key = { it.id }) { record ->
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

    if (showAddDialog) {
        RecordNameDialog(
            title = "New record",
            confirmLabel = "Create",
            initialName = "",
            initialNote = "",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, note -> viewModel.create(name, note) },
        )
    }

    renameTarget?.let { target ->
        RecordNameDialog(
            title = "Rename record",
            confirmLabel = "Save",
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
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete record?") },
            text = { Text("\"${target.name}\" and all of its entries will be permanently deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.delete(target.id)
                        deleteTarget = null
                    },
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text("Cancel") }
            },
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

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, top = 14.dp, bottom = 14.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(record.name, style = MaterialTheme.typography.titleMedium)
                if (!record.note.isNullOrBlank()) {
                    Text(
                        record.note.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        "In ${Money.format(record.depositMinor, state.currency)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.trackMintColors.success,
                    )
                    Text(
                        "Out ${Money.format(record.expenseMinor, state.currency)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.trackMintColors.danger,
                    )
                }
            }

            Text(
                text = Money.format(record.remainingMinor, state.currency),
                style = MaterialTheme.typography.titleMedium,
                color = if (record.remainingMinor < 0) {
                    MaterialTheme.trackMintColors.danger
                } else {
                    MaterialTheme.colorScheme.onSurface
                },
            )

            Box {
                IconButton(onClick = { menuOpen = true }) {
                    Icon(Icons.Filled.MoreVert, contentDescription = "Record actions")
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
    }
}

@Composable
private fun EmptyRecords(isLoaded: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Icon(
            Icons.AutoMirrored.Outlined.ReceiptLong,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(12.dp))
        Text(
            text = if (isLoaded) "No records yet" else "Loading…",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Create a record to start tracking deposits and expenses.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@Composable
private fun RecordNameDialog(
    title: String,
    confirmLabel: String,
    initialName: String,
    initialNote: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, note: String?) -> Unit,
    showNote: Boolean = true,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var note by rememberSaveable { mutableStateOf(initialNote) }
    var submitted by rememberSaveable { mutableStateOf(false) }
    val nameError = submitted && name.isBlank()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Name") },
                    singleLine = true,
                    isError = nameError,
                    supportingText = if (nameError) {
                        { Text("Name is required") }
                    } else {
                        null
                    },
                )
                if (showNote) {
                    OutlinedTextField(
                        value = note,
                        onValueChange = { note = it },
                        label = { Text("Note (optional)") },
                        minLines = 2,
                        maxLines = 3,
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    submitted = true
                    if (name.isNotBlank()) {
                        onConfirm(name.trim(), note.trim().ifBlank { null })
                    }
                },
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
