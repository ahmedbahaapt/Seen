# Seen 🎬

**Seen** is a modern Android application built with **Kotlin** and **Jetpack Compose** for discovering, organizing, and tracking movies and TV series. Developed as part of the *Mobile Device Programming (PDM)* course at **Universidade Lusófona - Centro Universitário do Porto**.

![Kotlin](https://img.shields.io/badge/Kotlin-100%25-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
![Firebase](https://img.shields.io/badge/Firebase-Auth%20%26%20Firestore-FFCA28?style=flat-square&logo=firebase&logoColor=black)
![Status](https://img.shields.io/badge/Status-In%20Development-orange?style=flat-square)

---

## Overview

Seen provides a clean, minimalist experience for movie and series enthusiasts to manage their personal watchlist. Users can search for titles in real time via the **OMDb API**, organize content by watch status, and monitor their viewing habits through built-in statistics synced across devices with **Firebase**.

## Key Features

- **Real-Time Search:** Discover movies and TV series using the OMDb API with detailed metadata (posters, ratings, genres, runtime, and synopsis).
- **Watchlist Management:** Organize titles by viewing status (*Want to Watch*, *Watching*, *Watched*).
- **Viewing Statistics:** Track total watched titles and viewing activity directly from the user profile.
- **Cloud Sync & Authentication:** Secure user accounts and real-time watchlist persistence powered by Firebase Authentication and Cloud Firestore.
- **Modern Navigation:** Bottom navigation architecture with state preservation across four core screens (*Home*, *Search*, *Watchlist*, and *Profile*).

## Tech Stack

- **Language:** Kotlin
- **UI Framework:** Jetpack Compose (Material Design 3)
- **Navigation:** Jetpack Navigation Compose
- **Networking & Images:** Retrofit 2, Gson & Coil (OMDb API)
- **Backend & Database:** Firebase Authentication & Cloud Firestore
- **Build System:** Gradle (Kotlin DSL)

## Project Structure

```text
app/src/main/java/pt/ulusofona/seen/
├── data/          # Auth, Watchlist (Firestore), OMDb repositories & demo data
├── model/         # Data models (OMDb responses, WatchlistItem, MediaDetail)
├── network/       # Retrofit client and OMDb API service definitions
├── ui/            # Jetpack Compose screens, components, ViewModel, and theme
│   ├── components/# Reusable UI components (Top bar, posters, filters)
│   ├── screens/   # Auth, Home, Search, Detail, Watchlist, and Profile screens
│   ├── theme/     # Dark color palette, typography, and theme setup
│   ├── Screens.kt # Screen entry points
│   └── SeenViewModel.kt
└── MainActivity.kt
```

## Getting Started

### Prerequisites
- **Android Studio** (Ladybug or newer recommended)
- **JDK 11** or higher
- An **OMDb API Key** (free at [omdbapi.com](https://www.omdbapi.com/apikey.aspx))
- A **Firebase** project configured for Android (`google-services.json`)

### Installation

1. Clone the repository:
   ```bash
   git clone https://github.com/ahmedbahaapt/Seen.git
   ```
2. Open the project in **Android Studio**.
3. Configure your **OMDb API Key** in the `local.properties` file at the root of the project (this file is ignored by Git and should never be committed):
   ```properties
   OMDB_API_KEY=your_omdb_api_key_here
   ```
   Gradle reads this property automatically and exposes it via `BuildConfig.OMDB_API_KEY`. If no key is provided, the app still compiles, and the Search screen displays a configuration message.
4. *(Phase 3)* Place your `google-services.json` file inside the `app/` directory for Firebase integration.
5. Sync Gradle and run the application on an emulator or physical Android device.

## Development Roadmap

- [x] Project architecture & package setup
- [x] Base navigation & Bottom Navigation Bar (4 core screens)
- [x] Dark theme & custom UI styling
- [x] OMDb API integration (Search & Title Details)
- [x] Firebase Authentication & Firestore Watchlist sync
- [x] Viewing statistics & Profile management (Edit name, Help, About, Logout)


