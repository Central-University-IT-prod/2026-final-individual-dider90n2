package com.mvnh.feature.loans.domain.usecase

import com.mvnh.feature.loans.domain.model.suggestion.FmsUnitSuggestion
import com.mvnh.feature.loans.domain.repository.SuggestionsRepository
import javax.inject.Inject

class GetFmsUnitSuggestionsUseCase @Inject constructor(
    private val repository: SuggestionsRepository
) {
    suspend operator fun invoke(
        query: String,
        count: Int = 5
    ): Result<List<FmsUnitSuggestion>> =
        repository.getFmsUnitSuggestions(query, count)
}
