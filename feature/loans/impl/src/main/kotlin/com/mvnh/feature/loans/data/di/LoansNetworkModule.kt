package com.mvnh.feature.loans.data.di

import com.mvnh.core.network.util.bind
import com.mvnh.core.network.util.provideOkHttpClient
import com.mvnh.core.network.util.provideRetrofit
import com.mvnh.feature.loans.data.remote.api.CurrencyApi
import com.mvnh.feature.loans.data.remote.api.SuggestionsApi
import com.mvnh.feature.loans.data.remote.repository.CurrencyRepositoryImpl
import com.mvnh.feature.loans.data.remote.repository.SuggestionsRepositoryImpl
import com.mvnh.feature.loans.domain.repository.CurrencyRepository
import com.mvnh.feature.loans.domain.repository.SuggestionsRepository
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import javax.inject.Named
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
internal object LoansNetworkModule {

    private const val DADATA_BASE_URL = "https://suggestions.dadata.ru/suggestions/api/4_1/rs/"
    private const val CURRENCY_BASE_URL = "https://unirateapi.com/api/"
    private const val DADATA_API_KEY = ""

    @Provides
    @Singleton
    @Named("dadata")
    fun provideDadataAuthInterceptor(): Interceptor = Interceptor { chain ->
        val originalRequest = chain.request()
        val requestWithAuth = originalRequest.newBuilder()
            .addHeader("Content-Type", "application/json")
            .addHeader("Accept", "application/json")
            .addHeader("Authorization", "Token $DADATA_API_KEY")
            .build()
        chain.proceed(requestWithAuth)
    }

    @Provides
    @Singleton
    @Named("dadata")
    fun provideDadataOkHttpClient(
        @Named("dadata") authInterceptor: Interceptor
    ): OkHttpClient = provideOkHttpClient(interceptor = authInterceptor)

    @Provides
    @Singleton
    @Named("dadata")
    fun provideDadataRetrofit(
        @Named("dadata") okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit = provideRetrofit(DADATA_BASE_URL, okHttpClient, json)

    @Provides
    @Singleton
    fun provideSuggestionsApi(@Named("dadata") retrofit: Retrofit): SuggestionsApi =
        retrofit.bind<SuggestionsApi>()

    @Provides
    @Singleton
    fun provideSuggestionsRepository(
        impl: SuggestionsRepositoryImpl
    ): SuggestionsRepository = impl

    @Provides
    @Singleton
    @Named("currency")
    fun provideCurrencyOkHttpClient(): OkHttpClient = provideOkHttpClient(interceptor = null)

    @Provides
    @Singleton
    @Named("currency")
    fun provideCurrencyRetrofit(
        @Named("currency") okHttpClient: OkHttpClient,
        json: Json
    ): Retrofit = provideRetrofit(CURRENCY_BASE_URL, okHttpClient, json)

    @Provides
    @Singleton
    fun provideCurrencyApi(@Named("currency") retrofit: Retrofit): CurrencyApi =
        retrofit.bind<CurrencyApi>()

    @Provides
    @Singleton
    fun provideCurrencyRepository(
        impl: CurrencyRepositoryImpl
    ): CurrencyRepository = impl
}
