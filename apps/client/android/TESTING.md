# Android private test milestone

## Scope

Private Android testing only. This is not a public release or store submission.

## Build environment

- Qt 5.15.2 with the Android kit installed
- The SDK, NDK, JDK and Gradle versions compatible with that exact Qt installation
- Qt Creator and CMake
- Android test device or emulator

Qt Creator's Android settings can help install and configure SDK tools and create Android kits. Use the versions required by the installed Qt kit rather than mixing arbitrary SDK/NDK versions.

## Build

1. Open `apps/client/CMakeLists.txt` in Qt Creator.
2. Select the installed Qt 5.15.2 Android kit.
3. Choose Debug.
4. Build and deploy to an attached test device, or package a debug APK.
5. Keep the APK private to the test group.

## API smoke test

1. Deploy the Cloudflare Worker API and configure its D1 database first.
2. Launch Kryzowatch Test.
3. Enter the deployed API's HTTPS base address (without `/api/health`).
4. Tap **Test API connection**.
5. Confirm the app reports that the API is responding.

The app only tests the unauthenticated health endpoint at this stage. Login, catalogue, playback, subtitles, downloads and DRM are not yet connected.

## Device checklist

- [ ] APK installs on the test device.
- [ ] App launches without crashing.
- [ ] Layout is usable on the screen.
- [ ] API health test succeeds on Wi-Fi and mobile data.
- [ ] App handles offline/network errors.
- [ ] App can be closed and relaunched.
- [ ] Idle and playback memory are measured before claiming the 300 MB target.

Record device model, Android version, Qt kit, SDK/NDK versions and results. Do not publish or publicly distribute this test build.
