package com.cardcollection.sdk.api

import com.cardcollection.sdk.models.Card
import com.cardcollection.sdk.models.CollectionItem
import com.cardcollection.sdk.models.CollectionStats
import com.cardcollection.sdk.models.PriceHistory
import retrofit2.Response
import retrofit2.http.*

interface ApiService {

    // ==================== CARDS ====================

    @GET("api/cards")
    suspend fun getAllCards(): List<Card>

    @GET("api/cards/{id}")
    suspend fun getCardById(@Path("id") id: String): Card

    @GET("api/cards/search")
    suspend fun searchCards(
        @Query("query") query: String? = null,
        @Query("game") game: String? = null,
        @Query("cardType") cardType: String? = null
    ): List<Card>

    // ==================== COLLECTIONS ====================

    @GET("api/collections/{userId}")
    suspend fun getUserCollection(@Path("userId") userId: String): List<CollectionItem>

    @GET("api/collections/{userId}/test/add-card")
    suspend fun addToCollection(
        @Path("userId") userId: String,
        @Query("cardId") cardId: String,
        @Query("quantity") quantity: Int,
        @Query("condition") condition: String?,
        @Query("purchasePrice") purchasePrice: Double?
    ): CollectionItem

    @DELETE("api/collections/items/{itemId}")
    suspend fun removeFromCollection(@Path("itemId") itemId: String): Response<Void>

    @GET("api/collections/{userId}/value")
    suspend fun getTotalCollectionValue(@Path("userId") userId: String): Map<String, Double>

    @GET("api/collections/{userId}/stats")
    suspend fun getCollectionStats(@Path("userId") userId: String): CollectionStats

    // ==================== PRICES ====================

    @GET("api/prices/card/{cardId}")
    suspend fun getCardPriceHistory(@Path("cardId") cardId: String): List<PriceHistory>

    @GET("api/prices/card/{cardId}/latest")
    suspend fun getLatestPrice(@Path("cardId") cardId: String): PriceHistory

    @GET("api/prices/card/{cardId}/change")
    suspend fun getPriceChange(
        @Path("cardId") cardId: String,
        @Query("daysAgo") daysAgo: Long = 7
    ): PriceChangeResponse

    @POST("api/prices")
    suspend fun addPricePoint(@Body priceHistory: PriceHistory): PriceHistory
}

// Response model for price change
data class PriceChangeResponse(
    val oldPrice: Double,
    val newPrice: Double,
    val change: Double,
    val changePercent: Double
)