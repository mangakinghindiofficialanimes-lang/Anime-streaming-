# Implementation status

## Included in this reset
- New Kryzowatch project structure and responsive catalogue UI
- Cloudflare Worker API and D1 schema
- Registration, login, logout and session lookup
- PBKDF2 password hashing and opaque hashed sessions
- Watchlist endpoints and admin bootstrap/overview
- Removed hardcoded privileged credentials and JWT secret

## Still required before production
- Set the real D1 database ID and apply migrations
- Configure Cloudflare rate limiting, email verification and password recovery
- Add admin content-management endpoints and audit-log UI
- Connect an authorised provider adapter
- Integrate licensed DRM, certificates and licence policies
- Build platform-specific clients and test supported OS versions
- Add automated tests, monitoring, backups, CSP review and security audit

Playback and offline downloads are not claimed as operational until provider and DRM dependencies are configured.
