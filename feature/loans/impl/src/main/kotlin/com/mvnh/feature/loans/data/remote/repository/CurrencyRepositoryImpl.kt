package com.mvnh.feature.loans.data.remote.repository

import android.util.Log
import com.mvnh.core.common.di.IoDispatcher
import com.mvnh.feature.loans.data.remote.api.CurrencyApi
import com.mvnh.feature.loans.domain.repository.CurrencyRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

internal class CurrencyRepositoryImpl @Inject constructor(
    private val api: CurrencyApi,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : CurrencyRepository {

    override suspend fun convert(
        amount: Double,
        from: String,
        to: String
    ): Result<Double> = withContext(ioDispatcher) {
        Log.d(TAG, "convert: amount=$amount, from=$from, to=$to")

        if (from == to) {
            return@withContext Result.success(amount)
        }

        runCatching {
            val response = api.convert(
                apiKey = API_KEY,
                amount = amount,
                from = from,
                to = to
            )

            if (response.isSuccessful) {
                val result = response.body()?.result
                    ?: throw Exception("Empty response body")
                Log.d(TAG, "Conversion result: $result")
                result
            } else {
                Log.e(TAG, "API call failed with code ${response.code()}: ${response.message()}")
                FALLBACK_RATES[from]?.let { rate ->
                    val fallbackResult = amount * rate
                    Log.d(TAG, "Using fallback rate $rate for $from to $to conversion. Fallback result: $fallbackResult")
                    fallbackResult
                } ?: throw IOException("No fallback rate available for currency: $from")
            }
        }.onFailure { error ->
            Log.e(TAG, "convert failed", error)
        }
    }

    companion object {
        private const val TAG = "CurrencyRepository"
        private const val API_KEY = ""

        private const val USD_TO_RUB_RATE = 75.0
        private const val EUR_TO_RUB_RATE = 90.0
        private const val CNY_TO_RUB_RATE = 10.0
        private const val USDT_TO_RUB_RATE = 75.0
        private val FALLBACK_RATES = mapOf(
            "USD" to USD_TO_RUB_RATE,
            "EUR" to EUR_TO_RUB_RATE,
            "CNY" to CNY_TO_RUB_RATE,
            "USDT" to USDT_TO_RUB_RATE
        )
    }
}
