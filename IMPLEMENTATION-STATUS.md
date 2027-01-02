# Implementation status

## Implemented in repository

- Cloudflare Worker API and D1 schema
- Account registration, login, logout and session lookup
- PBKDF2 password hashing and hashed opaque sessions
- Email verification with single-use, hashed 30-minute tokens
- Password reset with single-use, hashed 20-minute tokens and session revocation
- D1-backed throttling for registration, login, verification resend and password reset
- Active-session listing and revoke-other-sessions endpoint
- Generic password-reset/resend responses to reduce account enumeration
- Per-user watchlist and watch-history API
- Admin catalogue CRUD, user enable/disable and audit-log API
- API-only Worker configuration; no public website assets
- Native Android test client with saved HTTPS API URL and health-check screen
- GitHub Actions workflow for private arm64-v8a Android debug APK builds

## Current milestone: private Android testing only

- Android is the first and only active client target.
- Intended output is a debug APK for selected test devices.
- No public release, Play Store submission or public distribution is planned.
- The client currently tests only the unauthenticated API health endpoint.
- APK build and real-device validation must succeed before calling the test milestone complete.

## Deferred platform targets

Windows 7, 8, 8.1, 10 and 11, iOS and Linux are deferred until the Android test milestone is stable.

## Still required

- Configure D1, secrets and apply migrations
- Android app authentication flow and secure API connection
- TOTP/passkey MFA and MFA-enforced login (not implemented yet)
- Cloudflare WAF/rate-limiting configuration and automated auth integration tests
- Initial custom DRM device-identity and signed playback-authorization control plane (see CUSTOM-DRM.md)
- Catalogue UI and authorised provider adapter
- Video playback, subtitles, adaptive streaming and licensed DRM
- Protected offline downloads and licence renewal (not implemented)
- Install, crash, network and device compatibility testing
- Automated tests and measured memory benchmarks
- Monitoring, backups and independent security review

The 300 MB RAM figure is a target budget, not a guaranteed hard cap. No measured benchmark has been run yet. Only distribute content the operator is authorised to serve.
