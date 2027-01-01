# Kryzowatch Android client

The first milestone is a private native Android debug build. This lightweight Java client targets Android 8.0 (API 26) and newer and provides a simple test interface with an HTTPS API health check.

## Build

The repository's GitHub Actions workflow builds the debug APK automatically when Android client files change. It uses JDK 17, Android Gradle Plugin 8.6.1 and Android SDK 35.

## Current functionality

- Native Android test interface.
- User-configurable HTTPS API base URL, saved locally.
- Health-check request to `/api/health`.
- Connection status and network timeout handling.

Login, catalogue browsing, playback, subtitles, downloads and DRM are not yet implemented. Do not distribute the test APK publicly.
