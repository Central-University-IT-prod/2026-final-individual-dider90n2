package com.mvnh.feature.loans.domain.usecase

import com.mvnh.feature.loans.data.remote.mapper.filterEmailSuggestions
import com.mvnh.feature.loans.domain.model.suggestion.EmailSuggestion
import com.mvnh.feature.loans.domain.repository.SuggestionsRepository
import javax.inject.Inject

class GetEmailSuggestionsUseCase @Inject constructor(
    private val repository: SuggestionsRepository
) {
    suspend operator fun invoke(
        query: String,
        count: Int = 5
    ): Result<List<EmailSuggestion>> =
        repository.getEmailSuggestions(query, count)
            .map { suggestions ->
                suggestions.filterEmailSuggestions()
            }
}