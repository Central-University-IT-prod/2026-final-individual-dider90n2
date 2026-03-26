package com.mvnh.feature.loans.domain.usecase

import com.mvnh.feature.loans.domain.repository.CurrencyRepository
import javax.inject.Inject

class ConvertCurrencyUseCase @Inject constructor(
    private val repository: CurrencyRepository
) {
    suspend operator fun invoke(
        amount: Double,
        from: String,
        to: String = "RUB"
    ): Result<Double> = repository.convert(amount, from, to)
}
