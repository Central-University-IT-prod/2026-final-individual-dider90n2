package com.mvnh.feature.loans.data.repository

import com.mvnh.feature.loans.api.model.LoanType
import com.mvnh.feature.loans.domain.model.LoanOption
import com.mvnh.feature.loans.domain.repository.LoanOptionsProvider
import kotlinx.collections.immutable.PersistentList
import kotlinx.collections.immutable.persistentListOf
import javax.inject.Inject

class StaticLoanOptionsProvider @Inject constructor() : LoanOptionsProvider {

    private val cachedOptions = persistentListOf(
        LoanOption.StandardLoan(
            id = "cash",
            type = LoanType.CASH,
            minAmount = 30_000,
            maxAmount = 5_000_000,
            minInterestRate = 10.0,
            minLoanTermMonths = 3,
            maxLoanTermMonths = 60
        ),
        LoanOption.StandardLoan(
            id = "mortgage",
            type = LoanType.MORTGAGE,
            minAmount = 500_000,
            maxAmount = 50_000_000,
            minInterestRate = 10.0,
            minLoanTermMonths = 12,
            maxLoanTermMonths = 360
        ),
        LoanOption.StandardLoan(
            id = "car",
            type = LoanType.CAR,
            minAmount = 100_000,
            maxAmount = 8_000_000,
            minInterestRate = 10.0,
            minLoanTermMonths = 12,
            maxLoanTermMonths = 96
        ),
        LoanOption.CreditCard(
            id = "credit_card",
            type = LoanType.CARD,
            minAmount = 15_000,
            maxAmount = 1_000_000,
            gracePeriodDays = 150
        )
    )

    override suspend fun getLoanOptions(): PersistentList<LoanOption> = cachedOptions

    override suspend fun getLoanOptionById(id: String): LoanOption? =
        cachedOptions.firstOrNull { it.id == id }

    override suspend fun getLoanOptionByType(type: String): LoanOption? =
        cachedOptions.firstOrNull { it.type.name == type }
}