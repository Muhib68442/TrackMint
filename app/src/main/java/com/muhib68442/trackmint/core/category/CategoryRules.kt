package com.muhib68442.trackmint.core.category

/** Pure validation and formatting rules for user-created categories. */
object CategoryRules {

    const val MAX_NAME_LENGTH = 40

    /** Trims the name and collapses runs of whitespace into single spaces. */
    fun normalizeName(raw: String): String =
        raw.trim().replace(WHITESPACE, " ")

    /**
     * Returns a user-facing error for [raw], or null when the name is usable.
     *
     * @param existingNames every category name already stored.
     * @param ignoredName the current name when editing, so a rename that keeps
     *   (or only re-spaces) its own name is not treated as a duplicate.
     */
    fun validateName(
        raw: String,
        existingNames: List<String>,
        ignoredName: String? = null,
    ): String? {
        val name = normalizeName(raw)
        if (name.isEmpty()) return "Enter a category name"
        if (name.length > MAX_NAME_LENGTH) return "Name is too long (max $MAX_NAME_LENGTH)"
        val ignored = ignoredName?.let { normalizeName(it).lowercase() }
        val duplicate = existingNames.any { existing ->
            val candidate = normalizeName(existing).lowercase()
            candidate == name.lowercase() && candidate != ignored
        }
        if (duplicate) return "A category with this name already exists"
        return null
    }

    private val WHITESPACE = Regex("\\s+")
}
