# Implementation status

## Implemented in repository
- Responsive catalogue interface and search
- Lazy poster loading, asynchronous image decoding and batched catalogue rendering
- Debounced search and cancellation of stale requests
- Account registration, login, logout and session lookup
- PBKDF2 password hashing and hashed opaque sessions
- Per-user watchlist and watch-history API
- Admin catalogue CRUD, user enable/disable and audit-log endpoints/dashboard
- Cloudflare Worker API and D1 schema

## Memory target
- 300 MB is an optimisation and test budget, not a guaranteed browser hard limit.
- Client-side images and catalogue rendering are optimised to reduce peak use.
- Adaptive video buffering and device-specific playback caps remain dependent on the future licensed player/provider.
- No measured memory benchmark has been run yet.

## Still required before production
- Configure D1, secrets and apply migrations
- Rate limiting, email verification, password recovery and MFA
- Authorised provider adapter and catalogue ingestion
- Video playback, subtitles, adaptive streaming and licensed DRM
- Protected offline downloads and licence renewal
- Native Android, iOS, Windows and Linux clients
- Automated tests, memory benchmarks, monitoring, backups, CSP and independent security review

Only distribute content the operator is authorised to serve. A provider API does not itself grant media rights.
