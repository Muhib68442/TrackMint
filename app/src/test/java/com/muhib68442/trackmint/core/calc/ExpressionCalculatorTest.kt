package com.muhib68442.trackmint.core.calc

import java.math.BigDecimal
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class ExpressionCalculatorTest {

    private fun assertEvaluates(expected: String, input: String) {
        val actual = ExpressionCalculator.evaluate(input)
        assertEquals(
            "Expected $input to evaluate to $expected, got $actual",
            0,
            BigDecimal(expected).compareTo(actual),
        )
    }

    @Test
    fun plainNumberIsReturned() {
        assertEvaluates("125.50", "125.50")
    }

    @Test
    fun respectsMultiplicationPrecedence() {
        assertEvaluates("190", "120+35*2")
    }

    @Test
    fun supportsParentheses() {
        assertEvaluates("310", "(120+35)*2")
    }

    @Test
    fun supportsDivision() {
        assertEvaluates("12.5", "100/8")
    }

    @Test
    fun supportsUnaryMinusAndPlus() {
        assertEvaluates("5", "-5+10")
        assertEvaluates("15", "+5+10")
    }

    @Test
    fun ignoresSpacesAndGroupingCommas() {
        assertEvaluates("1000.5", " 1,000.50 ")
    }

    @Test
    fun acceptsCalculatorSymbols() {
        assertEvaluates("190", "120+35×2")
        assertEvaluates("12.5", "100÷8")
    }

    @Test
    fun ignoresLeadingEquals() {
        assertEvaluates("42", "= 40+2")
    }

    @Test
    fun divisionByZeroReturnsNull() {
        assertNull(ExpressionCalculator.evaluate("10/0"))
    }

    @Test
    fun malformedExpressionsReturnNull() {
        assertNull(ExpressionCalculator.evaluate("12++"))
        assertNull(ExpressionCalculator.evaluate(""))
        assertNull(ExpressionCalculator.evaluate("abc"))
        assertNull(ExpressionCalculator.evaluate("(12+3"))
        assertNull(ExpressionCalculator.evaluate("12+"))
        assertNull(ExpressionCalculator.evaluate("12+."))
    }

    @Test
    fun looksLikeExpressionDetectsOperators() {
        assertTrue(ExpressionCalculator.looksLikeExpression("120+35*2"))
        assertTrue(ExpressionCalculator.looksLikeExpression("10-2"))
        assertTrue(ExpressionCalculator.looksLikeExpression("100/4"))
        assertFalse(ExpressionCalculator.looksLikeExpression("1200"))
        assertFalse(ExpressionCalculator.looksLikeExpression("100.50"))
        assertFalse(ExpressionCalculator.looksLikeExpression("-5"))
    }
}
