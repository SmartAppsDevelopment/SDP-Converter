package com.example

import com.example.domain.DpSdpConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class DpSdpConverterTest {

    @Test
    fun `convert known example dp values accurately`() {
        assertEquals(20L, DpSdpConverter.convert("24").roundedSdp)
        assertEquals(26L, DpSdpConverter.convert("32").roundedSdp)
        assertEquals(39L, DpSdpConverter.convert("48").roundedSdp)
        assertEquals(81L, DpSdpConverter.convert("100").roundedSdp)
        assertEquals(13L, DpSdpConverter.convert("16").roundedSdp)
    }

    @Test
    fun `convert empty and zero inputs safely`() {
        val emptyResult = DpSdpConverter.convert("")
        assertEquals(0L, emptyResult.roundedSdp)
        assertTrue(emptyResult.isZeroOrEmpty)
        assertEquals("0 / 1.23 =", emptyResult.formulaText)

        val zeroResult = DpSdpConverter.convert("0")
        assertEquals(0L, zeroResult.roundedSdp)
        assertTrue(zeroResult.isZeroOrEmpty)

        val zeroDecimalResult = DpSdpConverter.convert("0.00")
        assertEquals(0L, zeroDecimalResult.roundedSdp)
        assertTrue(zeroDecimalResult.isZeroOrEmpty)
    }

    @Test
    fun `convert decimal dp values and trailing decimal point`() {
        val decimalResult = DpSdpConverter.convert("12.5")
        assertEquals(10L, decimalResult.roundedSdp)
        assertFalse(decimalResult.isZeroOrEmpty)
        assertEquals("12.5 / 1.23 =", decimalResult.formulaText)

        val trailingDotResult = DpSdpConverter.convert("24.")
        assertEquals(20L, trailingDotResult.roundedSdp)
        assertEquals("24 / 1.23 =", trailingDotResult.formulaText)
    }

    @Test
    fun `validate keypad input prevents invalid decimals and leading zeros`() {
        assertEquals("0.", DpSdpConverter.appendDecimalPoint(""))
        assertEquals("0.", DpSdpConverter.appendDecimalPoint("0."))
        assertEquals("12.3", DpSdpConverter.appendDecimalPoint("12.3"))
        assertEquals("5", DpSdpConverter.appendDigit("0", '5'))
        assertEquals("0", DpSdpConverter.appendDigit("0", '0'))
        assertEquals("12", DpSdpConverter.deleteLastCharacter("123"))
        assertEquals("", DpSdpConverter.deleteLastCharacter("1"))
    }
}
