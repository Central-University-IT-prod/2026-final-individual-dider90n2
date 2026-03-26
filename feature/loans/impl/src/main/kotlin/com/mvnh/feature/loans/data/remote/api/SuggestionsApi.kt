package com.mvnh.feature.loans.data.remote.api

import com.mvnh.feature.loans.data.remote.dto.AddressResponse
import com.mvnh.feature.loans.data.remote.dto.FmsUnitResponse
import com.mvnh.feature.loans.data.remote.dto.PartyResponse
import com.mvnh.feature.loans.data.remote.dto.SuggestionRequest
import com.mvnh.feature.loans.data.remote.dto.SuggestionResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

internal interface SuggestionsApi {

    @POST("suggest/fio")
    suspend fun getFioSuggestions(@Body request: SuggestionRequest): Response<SuggestionResponse>

    @POST("suggest/email")
    suspend fun getEmailSuggestions(@Body request: SuggestionRequest): Response<SuggestionResponse>

    @POST("suggest/fms_unit")
    suspend fun getFmsUnitSuggestions(@Body request: SuggestionRequest): Response<FmsUnitResponse>

    @POST("suggest/address")
    suspend fun getAddressSuggestions(@Body request: SuggestionRequest): Response<AddressResponse>

    @POST("findById/party")
    suspend fun findPartyByInn(@Body request: SuggestionRequest): Response<PartyResponse>
}
