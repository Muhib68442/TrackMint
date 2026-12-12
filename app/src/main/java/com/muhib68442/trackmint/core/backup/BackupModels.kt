package com.muhib68442.trackmint.core.backup

import kotlinx.serialization.Serializable

/**
 * Versioned, portable backup document. Monetary values are integer minor units
 * in [currencyCode]'s smallest denomination. IDs are export-local and are
 * remapped by the importer.
 */
@Serializable
data class BackupFile(
    val format: String,
    val schemaVersion: Int,
    val appVersion: String,
    val exportedAt: String,
    val currencyCode: String,
    val categories: List<BackupCategory> = emptyList(),
    val records: List<BackupRecord> = emptyList(),
) {
    companion object {
        const val FORMAT = "trackmint-backup"
        const val SCHEMA_VERSION = 2
    }
}

/** Category definition, including the seeded defaults. */
@Serializable
data class BackupCategory(
    val id: Long,
    val name: String,
    /** 0 = expense, 1 = deposit, 2 = both. */
    val type: Int = 0,
    val colorHex: String? = null,
    val iconKey: String? = null,
    val isDefault: Boolean = false,
)

/** A record with its entries nested for readability. */
@Serializable
data class BackupRecord(
    val id: Long,
    val name: String,
    val note: String? = null,
    val colorTag: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val sortOrder: Int = 0,
    val isArchived: Boolean = false,
    val entries: List<BackupEntry> = emptyList(),
)

/** A single deposit or expense. `type` uses the storage encoding: 1/0. */
@Serializable
data class BackupEntry(
    val id: Long,
    val name: String,
    /** 1 = deposit, 0 = expense. */
    val type: Int,
    val amountMinor: Long,
    val categoryId: Long? = null,
    val entryDate: Long,
    val note: String? = null,
    val createdAt: Long,
    val updatedAt: Long,
    val sortOrder: Int = 0,
)

/** Raised for any user-correctable backup problem; the message is shown as-is. */
class BackupException(message: String) : Exception(message)
