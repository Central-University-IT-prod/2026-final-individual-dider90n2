package com.mvnh.feature.loans.data.remote.mapper

import com.mvnh.feature.loans.data.remote.dto.SuggestionDto
import com.mvnh.feature.loans.domain.model.suggestion.EmailSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.FioSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.Suggestion

internal fun SuggestionDto.toDomain(): Suggestion? {
    return when {
        data.isFio() -> FioSuggestion(
            fullName = value,
            firstName = data.name,
            lastName = data.surname,
            middleName = data.patronymic
        )
        data.isEmail() -> EmailSuggestion(
            email = value,
            local = data.local!!,
            domain = data.domain!!
        )
        else -> null
    }
}

internal fun List<SuggestionDto>.toDomain(): List<Suggestion> {
    return mapNotNull { it.toDomain() }
}

internal fun List<Suggestion>.filterFioSuggestions(): List<FioSuggestion> {
    return filterIsInstance<FioSuggestion>()
}

internal fun List<Suggestion>.filterEmailSuggestions(): List<EmailSuggestion> {
    return filterIsInstance<EmailSuggestion>()
}
