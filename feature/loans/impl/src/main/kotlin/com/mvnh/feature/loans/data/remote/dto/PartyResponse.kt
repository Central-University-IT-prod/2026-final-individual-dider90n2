@file:OptIn(InternalSerializationApi::class)

package com.mvnh.feature.loans.data.remote.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PartyResponse(
    val suggestions: List<PartyDto>
)

@Serializable
data class PartyDto(
    val value: String,
    @SerialName("unrestricted_value")
    val unrestrictedValue: String,
    val data: PartyDataDto
)

@Serializable
data class PartyDataDto(
    val inn: String? = null,
    val ogrn: String? = null,
    val kpp: String? = null,
    val name: PartyNameDto? = null,
    val type: String? = null,
    val state: PartyStateDto? = null,
    val opf: PartyOpfDto? = null,
    val management: PartyManagementDto? = null,
    val address: PartyAddressDto? = null,
    val okved: String? = null,
    @SerialName("employee_count")
    val employeeCount: Int? = null
)

@Serializable
data class PartyNameDto(
    @SerialName("full_with_opf")
    val fullWithOpf: String? = null,
    @SerialName("short_with_opf")
    val shortWithOpf: String? = null,
    val full: String? = null,
    val short: String? = null
)

@Serializable
data class PartyStateDto(
    val status: String? = null,
    @SerialName("registration_date")
    val registrationDate: Long? = null,
    @SerialName("liquidation_date")
    val liquidationDate: Long? = null
)

@Serializable
data class PartyOpfDto(
    val type: String? = null,
    val code: String? = null,
    val full: String? = null,
    val short: String? = null
)

@Serializable
data class PartyManagementDto(
    val name: String? = null,
    val post: String? = null
)

@Serializable
data class PartyAddressDto(
    val value: String? = null,
    @SerialName("unrestricted_value")
    val unrestrictedValue: String? = null
)
