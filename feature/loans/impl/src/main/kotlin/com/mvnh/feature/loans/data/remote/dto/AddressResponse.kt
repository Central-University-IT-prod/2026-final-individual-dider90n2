@file:OptIn(InternalSerializationApi::class)

package com.mvnh.feature.loans.data.remote.dto

import kotlinx.serialization.InternalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AddressResponse(
    val suggestions: List<AddressDto>
)

@Serializable
data class AddressDto(
    val value: String,
    @SerialName("unrestricted_value")
    val unrestrictedValue: String,
    val data: AddressDataDto
)

@Serializable
data class AddressDataDto(
    @SerialName("postal_code")
    val postalCode: String? = null,
    val country: String? = null,
    @SerialName("country_iso_code")
    val countryIsoCode: String? = null,
    @SerialName("federal_district")
    val federalDistrict: String? = null,
    @SerialName("region_with_type")
    val regionWithType: String? = null,
    @SerialName("region_type")
    val regionType: String? = null,
    @SerialName("region_type_full")
    val regionTypeFull: String? = null,
    val region: String? = null,
    @SerialName("city_with_type")
    val cityWithType: String? = null,
    @SerialName("city_type")
    val cityType: String? = null,
    @SerialName("city_type_full")
    val cityTypeFull: String? = null,
    val city: String? = null,
    @SerialName("city_area")
    val cityArea: String? = null,
    @SerialName("street_with_type")
    val streetWithType: String? = null,
    @SerialName("street_type")
    val streetType: String? = null,
    @SerialName("street_type_full")
    val streetTypeFull: String? = null,
    val street: String? = null,
    @SerialName("house_type")
    val houseType: String? = null,
    @SerialName("house_type_full")
    val houseTypeFull: String? = null,
    val house: String? = null,
    @SerialName("block_type")
    val blockType: String? = null,
    @SerialName("block_type_full")
    val blockTypeFull: String? = null,
    val block: String? = null,
    @SerialName("flat_type")
    val flatType: String? = null,
    @SerialName("flat_type_full")
    val flatTypeFull: String? = null,
    val flat: String? = null,
    @SerialName("fias_id")
    val fiasId: String? = null,
    @SerialName("fias_level")
    val fiasLevel: String? = null,
    @SerialName("kladr_id")
    val kladrId: String? = null,
    @SerialName("geo_lat")
    val geoLat: String? = null,
    @SerialName("geo_lon")
    val geoLon: String? = null,
    val timezone: String? = null
)
