ALTER TABLE users ADD COLUMN email_verified INTEGER NOT NULL DEFAULT 0;
CREATE TABLE auth_tokens (
 token_hash TEXT PRIMARY KEY,
 user_id TEXT NOT NULL REFERENCES users(id) ON DELETE CASCADE,
 purpose TEXT NOT NULL CHECK(purpose IN ('verify_email','reset_password')),
 expires_at TEXT NOT NULL,
 created_at TEXT NOT NULL DEFAULT CURRENT_TIMESTAMP
);
CREATE INDEX auth_tokens_user_purpose_idx ON auth_tokens(user_id,purpose);
CREATE TABLE auth_rate_limits (
 bucket TEXT PRIMARY KEY,
 hits INTEGER NOT NULL,
 window_started_at INTEGER NOT NULL,
 blocked_until INTEGER NOT NULL DEFAULT 0
);
