package com.mvnh.feature.loans.data.remote.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@OptIn(InternalSerializationApi::class)
@Serializable
data class SuggestionRequest(
    val query: String,
    val count: Int = 5,
    val parts: List<String>? = null
)
