package com.muhib68442.trackmint.core.entry

/** Pure validation and formatting rules for entries. */
object EntryRules {

    const val MAX_NAME_LENGTH = 120
    const val MAX_NOTE_LENGTH = 300

    fun normalizeName(raw: String): String = raw.trim()

    /** Returns a user-facing error for [raw], or null when the name is usable. */
    fun validateName(raw: String): String? {
        val name = normalizeName(raw)
        if (name.isEmpty()) return "Entry name cannot be empty"
        if (name.length > MAX_NAME_LENGTH) return "Entry name is too long (max $MAX_NAME_LENGTH)"
        return null
    }

    /**
     * Notes are optional. Leading/trailing whitespace is dropped and overly
     * long text is clipped so a single paste cannot bloat a row.
     */
    fun normalizeNote(raw: String?): String? =
        raw?.trim()?.take(MAX_NOTE_LENGTH)?.ifBlank { null }
}
