package com.mvnh.core.common.util

import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

fun Number.formatWithSpaces(): String {
    val symbols = DecimalFormatSymbols(Locale.getDefault()).apply {
        groupingSeparator = ' '
    }
    val formatter = DecimalFormat("#,###", symbols)
    return formatter.format(this)
}

fun Double.formatDecimal(
    decimalPlaces: Int = 1,
    decimalSeparator: Char = '.',
): String {
    val symbols = DecimalFormatSymbols(Locale.getDefault()).apply {
        groupingSeparator = ' '
        this.decimalSeparator = decimalSeparator
    }
    var pattern = "#,###"
    if (decimalPlaces != 0) pattern += "." + "0".repeat(decimalPlaces)
    val formatter = DecimalFormat(pattern, symbols)
    return formatter.format(this)
}
