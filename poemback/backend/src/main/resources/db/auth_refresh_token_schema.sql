CREATE TABLE IF NOT EXISTS poemaster_auth_refresh_token (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(64) NOT NULL UNIQUE,
    expires_at TIMESTAMPTZ NOT NULL,
    revoked_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    deleted SMALLINT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_auth_refresh_user
    ON poemaster_auth_refresh_token(user_id, revoked_at, deleted);

CREATE INDEX IF NOT EXISTS idx_auth_refresh_expire
    ON poemaster_auth_refresh_token(expires_at, deleted);
