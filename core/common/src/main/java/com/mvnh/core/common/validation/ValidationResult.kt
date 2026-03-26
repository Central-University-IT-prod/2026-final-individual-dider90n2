package com.mvnh.core.common.validation

/**
 * Represents the result of a single field validation.
 * Use [isValid] extension to check quickly, or pattern-match
 * on [Valid] / [Invalid] for error details.
 */
sealed interface ValidationResult {
    data object Valid : ValidationResult
    data class Invalid(val errorResId: Int, val args: List<Any> = emptyList()) : ValidationResult
}

/** Returns `true` when the validation passed. */
val ValidationResult.isValid: Boolean get() = this is ValidationResult.Valid
