package com.cardcollection.sdk.models

data class CollectionStats(
    val uniqueCards: Int,
    val totalCards: Int,
    val totalValue: Double,
    val totalInvested: Double,
    val profitLoss: Double
)