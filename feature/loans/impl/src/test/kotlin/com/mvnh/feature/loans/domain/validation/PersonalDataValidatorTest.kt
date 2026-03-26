package com.mvnh.feature.loans.domain.validation

import com.mvnh.core.common.validation.ValidationResult
import org.junit.Assert.assertTrue
import org.junit.Test

class PersonalDataValidatorTest {

    // ── Phone validation ────────────────────────────────────────────────

    @Test
    fun `given empty phone, when validated, then returns Valid`() {
        assertTrue(PersonalDataValidator.validatePhone("") is ValidationResult.Valid)
    }

    @Test
    fun `given 10 digit phone, when validated, then returns Valid`() {
        assertTrue(PersonalDataValidator.validatePhone("9001234567") is ValidationResult.Valid)
    }

    @Test
    fun `given 9 digit phone, when validated, then returns Invalid`() {
        assertTrue(PersonalDataValidator.validatePhone("900123456") is ValidationResult.Invalid)
    }

    @Test
    fun `given 11 digit phone, when validated, then returns Invalid`() {
        assertTrue(PersonalDataValidator.validatePhone("90012345678") is ValidationResult.Invalid)
    }

    @Test
    fun `given 1 digit phone, when validated, then returns Invalid`() {
        assertTrue(PersonalDataValidator.validatePhone("9") is ValidationResult.Invalid)
    }

    // ── Email validation ────────────────────────────────────────────────

    @Test
    fun `given empty email, when validated, then returns Valid`() {
        assertTrue(PersonalDataValidator.validateEmail("") is ValidationResult.Valid)
    }

    @Test
    fun `given valid email, when validated, then returns Valid`() {
        assertTrue(PersonalDataValidator.validateEmail("user@example.com") is ValidationResult.Valid)
    }

    @Test
    fun `given email without at sign, when validated, then returns Invalid`() {
        assertTrue(PersonalDataValidator.validateEmail("userexample.com") is ValidationResult.Invalid)
    }

    @Test
    fun `given email without domain, when validated, then returns Invalid`() {
        assertTrue(PersonalDataValidator.validateEmail("user@") is ValidationResult.Invalid)
    }

    @Test
    fun `given email with subdomains, when validated, then returns Valid`() {
        assertTrue(PersonalDataValidator.validateEmail("a@b.c.d") is ValidationResult.Valid)
    }

    // ── SNILS validation ────────────────────────────────────────────────

    @Test
    fun `given empty snils, when validated, then returns Valid`() {
        assertTrue(PersonalDataValidator.validateSnils("") is ValidationResult.Valid)
    }

    @Test
    fun `given 11 digit snils, when validated, then returns Valid`() {
        assertTrue(PersonalDataValidator.validateSnils("12345678901") is ValidationResult.Valid)
    }

    @Test
    fun `given 10 digit snils, when validated, then returns Invalid`() {
        assertTrue(PersonalDataValidator.validateSnils("1234567890") is ValidationResult.Invalid)
    }

    @Test
    fun `given 12 digit snils, when validated, then returns Invalid`() {
        assertTrue(PersonalDataValidator.validateSnils("123456789012") is ValidationResult.Invalid)
    }

    @Test
    fun `given 1 digit snils, when validated, then returns Invalid`() {
        assertTrue(PersonalDataValidator.validateSnils("1") is ValidationResult.Invalid)
    }
}
