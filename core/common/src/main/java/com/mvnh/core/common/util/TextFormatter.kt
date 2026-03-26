package com.mvnh.core.common.util

/**
 * Capitalizes the first letter of the word if the text
 * contains only letters and whitespace.
 */
fun capitalizeWord(text: String): String {
    return if (text.all { it.isLetter() || it.isWhitespace() }) {
        text.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
    } else text
}
