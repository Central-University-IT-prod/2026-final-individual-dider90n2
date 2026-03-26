package com.mvnh.core.ui.util

import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

class ThousandSeparatorTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        val symbols = DecimalFormatSymbols(Locale.getDefault()).apply {
            groupingSeparator = ' '
        }
        val formatter = DecimalFormat("#,###", symbols)

        val originalText = text.text
        if (originalText.isBlank()) return TransformedText(text, OffsetMapping.Identity)

        val formattedText = try {
            formatter.format(originalText.toLong())
        } catch (_: Exception) {
            originalText
        }

        val offsetMapping = object : OffsetMapping {
            override fun originalToTransformed(offset: Int): Int {
                if (offset <= 0) return 0
                var spaces = 0
                var originalIdx = 0
                for (i in 0 until formattedText.length) {
                    if (originalIdx >= offset) break
                    if (formattedText[i] == ' ') {
                        spaces++
                    } else {
                        originalIdx++
                    }
                }
                return offset + spaces
            }

            override fun transformedToOriginal(offset: Int): Int {
                if (offset <= 0) return 0
                val spacesBefore = formattedText.take(offset).count { it == ' ' }
                return offset - spacesBefore
            }
        }

        return TransformedText(AnnotatedString(formattedText), offsetMapping)
    }
}