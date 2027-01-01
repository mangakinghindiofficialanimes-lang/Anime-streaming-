# Kryzowatch native client

The first milestone is a private Android debug build. The client uses Qt 6.8.3, C++17 and QML. It currently provides the test shell and an HTTPS API health check; it is not the complete streaming application.

## Android build

Use Qt 6.8.3 for Android (arm64-v8a), a matching Android SDK/NDK, JDK 17, CMake and Ninja. The repository's GitHub Actions workflow installs the toolchain and builds a private debug APK automatically when client files change.

For a local build, open this directory's `CMakeLists.txt` in Qt Creator and select the Qt 6.8.3 Android arm64 kit. Build the `apk` target in Debug configuration. Do not distribute this development APK publicly.

## Current functionality

- Native QML test interface.
- User-configurable HTTPS API base URL, saved locally.
- Health-check request to `/api/health`.
- Connection status and basic timeout/error handling.

Login, catalogue browsing, playback, subtitles, downloads and DRM are not yet implemented.
