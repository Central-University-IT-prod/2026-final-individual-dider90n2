package com.mvnh.feature.loans.domain.validation

import com.mvnh.core.common.validation.ValidationResult
import com.mvnh.core.ui.util.DateValidationError
import com.mvnh.core.ui.util.validateDate
import com.mvnh.feature.loans.R

/**
 * Validates passport-data form fields (series+number, department code, issue date).
 *
 * Returns [ValidationResult.Valid] when still typing or correctly filled,
 * [ValidationResult.Invalid] with a localised error resource when malformed.
 */
object PassportDataValidator {

    private const val PASSPORT_SERIES_NUMBER_LENGTH = 10
    private const val DEPARTMENT_CODE_LENGTH = 6
    private const val DATE_STRING_LENGTH = 8

    fun validateSeriesNumber(value: String): ValidationResult {
        if (value.isEmpty()) return ValidationResult.Valid
        return if (value.length == PASSPORT_SERIES_NUMBER_LENGTH) ValidationResult.Valid
        else ValidationResult.Invalid(R.string.error_invalid_passport)
    }

    fun validateDepartmentCode(value: String): ValidationResult {
        if (value.isEmpty()) return ValidationResult.Valid
        return if (value.length == DEPARTMENT_CODE_LENGTH) ValidationResult.Valid
        else ValidationResult.Invalid(R.string.error_invalid_department_code)
    }

    fun validateIssueDate(rawDate: String): ValidationResult {
        if (rawDate.isEmpty() || rawDate.length < DATE_STRING_LENGTH) return ValidationResult.Valid
        return when (validateDate(rawDate)) {
            null -> ValidationResult.Valid
            DateValidationError.INVALID_FORMAT -> ValidationResult.Invalid(R.string.error_invalid_issue_date)
            DateValidationError.INVALID_DAY -> ValidationResult.Invalid(R.string.error_invalid_issue_date_day)
            DateValidationError.INVALID_MONTH -> ValidationResult.Invalid(R.string.error_invalid_issue_date_month)
            DateValidationError.INVALID_YEAR -> ValidationResult.Invalid(R.string.error_invalid_issue_date_year)
            DateValidationError.FUTURE_DATE -> ValidationResult.Invalid(R.string.error_future_issue_date)
        }
    }
}
