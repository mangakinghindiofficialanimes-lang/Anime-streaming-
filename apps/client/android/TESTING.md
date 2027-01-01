# Android private test milestone

## Scope

This folder documents the first Kryzowatch client milestone: private Android testing only. It is not a public release checklist.

## Build

1. Install Qt 5.15.2 and its Android development components.
2. Install the Android SDK and NDK versions supported by the installed Qt kit.
3. Open `apps/client/CMakeLists.txt` in Qt Creator.
4. Select the Android kit and a Debug build configuration.
5. Build the APK.
6. Install the APK only on an authorised test device or emulator.

## Test checklist

- [ ] App installs on the selected test device.
- [ ] App launches without crashing.
- [ ] Layout is usable on the device's screen size and density.
- [ ] App can be closed and relaunched.
- [ ] App handles temporary network loss without crashing.
- [ ] API connection is added and tested before account/catalogue features are marked complete.
- [ ] Memory use is measured during idle and real playback tests before claiming the 300 MB target.

## Not in scope yet

- Public distribution or Play Store submission
- Production signing and release pipeline
- iOS, Windows or Linux builds
- Claims of support for every Android version
- Playback, DRM and offline downloads until their authorised provider integrations exist

Record the Android version, device model, Qt kit, SDK/NDK versions and test results for each device.
