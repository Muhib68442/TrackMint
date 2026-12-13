package com.muhib68442.trackmint.core.entry

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class EntryRulesTest {

    @Test
    fun `name is trimmed`() {
        assertEquals("Lunch", EntryRules.normalizeName("  Lunch "))
    }

    @Test
    fun `blank name is rejected`() {
        assertEquals("Entry name cannot be empty", EntryRules.validateName("  "))
    }

    @Test
    fun `name over the limit is rejected`() {
        val name = "a".repeat(EntryRules.MAX_NAME_LENGTH + 1)
        assertEquals(
            "Entry name is too long (max ${EntryRules.MAX_NAME_LENGTH})",
            EntryRules.validateName(name),
        )
    }

    @Test
    fun `note is trimmed and blank becomes null`() {
        assertEquals("Paid by card", EntryRules.normalizeNote("  Paid by card  "))
        assertNull(EntryRules.normalizeNote("   "))
        assertNull(EntryRules.normalizeNote(null))
    }

    @Test
    fun `note is clipped to the limit`() {
        val note = "n".repeat(EntryRules.MAX_NOTE_LENGTH + 50)
        assertEquals(EntryRules.MAX_NOTE_LENGTH, EntryRules.normalizeNote(note)?.length)
    }
}
