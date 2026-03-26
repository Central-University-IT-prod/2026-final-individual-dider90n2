package com.mvnh.feature.loans.domain.validation

import com.mvnh.core.common.validation.ValidationResult
import org.junit.Assert.assertTrue
import org.junit.Test

class PassportDataValidatorTest {

    // ── Series + Number validation ──────────────────────────────────────

    @Test
    fun `given empty series number, when validated, then returns Valid`() {
        assertTrue(PassportDataValidator.validateSeriesNumber("") is ValidationResult.Valid)
    }

    @Test
    fun `given 10 digit series number, when validated, then returns Valid`() {
        assertTrue(PassportDataValidator.validateSeriesNumber("1234567890") is ValidationResult.Valid)
    }

    @Test
    fun `given 9 digit series number, when validated, then returns Invalid`() {
        assertTrue(PassportDataValidator.validateSeriesNumber("123456789") is ValidationResult.Invalid)
    }

    @Test
    fun `given 11 digit series number, when validated, then returns Invalid`() {
        assertTrue(PassportDataValidator.validateSeriesNumber("12345678901") is ValidationResult.Invalid)
    }

    @Test
    fun `given 5 digit series number, when validated, then returns Invalid`() {
        assertTrue(PassportDataValidator.validateSeriesNumber("12345") is ValidationResult.Invalid)
    }

    // ── Department Code validation ──────────────────────────────────────

    @Test
    fun `given empty department code, when validated, then returns Valid`() {
        assertTrue(PassportDataValidator.validateDepartmentCode("") is ValidationResult.Valid)
    }

    @Test
    fun `given 6 digit code, when validated, then returns Valid`() {
        assertTrue(PassportDataValidator.validateDepartmentCode("123456") is ValidationResult.Valid)
    }

    @Test
    fun `given 5 digit code, when validated, then returns Invalid`() {
        assertTrue(PassportDataValidator.validateDepartmentCode("12345") is ValidationResult.Invalid)
    }

    @Test
    fun `given 7 digit code, when validated, then returns Invalid`() {
        assertTrue(PassportDataValidator.validateDepartmentCode("1234567") is ValidationResult.Invalid)
    }

    // ── Issue Date validation ───────────────────────────────────────────

    @Test
    fun `given empty date, when validated, then returns Valid (still typing)`() {
        assertTrue(PassportDataValidator.validateIssueDate("") is ValidationResult.Valid)
    }

    @Test
    fun `given partial date under 8 chars, when validated, then returns Valid (still typing)`() {
        assertTrue(PassportDataValidator.validateIssueDate("0101") is ValidationResult.Valid)
    }

    @Test
    fun `given valid date 01012020, when validated, then returns Valid`() {
        assertTrue(PassportDataValidator.validateIssueDate("01012020") is ValidationResult.Valid)
    }

    @Test
    fun `given date with month 13, when validated, then returns Invalid`() {
        val result = PassportDataValidator.validateIssueDate("01132020")
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `given date with day 32, when validated, then returns Invalid`() {
        val result = PassportDataValidator.validateIssueDate("32012020")
        assertTrue(result is ValidationResult.Invalid)
    }

    @Test
    fun `given future date, when validated, then returns Invalid`() {
        val result = PassportDataValidator.validateIssueDate("01012099")
        assertTrue(result is ValidationResult.Invalid)
    }
}
