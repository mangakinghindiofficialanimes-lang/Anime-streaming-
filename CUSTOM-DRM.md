# Kryzowatch DRM — device-bound HLS AES-128 milestone

## Implemented control plane

- Per-install P-256 signing identity, with private key held in Android Keystore.
- One-time signed device-enrolment challenges.
- Device inventory and individual device revocation.
- One-time playback challenges bound to account, device and published catalogue item.
- Five-minute HMAC-signed playback licences.
- AES-128 content-key vault: random 16-byte keys are envelope-encrypted with AES-256-GCM before storage in D1. The master key is a Worker secret and is never stored in the repository or D1.
- Admin-only key provisioning and rotation. Rotation invalidates pending playback challenges for the title.
- A valid device proof is required before a content key can be included in the signed playback licence.

## Required Worker secrets

Configure both secrets before using protected playback:

```sh
npx wrangler secret put DRM_MASTER_KEY
npx wrangler secret put DRM_LICENSE_SIGNING_KEY
```

Each secret must be independently generated from 32 cryptographically random bytes and encoded as unpadded base64url. Do not reuse passwords, commit secrets, or put them in app resources. Keep an encrypted offline recovery copy of the master key: losing it makes stored content keys unrecoverable.

Apply migrations 0001 through 0004 in order. Ensure the Worker D1 binding points to the intended database.

## Key provisioning

An authenticated administrator can provision or rotate the AES-128 key for an existing catalogue title:

- POST `/api/admin/drm/keys/{contentId}` with `{"contentKey":"<base64url-encoded 16-byte AES key>"}`
- GET `/api/admin/drm/keys` lists key metadata only, never key material.

The trusted packaging process generates the AES-128 key and supplies it over HTTPS to the admin endpoint. The Worker validates the exact 16-byte key, envelope-encrypts it with AES-256-GCM, and stores only ciphertext in D1. The API never returns the raw key during provisioning. Key rotation requires re-packaging the title with the new key before publishing the new playlist.

## Playback licensing

1. A verified account enrolls its P-256 device public key.
2. The app requests `POST /api/drm/license/challenge` with its device ID and a published content ID.
3. The app signs the exact returned `signingMessage` using ECDSA P-256 / SHA-256.
4. It posts the challenge ID, device ID and raw 64-byte base64url signature to `POST /api/drm/license`.
5. The Worker checks account ownership, device status, one-time challenge, content publication and the content-key vault. It returns a short-lived signed licence containing the AES-128 key over HTTPS.

A revoked device cannot obtain another licence. Existing licences are valid for at most five minutes; a media gateway/player must enforce expiry and re-check authorization for timely revocation.

## Media packaging and limitations

This milestone adds **key management and licence issuance**, not a completed HLS packaging pipeline or protected Android player. Media files must be packaged as HLS AES-128 using the matching title key and IV, stored behind an authenticated media gateway, and delivered only after licence validation. The Android app does not yet fetch the licence or decrypt/play protected HLS. Do not publish unencrypted originals in a public bucket.

This is a custom first-party software DRM layer. It is not Widevine, FairPlay or PlayReady, and it cannot prevent capture from a compromised/rooted device or protect decoded frames as a hardware-backed commercial DRM system can. Offline licences are disabled. The "190 layers" target is not a count of implemented controls; count a control only after implementation, tests and review.

## Security operations

- Use HTTPS only.
- Keep the master key and licence-signing key separate, rotate with a planned migration, and restrict Worker secret access.
- Back up D1 and the master key separately and securely.
- Run independent security review and integration tests before public release.
