package com.cardcollection.sdk

import android.content.Context
import com.cardcollection.sdk.api.RetrofitClient
import com.cardcollection.sdk.repository.CardRepository
import com.cardcollection.sdk.repository.CollectionRepository
import com.cardcollection.sdk.repository.PriceRepository

object CardCollectionSDK {

    private var isInitialized = false
    private lateinit var appContext: Context

    // Repository instances
    private val cardRepository by lazy { CardRepository(RetrofitClient.getApiService()) }
    private val collectionRepository by lazy { CollectionRepository(RetrofitClient.getApiService()) }
    private val priceRepository by lazy { PriceRepository(RetrofitClient.getApiService()) }

    /**
     * Initialize the SDK
     *
     * @param context Application context
     * @param baseUrl Base URL of your API (e.g., "http://localhost:8080" or "https://your-api.com")
     * @param apiKey Optional API key for authentication
     */
    fun initialize(context: Context, baseUrl: String, apiKey: String = "") {
        appContext = context.applicationContext
        RetrofitClient.initialize(baseUrl, apiKey)
        isInitialized = true
    }

    /**
     * Get the Card Repository
     *
     * Use this to:
     * - Browse all cards
     * - Search for specific cards
     * - Get card details
     */
    fun cards(): CardRepository {
        checkInitialized()
        return cardRepository
    }

    /**
     * Get the Collection Repository
     *
     * Use this to:
     * - View user's collection
     * - Add/remove cards from collection
     * - Calculate collection value
     * - Get collection statistics
     */
    fun collection(): CollectionRepository {
        checkInitialized()
        return collectionRepository
    }

    /**
     * Get the Price Repository
     *
     * Use this to:
     * - Get price history for cards
     * - Track price changes
     * - Get latest prices
     */
    fun prices(): PriceRepository {
        checkInitialized()
        return priceRepository
    }

    /**
     * Check if SDK is initialized
     */
    fun isInitialized(): Boolean {
        return isInitialized && RetrofitClient.isInitialized()
    }

    /**
     * Internal check to ensure SDK is initialized before use
     */
    private fun checkInitialized() {
        if (!isInitialized) {
            throw IllegalStateException(
                """
                CardCollectionSDK is not initialized!
                
                Please initialize the SDK in your Application class:
                
                class MyApp : Application() {
                    override fun onCreate() {
                        super.onCreate()
                        CardCollectionSDK.initialize(
                            context = this,
                            baseUrl = "https://your-api-url.com"
                        )
                    }
                }
                """.trimIndent()
            )
        }
    }
}