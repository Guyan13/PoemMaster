CREATE TABLE IF NOT EXISTS poemaster_user (
    id BIGSERIAL PRIMARY KEY,
    username VARCHAR(32) NOT NULL UNIQUE,
    nickname VARCHAR(64) NOT NULL,
    password_hash VARCHAR(128) NOT NULL,
    avatar_url VARCHAR(512),
    phone VARCHAR(20) UNIQUE,
    email VARCHAR(128) UNIQUE,
    gender SMALLINT DEFAULT 0,
    birthday DATE,
    status SMALLINT DEFAULT 1,
    level SMALLINT DEFAULT 1,
    level_type VARCHAR(16) DEFAULT 'professional',
    total_points INT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    deleted SMALLINT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_poemaster_user_phone
    ON poemaster_user(phone, deleted);

CREATE INDEX IF NOT EXISTS idx_poemaster_user_status
    ON poemaster_user(status, deleted);
