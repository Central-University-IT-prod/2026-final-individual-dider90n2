package com.mvnh.feature.loans.domain.model

import com.mvnh.feature.loans.api.model.LoanType

sealed class LoanOption {
    abstract val id: String
    abstract val type: LoanType
    abstract val minAmount: Int
    abstract val maxAmount: Int

    data class StandardLoan(
        override val id: String,
        override val type: LoanType,
        override val minAmount: Int,
        override val maxAmount: Int,
        val minInterestRate: Double,
        val minLoanTermMonths: Int,
        val maxLoanTermMonths: Int
    ) : LoanOption()

    data class CreditCard(
        override val id: String,
        override val type: LoanType,
        override val minAmount: Int,
        override val maxAmount: Int,
        val gracePeriodDays: Int
    ) : LoanOption()
}