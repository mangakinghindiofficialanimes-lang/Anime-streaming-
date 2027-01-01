# Kryzowatch

Responsive streaming-platform foundation using Cloudflare Workers and D1.

## Setup
1. Install Node.js 20+ and run npm install.
2. Create a Cloudflare D1 database: npx wrangler d1 create kryzowatch.
3. Set the database ID in wrangler.toml.
4. Apply schema: npm run db:migrate.
5. Set secret: npx wrangler secret put ADMIN_BOOTSTRAP_KEY.
6. Run: npm run dev.

Bootstrap the first administrator once with POST /api/admin/bootstrap and JSON containing key, email and a unique 16+ character password. Rotate/remove the bootstrap secret afterwards.

## Security and media
Passwords use PBKDF2 via WebCrypto; sessions are opaque and stored as hashes. Configure rate limiting, email verification/recovery, monitoring, backups and a security review before production. Playback and offline downloads require an authorised provider and licensed DRM integration; this project does not claim those services are already configured.
GitHub provides a source ZIP through Code → Download ZIP.
