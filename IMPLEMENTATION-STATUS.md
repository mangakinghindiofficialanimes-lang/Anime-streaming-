# Implementation status

## Implemented in repository

- Cloudflare Worker API and D1 schema
- Account registration, login, logout and session lookup
- PBKDF2 password hashing and hashed opaque sessions
- Per-user watchlist and watch-history API
- Admin catalogue CRUD, user enable/disable and audit-log API
- Public static website asset binding removed; the Worker is now API-only
- Qt 5.15 / C++ / QML native client starter added

## Platform targets

- Windows 7, 8, 8.1, 10 and 11
- Android
- iOS
- Linux

These are targets, not verified compatibility claims. Each OS version needs a successful build, install, runtime, network, playback and memory test. Qt kit availability and OS vendor support may constrain some combinations.

## Still required before production

- Configure D1, secrets and apply migrations
- Rate limiting, email verification, password recovery and MFA
- Authorised provider adapter and catalogue ingestion
- Video playback, subtitles, adaptive streaming and licensed DRM
- Protected offline downloads and licence renewal
- Native client screens, authentication flow and platform packaging
- Build/test matrix for every requested OS version
- Automated tests, memory benchmarks, monitoring, backups and independent security review

The 300 MB RAM figure is a target budget, not a guaranteed hard cap. No measured benchmark has been run yet. Only distribute content the operator is authorised to serve.
