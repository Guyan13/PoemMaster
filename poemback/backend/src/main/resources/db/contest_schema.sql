CREATE TABLE IF NOT EXISTS poemaster_contest (
    id BIGSERIAL PRIMARY KEY,
    contest_id VARCHAR(32) NOT NULL UNIQUE,
    name VARCHAR(128) NOT NULL,
    description TEXT,
    status VARCHAR(16) NOT NULL,
    start_time TIMESTAMPTZ,
    end_time TIMESTAMPTZ,
    location VARCHAR(128),
    fee INT DEFAULT 0,
    max_participants INT DEFAULT 0,
    type VARCHAR(32),
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_poemaster_contest_contest_id
    ON poemaster_contest(contest_id, deleted);

CREATE INDEX IF NOT EXISTS idx_poemaster_contest_status
    ON poemaster_contest(status, deleted);
