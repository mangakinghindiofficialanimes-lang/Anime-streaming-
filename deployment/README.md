# Kryzowatch Cloudflare deployment

This folder contains deployment instructions. The application Worker configuration remains at the repository root in `wrangler.toml`; run Wrangler commands from the repository root.

## 1. Prepare Cloudflare

1. Sign in to your Cloudflare account and open **Workers & Pages**.
2. Install Node.js 20+ locally and clone this repository.
3. From the repository root, install dependencies:

   ```sh
   npm install
   ```

4. Authenticate Wrangler:

   ```sh
   npx wrangler login
   ```

## 2. Create the D1 database

Create the database once:

```sh
npx wrangler d1 create kryzowatch
```

Cloudflare prints a database ID. Open the root `wrangler.toml` and replace:

```toml
database_id = "REPLACE_WITH_YOUR_D1_DATABASE_ID"
```

with the real ID from your own Cloudflare account. Do not commit account tokens or secrets.

## 3. Apply database migrations

Run migrations in order against the remote D1 database:

```sh
npx wrangler d1 migrations apply DB --remote
```

This applies the repository's migration files, including account, authentication, device DRM and encrypted content-key tables. Verify the migration output before deploying.

## 4. Configure Worker variables and secrets

Set the non-secret values in the Cloudflare Worker settings or with Wrangler:

```sh
npx wrangler secret put RESEND_API_KEY
npx wrangler secret put DRM_MASTER_KEY
npx wrangler secret put DRM_LICENSE_SIGNING_KEY
npx wrangler secret put ADMIN_BOOTSTRAP_KEY
```

For `MAIL_FROM` and `APP_BASE_URL`, add Worker variables in the Cloudflare dashboard:
- `MAIL_FROM`: a sender address verified with your email provider.
- `APP_BASE_URL`: the HTTPS base URL used in account verification and password-reset links.

Generate `DRM_MASTER_KEY` and `DRM_LICENSE_SIGNING_KEY` independently. Each must be 32 cryptographically random bytes encoded as unpadded base64url. Never paste either value into GitHub, source files, chat, screenshots, or a public issue. Keep a secure offline recovery copy of the master key; losing it makes existing encrypted content keys unrecoverable. Do not reuse the same value for both secrets.

## 5. Deploy the Worker

From the repository root, you can use the preflight script. It checks the local syntax, Wrangler login, D1 ID, and asks you to confirm that secrets and variables are configured before applying migrations and deploying:

```sh
bash deployment/deploy.sh
```

Or run the commands manually:

```sh
npm run check
npm run deploy
```

The Worker name and D1 binding are read from the root `wrangler.toml`. Deploy only after the syntax check passes and all required variables/secrets are configured.

## 6. Verify the deployment

Use the Worker URL printed by Wrangler:

```sh
curl https://YOUR-WORKER-URL/api/health
```

Confirm the health response, then test registration and email verification with a test account. Do not use real user data for initial testing.

## Important current limitations

- This deployment guide does not mean the service is production-ready.
- TOTP authenticator MFA, email OTP as a second factor, and FIDO2/WebAuthn security-key login are not fully implemented.
- The DRM work currently covers device enrolment/revocation, encrypted content-key storage and short-lived device-bound licence issuance. It does not yet include a finished HLS packaging pipeline, authenticated media gateway, or protected Android playback integration.
- Do not publish media until you have the rights to distribute it and the packaging/player pipeline is implemented and tested.
- Do not put API tokens, database credentials, DRM keys, email-provider secrets, or private signing material in this folder or the repository.
- Cloudflare deployment is for the Worker API. It does not automatically produce a complete Android/iOS/desktop app.

## Troubleshooting

- **D1 binding error:** confirm the database ID and binding name `DB` in root `wrangler.toml`.
- **Email not sent:** verify `RESEND_API_KEY`, `MAIL_FROM`, and sender-domain status.
- **DRM key vault unavailable:** verify both DRM secrets are configured and each is a valid 32-byte base64url value.
- **Migration error:** inspect the D1 migration history before retrying; do not manually rerun SQL already recorded as applied.
