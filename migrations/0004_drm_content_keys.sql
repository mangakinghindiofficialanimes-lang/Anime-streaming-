CREATE TABLE drm_content_keys (
 content_id TEXT PRIMARY KEY REFERENCES catalogue(id) ON DELETE CASCADE,
 key_id TEXT NOT NULL UNIQUE,
 encrypted_key TEXT NOT NULL,
 nonce TEXT NOT NULL,
 key_version INTEGER NOT NULL DEFAULT 1,
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP,
 rotated_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX drm_content_keys_rotated_idx ON drm_content_keys(rotated_at);
