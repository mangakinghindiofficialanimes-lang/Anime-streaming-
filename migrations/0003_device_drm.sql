CREATE TABLE drm_devices (
 id TEXT PRIMARY KEY,
 user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
 device_label TEXT NOT NULL DEFAULT 'Kryzowatch device',
 public_jwk TEXT NOT NULL,
 status TEXT NOT NULL DEFAULT 'active' CHECK(status IN ('active','revoked')),
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
 revoked_at TEXT,
 last_seen_at TEXT
);
CREATE INDEX drm_devices_user_status_idx ON drm_devices(user_id,status);
CREATE TABLE drm_enrollment_challenges (
 id TEXT PRIMARY KEY,
 user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
 public_jwk TEXT NOT NULL,
 device_label TEXT NOT NULL,
 challenge TEXT NOT NULL,
 expires_at TEXT NOT NULL,
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX drm_enroll_expiry_idx ON drm_enrollment_challenges(expires_at);
CREATE TABLE drm_license_challenges (
 id TEXT PRIMARY KEY,
 user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
 device_id TEXT NOT NULL REFERENCES drm_devices(id) ON DELETE CASCADE,
 content_id TEXT NOT NULL REFERENCES catalogue(id) ON DELETE CASCADE,
 challenge TEXT NOT NULL,
 expires_at TEXT NOT NULL,
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX drm_license_challenge_expiry_idx ON drm_license_challenges(expires_at);
