package com.muhib68442.trackmint.ui.screens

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.core.time.Dates
import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.ui.recorddetail.RecordDetailEvent
import com.muhib68442.trackmint.ui.recorddetail.RecordDetailUiState
import com.muhib68442.trackmint.ui.recorddetail.RecordDetailViewModel
import com.muhib68442.trackmint.ui.theme.trackMintColors
import java.time.format.DateTimeFormatter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordDetailScreen(
    onBack: () -> Unit,
    viewModel: RecordDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }

    var showAddDialog by rememberSaveable { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Entry?>(null) }
    var deleteEntryTarget by remember { mutableStateOf<Entry?>(null) }
    var showDeleteRecordDialog by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is RecordDetailEvent.Message -> snackbarHostState.showSnackbar(event.text)
                RecordDetailEvent.RecordDeleted -> onBack()
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(state.record?.name ?: "Record") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showDeleteRecordDialog = true }) {
                        Icon(
                            Icons.Filled.DeleteOutline,
                            contentDescription = "Delete record",
                            tint = MaterialTheme.colorScheme.error,
                        )
                    }
                },
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { showAddDialog = true },
                icon = { Icon(Icons.Filled.Add, contentDescription = null) },
                text = { Text("Add entry") },
            )
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
        ) {
            if (state.entries.isEmpty()) {
                EmptyEntries(
                    isLoaded = !state.isLoading,
                    modifier = Modifier.fillMaxSize(),
                )
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    item { TotalsCard(state) }
                    items(state.entries, key = { it.id }) { entry ->
                        EntryRow(
                            entry = entry,
                            state = state,
                            onClick = { editTarget = entry },
                            onDelete = { deleteEntryTarget = entry },
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        EntryDialog(
            title = "Add entry",
            currency = state.currency,
            initialName = "",
            initialType = EntryType.EXPENSE,
            initialAmount = "",
            confirmLabel = "Add",
            onDismiss = { showAddDialog = false },
            onConfirm = { name, type, amount ->
                viewModel.addEntry(name, type, amount)
                showAddDialog = false
            },
        )
    }

    editTarget?.let { entry ->
        EntryDialog(
            title = "Edit entry",
            currency = state.currency,
            initialName = entry.name,
            initialType = entry.type,
            initialAmount = Money.toPlainString(entry.amountMinor, state.currency),
            confirmLabel = "Save",
            onDismiss = { editTarget = null },
            onConfirm = { name, type, amount ->
                viewModel.updateEntry(entry.id, name, type, amount)
                editTarget = null
            },
        )
    }

    deleteEntryTarget?.let { entry ->
        AlertDialog(
            onDismissRequest = { deleteEntryTarget = null },
            title = { Text("Delete entry?") },
            text = { Text("\"${entry.name}\" will be removed from this record.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteEntry(entry.id)
                        deleteEntryTarget = null
                    },
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteEntryTarget = null }) { Text("Cancel") }
            },
        )
    }

    if (showDeleteRecordDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteRecordDialog = false },
            title = { Text("Delete record?") },
            text = { Text("This record and all of its entries will be permanently deleted.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteRecordDialog = false
                        viewModel.deleteRecord()
                    },
                ) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteRecordDialog = false }) { Text("Cancel") }
            },
        )
    }
}

@Composable
private fun TotalsCard(state: RecordDetailUiState) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            contentColor = MaterialTheme.colorScheme.onPrimaryContainer,
        ),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Text("Remaining", style = MaterialTheme.typography.labelLarge)
            Text(
                Money.format(state.remainingMinor, state.currency),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.SemiBold,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    Text("Deposits", style = MaterialTheme.typography.labelMedium)
                    Text(
                        Money.format(state.totals.depositMinor, state.currency),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Expenses", style = MaterialTheme.typography.labelMedium)
                    Text(
                        Money.format(state.totals.expenseMinor, state.currency),
                        style = MaterialTheme.typography.titleMedium,
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryRow(
    entry: Entry,
    state: RecordDetailUiState,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val isDeposit = entry.type == EntryType.DEPOSIT
    val tint = if (isDeposit) MaterialTheme.trackMintColors.success else MaterialTheme.trackMintColors.danger

    Card(onClick = onClick, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, end = 4.dp, top = 10.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = MaterialTheme.shapes.small,
                color = tint.copy(alpha = 0.14f),
                modifier = Modifier.size(38.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDeposit) Icons.Filled.Add else Icons.Filled.Remove,
                        contentDescription = null,
                        tint = tint,
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(entry.name, style = MaterialTheme.typography.titleSmall)
                Text(
                    Dates.toLocalDate(entry.entryDate).format(DateTimeFormatter.ofPattern("d MMM yyyy")),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            Text(
                text = (if (isDeposit) "+" else "−") + Money.format(entry.amountMinor, state.currency),
                style = MaterialTheme.typography.titleSmall,
                color = tint,
            )
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Filled.DeleteOutline,
                    contentDescription = "Delete entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@Composable
private fun EmptyEntries(isLoaded: Boolean, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            text = if (isLoaded) "No entries yet" else "Loading…",
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            text = "Add a deposit or expense to see totals here.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EntryDialog(
    title: String,
    currency: Currency,
    initialName: String,
    initialType: EntryType,
    initialAmount: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (name: String, type: EntryType, amount: String) -> Unit,
) {
    var name by rememberSaveable { mutableStateOf(initialName) }
    var amount by rememberSaveable { mutableStateOf(initialAmount) }
    var type by rememberSaveable { mutableStateOf(initialType) }
    var submitted by rememberSaveable { mutableStateOf(false) }

    val parsedAmount = Money.parse(amount, currency)
    val nameError = submitted && name.isBlank()
    val amountError = submitted && (parsedAmount == null || parsedAmount <= 0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                    EntryType.entries.forEachIndexed { index, entryType ->
                        SegmentedButton(
                            selected = type == entryType,
                            onClick = { type = entryType },
                            shape = SegmentedButtonDefaults.itemShape(
                                index = index,
                                count = EntryType.entries.size,
                            ),
                            label = {
                                Text(if (entryType == EntryType.DEPOSIT) "Deposit" else "Expense")
                            },
                        )
                    }
                }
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
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("Amount (${currency.code})") },
                    singleLine = true,
                    isError = amountError,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    supportingText = if (amountError) {
                        { Text("Enter a valid amount greater than zero") }
                    } else {
                        null
                    },
                )
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    submitted = true
                    if (name.isNotBlank() && parsedAmount != null && parsedAmount > 0) {
                        onConfirm(name.trim(), type, amount)
                    }
                },
            ) { Text(confirmLabel) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        },
    )
}
