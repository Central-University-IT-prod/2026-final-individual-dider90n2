package com.mvnh.core.common.util

import org.junit.Assert.assertEquals
import org.junit.Test

class TextFormatterTest {

    @Test
    fun `given lowercase word, when capitalized, then first letter is uppercase`() {
        assertEquals("Hello", capitalizeWord("hello"))
    }

    @Test
    fun `given already capitalized word, when capitalized, then stays unchanged`() {
        assertEquals("Hello", capitalizeWord("Hello"))
    }

    @Test
    fun `given all uppercase word, when capitalized, then stays unchanged`() {
        assertEquals("HELLO", capitalizeWord("HELLO"))
    }

    @Test
    fun `given empty string, when capitalized, then returns empty`() {
        assertEquals("", capitalizeWord(""))
    }

    @Test
    fun `given string with digits, when capitalized, then returns original`() {
        assertEquals("hello123", capitalizeWord("hello123"))
    }

    @Test
    fun `given multi word string, when capitalized, then only first letter is uppercased`() {
        assertEquals("Hello world", capitalizeWord("hello world"))
    }

    @Test
    fun `given string with special chars, when capitalized, then returns original unchanged`() {
        assertEquals("hello!", capitalizeWord("hello!"))
    }
}
