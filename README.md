<div align="center">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.webp" alt="Seen logo" width="96" />
  <h1>Seen</h1>
  <p>Android application for discovering, organizing, and tracking movies and TV series.</p>

  ![Kotlin](https://img.shields.io/badge/Kotlin-2.2.10-7F52FF?style=flat-square&logo=kotlin&logoColor=white)
  ![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white)
  ![Firebase](https://img.shields.io/badge/Firebase-Auth%20%26%20Firestore-FFCA28?style=flat-square&logo=firebase&logoColor=black)
  ![OMDb API](https://img.shields.io/badge/API-OMDb-0D151F?style=flat-square)
  ![Status](https://img.shields.io/badge/Status-Completed-2EA043?style=flat-square)
</div>

---

## Overview

**Seen** is a native Android application built with **Kotlin** and **Jetpack Compose** for personal movie and TV series watchlist management. Users can search for titles via the **OMDb API**, inspect detailed metadata, organize items by viewing status, rate and favorite entries, and view activity statistics synchronized with **Firebase**.

## Features

- **User Authentication:** Account creation and email/password sign-in powered by Firebase Authentication, plus an optional local demo mode.
- **Movie & TV Series Search:** Real-time title lookup via the OMDb API with debounced input handling and loading/error/empty states.
- **Search Filters & Title Details:** Filter search results by *All*, *Movies*, or *Series*, and inspect full details by IMDb ID (poster, release year, genre, runtime, synopsis, cast, IMDb rating, and season count for series).
- **Personal Watchlist:** Add and remove titles from a personal watchlist with real-time updates.
- **Viewing Status Management:** Categorize titles into *Want to Watch*, *Watching*, and *Watched*.
- **Favorites & Personal Ratings:** Mark titles as favorites, filter the watchlist by favorites, and assign personal ratings from 1 to 5 stars.
- **Viewing Statistics:** Automatic summary on the Home screen showing total movies watched, series watched, and accumulated watch time, along with *Continue Watching* and *Watched* carousels.
- **Cloud Firestore Persistence:** User profile data (`users/{uid}`) and watchlist entries (`users/{uid}/watchlist/{imdbId}`) persisted in Cloud Firestore.
- **Profile Management:** Edit and persist the user's display name across Firebase Authentication and Cloud Firestore, inspect account info, and access *Help*, *About Seen*, and *Sign Out*.
- **Custom Dark Theme & Visual Identity:** Consistent dark Material 3 palette (`#0D151F`, `#1C2A38`, `#245674`, `#75A9CF`), custom vector logo, adaptive/legacy launcher icons, and native splash screen configuration.

## Tech Stack

- **Language:** Kotlin (`2.2.10`), Java 11 bytecode compatibility
- **UI & Navigation:** Jetpack Compose (BOM `2026.02.01`), Material Design 3, Navigation Compose (`2.8.4`), Lifecycle ViewModel Compose (`2.11.0`)
- **Networking & JSON:** Retrofit (`2.11.0`) and Gson Converter
- **Image Loading:** Coil Compose (`2.7.0`)
- **Backend & Persistence:** Firebase Authentication and Cloud Firestore (Firebase BOM `34.19.0`)
- **Build & Tooling:** Gradle (`9.6.0`, Kotlin DSL), Android Gradle Plugin (`9.4.1`), Google Services plugin (`4.6.0`)
- **Android SDK:** `minSdk 24` · `compileSdk 37` · `targetSdk 37`

## Screenshots

<div align="center">
  <table>
    <tr>
      <td align="center">
        <img src="docs/screenshots/auth.png" alt="Authentication screen" width="210" /><br />
        <sub><b>Authentication</b></sub>
      </td>
      <td align="center">
        <img src="docs/screenshots/home.png" alt="Home screen" width="210" /><br />
        <sub><b>Home</b></sub>
      </td>
      <td align="center">
        <img src="docs/screenshots/search.png" alt="Search screen" width="210" /><br />
        <sub><b>Search</b></sub>
      </td>
    </tr>
    <tr>
      <td align="center">
        <img src="docs/screenshots/details.png" alt="Details screen" width="210" /><br />
        <sub><b>Details</b></sub>
      </td>
      <td align="center">
        <img src="docs/screenshots/watchlist.png" alt="Watchlist screen" width="210" /><br />
        <sub><b>Watchlist</b></sub>
      </td>
      <td align="center">
        <img src="docs/screenshots/profile.png" alt="Profile screen" width="210" /><br />
        <sub><b>Profile</b></sub>
      </td>
    </tr>
  </table>
</div>

## Project Structure

```text
Seen/
├── app/src/main/
│   ├── AndroidManifest.xml
│   ├── java/pt/ulusofona/seen/
│   │   ├── data/
│   │   │   ├── AuthRepository.kt       # Firebase Auth & user profile persistence
│   │   │   ├── WatchlistRepository.kt  # Cloud Firestore watchlist operations
│   │   │   ├── OmdbRepository.kt       # OMDb requests & in-memory cache
│   │   │   └── DemoData.kt             # Local fallback data for demo mode
│   │   ├── model/
│   │   │   ├── DemoModels.kt           # Shared enums and user/media models
│   │   │   ├── OmdbModels.kt           # OMDb API DTOs and domain mappers
│   │   │   └── WatchlistItem.kt        # Firestore watchlist document model
│   │   ├── network/
│   │   │   ├── OmdbApiService.kt       # Retrofit endpoint definitions
│   │   │   └── RetrofitClient.kt       # Singleton Retrofit client
│   │   ├── ui/
│   │   │   ├── components/
│   │   │   │   └── SeenComponents.kt   # Shared logo, top bar, posters, and filters
│   │   │   ├── screens/
│   │   │   │   ├── AuthScreen.kt       # Sign-in, registration, and demo entry
│   │   │   │   ├── HomeScreen.kt       # Greeting, statistics, and carousels
│   │   │   │   ├── SearchScreen.kt     # Real-time OMDb search and type filters
│   │   │   │   ├── DetailScreen.kt     # Title details, status, favorites, rating
│   │   │   │   ├── WatchlistScreen.kt  # Filtered watchlist and item actions
│   │   │   │   └── ProfileScreen.kt    # Edit name, Help, About Seen, Sign out
│   │   │   ├── theme/                  # Color palette, typography, and dark theme
│   │   │   ├── Screens.kt              # Screen entry wrappers
│   │   │   └── SeenViewModel.kt        # Shared UI state and coroutine orchestration
│   │   └── MainActivity.kt             # App entry point and bottom navigation host
│   └── res/                            # Vector logo, adaptive/legacy icons, splash, themes
├── docs/                               # Project phase reports and screen captures
├── gradle/libs.versions.toml           # Centralized dependency versions
└── build.gradle.kts                    # Top-level Gradle configuration
```

## Getting Started

### Prerequisites

- **Android Studio** (compatible with AGP `9.4.1` and Gradle `9.6.0`)
- **JDK 11** or higher (project Gradle toolchain configured for JDK 25 / Android Studio JBR)
- **Android SDK** with API Level 37 installed (`minSdk 24`)
- An **OMDb API Key** from [omdbapi.com](https://www.omdbapi.com/apikey.aspx)
- A **Firebase** project configured for Android (`pt.ulusofona.seen`)

### 1. Clone and Open the Project

```bash
git clone https://github.com/ahmedbahaapt/Seen.git
```

Open the cloned directory in **Android Studio**.

### 2. Configure the OMDb API Key

Add your API key to `local.properties` in the project root (this file is listed in `.gitignore` and must never be committed):

```properties
OMDB_API_KEY=your_omdb_api_key_here
```

Gradle reads `OMDB_API_KEY` from `local.properties` during the build and exposes it via `BuildConfig.OMDB_API_KEY`. If the property is omitted, the project still compiles and the Search screen displays a configuration message.

### 3. Configure Firebase

1. Create or open a project in the [Firebase Console](https://console.firebase.google.com/) and register an Android app with package name `pt.ulusofona.seen`.
2. Download `google-services.json` and place it inside `app/google-services.json` (excluded from Git via `.gitignore`).
3. Enable **Firebase Authentication** with the **Email/Password** sign-in provider.
4. Enable **Cloud Firestore** and configure security rules so each authenticated user can only access their own profile document (`users/{uid}`) and watchlist subcollection (`users/{uid}/watchlist/{imdbId}`):

```javascript
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId} {
      allow read, write: if request.auth != null && request.auth.uid == userId;

      match /watchlist/{itemId} {
        allow read, write: if request.auth != null && request.auth.uid == userId;
      }
    }
  }
}
```

### 4. Sync and Run

1. Run **Sync Project with Gradle Files** in Android Studio.
2. Select an Android emulator or physical device (Android 7.0 / API 24 or higher).
3. Run the `app` configuration.

## Academic Context

- **Institution:** Universidade Lusófona — Centro Universitário do Porto
- **Degree:** Engenharia Informática
- **Curricular Unit:** Programação para Dispositivos Móveis

## Authors

- **José Pedro Moreira** — `a22406337`
- **Ahmed Al-Majmaie** — `a22407520`
