package com.mvnh.feature.loans.domain.usecase

import android.util.Log
import com.mvnh.feature.loans.data.remote.mapper.filterFioSuggestions
import com.mvnh.feature.loans.domain.model.suggestion.FioSuggestion
import com.mvnh.feature.loans.domain.repository.SuggestionsRepository
import javax.inject.Inject

class GetFioSuggestionsUseCase @Inject constructor(
    private val repository: SuggestionsRepository
) {
    suspend operator fun invoke(
        query: String,
        count: Int = 5,
        parts: List<String>? = null
    ): Result<List<FioSuggestion>> {
        Log.d(TAG, "GetFioSuggestionsUseCase called: query='$query', count=$count, parts=$parts")
        return repository.getFioSuggestions(query, count, parts)
            .map { suggestions ->
                Log.d(TAG, "Repository returned ${suggestions.size} suggestions")
                val fioSuggestions = suggestions.filterFioSuggestions()
                Log.d(TAG, "After filtering FIO: ${fioSuggestions.size} suggestions")
                fioSuggestions
            }.onFailure { error ->
                Log.e(TAG, "GetFioSuggestionsUseCase failed", error)
            }
    }

    companion object {
        private const val TAG = "GetFioSuggestionsUC"
    }
}