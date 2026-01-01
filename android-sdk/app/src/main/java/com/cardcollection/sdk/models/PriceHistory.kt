package com.cardcollection.sdk.models

data class PriceHistory(
    val id: String? = null,
    val cardId: String,
    val price: Double,
    val currency: String? = null,
    val condition: String? = null,
    val source: String? = null,
    val timestamp: Long? = null,
    val notes: String? = null,
    val createdAt: Long? = null
)