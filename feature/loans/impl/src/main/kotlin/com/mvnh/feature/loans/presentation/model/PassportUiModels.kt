package com.mvnh.feature.loans.presentation.model

import androidx.compose.runtime.Immutable
import com.mvnh.feature.loans.domain.model.suggestion.AddressSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.FmsUnitSuggestion

@Immutable
data class FmsUnitUiModel(
    val value: String,
    val code: String?,
    val name: String?
)

fun FmsUnitSuggestion.toUiModel() = FmsUnitUiModel(
    value = value,
    code = code,
    name = name
)

@Immutable
data class AddressUiModel(
    val value: String,
    val fullAddress: String,
    val postalCode: String?,
    val city: String?,
    val street: String?
)

fun AddressSuggestion.toUiModel() = AddressUiModel(
    value = value,
    fullAddress = unrestrictedValue,
    postalCode = postalCode,
    city = city,
    street = street
)
