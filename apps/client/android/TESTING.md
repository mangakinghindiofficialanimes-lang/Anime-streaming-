# Android private test milestone

This is a private Android debug build for testing, not a public release or store submission.

## Build

The GitHub Actions workflow `.github/workflows/android-debug-apk.yml` builds the APK using the Android Gradle plugin and uploads it as a short-lived artifact. The test client targets Android 8.0 (API 26) and newer, with an arm64-v8a build.

## API smoke test

1. Deploy the Kryzowatch Worker API and configure its D1 database.
2. Launch Kryzowatch Test.
3. Enter the deployed API's HTTPS base address (without `/api/health`).
4. Tap **Test API Connection**.
5. Confirm the app reports that the API is responding.

The app currently tests only the unauthenticated health endpoint. Login, catalogue, playback, subtitles, downloads and DRM are not yet connected.

## Device checklist

- [ ] APK installs on the test device.
- [ ] App launches without crashing.
- [ ] Layout is usable on the screen.
- [ ] API health test succeeds on Wi-Fi and mobile data.
- [ ] App handles offline/network errors.
- [ ] App can be closed and relaunched.
- [ ] Idle memory use is measured.

Record device model, Android version and test results. Do not publish or publicly distribute this test build.
