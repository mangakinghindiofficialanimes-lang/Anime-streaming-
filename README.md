# Kryzowatch

Kryzowatch is an **app-only** streaming platform. This repository contains its private API/backend and the beginning of its shared native client. It does not publish a public website.

## Platform targets

- Windows 7, 8, 8.1, 10 and 11
- Android
- iOS
- Linux distributions

The shared client foundation is Qt 5.15 / C++ / QML, selected to cover legacy Windows as well as Android, iOS and Linux. Exact minimum OS versions, toolchain combinations, codecs and DRM capabilities must be verified on real devices. A platform is not considered supported until its build and test suite pass.

## Repository layout

- `src/`: Cloudflare Worker API
- `migrations/`: Cloudflare D1 database schema
- `apps/client/`: shared Qt native-app shell

## Backend setup

1. Install Node.js 20+ and run `npm install`.
2. Create a Cloudflare D1 database: `npx wrangler d1 create kryzowatch`.
3. Set the database ID in `wrangler.toml`.
4. Apply schema: `npm run db:migrate`.
5. Set the secret: `npx wrangler secret put ADMIN_BOOTSTRAP_KEY`.
6. Run locally: `npm run dev`.

Bootstrap the first administrator once with POST `/api/admin/bootstrap` and JSON containing key, email and a unique 16+ character password. Rotate/remove the bootstrap secret afterwards.

## Native client

Open `apps/client/CMakeLists.txt` with a Qt 5.15.2-compatible CMake toolchain. Build separate packages using the relevant Windows, Android, iOS and Linux kits. The checked-in client is a starter shell, not finished store-ready apps.

## Memory target

300 MB is a target budget, not a guaranteed hard cap. Native player buffers, OS services and video decoders affect actual memory use. Measure each build and enforce bounded playback buffers when the authorised media provider is integrated.

## Security and media

Passwords use PBKDF2 via WebCrypto; sessions are opaque and stored as hashes. Configure rate limiting, email verification/recovery, monitoring, backups and a security review before production. Playback and offline downloads require an authorised provider and licensed DRM integration. Only distribute content the operator is authorised to serve.
