package com.mvnh.feature.loans.domain.usecase

import com.mvnh.feature.loans.domain.model.suggestion.PartySuggestion
import com.mvnh.feature.loans.domain.repository.SuggestionsRepository
import javax.inject.Inject

class FindPartyByInnUseCase @Inject constructor(
    private val repository: SuggestionsRepository
) {
    suspend operator fun invoke(inn: String): Result<PartySuggestion?> =
        repository.findPartyByInn(inn)
}
