package com.mvnh.core.common.util

import org.junit.Assert.assertEquals
import org.junit.Test

class FinanceCalculatorTest {

    // ── calculateAnnuityPayment ─────────────────────────────────────────

    @Test
    fun `given zero amount, when calculated, then returns 0`() {
        assertEquals(0.0, calculateAnnuityPayment(0.0, 10.0, 12), 0.01)
    }

    @Test
    fun `given negative amount, when calculated, then returns 0`() {
        assertEquals(0.0, calculateAnnuityPayment(-1000.0, 10.0, 12), 0.01)
    }

    @Test
    fun `given zero interest rate, when calculated, then returns 0`() {
        assertEquals(0.0, calculateAnnuityPayment(1000.0, 0.0, 12), 0.01)
    }

    @Test
    fun `given zero months, when calculated, then returns 0`() {
        assertEquals(0.0, calculateAnnuityPayment(1000.0, 10.0, 0), 0.01)
    }

    @Test
    fun `given negative months, when calculated, then returns 0`() {
        assertEquals(0.0, calculateAnnuityPayment(1000.0, 10.0, -5), 0.01)
    }

    @Test
    fun `given valid inputs, when calculated, then returns correct annuity payment`() {
        // 1,000,000 at 12% for 12 months → ≈ 88,848.79
        val result = calculateAnnuityPayment(1_000_000.0, 12.0, 12)
        assertEquals(88848.79, result, 1.0)
    }

    @Test
    fun `given small loan, when calculated, then returns positive value`() {
        // 10,000 at 5% for 6 months
        val result = calculateAnnuityPayment(10_000.0, 5.0, 6)
        assert(result > 0)
        assert(result > 10_000.0 / 6) // must be greater than simple principal division
    }

    @Test
    fun `given 1 month term, when calculated, then equals principal plus one months interest`() {
        // For 1 month: payment = amount * (r * (1+r)) / ((1+r) - 1) = amount * (1+r)
        val amount = 100_000.0
        val rate = 12.0 // 12% annual → 1% monthly
        val result = calculateAnnuityPayment(amount, rate, 1)
        assertEquals(amount * 1.01, result, 0.01)
    }
}
