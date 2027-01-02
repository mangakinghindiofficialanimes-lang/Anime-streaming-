# Cloudflare Worker configuration checklist

Set these in the Cloudflare dashboard for the `kryzowatch-api` Worker.

## Variables (not secret)
- `APP_NAME`: `Kryzowatch` (already present in root wrangler.toml)
- `MAIL_FROM`: verified sender address for account email
- `APP_BASE_URL`: `kryzowatch://app` for Android app deep links used by email verification and password reset.

## Secrets
- `RESEND_API_KEY`: email provider API key
- `DRM_MASTER_KEY`: independent 32-byte random key, unpadded base64url
- `DRM_LICENSE_SIGNING_KEY`: another independent 32-byte random key, unpadded base64url
- `ADMIN_BOOTSTRAP_KEY`: strong one-time administrator bootstrap secret

Never commit real values. Do not use the same DRM key for both secrets. Keep the DRM master key's recovery copy secure and offline.

## Database
- D1 binding name: `DB`
- Database name: `kryzowatch`
- The actual database ID must be entered in root `wrangler.toml`.
- Run migrations from the repository root using Wrangler.

## Important
The current backend login does not yet enforce TOTP, email OTP, or WebAuthn MFA. The Worker must not be considered production-ready until those factors, the media pipeline, and the protected player are completed and tested.
