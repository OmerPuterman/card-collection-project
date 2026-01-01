package com.cardcollection.sdk.repository

import com.cardcollection.sdk.api.ApiService
import com.cardcollection.sdk.models.Card

class CardRepository(private val apiService: ApiService) {

    /**
     * Get all cards
     */
    suspend fun getAllCards(): Result<List<Card>> {
        return try {
            val cards = apiService.getAllCards()
            Result.success(cards)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Get card by ID
     */
    suspend fun getCardById(id: String): Result<Card> {
        return try {
            val card = apiService.getCardById(id)
            Result.success(card)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Search cards with filters
     */
    suspend fun searchCards(
        query: String? = null,
        game: String? = null,
        cardType: String? = null
    ): Result<List<Card>> {
        return try {
            val cards = apiService.searchCards(query, game, cardType)
            Result.success(cards)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Search cards by game type
     */
    suspend fun getCardsByGame(game: String): Result<List<Card>> {
        return searchCards(game = game)
    }

    /**
     * Search cards by type
     */
    suspend fun getCardsByType(cardType: String): Result<List<Card>> {
        return searchCards(cardType = cardType)
    }
}