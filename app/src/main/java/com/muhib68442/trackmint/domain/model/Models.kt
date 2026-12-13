package com.muhib68442.trackmint.domain.model

/** A named collection of deposits and expenses, e.g. "Tour" or "Household". */
data class Record(
    val id: Long,
    val name: String,
    val note: String?,
    val colorTag: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val sortOrder: Int,
    val isArchived: Boolean,
)

/** A single deposit or expense inside a record. */
data class Entry(
    val id: Long,
    val recordId: Long,
    val name: String,
    val type: EntryType,
    val amountMinor: Long,
    val categoryId: Long?,
    val entryDate: Long,
    val note: String?,
    val createdAt: Long,
    val updatedAt: Long,
    val sortOrder: Int,
)

/** List/dashboard projection with aggregate totals per record. */
data class RecordSummary(
    val id: Long,
    val name: String,
    val note: String?,
    val updatedAt: Long,
    val depositMinor: Long,
    val expenseMinor: Long,
) {
    val remainingMinor: Long get() = depositMinor - expenseMinor
}

/** Aggregate totals for one record. */
data class RecordTotals(
    val depositMinor: Long,
    val expenseMinor: Long,
) {
    val remainingMinor: Long get() = depositMinor - expenseMinor
}

/** Everything needed to bring a deleted record back exactly as it was. */
data class RecordSnapshot(
    val record: Record,
    val entries: List<Entry>,
)

/** A recent deletion that can still be reversed from a snackbar. */
sealed interface Undoable {
    val label: String

    data class EntryDeleted(val entry: Entry) : Undoable {
        override val label: String = "Entry deleted"
    }

    data class RecordDeleted(val snapshot: RecordSnapshot) : Undoable {
        override val label: String = "Record deleted"
    }
}
