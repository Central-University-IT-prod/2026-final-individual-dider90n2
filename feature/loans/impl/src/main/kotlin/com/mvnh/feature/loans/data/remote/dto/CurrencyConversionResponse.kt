package com.mvnh.feature.loans.data.remote.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@OptIn(InternalSerializationApi::class)
@Serializable
data class CurrencyConversionResponse(
    val amount: Double,
    val from: String,
    val to: String,
    val result: Double
)
