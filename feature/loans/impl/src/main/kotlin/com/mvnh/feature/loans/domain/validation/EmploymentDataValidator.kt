package com.mvnh.feature.loans.domain.validation

import com.mvnh.core.common.validation.ValidationResult
import com.mvnh.feature.loans.R

/**
 * Validates employment-related form fields (employer INN, personal INN).
 *
 * Russian employer INN is 10 or 12 digits; personal INN is always 12 digits.
 */
object EmploymentDataValidator {

    private const val EMPLOYER_INN_SHORT_LENGTH = 10
    private const val INN_LONG_LENGTH = 12

    fun validateEmployerInn(inn: String): ValidationResult {
        if (inn.isEmpty()) return ValidationResult.Valid
        return if (inn.length == EMPLOYER_INN_SHORT_LENGTH || inn.length == INN_LONG_LENGTH) ValidationResult.Valid
        else ValidationResult.Invalid(R.string.error_invalid_employer_inn)
    }

    fun validatePersonalInn(inn: String): ValidationResult {
        if (inn.isEmpty()) return ValidationResult.Valid
        return if (inn.length == INN_LONG_LENGTH) ValidationResult.Valid
        else ValidationResult.Invalid(R.string.error_invalid_personal_inn)
    }
}
