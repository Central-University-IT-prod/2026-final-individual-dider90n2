package com.mvnh.feature.loans.domain.model.suggestion

sealed interface Suggestion

data class FioSuggestion(
    val fullName: String,
    val firstName: String?,
    val lastName: String?,
    val middleName: String?
) : Suggestion

data class EmailSuggestion(
    val email: String,
    val local: String,
    val domain: String
) : Suggestion

data class FmsUnitSuggestion(
    val value: String,
    val code: String?,
    val name: String?,
    val regionCode: String?
) : Suggestion

data class AddressSuggestion(
    val value: String,
    val unrestrictedValue: String,
    val postalCode: String?,
    val region: String?,
    val city: String?,
    val street: String?,
    val house: String?,
    val flat: String?,
    val fiasId: String?,
    val geoLat: String?,
    val geoLon: String?
) : Suggestion

data class PartySuggestion(
    val name: String,
    val fullName: String?,
    val inn: String?,
    val ogrn: String?,
    val kpp: String?,
    val type: String?,
    val status: String?,
    val opfShort: String?,
    val address: String?,
    val managementName: String?,
    val managementPost: String?,
    val employeeCount: Int?
) : Suggestion
