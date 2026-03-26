@file:OptIn(InternalSerializationApi::class)

package com.mvnh.feature.loans.data.remote.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class FmsUnitResponse(
    val suggestions: List<FmsUnitDto>
)

@Serializable
data class FmsUnitDto(
    val value: String,
    @SerialName("unrestricted_value")
    val unrestrictedValue: String,
    val data: FmsUnitDataDto
)

@Serializable
data class FmsUnitDataDto(
    val code: String? = null,
    val name: String? = null,
    @SerialName("region_code")
    val regionCode: String? = null,
    val type: String? = null
)
