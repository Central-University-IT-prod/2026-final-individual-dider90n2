package com.mvnh.feature.loans.domain.usecase

import com.mvnh.feature.loans.domain.model.suggestion.AddressSuggestion
import com.mvnh.feature.loans.domain.repository.SuggestionsRepository
import javax.inject.Inject

class GetAddressSuggestionsUseCase @Inject constructor(
    private val repository: SuggestionsRepository
) {
    suspend operator fun invoke(
        query: String,
        count: Int = 5
    ): Result<List<AddressSuggestion>> =
        repository.getAddressSuggestions(query, count)
}
