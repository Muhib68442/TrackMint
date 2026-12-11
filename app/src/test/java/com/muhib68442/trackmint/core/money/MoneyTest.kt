package com.muhib68442.trackmint.core.money

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Before
import org.junit.Test
import java.util.Locale

class MoneyTest {

    @Before
    fun setUp() {
        Locale.setDefault(Locale.US)
    }

    @Test
    fun `formats BDT with symbol and two decimals`() {
        assertEquals("\u09F3 1,234.56", Money.format(123_456, Currency.BDT))
    }

    @Test
    fun `formats negative amounts with leading sign`() {
        assertEquals("-\u09F3 80.00", Money.format(-8_000, Currency.BDT))
    }

    @Test
    fun `formats JPY without decimals`() {
        assertEquals("\u00A5 1,500", Money.format(1_500, Currency.JPY))
    }

    @Test
    fun `parses grouped input`() {
        assertEquals(123_456L, Money.parse("1,234.56", Currency.BDT))
    }

    @Test
    fun `parses one decimal place`() {
        assertEquals(123_450L, Money.parse("1234.5", Currency.BDT))
    }

    @Test
    fun `parses zero-decimal currency`() {
        assertEquals(100L, Money.parse("100", Currency.JPY))
    }

    @Test
    fun `rejects fractional input for zero-decimal currency`() {
        assertNull(Money.parse("10.5", Currency.JPY))
    }

    @Test
    fun `rejects more precision than currency allows`() {
        assertNull(Money.parse("1.005", Currency.BDT))
    }

    @Test
    fun `rejects negative input`() {
        assertNull(Money.parse("-5", Currency.BDT))
    }

    @Test
    fun `rejects empty and invalid input`() {
        assertNull(Money.parse("", Currency.BDT))
        assertNull(Money.parse("abc", Currency.BDT))
    }

    @Test
    fun `plain string is suitable for editing`() {
        assertEquals("1234.56", Money.toPlainString(123_456, Currency.BDT))
        assertEquals("500", Money.toPlainString(500, Currency.JPY))
    }
}
