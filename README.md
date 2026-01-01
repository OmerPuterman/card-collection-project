# 🃏 One Piece TCG Card Collection App

**Full-stack mobile application for managing One Piece Trading Card Game collections with real-time price tracking.**

---

## 🌐 Live Demo

**Backend API:** https://harsh-josepha-omerputerman-0882e868.koyeb.app

**Test Endpoint:** https://harsh-josepha-omerputerman-0882e868.koyeb.app/api/cards

---

## 📱 Features

### Android App
- ✅ Modern Material Design dark theme UI
- ✅ Browse 43+ One Piece TCG cards with real images
- ✅ Interactive card details popup with price charts
- ✅ Personal collection management (add/remove cards)
- ✅ Real-time price tracking with 30-day history
- ✅ Beautiful data visualization using MPAndroidChart
- ✅ Settings page for user preferences

### Backend API
- ✅ RESTful API built with Spring Boot
- ✅ Firebase Firestore for cloud database
- ✅ Automated price generation with realistic trends
- ✅ Collection management endpoints
- ✅ Price history tracking
- ✅ Deployed to Koyeb cloud platform

---

## 🏗️ Architecture

### Tech Stack

**Backend:**
- Java 17
- Spring Boot 3.2.0
- Firebase Admin SDK
- Google Cloud Firestore
- Maven
- Docker

**Android:**
- Kotlin
- Android SDK (minSdk 24, targetSdk 34)
- Material Design Components
- Retrofit for API calls
- MPAndroidChart for data visualization
- Glide for image loading
- Coroutines for async operations

**Cloud Deployment:**
- Koyeb (Backend hosting)
- Firebase (Database)
- Docker containerization

---

## 📂 Project Structure
```
card-collection-sdk/
├── backend/                    # Spring Boot REST API
│   ├── src/
│   │   └── main/
│   │       ├── java/com/cardcollection/
│   │       │   ├── config/     # Firebase configuration
│   │       │   ├── controller/ # REST controllers
│   │       │   ├── models/     # Data models
│   │       │   └── service/    # Business logic
│   │       └── resources/
│   ├── Dockerfile              # Docker configuration
│   └── pom.xml                # Maven dependencies
│
└── android-sdk/               # Android application
    ├── app/                   # SDK library module
    │   └── src/main/java/com/cardcollection/sdk/
    │       ├── api/           # Retrofit API interfaces
    │       ├── models/        # Data models
    │       └── repository/    # Repository pattern
    │
    └── example-app/           # Example Android app
        └── src/main/
            ├── java/com/cardcollection/example/
            │   ├── CardDetailsDialog.kt    # Card popup
            │   ├── HomeFragment.kt         # Browse cards
            │   ├── CollectionFragment.kt   # User collection
            │   └── SettingsFragment.kt     # Settings
            └── res/
                ├── layout/    # XML layouts
                ├── drawable/  # Images & icons
                └── values/    # Colors & themes
```

---

## 🚀 Getting Started

### Prerequisites
- Java 17+
- Android Studio
- Firebase account
- Koyeb account (for deployment)

### Backend Setup

1. **Clone the repository:**
```bash
   git clone https://github.com/OmerPuterman/card-collection-project.git
   cd card-collection-project/backend
```

2. **Add Firebase credentials:**
   - Place `firebase-service-account.json` in `src/main/resources/`

3. **Run locally:**
```bash
   mvn spring-boot:run
```

4. **Access API:**
   - http://localhost:8080/api/cards

### Android App Setup

1. **Open in Android Studio:**
   - Open `card-collection-sdk/android-sdk` folder

2. **Configure backend URL:**
   - In `ExampleApp.kt`, set:
```kotlin
   CardCollectionSDK.initialize(
       context = this,
       baseUrl = "https://harsh-josepha-omerputerman-0882e868.koyeb.app"
   )
```

3. **Run the app:**
   - Select `example-app` configuration
   - Click Run

---

## 🎯 API Endpoints

### Cards
- `GET /api/cards` - Get all cards
- `GET /api/cards/{id}` - Get card by ID
- `GET /api/cards/search` - Search cards

### Collection
- `GET /api/collections/{userId}` - Get user collection
- `GET /api/collections/{userId}/test/add-card` - Add card to collection
- `GET /api/collections/{userId}/stats` - Get collection statistics
- `DELETE /api/collections/items/{itemId}` - Remove from collection

### Prices
- `GET /api/prices/card/{cardId}` - Get price history
- `GET /api/prices/card/{cardId}/change` - Get price change

---

## 🐳 Docker Deployment

**Build and run:**
```bash
docker build -t card-collection-api .
docker run -p 8080:8080 -e FIREBASE_CREDENTIALS="..." card-collection-api
```

---

## 📊 Key Features Implemented

1. **Professional SDK Design** - Reusable Android library
2. **Repository Pattern** - Clean architecture
3. **Real-time Data** - Firebase Firestore integration
4. **Interactive Charts** - 30-day price history visualization
5. **Modern UI/UX** - Material Design with dark theme
6. **Cloud Deployment** - Production-ready on Koyeb
7. **Error Handling** - Comprehensive exception handling
8. **Image Loading** - Optimized with Glide and caching

---

## 👨‍💻 Author

**Omer Puterman**

Advanced Seminar in Mobile Development - 2026

---

## 📝 License

This project was created for educational purposes.

---

## 🙏 Acknowledgments

- One Piece TCG for card images
- Firebase for cloud database
- Koyeb for hosting
- MPAndroidChart for data visualization
