package com.mvnh.core.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class PassportVisualTransformation : VisualTransformation {

    private companion object {
        const val MAX_PASSPORT_DIGITS = 10
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(MAX_PASSPORT_DIGITS)

        val formatted = buildString {
            digits.forEachIndexed { index, char ->
                append(char)
                if (index == 3 && digits.length > 4) {
                    append(' ')
                }
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return when {
                    offset <= 4 -> offset
                    else -> offset + 1
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                return when {
                    offset <= 4 -> offset
                    else -> offset - 1
                }.coerceAtMost(digits.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

class DepartmentCodeVisualTransformation : VisualTransformation {

    private companion object {
        const val MAX_DEPT_CODE_DIGITS = 6
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val digits = text.text.filter { it.isDigit() }.take(MAX_DEPT_CODE_DIGITS)

        val formatted = buildString {
            digits.forEachIndexed { index, char ->
                append(char)
                if (index == 2 && digits.length > 3) {
                    append('-')
                }
            }
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                return when {
                    offset <= 3 -> offset
                    else -> offset + 1
                }.coerceAtMost(formatted.length)
            }

            override fun transformedToOriginal(offset: Int): Int {
                return when {
                    offset <= 3 -> offset
                    else -> offset - 1
                }.coerceAtMost(digits.length)
            }
        }

        return TransformedText(AnnotatedString(formatted), offsetMapping)
    }
}

