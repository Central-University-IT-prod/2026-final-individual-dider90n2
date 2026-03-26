package com.mvnh.core.ui.util

import java.time.LocalDate

private const val DATE_STRING_LENGTH = 8
private val VALID_YEAR_RANGE = 1900..2100

/**
 * Validates a date string in DDMMYYYY format.
 * Returns null if valid, or a [DateValidationError] if invalid.
 */
fun validateDate(rawDate: String): DateValidationError? {
    if (rawDate.isEmpty()) return null
    if (rawDate.length < DATE_STRING_LENGTH) return null

    if (rawDate.length != DATE_STRING_LENGTH) return DateValidationError.INVALID_FORMAT

    val day = rawDate.take(2).toIntOrNull() ?: return DateValidationError.INVALID_FORMAT
    val month = rawDate.substring(2, 4).toIntOrNull() ?: return DateValidationError.INVALID_FORMAT
    val year = rawDate.substring(4, 8).toIntOrNull() ?: return DateValidationError.INVALID_FORMAT

    if (month !in 1..12) return DateValidationError.INVALID_MONTH
    if (year !in VALID_YEAR_RANGE) return DateValidationError.INVALID_YEAR

    val maxDay = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isLeapYear(year)) 29 else 28
        else -> 31
    }

    if (day !in 1..maxDay) return DateValidationError.INVALID_DAY

    val enteredDate = LocalDate.of(year, month, day)
    if (enteredDate.isAfter(LocalDate.now())) return DateValidationError.FUTURE_DATE

    return null
}

private fun isLeapYear(year: Int): Boolean {
    return (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
}

enum class DateValidationError {
    INVALID_FORMAT,
    INVALID_DAY,
    INVALID_MONTH,
    INVALID_YEAR,
    FUTURE_DATE
}
