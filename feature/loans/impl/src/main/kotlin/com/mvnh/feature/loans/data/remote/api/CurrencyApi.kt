package com.mvnh.feature.loans.data.remote.api

import com.mvnh.feature.loans.data.remote.dto.CurrencyConversionResponse
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

internal interface CurrencyApi {

    @GET("convert")
    suspend fun convert(
        @Query("api_key") apiKey: String,
        @Query("amount") amount: Double,
        @Query("from") from: String,
        @Query("to") to: String
    ): Response<CurrencyConversionResponse>
}
