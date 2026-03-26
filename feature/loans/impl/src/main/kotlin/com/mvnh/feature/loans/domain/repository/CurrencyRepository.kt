package com.mvnh.feature.loans.domain.repository

interface CurrencyRepository {
    suspend fun convert(
        amount: Double,
        from: String,
        to: String
    ): Result<Double>
}
