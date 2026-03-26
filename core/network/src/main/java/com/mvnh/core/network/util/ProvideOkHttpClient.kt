package com.mvnh.core.network.util

import okhttp3.Interceptor
import okhttp3.OkHttpClient

fun provideOkHttpClient(interceptor: Interceptor? = null): OkHttpClient {
    return OkHttpClient.Builder()
        .apply {
            interceptor?.let { addInterceptor(it) }
        }
        .build()
}