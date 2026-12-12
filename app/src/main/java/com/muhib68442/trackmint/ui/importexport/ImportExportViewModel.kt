package com.muhib68442.trackmint.ui.importexport

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.muhib68442.trackmint.core.backup.BackupCodec
import com.muhib68442.trackmint.core.backup.BackupException
import com.muhib68442.trackmint.core.backup.BackupValidator
import com.muhib68442.trackmint.core.backup.ValidationResult
import com.muhib68442.trackmint.core.money.Currency
import com.muhib68442.trackmint.data.backup.BackupFileIO
import com.muhib68442.trackmint.data.backup.BackupManager
import com.muhib68442.trackmint.data.backup.ImportMode
import com.muhib68442.trackmint.data.backup.ImportSummary
import com.muhib68442.trackmint.domain.repository.SettingsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import java.io.IOException
import javax.inject.Inject
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ExportFormat { JSON, CSV }

data class PendingImport(
    val validation: ValidationResult,
    val fileName: String?,
) {
    val recordCount: Int get() = validation.backup.records.size
    val entryCount: Int get() = validation.backup.records.sumOf { it.entries.size }
    val warnings: List<String> get() = validation.warnings
}

data class ImportExportUiState(
    val records: Int = 0,
    val entries: Int = 0,
    val currency: Currency = Currency.BDT,
    val busy: Boolean = false,
    val pendingImport: PendingImport? = null,
    val summary: ImportSummary? = null,
    val error: String? = null,
)

@HiltViewModel
class ImportExportViewModel @Inject constructor(
    private val backupManager: BackupManager,
    private val fileIO: BackupFileIO,
    settingsRepository: SettingsRepository,
) : ViewModel() {

    private val local = MutableStateFlow(ImportExportUiState())
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages = _messages.receiveAsFlow()

    val state: StateFlow<ImportExportUiState> = combine(
        local,
        backupManager.stats,
        settingsRepository.settings,
    ) { current, stats, settings ->
        current.copy(
            records = stats.records,
            entries = stats.entries,
            currency = settings.currency,
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = ImportExportUiState(),
    )

    fun exportJson(uri: Uri) = export(uri, ExportFormat.JSON)

    fun exportCsv(uri: Uri) = export(uri, ExportFormat.CSV)

    private fun export(uri: Uri, format: ExportFormat) = viewModelScope.launch {
        local.update { it.copy(busy = true, error = null) }
        runCatching {
            when (format) {
                ExportFormat.JSON -> fileIO.write(
                    uri = uri,
                    text = BackupCodec.encode(backupManager.exportDocument()),
                )
                ExportFormat.CSV -> fileIO.write(
                    uri = uri,
                    text = backupManager.exportCsv(),
                    withBom = true,
                )
            }
            fileIO.displayName(uri)
        }.onSuccess { name ->
            _messages.send(if (name.isNullOrBlank()) "File saved" else "Saved $name")
        }.onFailure { throwable ->
            local.update { it.copy(error = throwable.exportMessage()) }
        }
        local.update { it.copy(busy = false) }
    }

    fun readImport(uri: Uri) = viewModelScope.launch {
        local.update { it.copy(busy = true, error = null) }
        runCatching {
            val name = fileIO.displayName(uri)
            val raw = BackupCodec.decode(fileIO.read(uri))
            PendingImport(
                validation = BackupValidator.validate(raw, System.currentTimeMillis()),
                fileName = name,
            )
        }.onSuccess { pending ->
            local.update { it.copy(pendingImport = pending) }
        }.onFailure { throwable ->
            local.update { it.copy(error = throwable.importMessage()) }
        }
        local.update { it.copy(busy = false) }
    }

    fun confirmImport(mode: ImportMode) = viewModelScope.launch {
        val pending = local.value.pendingImport ?: return@launch
        local.update { it.copy(busy = true, pendingImport = null, error = null) }
        runCatching {
            backupManager.importDocument(pending.validation, mode)
        }.onSuccess { summary ->
            local.update { it.copy(summary = summary) }
        }.onFailure { throwable ->
            local.update { it.copy(error = throwable.importMessage()) }
        }
        local.update { it.copy(busy = false) }
    }

    fun dismissImport() {
        local.update { it.copy(pendingImport = null) }
    }

    fun dismissSummary() {
        local.update { it.copy(summary = null) }
    }

    fun dismissError() {
        local.update { it.copy(error = null) }
    }

    fun clearAll() = viewModelScope.launch {
        local.update { it.copy(busy = true, error = null) }
        runCatching { backupManager.clearAll() }
            .onSuccess { _messages.send("All data deleted") }
            .onFailure { throwable -> local.update { it.copy(error = throwable.importMessage()) } }
        local.update { it.copy(busy = false) }
    }

    private fun Throwable.exportMessage(): String = when (this) {
        is BackupException -> message ?: "Could not export your data."
        is IOException -> "Could not write the file. Try a different location."
        else -> message ?: "Could not export your data."
    }

    private fun Throwable.importMessage(): String = when (this) {
        is BackupException -> message ?: "Could not read this backup."
        is IOException -> "Could not read the file."
        else -> message ?: "Could not read this backup."
    }
}
