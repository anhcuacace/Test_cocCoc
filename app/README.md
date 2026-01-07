# Android App - Usage Guide

## Overview

- Android app built with Jetpack Compose and MVI, fetching podcast data from the backend.
- Base URL is provided via `BuildConfig.BASE_URL` per flavor (dev/prod).

## Requirements

- Android Studio (LTS recommended) with Android SDK installed.
- If running backend locally, Node.js is required (see backend docs).

## Base URL Configuration

- `dev` flavor: use LAN address for a physical device (example `http://192.168.x.x:8080`).
- `prod` flavor: defaults to `http://10.0.2.2:8080` for emulator access.
- If you change Base URL, update `app/build.gradle.kts` and avoid committing personal LAN IPs unless
  intentional.

## Build and Install

- Build debug (LAN/dev backend):
  ```bash
  ./gradlew :app:assembleDevDebug
  ```
- Build debug (emulator/prod):
  ```bash
  ./gradlew :app:assembleProdDebug
  ```
- Install on device/emulator:
  ```bash
  ./gradlew :app:installDevDebug
  ./gradlew :app:installProdDebug
  ```

## Run with Backend

1. Start the backend locally (see `backend/README.md`).
2. Ensure the device/emulator can reach the backend address.
3. Pick the correct flavor (dev for physical devices, prod for emulator).

## Tests

- Unit tests:
  ```bash
  ./gradlew test
  ```
- Instrumented/UI tests (requires device):
  ```bash
  ./gradlew connectedAndroidTest
  ```

## Upcoming Features

- Account-based personalization: listening history, downloaded items, favorites, saved articles.
- AI-powered news summarization and personalized read-aloud experience.
- Search across podcasts and articles.
- Notifications for new content and updates.

## Planned Technical Improvements

- Data and caching: Room for local storage and offline-first behavior.
- Networking: Retrofit for safer, more maintainable API calls.
- Images: Glide for efficient image loading and caching.
- DI: Hilt for consistent dependency injection across layers.
- Playback: Media3 for robust media controls and background playback.
- App logic: tighter MVI state handling and smoother UX transitions.

## Common Issues

- Connection errors: verify Base URL and LAN/emulator networking.
- Backend not running: start it with `npm run start` inside `backend/`.
