# Kryzowatch Android private test build

This is a private debug build for development testing, not a public release.

## Build

GitHub Actions builds the APK from `.github/workflows/android-debug-apk.yml`. The Android app targets API 26 (Android 8.0) and newer. The current test handset is expected to be Android 8.1 / API 27.

## Account setup

1. In Cloudflare Worker `kryzowatch-api`, configure `RESEND_API_KEY` as a secret.
2. Set `MAIL_FROM` to a sender address verified with the email provider.
3. Set `APP_BASE_URL` to `kryzowatch://app` so verification and password-reset links open the Android app.
4. Install the newest debug APK and open it.
5. Enter the email address and a password between 12 and 128 characters, then tap **Create Account**.
6. Open the verification email on the Android device and tap its link. The app should open and verify the token.
7. Return to the app and sign in.

If the API reports that the account was created but the email was not sent, check the Worker email configuration before attempting another registration. Do not repeatedly submit the same email.

## Recovery

- **Resend verification email** requests another verification link.
- **Forgot password** requests a reset link.
- The reset link should open the app and show the new-password screen.

## Device and API tests

- [ ] App installs and launches on Android 8.1 / API 27.
- [ ] Create-account validation rejects invalid email and passwords outside 12–128 characters.
- [ ] Registration creates one unverified account.
- [ ] Verification email arrives and the deep link opens the app.
- [ ] Verified account can sign in.
- [ ] Wrong password and unverified account are rejected with clear messages.
- [ ] Password reset link opens the app and updates the password.
- [ ] Account, catalogue and watchlist requests complete after sign-in.
- [ ] Device key creation and device enrolment complete.
- [ ] Revoked device is denied new DRM licences.
- [ ] Offline/network errors are readable and do not crash the app.

Record the device model, Android version, APK commit and actual test results. Do not mark a test as passed until it has been run on a device. Video playback, protected HLS packaging and offline downloads are not included in this test milestone.
