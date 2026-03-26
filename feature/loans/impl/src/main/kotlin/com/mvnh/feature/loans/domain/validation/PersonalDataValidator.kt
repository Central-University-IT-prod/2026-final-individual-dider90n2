package com.mvnh.feature.loans.domain.validation

import com.mvnh.core.common.validation.ValidationResult
import com.mvnh.feature.loans.R

/**
 * Validates personal-data form fields (phone, email, SNILS).
 *
 * Each function returns [ValidationResult.Valid] when the field is empty
 * (not-yet-filled) or correctly formatted, and [ValidationResult.Invalid]
 * with a localised string resource ID otherwise.
 */
object PersonalDataValidator {


    private const val PHONE_NUMBER_LENGTH = 10
    private const val SNILS_LENGTH = 11

    private val EMAIL_REGEX = Regex(
        "^[a-zA-Z0-9.!#\$%&'*+/=?^_`{|}~-]+@[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?(?:\\.[a-zA-Z0-9](?:[a-zA-Z0-9-]{0,61}[a-zA-Z0-9])?)*\$"
    )

    fun validatePhone(phone: String): ValidationResult {
        if (phone.isEmpty()) return ValidationResult.Valid
        return if (phone.length == PHONE_NUMBER_LENGTH) ValidationResult.Valid
        else ValidationResult.Invalid(R.string.error_invalid_phone_number)
    }

    fun validateEmail(email: String): ValidationResult {
        if (email.isEmpty()) return ValidationResult.Valid
        return if (EMAIL_REGEX.matches(email)) ValidationResult.Valid
        else ValidationResult.Invalid(R.string.error_invalid_email)
    }

    fun validateSnils(snils: String): ValidationResult {
        if (snils.isEmpty()) return ValidationResult.Valid
        return if (snils.length == SNILS_LENGTH) ValidationResult.Valid
        else ValidationResult.Invalid(R.string.error_invalid_snils)
    }
}
