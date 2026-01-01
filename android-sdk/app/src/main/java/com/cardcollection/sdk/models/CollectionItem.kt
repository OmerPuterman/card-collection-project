package com.cardcollection.sdk.models

data class CollectionItem(
    val id: String? = null,
    val userId: String? = null,
    val cardId: String,
    val card: Card? = null,

    // Collection-specific fields
    val quantity: Int,
    val condition: String,
    val purchasePrice: Double? = null,
    val purchaseCurrency: String? = null,
    val dateAcquired: Long? = null,
    val notes: String? = null,
    val isWishlist: Boolean? = null,

    // Metadata
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)