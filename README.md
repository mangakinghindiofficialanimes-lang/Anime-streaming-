# Kryzowatch

Lightweight streaming-platform foundation built with static HTML/CSS/JavaScript, Cloudflare Workers and D1.

## Memory target
The web client is optimised for a **300 MB RAM budget target**, not a guaranteed hard cap. Browser memory is shared with the browser, operating system, other tabs and video-decoder buffers. Actual use varies by device and media resolution.
- Poster images load lazily and decode asynchronously.
- Catalogue cards are rendered in batches of 18.
- Search requests are debounced and superseded requests are cancelled.
- The interface avoids large client-side frameworks and unnecessary animation work.
- Video playback must use adaptive bitrate, bounded buffering and device-appropriate resolution when the authorised media provider is integrated.
- Measure real memory on low-memory Android, Windows and Linux devices before claiming compliance. Keep playback and browser memory tests separate.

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
