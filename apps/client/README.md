# Kryzowatch native client

The first milestone is **Android test builds only**. Do not make a public release or submit to an app store at this stage.

## Android test setup

- Qt 5.15.2 with a matching Android kit
- Android SDK and NDK versions supported by that exact Qt installation
- Qt Creator and CMake
- A physical Android test device or emulator

Open this folder's `CMakeLists.txt` in Qt Creator, select the Android kit, build a debug APK, then install it on a test device. Keep signing in debug/test mode; do not prepare production release signing or public distribution.

The exact SDK/NDK versions must be taken from the selected Qt 5.15.2 installation's documentation and kit configuration. Do not mix arbitrary SDK/NDK versions.

## Current functionality

The app currently displays a native QML starter screen only. Login, API connection, catalogue, video playback, subtitles, downloads and DRM are not implemented.

## Later platforms

Windows 7 / 8 / 8.1 / 10 / 11, iOS and Linux are deferred. They are not part of the current milestone.
