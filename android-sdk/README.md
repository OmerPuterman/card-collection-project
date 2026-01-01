# Card Collection SDK

A powerful Android library for managing card collections with real-time price tracking and portfolio analytics. Perfect for trading card collectors (One Piece TCG, Soccer Cards, Pokemon, MTG, and more!).

## Features

- Browse & Search Cards - Explore thousands of cards across multiple games
- Collection Management - Track your personal collection with quantities and conditions
- Price Tracking - Monitor card values with historical price data
- Portfolio Analytics - Calculate total value, profit/loss, and ROI
- Async Operations - Built with Kotlin Coroutines for smooth performance
- Type-Safe - Fully typed Kotlin API with null safety
- Lightweight - Minimal dependencies, optimized for performance

## Installation

### Step 1: Add JitPack repository

In your settings.gradle.kts:
```
dependencyResolutionManagement {
    repositories {
        google()
        mavenCentral()
        maven { url = uri("https://jitpack.io") }
    }
}
```

### Step 2: Add the dependency

In your app's build.gradle.kts:
```
dependencies {
    implementation("com.github.yourusername:card-collection-sdk:1.0.0")
}
```

## Quick Start

### 1. Initialize the SDK

In your Application class:
```
class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        
        CardCollectionSDK.initialize(
            context = this,
            baseUrl = "https://your-api-url.com"
        )
    }
}
```

### 2. Browse Cards
```
lifecycleScope.launch {
    CardCollectionSDK.cards().getAllCards()
        .onSuccess { cards ->
            println("Found ${cards.size} cards!")
        }
}
```

### 3. Search for Specific Cards
```
lifecycleScope.launch {
    CardCollectionSDK.cards()
        .searchCards(query = "Luffy", game = "ONE_PIECE_TCG")
        .onSuccess { cards ->
            cards.forEach { card ->
                println("${card.name} - ${card.rarity}")
            }
        }
}
```

### 4. Manage Your Collection
```
lifecycleScope.launch {
    // Add card to collection
    CardCollectionSDK.collection()
        .addToCollection(
            userId = "user123",
            cardId = "card-id",
            quantity = 2,
            condition = "Near Mint",
            purchasePrice = 45.99
        )
    
    // Get collection value
    CardCollectionSDK.collection()
        .getTotalCollectionValue("user123")
        .onSuccess { totalValue ->
            println("Collection worth: $totalValue")
        }
}
```

### 5. Track Prices
```
lifecycleScope.launch {
    // Get price history
    CardCollectionSDK.prices()
        .getCardPriceHistory(cardId)
        .onSuccess { history ->
            println("Found ${history.size} price points")
        }
    
    // Get price change
    CardCollectionSDK.prices()
        .getPriceChange(cardId, daysAgo = 7)
        .onSuccess { change ->
            println("Price changed by ${change.changePercent}%")
        }
}
```

## API Reference

### CardRepository

- getAllCards() - Get all cards
- getCardById(id) - Get specific card
- searchCards(query, game, type) - Search with filters
- getCardsByGame(game) - Filter by game type

### CollectionRepository

- getUserCollection(userId) - Get user's collection
- addToCollection(...) - Add card to collection
- removeFromCollection(itemId) - Remove card
- getTotalCollectionValue(userId) - Get total value
- getCollectionStats(userId) - Get statistics

### PriceRepository

- getCardPriceHistory(cardId) - Get price history
- getLatestPrice(cardId) - Get current price
- getPriceChange(cardId, days) - Get price change

## Supported Card Types

- One Piece TCG - Characters, Events, Stages, Leaders
- Soccer Cards - Player cards, Team badges
- Pokemon (expandable)
- Magic: The Gathering (expandable)

## Requirements

- Minimum SDK: 24 (Android 7.0)
- Target SDK: 34 (Android 14)
- Kotlin: 1.9+

