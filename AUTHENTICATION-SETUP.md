# Advanced authentication setup

Apply migration `0002_advanced_auth.sql` before deploying. Configure Worker settings:
- Secret `RESEND_API_KEY`
- Variable `MAIL_FROM` with a verified sender
- Variable `APP_BASE_URL` with the HTTPS base used in email links

Endpoints added:
- POST `/api/auth/verify-email` — body: `{"token":"..."}`
- POST `/api/auth/resend-verification` — body: `{"email":"..."}`
- POST `/api/auth/forgot-password` — body: `{"email":"..."}`
- POST `/api/auth/reset-password` — body: `{"token":"...","password":"..."}`
- GET `/api/auth/sessions` — list current user's active sessions
- POST `/api/auth/sessions/revoke-others` — revoke other sessions

Email/reset tokens are single-use and stored only as SHA-256 hashes. Verification links expire after 30 minutes; reset links after 20 minutes. Responses avoid disclosing whether an account exists.

Registration now creates an unverified account and sends a verification link; login rejects unverified accounts. Login, registration, resend and reset requests have D1-backed throttling. The administrator bootstrap route marks the first administrator as verified. The Android UI still needs to implement these flows, and the backend has not yet been deployed or integration-tested. TOTP/passkeys and MFA enforcement are not implemented in this change. Add Cloudflare WAF/rate limiting and complete automated tests before production.
