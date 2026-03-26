package com.mvnh.feature.loans.presentation.model

import androidx.compose.runtime.Immutable
import com.mvnh.feature.loans.domain.model.suggestion.PartySuggestion

@Immutable
data class PartyUiModel(
    val name: String,
    val fullName: String?,
    val inn: String?,
    val ogrn: String?,
    val status: String?,
    val opfShort: String?,
    val address: String?,
    val managementName: String?,
    val employeeCount: Int?
)

fun PartySuggestion.toUiModel() = PartyUiModel(
    name = name,
    fullName = fullName,
    inn = inn,
    ogrn = ogrn,
    status = status,
    opfShort = opfShort,
    address = address,
    managementName = managementName,
    employeeCount = employeeCount
)