package com.mvnh.feature.loans.data.remote.repository

import android.util.Log
import com.mvnh.core.common.di.IoDispatcher
import com.mvnh.feature.loans.data.remote.api.SuggestionsApi
import com.mvnh.feature.loans.data.remote.dto.SuggestionRequest
import com.mvnh.feature.loans.data.remote.mapper.toAddressDomain
import com.mvnh.feature.loans.data.remote.mapper.toDomain
import com.mvnh.feature.loans.data.remote.mapper.toFmsUnitDomain
import com.mvnh.feature.loans.domain.model.suggestion.AddressSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.FmsUnitSuggestion
import com.mvnh.feature.loans.domain.model.suggestion.PartySuggestion
import com.mvnh.feature.loans.domain.model.suggestion.Suggestion
import com.mvnh.feature.loans.domain.repository.SuggestionsRepository
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.withContext
import java.io.IOException
import javax.inject.Inject

internal class SuggestionsRepositoryImpl @Inject constructor(
    private val api: SuggestionsApi,
    @IoDispatcher private val ioDispatcher: CoroutineDispatcher
) : SuggestionsRepository {

    override suspend fun getFioSuggestions(
        query: String,
        count: Int,
        parts: List<String>?
    ): Result<List<Suggestion>> = withContext(ioDispatcher) {
        Log.d(TAG, "getFioSuggestions: query='$query', count=$count, parts=$parts")
        runCatching {
            val request = SuggestionRequest(query = query, count = count, parts = parts)
            val response = api.getFioSuggestions(request)
            if (response.isSuccessful) {
                response.body()?.suggestions?.toDomain()
                    ?: throw Exception("Empty response body")
            } else {
                throw IOException("Failed to fetch suggestions: ${response.code()} ${response.message()}")
            }
        }.onFailure { error ->
            Log.e(TAG, "getFioSuggestions failed", error)
        }
    }

    override suspend fun getEmailSuggestions(
        query: String,
        count: Int
    ): Result<List<Suggestion>> = withContext(ioDispatcher) {
        Log.d(TAG, "getEmailSuggestions: query='$query', count=$count")
        runCatching {
            val request = SuggestionRequest(query = query, count = count)
            val response = api.getEmailSuggestions(request)
            if (response.isSuccessful) {
                response.body()?.suggestions?.toDomain()
                    ?: throw Exception("Empty response body")
            } else {
                throw IOException("Failed to fetch suggestions: ${response.code()} ${response.message()}")
            }
        }.onFailure { error ->
            Log.e(TAG, "getEmailSuggestions failed", error)
        }
    }

    override suspend fun getFmsUnitSuggestions(
        query: String,
        count: Int
    ): Result<List<FmsUnitSuggestion>> = withContext(ioDispatcher) {
        Log.d(TAG, "getFmsUnitSuggestions: query='$query', count=$count")
        runCatching {
            val request = SuggestionRequest(query = query, count = count)
            val response = api.getFmsUnitSuggestions(request)
            if (response.isSuccessful) {
                response.body()?.suggestions?.toFmsUnitDomain()
                    ?: throw Exception("Empty response body")
            } else {
                throw IOException("Failed to fetch FMS unit suggestions: ${response.code()} ${response.message()}")
            }
        }.onFailure { error ->
            Log.e(TAG, "getFmsUnitSuggestions failed", error)
        }
    }

    override suspend fun getAddressSuggestions(
        query: String,
        count: Int
    ): Result<List<AddressSuggestion>> = withContext(ioDispatcher) {
        Log.d(TAG, "getAddressSuggestions: query='$query', count=$count")
        runCatching {
            val request = SuggestionRequest(query = query, count = count)
            val response = api.getAddressSuggestions(request)
            if (response.isSuccessful) {
                response.body()?.suggestions?.toAddressDomain()
                    ?: throw Exception("Empty response body")
            } else {
                throw IOException("Failed to fetch address suggestions: ${response.code()} ${response.message()}")
            }
        }.onFailure { error ->
            Log.e(TAG, "getAddressSuggestions failed", error)
        }
    }

    override suspend fun findPartyByInn(
        inn: String
    ): Result<PartySuggestion?> = withContext(ioDispatcher) {
        Log.d(TAG, "findPartyByInn: inn='$inn'")
        runCatching {
            val request = SuggestionRequest(query = inn, count = 1)
            val response = api.findPartyByInn(request)
            if (response.isSuccessful) {
                response.body()?.suggestions?.firstOrNull()?.toDomain()
            } else {
                throw IOException("Failed to find party by INN: ${response.code()} ${response.message()}")
            }
        }.onFailure { error ->
            Log.e(TAG, "findPartyByInn failed", error)
        }
    }

    companion object {
        private const val TAG = "SuggestionsRepository"
    }
}
