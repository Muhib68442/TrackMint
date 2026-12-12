package com.muhib68442.trackmint.core.calc

import java.math.BigDecimal
import java.math.RoundingMode

/**
 * Safe arithmetic evaluator behind the amount field's mini calculator.
 *
 * Supports `+`, `-`, `*`, `/`, parentheses, unary signs and decimal numbers.
 * Returns `null` for invalid expressions, so the UI can simply fall back to
 * normal amount parsing. No scripting, no `eval` — just a tiny recursive
 * descent parser.
 */
object ExpressionCalculator {

    private const val MAX_INPUT_LENGTH = 64
    private const val RESULT_SCALE = 10

    /** Evaluates [input] or returns `null` when it is not a valid expression. */
    fun evaluate(input: String): BigDecimal? {
        val normalized = normalize(input)
        if (normalized.isEmpty() || normalized.length > MAX_INPUT_LENGTH) return null
        if (normalized.any { it !in "0123456789.+-*/()" }) return null

        return try {
            val parser = Parser(normalized)
            val value = parser.parseExpression()
            parser.skipSpaces()
            if (!parser.atEnd) return null
            if (value.scale() > RESULT_SCALE) {
                value.setScale(RESULT_SCALE, RoundingMode.HALF_UP)
            } else {
                value
            }
        } catch (_: ArithmeticException) {
            null
        } catch (_: IllegalArgumentException) {
            null
        }
    }

    /** True when [input] contains an operator, i.e. a preview is useful. */
    fun looksLikeExpression(input: String): Boolean {
        val body = normalize(input)
        if (body.length < 2) return false
        return body.drop(1).any { it == '+' || it == '-' || it == '*' || it == '/' }
    }

    private fun normalize(input: String): String = input
        .trim()
        .removePrefix("=")
        .replace("×", "*")
        .replace("÷", "/")
        .replace("−", "-")
        .replace("\u2013", "-")
        .replace(",", "")
        .filter { !it.isWhitespace() }

    private class Parser(private val text: String) {

        private var pos = 0

        val atEnd: Boolean get() = pos >= text.length

        fun parseExpression(): BigDecimal {
            var value = parseTerm()
            while (true) {
                skipSpaces()
                val op = peek() ?: return value
                if (op != '+' && op != '-') return value
                pos++
                val rhs = parseTerm()
                value = if (op == '+') value.add(rhs) else value.subtract(rhs)
            }
        }

        private fun parseTerm(): BigDecimal {
            var value = parseFactor()
            while (true) {
                skipSpaces()
                val op = peek() ?: return value
                if (op != '*' && op != '/') return value
                pos++
                val rhs = parseFactor()
                value = if (op == '*') {
                    value.multiply(rhs)
                } else {
                    if (rhs.signum() == 0) throw ArithmeticException("Division by zero")
                    value.divide(rhs, RESULT_SCALE, RoundingMode.HALF_UP)
                }
            }
        }

        private fun parseFactor(): BigDecimal {
            skipSpaces()
            val c = peek() ?: throw IllegalArgumentException("Unexpected end")
            return when (c) {
                '+' -> {
                    pos++
                    parseFactor()
                }
                '-' -> {
                    pos++
                    parseFactor().negate()
                }
                '(' -> {
                    pos++
                    val value = parseExpression()
                    skipSpaces()
                    if (peek() != ')') throw IllegalArgumentException("Missing )")
                    pos++
                    value
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): BigDecimal {
            val start = pos
            var hasDot = false
            while (!atEnd) {
                val c = text[pos]
                when {
                    c.isDigit() -> pos++
                    c == '.' && !hasDot -> {
                        hasDot = true
                        pos++
                    }
                    else -> break
                }
            }
            if (pos == start) throw IllegalArgumentException("Expected number")
            val token = text.substring(start, pos)
            if (token == ".") throw IllegalArgumentException("Incomplete number")
            return BigDecimal(token)
        }

        fun skipSpaces() {
            while (!atEnd && text[pos].isWhitespace()) pos++
        }

        private fun peek(): Char? = if (pos < text.length) text[pos] else null
    }
}
