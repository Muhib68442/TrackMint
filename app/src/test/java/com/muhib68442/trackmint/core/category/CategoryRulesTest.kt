package com.muhib68442.trackmint.core.category

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class CategoryRulesTest {

    @Test
    fun `normalize trims and collapses whitespace`() {
        assertEquals("Eating out", CategoryRules.normalizeName("  Eating   out \t"))
    }

    @Test
    fun `blank name is rejected`() {
        assertEquals("Enter a category name", CategoryRules.validateName("   ", emptyList()))
    }

    @Test
    fun `name at the limit is accepted`() {
        val name = "a".repeat(CategoryRules.MAX_NAME_LENGTH)
        assertNull(CategoryRules.validateName(name, emptyList()))
    }

    @Test
    fun `name over the limit is rejected`() {
        val name = "a".repeat(CategoryRules.MAX_NAME_LENGTH + 1)
        assertEquals(
            "Name is too long (max ${CategoryRules.MAX_NAME_LENGTH})",
            CategoryRules.validateName(name, emptyList()),
        )
    }

    @Test
    fun `duplicate names are rejected ignoring case and spacing`() {
        assertEquals(
            "A category with this name already exists",
            CategoryRules.validateName("  FOOD ", listOf("Food", "Transport")),
        )
    }

    @Test
    fun `editing keeps its own name`() {
        assertNull(CategoryRules.validateName("Food", listOf("Food", "Transport"), ignoredName = "Food"))
        assertNull(CategoryRules.validateName("  Food ", listOf("Food"), ignoredName = "Food"))
    }

    @Test
    fun `editing may not take another category name`() {
        assertEquals(
            "A category with this name already exists",
            CategoryRules.validateName("Transport", listOf("Food", "Transport"), ignoredName = "Food"),
        )
    }

    @Test
    fun `unique name is accepted`() {
        assertNull(CategoryRules.validateName("Travel", listOf("Food", "Transport")))
    }
}
