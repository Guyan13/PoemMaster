CREATE TABLE IF NOT EXISTS poemaster_city (
    id BIGSERIAL PRIMARY KEY,
    city_code VARCHAR(16) NOT NULL UNIQUE,
    city_name VARCHAR(64) NOT NULL,
    alias VARCHAR(64),
    description TEXT,
    landmark VARCHAR(128),
    image_url VARCHAR(512),
    latitude DOUBLE PRECISION,
    longitude DOUBLE PRECISION,
    points INT DEFAULT 0,
    unlock_threshold INT DEFAULT 0,
    deleted SMALLINT DEFAULT 0,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_poemaster_city_city_code
    ON poemaster_city(city_code, deleted);
