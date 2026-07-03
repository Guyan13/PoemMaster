CREATE TABLE IF NOT EXISTS poemaster_question_bank (
    id BIGSERIAL PRIMARY KEY,
    level SMALLINT NOT NULL,
    level_type VARCHAR(16) NOT NULL,
    module_id VARCHAR(32) DEFAULT 'poetry',
    textbook_id VARCHAR(64) DEFAULT 'poetry-classic-2025',
    question_type VARCHAR(32) NOT NULL,
    category VARCHAR(32) NOT NULL,
    content TEXT NOT NULL,
    options JSONB,
    answer TEXT NOT NULL,
    score INT DEFAULT 10,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    deleted SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_level_exam (
    id BIGSERIAL PRIMARY KEY,
    user_id BIGINT NOT NULL,
    level SMALLINT NOT NULL,
    level_type VARCHAR(16) NOT NULL,
    status VARCHAR(32) DEFAULT 'in_progress',
    total_score INT DEFAULT 0,
    passing_score INT DEFAULT 80,
    started_at TIMESTAMPTZ DEFAULT NOW(),
    finished_at TIMESTAMPTZ,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    deleted SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_level_textbook (
    id BIGSERIAL PRIMARY KEY,
    textbook_code VARCHAR(64) NOT NULL UNIQUE,
    module_id VARCHAR(32) NOT NULL,
    name VARCHAR(128) NOT NULL,
    status VARCHAR(64),
    description VARCHAR(512),
    start_level INT DEFAULT 1,
    total_levels INT DEFAULT 10,
    question_count INT DEFAULT 0,
    sort_order INT DEFAULT 0,
    enabled SMALLINT DEFAULT 1,
    created_at TIMESTAMPTZ DEFAULT NOW(),
    updated_at TIMESTAMPTZ DEFAULT NOW(),
    deleted SMALLINT DEFAULT 0
);

ALTER TABLE poemaster_question_bank
    ADD COLUMN IF NOT EXISTS module_id VARCHAR(32) DEFAULT 'poetry';

ALTER TABLE poemaster_question_bank
    ADD COLUMN IF NOT EXISTS textbook_id VARCHAR(64) DEFAULT 'poetry-classic-2025';

CREATE INDEX IF NOT EXISTS idx_level_textbook_module
    ON poemaster_level_textbook(module_id, enabled, deleted, sort_order);

CREATE INDEX IF NOT EXISTS idx_question_bank_exam_scope
    ON poemaster_question_bank(level, level_type, module_id, textbook_id, deleted);

INSERT INTO poemaster_level_textbook
    (textbook_code, module_id, name, status, description, start_level, total_levels, question_count, sort_order, enabled)
VALUES
    ('poetry-classic-2025', 'poetry', '古典诗词分级精选', '2025年已出版', '诗词过级标准教材', 1, 10, 2, 10, 1),
    ('poetry-tang-basic', 'poetry', '唐诗基础分册', '数据库教材', '覆盖唐诗名篇、作者与上下句', 1, 6, 2, 20, 1),
    ('poetry-song-basic', 'poetry', '宋词基础分册', '数据库教材', '覆盖宋词名句、词牌与意象', 1, 6, 1, 30, 1),
    ('prose-classic-2027', 'prose', '古典诗文分级精选', '2027年待出版', '诗文过级标准教材', 1, 10, 1, 10, 1),
    ('overseas-classic-2027', 'overseas', '古典诗词文留学生版分级精选', '2027年待出版', '留学生双语教材', 1, 10, 1, 10, 1)
ON CONFLICT (textbook_code) DO UPDATE SET
    module_id = EXCLUDED.module_id,
    name = EXCLUDED.name,
    status = EXCLUDED.status,
    description = EXCLUDED.description,
    start_level = EXCLUDED.start_level,
    total_levels = EXCLUDED.total_levels,
    question_count = EXCLUDED.question_count,
    sort_order = EXCLUDED.sort_order,
    enabled = EXCLUDED.enabled,
    updated_at = NOW();
