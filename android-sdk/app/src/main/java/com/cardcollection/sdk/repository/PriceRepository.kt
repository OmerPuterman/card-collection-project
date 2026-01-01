package com.cardcollection.sdk.repository

import com.cardcollection.sdk.api.ApiService
import com.cardcollection.sdk.api.PriceChangeResponse
import com.cardcollection.sdk.models.PriceHistory

class PriceRepository(private val apiService: ApiService) {

    /**
     * Get price history for a card
     */
    suspend fun getCardPriceHistory(cardId: String): Result<List<PriceHistory>> {
        return try {
            val history = apiService.getCardPriceHistory(cardId)
            Result.success(history)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get latest price for a card
     */
    suspend fun getLatestPrice(cardId: String): Result<PriceHistory> {
        return try {
            val price = apiService.getLatestPrice(cardId)
            Result.success(price)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get price change over time
     */
    suspend fun getPriceChange(cardId: String, daysAgo: Long = 7): Result<PriceChangeResponse> {
        return try {
            val change = apiService.getPriceChange(cardId, daysAgo)
            Result.success(change)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Add a price point
     */
    suspend fun addPricePoint(
        cardId: String,
        price: Double,
        condition: String = "Near Mint",
        source: String = "manual"
    ): Result<PriceHistory> {
        return try {
            val priceHistory = PriceHistory(
                cardId = cardId,
                price = price,
                condition = condition,
                source = source,
                currency = "USD",
                timestamp = System.currentTimeMillis()
            )
            val created = apiService.addPricePoint(priceHistory)
            Result.success(created)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}