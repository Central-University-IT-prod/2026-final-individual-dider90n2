package com.mvnh.core.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation

class RussianPhoneNumberVisualTransformation : VisualTransformation {

    private companion object {
        const val MAX_PHONE_DIGITS = 10
        const val PHONE_MASK = "+7 (###) ###-##-##"
        const val MASK_CHAR = '#'
    }

    override fun filter(text: AnnotatedString): TransformedText {
        val trimmed =
            if (text.text.length >= MAX_PHONE_DIGITS) text.text.substring(0 until MAX_PHONE_DIGITS) else text.text

        val annotatedString = AnnotatedString.Builder().run {
            var inputIndex = 0

            for (char in PHONE_MASK) {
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

        return TransformedText(annotatedString, RussianPhoneOffsetMapper(PHONE_MASK, MASK_CHAR))
    }

    private class RussianPhoneOffsetMapper(val mask: String, val maskChar: Char) : OffsetMapping {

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