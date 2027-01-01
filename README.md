# Kryzowatch

Kryzowatch is an app-only streaming platform. This repository contains its private API/backend and native client foundation. It does not publish a public website.

## Current development milestone: Android testing only

The first client target is a **private Android test build** for installation and testing on selected devices. This is not a public release, Play Store submission, or production launch. Do not distribute it publicly.

The Windows, iOS and Linux targets are deferred until the Android test milestone is stable.

## Repository layout

- `src/`: Cloudflare Worker API
- `migrations/`: Cloudflare D1 database schema
- `apps/client/`: Qt 5.15 / C++ / QML native client
- `apps/client/android/`: Android test-build checklist and configuration notes

## Android test build

Use Qt 5.15.2 with the matching Android kit, Android SDK and NDK versions required by that Qt installation. Open `apps/client/CMakeLists.txt` in Qt Creator, select an Android kit, build a debug APK and install it only on test devices. Exact SDK/NDK compatibility depends on the selected Qt 5.15.2 package.

The current client is a starter shell. Authentication, catalogue, playback, subtitles, downloads and DRM are not implemented yet. Do not treat this build as a release candidate.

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

300 MB is a target budget, not a guaranteed hard cap. Native player buffers, OS services and video decoders affect actual memory use. Measure each test build. Playback and offline downloads require an authorised provider and licensed DRM integration. Only distribute content the operator is authorised to serve.
