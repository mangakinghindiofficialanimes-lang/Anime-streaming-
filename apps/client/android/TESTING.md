# Android private test milestone

Private Android testing only. This is not a public release or store submission.

## Build environment

- Qt 6.8.3 for Android, arm64-v8a
- Matching Android SDK and NDK installed for that Qt version
- JDK 17, CMake and Ninja
- Android test device or emulator

## Build

The GitHub Actions workflow `.github/workflows/android-debug-apk.yml` builds a Debug APK and uploads it as a short-lived workflow artifact. Alternatively, open `apps/client/CMakeLists.txt` in Qt Creator, select the Qt 6.8.3 Android arm64 kit, choose Debug, and build the `apk` target. Keep the APK private to the test group.

## API smoke test

1. Deploy the Kryzowatch Worker API and configure its D1 database.
2. Launch Kryzowatch Test.
3. Enter the deployed API's HTTPS base address (without `/api/health`).
4. Tap **Test API connection**.
5. Confirm the app reports that the API is responding.

The app currently tests only the unauthenticated health endpoint. Login, catalogue, playback, subtitles, downloads and DRM are not yet connected.

## Device checklist

- [ ] APK installs on the test device.
- [ ] App launches without crashing.
- [ ] Layout is usable on the screen.
- [ ] API health test succeeds on Wi-Fi and mobile data.
- [ ] App handles offline/network errors.
- [ ] App can be closed and relaunched.
- [ ] Idle and playback memory are measured before claiming the 300 MB target.

Record device model, Android version, Qt kit, SDK/NDK versions and results. Do not publish or publicly distribute this test build.
