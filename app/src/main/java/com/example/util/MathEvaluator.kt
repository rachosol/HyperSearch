package com.example.util

import com.example.model.CalcResult
import java.math.BigDecimal
import java.math.RoundingMode
import kotlin.math.pow

object MathEvaluator {

    private val operatorRegex = Regex("[+\\-*/×÷%^()]")
    private val allowedCharsRegex = Regex("^[0-9.,+\\-*/×÷%^()\\s]+$")

    fun evaluate(rawQuery: String): CalcResult? {
        val trimmed = rawQuery.trim()
        if (trimmed.length < 3) return null
        if (!allowedCharsRegex.matches(trimmed)) return null
        if (!trimmed.any { it.isDigit() }) return null
        if (!operatorRegex.containsMatchIn(trimmed)) return null

        // Avoid treating plain phone numbers like "555-1234" or dates as accidental math unless there's space or multiple ops,
        // Wait: "100-25" IS valid math, so let's evaluate any valid expression except leading '+' phone numbers.
        if (trimmed.startsWith("+") && !trimmed.drop(1).any { it in setOf('+', '-', '*', '/', '×', '÷', '%', '^') }) {
            return null
        }

        val normalized = trimmed
            .replace("×", "*")
            .replace("÷", "/")
            .replace(",", ".")
            .replace("\\s+".toRegex(), "")

        return try {
            val parser = Parser(normalized)
            val value = parser.parseExpression()
            if (parser.hasRemaining()) return null
            if (value.isNaN() || value.isInfinite()) return null

            val formatted = formatNumber(value)
            if (formatted == normalized) return null
            CalcResult(expression = trimmed, formattedResult = formatted)
        } catch (_: Exception) {
            null
        }
    }

    private fun formatNumber(value: Double): String {
        val bd = BigDecimal.valueOf(value)
            .setScale(6, RoundingMode.HALF_UP)
            .stripTrailingZeros()
        return if (bd.scale() <= 0) {
            bd.toBigInteger().toString()
        } else {
            bd.toPlainString()
        }
    }

    private class Parser(private val input: String) {
        private var pos = 0

        fun hasRemaining(): Boolean = pos < input.length

        private fun peek(): Char? = input.getOrNull(pos)

        private fun consume(): Char = input[pos++]

        fun parseExpression(): Double {
            var x = parseTerm()
            while (true) {
                when (peek()) {
                    '+' -> {
                        consume()
                        x += parseTerm()
                    }
                    '-' -> {
                        consume()
                        x -= parseTerm()
                    }
                    else -> return x
                }
            }
        }

        private fun parseTerm(): Double {
            var x = parsePower()
            while (true) {
                when (peek()) {
                    '*' -> {
                        consume()
                        x *= parsePower()
                    }
                    '/' -> {
                        consume()
                        val divisor = parsePower()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        x /= divisor
                    }
                    '%' -> {
                        consume()
                        val mod = parsePower()
                        if (mod == 0.0) throw ArithmeticException("Modulo by zero")
                        x %= mod
                    }
                    else -> return x
                }
            }
        }

        private fun parsePower(): Double {
            val base = parseFactor()
            return if (peek() == '^') {
                consume()
                val exponent = parsePower()
                base.pow(exponent)
            } else {
                base
            }
        }

        private fun parseFactor(): Double {
            return when (peek()) {
                '+' -> {
                    consume()
                    parseFactor()
                }
                '-' -> {
                    consume()
                    -parseFactor()
                }
                '(' -> {
                    consume()
                    val v = parseExpression()
                    if (peek() != ')') throw IllegalArgumentException("Missing closing parenthesis")
                    consume()
                    v
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): Double {
            val start = pos
            while (peek()?.let { it.isDigit() || it == '.' } == true) {
                consume()
            }
            if (start == pos) throw IllegalArgumentException("Expected number at $pos")
            return input.substring(start, pos).toDouble()
        }
    }
}
