# Kryzowatch

Kryzowatch is an app-only streaming platform. This repository contains its private API/backend and native client. It does not publish a public website.

## Current development milestone: Android testing only

The first client target is a **private Android test build** for selected devices. This is not a public release, Play Store submission, or production launch. Do not distribute it publicly.

The Windows, iOS and Linux targets are deferred until the Android test milestone is stable.

## Repository layout

- `src/`: Cloudflare Worker API, authentication and custom DRM control plane
- `migrations/`: Cloudflare D1 database schema
- `apps/client/android/`: native Android application and test instructions

## Android test build

The Android client uses Java and Gradle, targets Android 8.0 (API 26) and newer, and builds an arm64-v8a debug APK through GitHub Actions. The workflow uploads the APK as a short-lived private test artifact.

The current client provides a test interface and an HTTPS API health check only. Authentication, catalogue, playback, subtitles, downloads and DRM are not implemented yet.

## Backend setup

1. Install Node.js 20+ and run `npm install`.
2. Create a Cloudflare D1 database: `npx wrangler d1 create kryzowatch`.
3. Set the database ID in `wrangler.toml`.
4. Apply schema: `npm run db:migrate`.
5. Set the secret: `npx wrangler secret put ADMIN_BOOTSTRAP_KEY`.
6. Run locally: `npm run dev`.

Bootstrap the first administrator once with POST `/api/admin/bootstrap` and JSON containing key, email and a unique 16+ character password. Rotate/remove the bootstrap secret afterwards.

## Future platform targets

Windows 7, 8, 8.1, 10 and 11, iOS and Linux remain future targets. They are not part of this first test milestone and require separate build and compatibility testing.

## Memory and security

300 MB is a target budget, not a guaranteed hard cap. Native player buffers, OS services and video decoders affect actual memory use. Measure each test build. The initial custom DRM control plane supports per-device P-256 identity, device revocation and short-lived signed playback authorization. It does not yet encrypt or package media, deliver content keys, or implement protected offline playback; see CUSTOM-DRM.md. Only distribute content the operator is authorised to serve. Only distribute content the operator is authorised to serve.
