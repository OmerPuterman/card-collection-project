package com.cardcollection.sdk.models

data class Card(
    val id: String,
    val name: String,
    val cardType: String,
    val game: String,

    // One Piece TCG Specific
    val color: String? = null,
    val cost: Int? = null,
    val power: Int? = null,
    val counter: Int? = null,
    val attribute: String? = null,
    val effect: String? = null,
    val trigger: String? = null,

    // Soccer Cards Specific
    val playerName: String? = null,
    val team: String? = null,
    val league: String? = null,
    val position: String? = null,
    val rating: Int? = null,
    val season: String? = null,

    // Common Fields
    val set: String,
    val setCode: String? = null,
    val number: String? = null,
    val rarity: String,
    val imageUrl: String? = null,
    val artist: String? = null,
    val currentPrice: Double? = null,
    val releaseDate: String? = null,
    val tags: List<String>? = null,
    val attributes: Map<String, Any>? = null,

    // Metadata
    val createdAt: Long? = null,
    val updatedAt: Long? = null
)