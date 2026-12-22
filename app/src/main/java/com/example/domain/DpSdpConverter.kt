package com.example.domain

import java.math.BigDecimal
import java.math.RoundingMode

data class ConversionRecord(
    val id: String,
    val dpValue: String,
    val sdpValue: Long,
    val timestampMillis: Long
)

data class ConversionResult(
    val normalizedDp: String,
    val roundedSdp: Long,
    val exactSdpFormatted: String,
    val formulaText: String,
    val isZeroOrEmpty: Boolean
)

/**
 * Pure Kotlin DP-to-SDP conversion and input validation engine.
 * Formula: SDP = DP / 1.23, rounded to the nearest whole number (HALF_UP).
 */
object DpSdpConverter {

    const val DIVISOR_STRING = "1.23"
    private val DIVISOR = BigDecimal(DIVISOR_STRING)

    const val MAX_INTEGER_DIGITS = 7
    const val MAX_DECIMAL_DIGITS = 4
    const val MAX_HISTORY_ITEMS = 12

    fun appendDigit(currentInput: String, digit: Char): String {
        if (!digit.isDigit()) return currentInput

        if (currentInput.isEmpty()) {
            return digit.toString()
        }

        if (currentInput == "0") {
            return if (digit == '0') "0" else digit.toString()
        }

        val dotIndex = currentInput.indexOf('.')
        return if (dotIndex >= 0) {
            val decimalPartLength = currentInput.length - dotIndex - 1
            if (decimalPartLength >= MAX_DECIMAL_DIGITS) currentInput else currentInput + digit
        } else {
            if (currentInput.length >= MAX_INTEGER_DIGITS) currentInput else currentInput + digit
        }
    }

    fun appendDecimalPoint(currentInput: String): String {
        if (currentInput.contains('.')) return currentInput
        return if (currentInput.isEmpty()) "0." else "$currentInput."
    }

    fun deleteLastCharacter(currentInput: String): String {
        if (currentInput.isEmpty()) return ""
        return currentInput.dropLast(1)
    }

    fun sanitizeInput(rawValue: String): String {
        val cleaned = rawValue.trim()
        if (cleaned.isEmpty()) return ""

        val builder = StringBuilder()
        var hasDot = false
        var intDigits = 0
        var decDigits = 0

        for (ch in cleaned) {
            when {
                ch.isDigit() -> {
                    if (!hasDot && intDigits < MAX_INTEGER_DIGITS) {
                        builder.append(ch)
                        intDigits++
                    } else if (hasDot && decDigits < MAX_DECIMAL_DIGITS) {
                        builder.append(ch)
                        decDigits++
                    }
                }
                ch == '.' && !hasDot -> {
                    if (builder.isEmpty()) builder.append('0')
                    builder.append('.')
                    hasDot = true
                }
            }
        }

        return normalizeDpString(builder.toString())
    }

    fun normalizeDpString(input: String): String {
        if (input.isBlank()) return ""
        val parsed = parseBigDecimalOrNull(input) ?: return ""
        return if (parsed.compareTo(BigDecimal.ZERO) == 0) {
            "0"
        } else {
            parsed.stripTrailingZeros().toPlainString()
        }
    }

    fun convert(rawInput: String): ConversionResult {
        if (rawInput.isBlank()) {
            return ConversionResult(
                normalizedDp = "0",
                roundedSdp = 0L,
                exactSdpFormatted = "0",
                formulaText = "0 / $DIVISOR_STRING =",
                isZeroOrEmpty = true
            )
        }

        val dpDecimal = parseBigDecimalOrNull(rawInput)
        if (dpDecimal == null || dpDecimal.compareTo(BigDecimal.ZERO) == 0) {
            return ConversionResult(
                normalizedDp = "0",
                roundedSdp = 0L,
                exactSdpFormatted = "0",
                formulaText = "0 / $DIVISOR_STRING =",
                isZeroOrEmpty = true
            )
        }

        val normalizedDp = dpDecimal.stripTrailingZeros().toPlainString()
        val exactDivision = dpDecimal.divide(DIVISOR, 6, RoundingMode.HALF_UP)
        val roundedSdp = exactDivision.setScale(0, RoundingMode.HALF_UP).toLong()
        val exactSdpFormatted = exactDivision
            .setScale(2, RoundingMode.HALF_UP)
            .stripTrailingZeros()
            .toPlainString()

        return ConversionResult(
            normalizedDp = normalizedDp,
            roundedSdp = roundedSdp,
            exactSdpFormatted = exactSdpFormatted,
            formulaText = "$normalizedDp / $DIVISOR_STRING =",
            isZeroOrEmpty = false
        )
    }

    private fun parseBigDecimalOrNull(input: String): BigDecimal? {
        val candidate = when {
            input.isBlank() -> return null
            input == "." -> "0"
            input.endsWith('.') -> input.dropLast(1)
            else -> input
        }
        return runCatching { BigDecimal(candidate) }
            .getOrNull()
            ?.takeIf { it >= BigDecimal.ZERO }
    }
}
