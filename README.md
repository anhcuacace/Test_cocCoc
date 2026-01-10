# Podcast App + Backend

## Overview

- Android app built with Jetpack Compose and MVI for browsing and listening to podcasts.
- Node.js ESM backend that serves list and detail endpoints and caches feed data on disk.
- Android flavors:
    - dev/prod call the backend API.
    - sample reads a bundled JSON asset and does not require the backend.

## Project Structure

- app/: Android app module (Compose UI, MVI, data, domain, DI).
- backend/: Node.js ESM HTTP server.
- backend/data/podcasts.json: cached feed data and source for the sample asset.
- gradle/, build.gradle.kts, settings.gradle.kts: build configuration.

## Requirements

- Android Studio (LTS recommended) with Android SDK.
- JDK 11 (matches Gradle toolchain config).
- Node.js LTS for running the backend.

## Android App

### Flavors

- dev: uses DEV_BASE_URL for physical devices on LAN.
- prod: uses PROD_BASE_URL for emulator (default points to 10.0.2.2).
- sample: reads app/src/sample/assets/podcasts.json (no backend required).

### Base URL Configuration

- Set Gradle properties:
    - DEV_BASE_URL
    - PROD_BASE_URL
- Where to set them:
    - ~/.gradle/gradle.properties
    - project gradle.properties
    - or pass with -P on the Gradle command line
- Avoid committing personal LAN IPs unless intentional.

Example:

```bash
./gradlew :app:assembleDevDebug -PDEV_BASE_URL=http://192.168.1.20:8080
```

### Build and Install

```bash
./gradlew :app:assembleDevDebug
./gradlew :app:assembleProdDebug
./gradlew :app:assembleSampleDebug

./gradlew :app:installDevDebug
./gradlew :app:installProdDebug
./gradlew :app:installSampleDebug
```

### Run with Backend

1. Start the backend (see Backend section).
2. Ensure device/emulator can reach the backend address.
3. Choose the correct flavor (dev for device, prod for emulator).

## Backend

### Run the Server

```bash
cd backend
GEMINI_API_KEYS=key1,key2 npm run start
```

- Default port is 8080 (override with PORT).

### Environment Variables

- PORT: server port (default 8080).
- FEED_URL: RSS/Atom source override.
- FEED_REFRESH_MS: refresh interval in ms.
- GEMINI_API_KEYS: comma-separated API keys for transcript generation.

### API

- GET /health
- GET /api/podcasts?page=1&pageSize=20
- GET /api/podcasts/{id}

Quick checks:

```bash
curl http://localhost:8080/health
curl "http://localhost:8080/api/podcasts?page=1&pageSize=5"
```

## Sample Asset Workflow

- Source data: backend/data/podcasts.json
- Bundled asset: app/src/sample/assets/podcasts.json
- Refresh the asset when backend data changes:

```bash
cp backend/data/podcasts.json app/src/sample/assets/podcasts.json
```

## Tests

```bash
./gradlew test
./gradlew connectedAndroidTest
```

## Troubleshooting

- Backend not running: start it with npm run start inside backend/.
- Emulator cannot reach localhost: use http://10.0.2.2:8080.
- Device cannot reach backend: use your LAN IP and verify same Wi-Fi.
- Sample flavor shows empty content: the asset may contain items without transcripts.

## Roadmap

- Personalization: listening history, downloads, favorites, saved items.
- AI-assisted summaries and personalized read-aloud.
- Search across podcasts and articles.
- Notifications for new content and updates.
- Technical improvements: Room for offline storage, Retrofit for networking, Glide for images,
  Hilt for DI, Media3 for playback.
