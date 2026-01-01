package com.cardcollection.sdk.repository

import com.cardcollection.sdk.api.ApiService
import com.cardcollection.sdk.models.CollectionItem
import com.cardcollection.sdk.models.CollectionStats

class CollectionRepository(private val apiService: ApiService) {

    /**
     * Get user's entire collection
     */
    suspend fun getUserCollection(userId: String): Result<List<CollectionItem>> {
        return try {
            val collection = apiService.getUserCollection(userId)
            Result.success(collection)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Add a card to user's collection
     */
    suspend fun addToCollection(
        userId: String,
        cardId: String,
        quantity: Int,
        condition: String?,
        purchasePrice: Double?
    ): Result<CollectionItem> {
        return try {
            val response = apiService.addToCollection(
                userId = userId,
                cardId = cardId,
                quantity = quantity,
                condition = condition,
                purchasePrice = purchasePrice
            )
            Result.success(response)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Remove card from collection
     */
    suspend fun removeFromCollection(itemId: String): Result<Boolean> {
        return try {
            val response = apiService.removeFromCollection(itemId)
            Result.success(response.isSuccessful)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get total collection value
     */
    suspend fun getTotalCollectionValue(userId: String): Result<Double> {
        return try {
            val response = apiService.getTotalCollectionValue(userId)
            val totalValue = response["totalValue"] ?: 0.0
            Result.success(totalValue)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get collection statistics
     */
    suspend fun getCollectionStats(userId: String): Result<CollectionStats> {
        return try {
            val stats = apiService.getCollectionStats(userId)
            Result.success(stats)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}