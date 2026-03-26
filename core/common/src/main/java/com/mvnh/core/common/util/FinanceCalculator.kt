package com.mvnh.core.common.util

import kotlin.math.pow

/**
 * Calculates an annuity (equal monthly) payment.
 *
 * @param amount     total loan principal
 * @param interestRate annual interest rate in percent (e.g. 10.0 for 10%)
 * @param months     loan term in months
 * @return monthly payment amount, or 0.0 if any input is non-positive
 */
fun calculateAnnuityPayment(
    amount: Double,
    interestRate: Double,
    months: Int
): Double {
    if (amount <= 0 || interestRate <= 0 || months <= 0) return 0.0

    // Monthly rate: annual % → monthly decimal (e.g. 12% → 0.01)
    val monthlyRate = interestRate / 12 / 100
    // Annuity formula: P = A * [r(1+r)^n] / [(1+r)^n - 1]
    val commonFactor = (1 + monthlyRate).pow(months.toDouble())
    return amount * (monthlyRate * commonFactor) / (commonFactor - 1)
}
