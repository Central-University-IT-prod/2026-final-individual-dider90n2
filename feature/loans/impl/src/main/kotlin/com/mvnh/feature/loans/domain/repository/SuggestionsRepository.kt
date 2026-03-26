package com.mvnh.feature.loans.domain.repository

import com.mvnh.feature.loans.domain.model.suggestion.AddressSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.FmsUnitSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.PartySuggestion
import com.mvnh.feature.loans.domain.model.suggestion.Suggestion

interface SuggestionsRepository {
    suspend fun getFioSuggestions(
        query: String,
        count: Int = 5,
        parts: List<String>? = null
    ): Result<List<Suggestion>>

    suspend fun getEmailSuggestions(
        query: String,
        count: Int = 5,
    ): Result<List<Suggestion>>

    suspend fun getFmsUnitSuggestions(
        query: String,
        count: Int = 5
    ): Result<List<FmsUnitSuggestion>>

    suspend fun getAddressSuggestions(
        query: String,
        count: Int = 5
    ): Result<List<AddressSuggestion>>

    suspend fun findPartyByInn(
        inn: String
    ): Result<PartySuggestion?>
}
