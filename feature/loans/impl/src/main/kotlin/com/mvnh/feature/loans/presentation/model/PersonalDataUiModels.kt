package com.mvnh.feature.loans.presentation.model

import androidx.compose.runtime.Immutable
import com.mvnh.feature.loans.domain.model.suggestion.EmailSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.FioSuggestion

@Immutable
data class FioSuggestionUiModel(
    val value: String,
    val firstName: String? = null,
    val lastName: String? = null,
    val middleName: String? = null,
)

@Immutable
data class EmailSuggestionUiModel(
    val value: String,
    val local: String,
    val domain: String
)

fun FioSuggestion.toUiModel() = FioSuggestionUiModel(
    value = fullName,
    firstName = firstName,
    lastName = lastName,
    middleName = middleName
)

fun EmailSuggestion.toUiModel() = EmailSuggestionUiModel(
    value = email,
    local = local,
    domain = domain
)
