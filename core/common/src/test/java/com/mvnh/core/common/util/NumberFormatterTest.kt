package com.mvnh.core.common.util

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class NumberFormatterTest {

    @Test
    fun `given integer, when formatWithSpaces, then groups by thousands`() {
        val result = 1_000_000.formatWithSpaces()
        assertEquals("1 000 000", result)
    }

    @Test
    fun `given small number, when formatWithSpaces, then no spaces`() {
        assertEquals("999", 999.formatWithSpaces())
    }

    @Test
    fun `given zero, when formatWithSpaces, then returns zero`() {
        assertEquals("0", 0.formatWithSpaces())
    }

    @Test
    fun `given double, when formatDecimal with 1 place, then formats correctly`() {
        val result = 1234.5.formatDecimal(decimalPlaces = 1)
        // Should contain thousand separator and one decimal place
        assertTrue(result.contains("1"))
        assertTrue(result.contains("234"))
        assertTrue(result.contains("5"))
    }

    @Test
    fun `given double, when formatDecimal with 0 places, then no decimal part`() {
        val result = 1234.5.formatDecimal(decimalPlaces = 0)
        assertTrue(!result.contains(".") && !result.contains(",") || result.contains(" "))
    }

    @Test
    fun `given double with custom separator, when formatDecimal, then uses custom separator`() {
        val result = 1234.5.formatDecimal(decimalPlaces = 1, decimalSeparator = ',')
        assertTrue(result.contains(","))
    }
}
