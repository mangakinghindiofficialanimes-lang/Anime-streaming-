#!/usr/bin/env bash
set -euo pipefail

ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
cd "$ROOT"

echo "Kryzowatch Cloudflare deployment preflight"
command -v node >/dev/null || { echo "Node.js is required."; exit 1; }
command -v npm >/dev/null || { echo "npm is required."; exit 1; }
command -v npx >/dev/null || { echo "npx is required."; exit 1; }

if grep -q 'REPLACE_WITH_YOUR_D1_DATABASE_ID' wrangler.toml; then
  echo "Set the real D1 database_id in root wrangler.toml first."
  exit 1
fi

if [ ! -d node_modules ]; then npm install; fi
npm run check

echo
echo "Confirm Wrangler is authenticated:"
npx wrangler whoami

echo
echo "Before continuing, configure these Worker secrets in this Cloudflare account:"
echo "  RESEND_API_KEY"
echo "  DRM_MASTER_KEY"
echo "  DRM_LICENSE_SIGNING_KEY"
echo "Also configure MAIL_FROM and APP_BASE_URL as Worker variables."
echo
read -r -p "Have you configured the required secrets and variables? Type YES: " answer
[ "$answer" = "YES" ] || { echo "Stopped. Configure secrets/variables first."; exit 1; }

echo "Applying D1 migrations to the remote database..."
npx wrangler d1 migrations apply DB --remote

echo "Deploying Worker..."
npx wrangler deploy

echo "Deployment command completed. Verify the Worker /api/health endpoint and test account flows."
