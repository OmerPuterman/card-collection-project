package com.cardcollection.sdk.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

object RetrofitClient {

    private var baseUrl: String = ""
    private var apiKey: String = ""

    // Lazy initialization - only create once
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(60, TimeUnit.SECONDS)
            .readTimeout(60, TimeUnit.SECONDS)
            .writeTimeout(60, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor { chain ->
                val request = chain.request().newBuilder()
                    .apply {
                        if (apiKey.isNotEmpty()) {
                            addHeader("Authorization", "Bearer $apiKey")
                        }
                        addHeader("Content-Type", "application/json")
                    }
                    .build()
                chain.proceed(request)
            }
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            })
            .build()
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl.let { if (it.endsWith("/")) it else "$it/" })
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Initialize the Retrofit client with base URL and optional API key
     */
    fun initialize(baseUrl: String, apiKey: String = "") {
        this.baseUrl = baseUrl
        this.apiKey = apiKey
    }

    /**
     * Get the API service
     */
    fun getApiService(): ApiService {
        if (baseUrl.isEmpty()) {
            throw IllegalStateException(
                "CardCollectionSDK must be initialized first! " +
                        "Call CardCollectionSDK.initialize(context, baseUrl) before using the SDK."
            )
        }
        return retrofit.create(ApiService::class.java)
    }

    /**
     * Check if SDK is initialized
     */
    fun isInitialized(): Boolean {
        return baseUrl.isNotEmpty()
    }
}