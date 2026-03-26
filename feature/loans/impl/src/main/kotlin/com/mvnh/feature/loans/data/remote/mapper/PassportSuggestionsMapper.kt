package com.mvnh.feature.loans.data.remote.mapper

import com.mvnh.feature.loans.data.remote.dto.AddressDto
import com.mvnh.feature.loans.data.remote.dto.FmsUnitDto
import com.mvnh.feature.loans.data.remote.dto.PartyDto
import com.mvnh.feature.loans.domain.model.suggestion.AddressSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.FmsUnitSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.PartySuggestion

internal fun FmsUnitDto.toDomain(): FmsUnitSuggestion = FmsUnitSuggestion(
    value = value,
    code = data.code,
    name = data.name,
    regionCode = data.regionCode
)

internal fun List<FmsUnitDto>.toFmsUnitDomain(): List<FmsUnitSuggestion> = map { it.toDomain() }

internal fun AddressDto.toDomain(): AddressSuggestion = AddressSuggestion(
    value = value,
    unrestrictedValue = unrestrictedValue,
    postalCode = data.postalCode,
    region = data.region,
    city = data.city,
    street = data.street,
    house = data.house,
    flat = data.flat,
    fiasId = data.fiasId,
    geoLat = data.geoLat,
    geoLon = data.geoLon
)

internal fun List<AddressDto>.toAddressDomain(): List<AddressSuggestion> = map { it.toDomain() }

internal fun PartyDto.toDomain(): PartySuggestion = PartySuggestion(
    name = value,
    fullName = data.name?.fullWithOpf,
    inn = data.inn,
    ogrn = data.ogrn,
    kpp = data.kpp,
    type = data.type,
    status = data.state?.status,
    opfShort = data.opf?.short,
    address = data.address?.value,
    managementName = data.management?.name,
    managementPost = data.management?.post,
    employeeCount = data.employeeCount
)

internal fun List<PartyDto>.toPartyDomain(): List<PartySuggestion> = map { it.toDomain() }
