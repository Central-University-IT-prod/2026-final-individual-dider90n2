package com.mvnh.feature.loans.domain.validation

import com.mvnh.core.common.validation.ValidationResult
import org.junit.Assert.assertTrue
import org.junit.Test

class EmploymentDataValidatorTest {

    // ── Employer INN validation ─────────────────────────────────────────

    @Test
    fun `given empty employer inn, when validated, then returns Valid`() {
        assertTrue(EmploymentDataValidator.validateEmployerInn("") is ValidationResult.Valid)
    }

    @Test
    fun `given 10 digit employer inn, when validated, then returns Valid`() {
        assertTrue(EmploymentDataValidator.validateEmployerInn("1234567890") is ValidationResult.Valid)
    }

    @Test
    fun `given 12 digit employer inn, when validated, then returns Valid`() {
        assertTrue(EmploymentDataValidator.validateEmployerInn("123456789012") is ValidationResult.Valid)
    }

    @Test
    fun `given 9 digit employer inn, when validated, then returns Invalid`() {
        assertTrue(EmploymentDataValidator.validateEmployerInn("123456789") is ValidationResult.Invalid)
    }

    @Test
    fun `given 11 digit employer inn, when validated, then returns Invalid`() {
        assertTrue(EmploymentDataValidator.validateEmployerInn("12345678901") is ValidationResult.Invalid)
    }

    @Test
    fun `given 13 digit employer inn, when validated, then returns Invalid`() {
        assertTrue(EmploymentDataValidator.validateEmployerInn("1234567890123") is ValidationResult.Invalid)
    }

    @Test
    fun `given 1 digit employer inn, when validated, then returns Invalid`() {
        assertTrue(EmploymentDataValidator.validateEmployerInn("1") is ValidationResult.Invalid)
    }

    // ── Personal INN validation ─────────────────────────────────────────

    @Test
    fun `given empty personal inn, when validated, then returns Valid`() {
        assertTrue(EmploymentDataValidator.validatePersonalInn("") is ValidationResult.Valid)
    }

    @Test
    fun `given 12 digit personal inn, when validated, then returns Valid`() {
        assertTrue(EmploymentDataValidator.validatePersonalInn("123456789012") is ValidationResult.Valid)
    }

    @Test
    fun `given 10 digit personal inn, when validated, then returns Invalid`() {
        assertTrue(EmploymentDataValidator.validatePersonalInn("1234567890") is ValidationResult.Invalid)
    }

    @Test
    fun `given 11 digit personal inn, when validated, then returns Invalid`() {
        assertTrue(EmploymentDataValidator.validatePersonalInn("12345678901") is ValidationResult.Invalid)
    }

    @Test
    fun `given 13 digit personal inn, when validated, then returns Invalid`() {
        assertTrue(EmploymentDataValidator.validatePersonalInn("1234567890123") is ValidationResult.Invalid)
    }
}
