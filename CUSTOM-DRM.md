# Kryzowatch Custom DRM — initial device-bound authorization

## What this milestone implements

- Per-device P-256 public-key identity registration.
- Device private keys are generated and retained by the client; the server stores only public JWK material.
- Signed one-time enrollment challenges.
- Device inventory and per-device revocation.
- Signed one-time playback challenges bound to account, device and published catalogue item.
- Five-minute HMAC-signed playback authorization tokens.
- Revoked devices receive `DEVICE_REVOKED` and cannot obtain new playback authorizations.

This is the DRM control-plane foundation, **not complete media DRM**. It does not yet encrypt video segments, package DASH/HLS media, issue content decryption keys, protect decoded frames, or provide offline playback. The response explicitly has `contentKeyIncluded: false`. Do not describe this milestone as Widevine/FairPlay/PlayReady or as 190 completed security layers.

## Setup

1. Apply migration `0003_device_drm.sql` after migrations 0001 and 0002.
2. Configure a high-entropy Worker secret:
   `npx wrangler secret put DRM_LICENSE_SIGNING_KEY`
   Use at least 32 random bytes encoded as a secret string. Never commit it.
3. Deploy the Worker after configuring the D1 binding and required auth/email settings.
4. Client implementation must generate an ECDSA P-256 key pair on-device. Keep the private key in Android Keystore (hardware-backed where available). Send only the public JWK to the API.
5. The client must sign the exact UTF-8 `signingMessage` returned by the API using ECDSA/SHA-256. The signature field is base64url-encoded raw 64-byte P-256 signature (r||s); convert platform DER signatures to raw format where required.

## API

All endpoints require a verified, authenticated account.

- POST `/api/drm/devices/enroll/challenge`
  Body: `{"publicJwk":{"kty":"EC","crv":"P-256","x":"...","y":"..."},"label":"My Android phone"}`
  Returns one-time challenge and exact signing message.
- POST `/api/drm/devices/enroll/complete`
  Body: `{"challengeId":"...","signature":"<base64url raw P-256 signature>"}`
- GET `/api/drm/devices`
  Lists the account's devices and status.
- POST `/api/drm/devices/{deviceId}/revoke`
  Revokes only the selected device.
- POST `/api/drm/license/challenge`
  Body: `{"deviceId":"...","contentId":"published-catalogue-id"}`
  Returns a 2-minute one-time challenge.
- POST `/api/drm/license`
  Body: `{"challengeId":"...","deviceId":"...","signature":"<base64url raw P-256 signature>"}`
  Returns a five-minute signed playback-authorization token, not a media decryption key.

## Ban behaviour

A revoked device cannot receive a new license. Revocation is checked server-side; the device key is an identity/proof-of-possession mechanism, not the authority that decides whether the device is banned. Existing already-issued authorizations are short-lived (five minutes), so a revocation may not terminate an already-running stream instantly. Playback delivery must re-check authorization or use short segment authorization windows for faster enforcement.

## Remaining work before genuine content DRM

- Android client key generation, secure storage, signature conversion and device management UI.
- License verification at the media delivery gateway.
- Authenticated content ingest and encryption/packaging pipeline.
- Per-title content keys managed outside D1, with envelope encryption and rotation.
- Secure key delivery bound to the device and playback session.
- Protected offline license lifecycle, expiry and revocation.
- Platform integration and independent security review.
- Automated unit, integration, abuse and recovery tests.

The proposed 190-layer programme is a security-control inventory target. A layer counts only after it is specified, implemented, tested and reviewed. This repository currently implements only the controls listed in this document.
