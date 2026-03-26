@file:OptIn(InternalSerializationApi::class)

package com.mvnh.feature.loans.data.remote.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.Serializable

@Serializable
data class SuggestionResponse(
    val suggestions: List<SuggestionDto>
)

@Serializable
data class SuggestionDto(
    val value: String,
    val data: SuggestionDataDto
)

@Serializable
data class SuggestionDataDto(
    val surname: String? = null,
    val name: String? = null,
    val patronymic: String? = null,
    val local: String? = null,
    val domain: String? = null
) {
    fun isFio(): Boolean = surname != null || name != null

    fun isEmail(): Boolean = local != null && domain != null
}
