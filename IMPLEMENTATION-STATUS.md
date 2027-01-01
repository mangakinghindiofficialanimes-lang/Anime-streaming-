# Implementation status

## Implemented in repository

- Cloudflare Worker API and D1 schema
- Account registration, login, logout and session lookup
- PBKDF2 password hashing and hashed opaque sessions
- Per-user watchlist and watch-history API
- Admin catalogue CRUD, user enable/disable and audit-log API
- Public website asset binding removed; the Worker is API-only
- Qt 5.15 / C++ / QML native client starter

## Current milestone: private Android testing only

- Android is the first and only active client target.
- The intended output is a debug/test APK for selected test devices.
- No public release, Play Store submission or public distribution is planned at this stage.
- Android SDK/NDK and Qt kit compatibility must be checked in the actual build environment.
- The current client is only a starter shell; API integration and feature screens remain to be built.
- No Android APK build or device test has yet been completed from this repository.

## Deferred platform targets

Windows 7, 8, 8.1, 10 and 11, iOS and Linux are deferred until the Android test milestone is stable.

## Still required

- Configure D1, secrets and apply migrations
- Rate limiting, email verification, password recovery and MFA
- Android app authentication flow and secure API connection
- Catalogue UI and authorised provider adapter
- Video playback, subtitles, adaptive streaming and licensed DRM
- Protected offline downloads and licence renewal
- Debug APK build, install, crash testing and device compatibility testing
- Automated tests and measured 300 MB memory benchmarks
- Monitoring, backups and independent security review

The 300 MB RAM figure is a target budget, not a guaranteed hard cap. No measured benchmark has been run yet. Only distribute content the operator is authorised to serve.
