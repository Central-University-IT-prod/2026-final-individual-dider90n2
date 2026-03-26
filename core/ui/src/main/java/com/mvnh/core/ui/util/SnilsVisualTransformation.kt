package com.mvnh.core.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class SnilsVisualTransformation : VisualTransformation {

    private companion object {
        const val MAX_SNILS_DIGITS = 11
        const val SNILS_MASK = "###-###-### ##"
        const val MASK_CHAR = '#'
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed =
            if (text.text.length >= MAX_SNILS_DIGITS) text.text.substring(0 until MAX_SNILS_DIGITS) else text.text

        val annotatedString = AnnotatedString.Builder().run {
            var inputIndex = 0
            for (char in SNILS_MASK) {
                if (char == MASK_CHAR) {
                    if (inputIndex < trimmed.length) {
                        append(trimmed[inputIndex])
                        inputIndex++
                    } else {
                        break
                    }
                } else {
                    append(char)
                }
            }
            toAnnotatedString()
        }

        return TransformedText(annotatedString, SnilsOffsetMapper(SNILS_MASK, MASK_CHAR))
    }

    private class SnilsOffsetMapper(val mask: String, val maskChar: Char) : OffsetMapping {
        override fun originalToTransformed(offset: Int): Int {
            var noneDigitCount = 0
            var i = 0
            while (i < mask.length && noneDigitCount + (i - noneDigitCount) < offset + noneDigitCount) {
                if (mask[i++] != maskChar) noneDigitCount++
            }
            return offset + noneDigitCount
        }

        override fun transformedToOriginal(offset: Int): Int {
            var noneDigitCount = 0
            var i = 0
            while (i < offset && i < mask.length) {
                if (mask[i++] != maskChar) noneDigitCount++
            }
            return offset - noneDigitCount
        }
    }
}