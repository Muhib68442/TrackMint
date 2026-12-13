package com.muhib68442.trackmint.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.outlined.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.outlined.Calculate
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.FilterList
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.muhib68442.trackmint.core.calc.ExpressionCalculator
import com.muhib68442.trackmint.core.entry.EntryRules
import com.muhib68442.trackmint.core.filter.EntryFilter
import com.muhib68442.trackmint.core.filter.EntrySort
import com.muhib68442.trackmint.core.filter.EntryTypeFilter
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.core.money.Money
import com.muhib68442.trackmint.core.share.InvoiceFormatter
import com.muhib68442.trackmint.core.share.InvoiceLine
import com.muhib68442.trackmint.core.sound.rememberClickSound
import com.muhib68442.trackmint.core.time.Dates
import com.muhib68442.trackmint.domain.model.Category
import com.muhib68442.trackmint.domain.model.Entry
import com.muhib68442.trackmint.domain.model.EntryType
import com.muhib68442.trackmint.ui.components.CalculatorDialog
import com.muhib68442.trackmint.ui.components.ConfirmDialog
import com.muhib68442.trackmint.ui.components.EmptyState
import com.muhib68442.trackmint.ui.components.PrimaryButton
import com.muhib68442.trackmint.ui.components.SearchField
import com.muhib68442.trackmint.ui.components.SecondaryButton
import com.muhib68442.trackmint.ui.components.SectionHeader
import com.muhib68442.trackmint.ui.components.TrackMintCard
import com.muhib68442.trackmint.ui.components.TrackMintTextField
import com.muhib68442.trackmint.ui.recorddetail.RecordDetailEvent
import com.muhib68442.trackmint.ui.recorddetail.RecordDetailUiState
import com.muhib68442.trackmint.ui.recorddetail.RecordDetailViewModel
import com.muhib68442.trackmint.ui.theme.trackMintColors
import java.math.RoundingMode
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordDetailScreen(
    onBack: () -> Unit,
    viewModel: RecordDetailViewModel = hiltViewModel(),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val clickSound = rememberClickSound()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var showAddSheet by rememberSaveable { mutableStateOf(false) }
    var editTarget by remember { mutableStateOf<Entry?>(null) }
    var deleteEntryTarget by remember { mutableStateOf<Entry?>(null) }
    var showDeleteRecordDialog by rememberSaveable { mutableStateOf(false) }
    var showShareSheet by rememberSaveable { mutableStateOf(false) }
    var entryQuery by rememberSaveable { mutableStateOf("") }
    var typeFilter by rememberSaveable { mutableStateOf(EntryTypeFilter.ALL) }
    var categoryFilter by rememberSaveable { mutableLongStateOf(NO_CATEGORY) }
    var entrySort by rememberSaveable { mutableStateOf(EntrySort.NEWEST) }
    var searchVisible by rememberSaveable { mutableStateOf(false) }
    var showSortDialog by rememberSaveable { mutableStateOf(false) }
    var showCategoryDialog by rememberSaveable { mutableStateOf(false) }

    val invoiceText = remember(state.record, state.entries, state.totals, state.currency) {
        val record = state.record ?: return@remember ""
        val entryDateFormatter = DateTimeFormatter.ofPattern("d MMM", Locale.getDefault())
        InvoiceFormatter.build(
            recordName = record.name,
            recordId = record.id,
            note = record.note,
            generatedLabel = Dates.today().format(
                DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.getDefault()),
            ),
            lines = state.entries.map { entry ->
                InvoiceLine(
                    name = entry.name,
                    type = entry.type,
                    amountMinor = entry.amountMinor,
                    dateLabel = Dates.toLocalDate(entry.entryDate).format(entryDateFormatter),
                )
            },
            depositsMinor = state.totals.depositMinor,
            expensesMinor = state.totals.expenseMinor,
            currency = state.currency,
        )
    }

    val categoryNames = remember(state.categories) {
        state.categories.associate { it.id to it.name }
    }

    val visibleEntries = remember(
        state.entries,
        entryQuery,
        typeFilter,
        categoryFilter,
        entrySort,
        categoryNames,
    ) {
        EntryFilter.filterAndSort(
            entries = state.entries,
            query = entryQuery,
            type = typeFilter,
            categoryId = categoryFilter.takeIf { it > 0 },
            categoryNames = categoryNames,
            sort = entrySort,
        )
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            when (event) {
                is RecordDetailEvent.Message -> snackbarHostState.showSnackbar(event.text)
                RecordDetailEvent.RecordDeleted -> onBack()
            }
        }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            RecordHeader(
                name = state.record?.name ?: "Record",
                onBack = onBack,
                canShare = state.record != null && state.entries.isNotEmpty(),
                onShare = { showShareSheet = true },
                onDelete = { showDeleteRecordDialog = true },
                searchVisible = searchVisible,
                sort = entrySort,
                typeFilter = typeFilter,
                categoryLabel = if (categoryFilter > 0) {
                    categoryNames[categoryFilter] ?: "Category"
                } else {
                    "All"
                },
                controlsActive = categoryFilter > 0 ||
                    searchVisible ||
                    typeFilter != EntryTypeFilter.ALL,
                onSearch = {
                    searchVisible = !searchVisible
                    if (!searchVisible) entryQuery = ""
                },
                onSort = { showSortDialog = true },
                onCategory = { showCategoryDialog = true },
                onType = { typeFilter = it },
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
                text = { Text("Add entry") },
            )
        },
    ) { innerPadding ->
        if (state.entries.isEmpty()) {
            EmptyState(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                title = if (state.isLoading) "Loading…" else "No entries yet",
                message = if (state.isLoading) {
                    "Fetching this record."
                } else {
                    "Add a deposit or expense to see totals here."
                },
                icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                action = {
                    if (!state.isLoading) {
                        Spacer(Modifier.height(10.dp))
                        PrimaryButton(
                            text = "Add your first entry",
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
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                item { TotalsHero(state) }
                item { SectionHeader("Entries") }
                if (searchVisible) {
                    item(key = "entry-search") {
                        SearchField(
                            value = entryQuery,
                            onValueChange = { entryQuery = it },
                            placeholder = "Search entries",
                        )
                    }
                }
                if (visibleEntries.isEmpty()) {
                    item(key = "no-entry-matches") {
                        EmptyState(
                            title = "No matching entries",
                            message = "Adjust the search or filters to see more.",
                            icon = Icons.AutoMirrored.Outlined.ReceiptLong,
                            action = {
                                Spacer(Modifier.height(10.dp))
                                PrimaryButton(
                                    text = "Clear filters",
                                    onClick = {
                                        entryQuery = ""
                                        typeFilter = EntryTypeFilter.ALL
                                        categoryFilter = NO_CATEGORY
                                        entrySort = EntrySort.NEWEST
                                    },
                                    modifier = Modifier.fillMaxWidth(0.7f),
                                )
                            },
                        )
                    }
                } else {
                    items(visibleEntries, key = { it.id }) { entry ->
                        EntryCard(
                            entry = entry,
                            currency = state.currency,
                            categoryName = entry.categoryId?.let(categoryNames::get),
                            onClick = { editTarget = entry },
                            onDelete = { deleteEntryTarget = entry },
                        )
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        EntrySheet(
            title = "Add entry",
            subtitle = "Record a deposit or an expense.",
            currency = state.currency,
            initialName = "",
            initialType = EntryType.EXPENSE,
            initialAmount = "",
            initialDateMillis = Dates.todayNoonMillis(),
            initialNote = "",
            initialCategoryId = null,
            categories = state.categories,
            confirmLabel = "Add entry",
            onDismiss = { showAddSheet = false },
            onConfirm = { name, type, amount, entryDate, note, categoryId ->
                viewModel.addEntry(name, type, amount, entryDate, note, categoryId)
                showAddSheet = false
            },
        )
    }

    editTarget?.let { entry ->
        EntrySheet(
            title = "Edit entry",
            subtitle = "Update the details of this entry.",
            currency = state.currency,
            initialName = entry.name,
            initialType = entry.type,
            initialAmount = Money.toPlainString(entry.amountMinor, state.currency),
            initialDateMillis = entry.entryDate,
            initialNote = entry.note.orEmpty(),
            initialCategoryId = entry.categoryId,
            categories = state.categories,
            confirmLabel = "Save changes",
            onDismiss = { editTarget = null },
            onConfirm = { name, type, amount, entryDate, note, categoryId ->
                viewModel.updateEntry(entry.id, name, type, amount, entryDate, note, categoryId)
                editTarget = null
            },
        )
    }

    deleteEntryTarget?.let { entry ->
        ConfirmDialog(
            title = "Delete entry?",
            message = "\"${entry.name}\" will be removed from this record. You can undo right after.",
            onConfirm = {
                viewModel.deleteEntry(entry.id)
                deleteEntryTarget = null
            },
            onDismiss = { deleteEntryTarget = null },
        )
    }

    if (showDeleteRecordDialog) {
        ConfirmDialog(
            title = "Delete record?",
            message = "This record and all of its entries will be deleted. You can undo right after.",
            onConfirm = {
                showDeleteRecordDialog = false
                viewModel.deleteRecord()
            },
            onDismiss = { showDeleteRecordDialog = false },
        )
    }

    if (showSortDialog) {
        EntrySortDialog(
            sort = entrySort,
            onSelect = {
                entrySort = it
                showSortDialog = false
            },
            onDismiss = { showSortDialog = false },
        )
    }

    if (showCategoryDialog) {
        EntryCategoryDialog(
            categories = state.categories,
            selectedCategoryId = categoryFilter.takeIf { it > 0 },
            onSelect = {
                categoryFilter = it ?: NO_CATEGORY
                showCategoryDialog = false
            },
            onDismiss = { showCategoryDialog = false },
        )
    }

    if (showShareSheet && invoiceText.isNotEmpty()) {
        InvoiceSheet(
            invoiceText = invoiceText,
            onDismiss = { showShareSheet = false },
            onCopy = {
                val clipboard =
                    context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
                clipboard?.setPrimaryClip(ClipData.newPlainText("TrackMint invoice", invoiceText))
                showShareSheet = false
                scope.launch { snackbarHostState.showSnackbar("Invoice copied") }
            },
            onShare = {
                val send = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_TEXT, invoiceText)
                }
                context.startActivity(Intent.createChooser(send, "Share invoice"))
                showShareSheet = false
            },
        )
    }
}

@Composable
private fun RecordHeader(
    name: String,
    onBack: () -> Unit,
    canShare: Boolean,
    onShare: () -> Unit,
    onDelete: () -> Unit,
    searchVisible: Boolean,
    sort: EntrySort,
    typeFilter: EntryTypeFilter,
    categoryLabel: String,
    controlsActive: Boolean,
    onSearch: () -> Unit,
    onSort: () -> Unit,
    onCategory: () -> Unit,
    onType: (EntryTypeFilter) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Surface(
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            modifier = Modifier.size(42.dp),
        ) {
            IconButton(onClick = onBack) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Back",
                    tint = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = name,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = "Record details",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (canShare) {
            IconButton(onClick = onShare) {
                Icon(
                    imageVector = Icons.Outlined.Share,
                    contentDescription = "Share invoice",
                    tint = MaterialTheme.colorScheme.primary,
                )
            }
        }
        IconButton(onClick = onDelete) {
            Icon(
                imageVector = Icons.Filled.DeleteOutline,
                contentDescription = "Delete record",
                tint = MaterialTheme.trackMintColors.danger,
            )
        }
        RecordOptionsMenu(
            searchVisible = searchVisible,
            sort = sort,
            typeFilter = typeFilter,
            categoryLabel = categoryLabel,
            controlsActive = controlsActive,
            onSearch = onSearch,
            onSort = onSort,
            onCategory = onCategory,
            onType = onType,
        )
    }
}

@Composable
private fun TotalsHero(state: RecordDetailUiState) {
    val spentFraction = if (state.totals.depositMinor > 0) {
        (state.totals.expenseMinor.toFloat() / state.totals.depositMinor.toFloat()).coerceIn(0f, 1f)
    } else {
        0f
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Brush.linearGradient(MaterialTheme.trackMintColors.heroGradient)),
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(150.dp)
                .background(Color.White.copy(alpha = 0.07f), CircleShape),
        )
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            Text(
                text = "Remaining",
                style = MaterialTheme.typography.labelLarge,
                color = Color.White.copy(alpha = 0.82f),
            )
            Text(
                text = Money.format(state.remainingMinor, state.currency),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
            )
            Spacer(Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                HeroStat(
                    label = "Deposits",
                    value = Money.format(state.totals.depositMinor, state.currency),
                    modifier = Modifier.weight(1f),
                )
                HeroStat(
                    label = "Expenses",
                    value = Money.format(state.totals.expenseMinor, state.currency),
                    modifier = Modifier.weight(1f),
                )
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { spentFraction },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.2f),
            )
        }
    }
}

@Composable
private fun HeroStat(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = Color.White.copy(alpha = 0.14f),
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.8f),
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleSmall,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun RecordOptionsMenu(
    searchVisible: Boolean,
    sort: EntrySort,
    typeFilter: EntryTypeFilter,
    categoryLabel: String,
    controlsActive: Boolean,
    onSearch: () -> Unit,
    onSort: () -> Unit,
    onCategory: () -> Unit,
    onType: (EntryTypeFilter) -> Unit,
) {
    val clickSound = rememberClickSound()
    var menuOpen by remember { mutableStateOf(false) }
    var showTypes by remember { mutableStateOf(false) }

    Box {
        IconButton(
            onClick = {
                clickSound()
                showTypes = false
                menuOpen = true
            },
        ) {
            Icon(
                imageVector = Icons.Filled.MoreVert,
                contentDescription = "Entry options",
                tint = if (controlsActive) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
            )
        }
        DropdownMenu(
            expanded = menuOpen,
            onDismissRequest = {
                menuOpen = false
                showTypes = false
            },
        ) {
            if (showTypes) {
                DropdownMenuItem(
                    text = { Text("Type") },
                    leadingIcon = {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null)
                    },
                    onClick = { showTypes = false },
                )
                HorizontalDivider()
                EntryTypeFilter.entries.forEach { option ->
                    DropdownMenuItem(
                        text = { Text(option.label) },
                        trailingIcon = {
                            if (option == typeFilter) {
                                Icon(
                                    imageVector = Icons.Filled.Check,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                )
                            }
                        },
                        onClick = {
                            menuOpen = false
                            showTypes = false
                            onType(option)
                        },
                    )
                }
            } else {
                DropdownMenuItem(
                    text = { Text(if (searchVisible) "Hide search" else "Search") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Search, contentDescription = null)
                    },
                    onClick = {
                        menuOpen = false
                        onSearch()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Sort · ${sort.label}") },
                    leadingIcon = {
                        Icon(Icons.Filled.SwapVert, contentDescription = null)
                    },
                    onClick = {
                        menuOpen = false
                        onSort()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Category · $categoryLabel") },
                    leadingIcon = {
                        Icon(Icons.Outlined.FilterList, contentDescription = null)
                    },
                    onClick = {
                        menuOpen = false
                        onCategory()
                    },
                )
                DropdownMenuItem(
                    text = { Text("Type · ${typeFilter.label}") },
                    leadingIcon = {
                        Icon(Icons.Outlined.Category, contentDescription = null)
                    },
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                        )
                    },
                    onClick = { showTypes = true },
                )
            }
        }
    }
}

@Composable
private fun EntrySortDialog(
    sort: EntrySort,
    onSelect: (EntrySort) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Sort entries", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState())) {
                EntrySort.entries.forEach { option ->
                    SelectableRow(
                        selected = option == sort,
                        label = option.label,
                        onClick = { onSelect(option) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        },
    )
}

@Composable
private fun EntryCategoryDialog(
    categories: List<Category>,
    selectedCategoryId: Long?,
    onSelect: (Long?) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        shape = MaterialTheme.shapes.extraLarge,
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        title = { Text("Filter by category", fontWeight = FontWeight.SemiBold) },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 420.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                SelectableRow(
                    selected = selectedCategoryId == null,
                    label = "All categories",
                    onClick = { onSelect(null) },
                )
                categories.forEach { category ->
                    SelectableRow(
                        selected = selectedCategoryId == category.id,
                        label = category.name,
                        onClick = { onSelect(category.id) },
                    )
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Done") }
        },
    )
}

@Composable
private fun SelectableRow(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
) {
    val clickSound = rememberClickSound()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                clickSound()
                onClick()
            }
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        RadioButton(selected = selected, onClick = onClick)
        Text(text = label, style = MaterialTheme.typography.bodyLarge)
    }
}

@Composable
private fun EntryCard(
    entry: Entry,
    currency: Currency,
    categoryName: String?,
    onClick: () -> Unit,
    onDelete: () -> Unit,
) {
    val isDeposit = entry.type == EntryType.DEPOSIT
    val tint = if (isDeposit) {
        MaterialTheme.trackMintColors.success
    } else {
        MaterialTheme.trackMintColors.danger
    }
    val soft = if (isDeposit) {
        MaterialTheme.trackMintColors.successSoft
    } else {
        MaterialTheme.trackMintColors.dangerSoft
    }

    TrackMintCard(
        modifier = Modifier.fillMaxWidth(),
        onClick = onClick,
        contentPadding = PaddingValues(start = 14.dp, top = 12.dp, bottom = 12.dp, end = 6.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = soft,
                modifier = Modifier.size(42.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (isDeposit) Icons.Filled.Add else Icons.Filled.Remove,
                        contentDescription = null,
                        tint = tint,
                        modifier = Modifier.size(20.dp),
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = entry.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                Text(
                    text = buildString {
                        append(
                            Dates.toLocalDate(entry.entryDate).format(
                                DateTimeFormatter.ofPattern("d MMM yyyy", Locale.getDefault()),
                            ),
                        )
                        if (!categoryName.isNullOrBlank()) {
                            append(" · ")
                            append(categoryName)
                        }
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (!entry.note.isNullOrBlank()) {
                    Text(
                        text = entry.note,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Text(
                text = (if (isDeposit) "+" else "−") + Money.format(entry.amountMinor, currency),
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = tint,
            )
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Filled.DeleteOutline,
                    contentDescription = "Delete entry",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun EntrySheet(
    title: String,
    subtitle: String,
    currency: Currency,
    initialName: String,
    initialType: EntryType,
    initialAmount: String,
    initialDateMillis: Long,
    initialNote: String,
    initialCategoryId: Long?,
    categories: List<Category>,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: (
        name: String,
        type: EntryType,
        amount: String,
        entryDateMillis: Long,
        note: String?,
        categoryId: Long?,
    ) -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val clickSound = rememberClickSound()
    var name by rememberSaveable(initialName) { mutableStateOf(initialName) }
    var amount by rememberSaveable(initialAmount) { mutableStateOf(initialAmount) }
    var type by rememberSaveable(initialType) { mutableStateOf(initialType) }
    var note by rememberSaveable(initialNote) { mutableStateOf(initialNote) }
    var categoryId by rememberSaveable(initialCategoryId) {
        mutableLongStateOf(initialCategoryId ?: NO_CATEGORY)
    }
    var entryDateMillis by rememberSaveable(initialDateMillis) {
        mutableLongStateOf(initialDateMillis)
    }
    var submitted by rememberSaveable { mutableStateOf(false) }
    var showCalculator by remember { mutableStateOf(false) }
    var showDatePicker by rememberSaveable { mutableStateOf(false) }

    val entryDate = Dates.toLocalDate(entryDateMillis)
    val applicableCategories = categories.filter { it.type.appliesTo(type) }
    val selectType: (EntryType) -> Unit = { newType ->
        type = newType
        categoryId = categoryId.takeIf { id ->
            categories.firstOrNull { it.id == id }?.type?.appliesTo(newType) == true
        } ?: NO_CATEGORY
    }

    val parsedAmount = evaluateAmountInput(amount, currency)?.takeIf { it > 0 }
    val nameError = submitted && name.isBlank()
    val amountError = submitted && parsedAmount == null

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
                .verticalScroll(rememberScrollState())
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

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                TypeCard(
                    label = "Expense",
                    icon = Icons.Filled.Remove,
                    selected = type == EntryType.EXPENSE,
                    accent = MaterialTheme.trackMintColors.danger,
                    soft = MaterialTheme.trackMintColors.dangerSoft,
                    modifier = Modifier.weight(1f),
                    onClick = { selectType(EntryType.EXPENSE) },
                )
                TypeCard(
                    label = "Deposit",
                    icon = Icons.Filled.Add,
                    selected = type == EntryType.DEPOSIT,
                    accent = MaterialTheme.trackMintColors.success,
                    soft = MaterialTheme.trackMintColors.successSoft,
                    modifier = Modifier.weight(1f),
                    onClick = { selectType(EntryType.DEPOSIT) },
                )
            }

            TrackMintTextField(
                value = amount,
                onValueChange = { amount = it },
                label = "Amount",
                keyboardType = KeyboardType.Decimal,
                isError = amountError,
                supportingText = "Enter a valid amount greater than zero",
                textStyle = MaterialTheme.typography.headlineSmall,
                leading = {
                    Text(
                        text = currency.symbol.ifBlank { currency.code },
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                },
                trailing = {
                    IconButton(onClick = { showCalculator = true }) {
                        Icon(
                            imageVector = Icons.Outlined.Calculate,
                            contentDescription = "Open calculator",
                            tint = MaterialTheme.colorScheme.primary,
                        )
                    }
                },
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("+", "−", "×", "÷").forEach { symbol ->
                    CalcKey(
                        label = symbol,
                        modifier = Modifier.weight(1f),
                        onClick = { amount += symbol },
                    )
                }
                CalcKey(
                    label = "Delete last digit",
                    icon = Icons.AutoMirrored.Filled.Backspace,
                    modifier = Modifier.weight(1f),
                    onClick = { amount = amount.dropLast(1) },
                )
            }

            if (ExpressionCalculator.looksLikeExpression(amount) && parsedAmount != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.trackMintColors.successSoft,
                ) {
                    Text(
                        text = "= ${Money.format(parsedAmount, currency)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.trackMintColors.success,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    )
                }
            }

            TrackMintTextField(
                value = name,
                onValueChange = { name = it },
                label = "What was it for?",
                isError = nameError,
                supportingText = "Name is required",
            )

            if (applicableCategories.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = "Category",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        applicableCategories.forEach { category ->
                            val selected = category.id == categoryId
                            FilterChip(
                                selected = selected,
                                onClick = {
                                    clickSound()
                                    categoryId = if (selected) NO_CATEGORY else category.id
                                },
                                label = { Text(category.name) },
                                shape = RoundedCornerShape(10.dp),
                                colors = FilterChipDefaults.filterChipColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                ),
                            )
                        }
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Date",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable {
                            clickSound()
                            showDatePicker = true
                        }
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(20.dp),
                    )
                    Text(
                        text = entryDate.format(
                            DateTimeFormatter.ofPattern("EEE, d MMM yyyy", Locale.getDefault()),
                        ),
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f),
                    )
                    Text(
                        text = "Change",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                    )
                }
            }

            TrackMintTextField(
                value = note,
                onValueChange = { note = it.take(EntryRules.MAX_NOTE_LENGTH) },
                label = "Note (optional)",
                singleLine = false,
                minLines = 2,
            )

            Spacer(Modifier.height(2.dp))
            PrimaryButton(
                text = confirmLabel,
                onClick = {
                    submitted = true
                    if (name.isNotBlank() && parsedAmount != null) {
                        onConfirm(
                            name.trim(),
                            type,
                            Money.toPlainString(parsedAmount, currency),
                            entryDateMillis,
                            note,
                            categoryId.takeIf { it > 0 },
                        )
                    }
                },
            )
        }
    }

    if (showCalculator) {
        CalculatorDialog(
            currency = currency,
            initialExpression = amount,
            onDismiss = { showCalculator = false },
            onUse = { resolved ->
                amount = resolved
                showCalculator = false
            },
        )
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = Dates.dateToUtcMillis(entryDate),
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { selected ->
                            entryDateMillis = Dates.dateNoonMillis(Dates.utcMillisToDate(selected))
                        }
                        showDatePicker = false
                    },
                ) {
                    Text("Set date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            },
        ) {
            DatePicker(state = datePickerState, showModeToggle = false)
        }
    }
}

@Composable
private fun TypeCard(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    accent: Color,
    soft: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val shape = RoundedCornerShape(12.dp)
    val clickSound = rememberClickSound()
    Box(
        modifier = modifier
            .height(72.dp)
            .clip(shape)
            .background(if (selected) soft else MaterialTheme.colorScheme.surfaceContainerHigh)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) accent else MaterialTheme.colorScheme.outlineVariant,
                shape = shape,
            )
            .clickable {
                clickSound()
                onClick()
            }
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Surface(
                shape = CircleShape,
                color = accent.copy(alpha = 0.16f),
                modifier = Modifier.size(34.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accent,
                        modifier = Modifier.size(18.dp),
                    )
                }
            }
            Text(
                text = label,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
                color = if (selected) accent else MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
private fun CalcKey(
    label: String,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    onClick: () -> Unit,
) {
    val clickSound = rememberClickSound()
    Box(
        modifier = modifier
            .height(40.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .clickable {
                clickSound()
                onClick()
            },
        contentAlignment = Alignment.Center,
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.size(18.dp),
            )
        } else {
            Text(
                text = label,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

/** Resolves a plain amount or a mini-calculator expression to minor units. */
private fun evaluateAmountInput(input: String, currency: Currency): Long? {
    val evaluated = ExpressionCalculator.evaluate(input) ?: return null
    if (evaluated.signum() <= 0) return null
    val rounded = evaluated.setScale(currency.decimals, RoundingMode.HALF_UP)
    return Money.parse(rounded.toPlainString(), currency)
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun InvoiceSheet(
    invoiceText: String,
    onDismiss: () -> Unit,
    onCopy: () -> Unit,
    onShare: () -> Unit,
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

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
                .navigationBarsPadding()
                .padding(horizontal = 22.dp)
                .padding(bottom = 22.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Share invoice",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.SemiBold,
                )
                Text(
                    text = "Invoice-style summary of this record.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
            ) {
                Text(
                    text = invoiceText,
                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 300.dp)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                SecondaryButton(
                    text = "Copy",
                    onClick = onCopy,
                    modifier = Modifier.weight(1f),
                )
                PrimaryButton(
                    text = "Share",
                    onClick = onShare,
                    modifier = Modifier.weight(1f),
                )
            }
        }
    }
}

/** Sentinel for "no category selected" in saveable sheet state. */
private const val NO_CATEGORY = -1L
