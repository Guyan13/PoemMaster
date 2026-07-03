-- PoemMaster 数据库初始化脚本
-- 使用方法: psql -U poemaster -d poemaster -f init.sql

-- ==================== 用户模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_user (
    id                  BIGSERIAL PRIMARY KEY,
    username            VARCHAR(32) NOT NULL UNIQUE,
    nickname            VARCHAR(64) NOT NULL,
    password_hash       VARCHAR(128) NOT NULL,
    avatar_url          VARCHAR(512),
    phone               VARCHAR(20) UNIQUE,
    email               VARCHAR(128) UNIQUE,
    gender              SMALLINT DEFAULT 0,
    birthday            DATE,
    status              SMALLINT DEFAULT 1,
    level               SMALLINT DEFAULT 1,
    level_type          VARCHAR(16) DEFAULT 'professional',
    total_points        INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_user_follow (
    id                  BIGSERIAL PRIMARY KEY,
    follower_id         BIGINT NOT NULL,
    following_id        BIGINT NOT NULL,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(follower_id, following_id)
);

CREATE TABLE IF NOT EXISTS poemaster_user_favorite (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    target_type         VARCHAR(32) NOT NULL,
    target_id           BIGINT NOT NULL,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(user_id, target_type, target_id)
);

CREATE TABLE IF NOT EXISTS poemaster_user_settings (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE,
    push_enabled        BOOLEAN DEFAULT TRUE,
    sound_enabled       BOOLEAN DEFAULT TRUE,
    font_size           VARCHAR(16) DEFAULT 'normal',
    theme               VARCHAR(16) DEFAULT 'light',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 诗词模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_poetry (
    id                  BIGSERIAL PRIMARY KEY,
    title               VARCHAR(128) NOT NULL,
    author              VARCHAR(64) NOT NULL,
    dynasty             VARCHAR(32) NOT NULL,
    content             TEXT NOT NULL,
    annotation          TEXT,
    translation         TEXT,
    appreciation        TEXT,
    tags                VARCHAR(256),
    image_url           VARCHAR(512),
    audio_url           VARCHAR(512),
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_flower_command (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    keyword             VARCHAR(16) NOT NULL,
    input_poetry        TEXT NOT NULL,
    is_valid            BOOLEAN NOT NULL,
    score               INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_flower_room (
    id                  BIGSERIAL PRIMARY KEY,
    keyword             VARCHAR(16) NOT NULL,
    mode                VARCHAR(32) NOT NULL,
    host_id             BIGINT NOT NULL,
    status              VARCHAR(32) DEFAULT 'waiting',
    max_players         INT DEFAULT 10,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    finished_at         TIMESTAMPTZ,
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_flower_room_player (
    id                  BIGSERIAL PRIMARY KEY,
    room_id             BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    is_ready            BOOLEAN DEFAULT FALSE,
    score               INT DEFAULT 0,
    eliminated          BOOLEAN DEFAULT FALSE,
    forfeited           BOOLEAN DEFAULT FALSE,
    joined_at           TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(room_id, user_id)
);

CREATE TABLE IF NOT EXISTS poemaster_poetry_creation (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    theme               VARCHAR(64) NOT NULL,
    content             TEXT NOT NULL,
    ai_score            INT,
    ai_comment          TEXT,
    is_published        BOOLEAN DEFAULT FALSE,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 赛事模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_contest (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(128) NOT NULL,
    season              VARCHAR(32) NOT NULL,
    stage               VARCHAR(32) NOT NULL,
    description         TEXT,
    registration_start  TIMESTAMPTZ,
    registration_end    TIMESTAMPTZ,
    contest_start       TIMESTAMPTZ,
    contest_end         TIMESTAMPTZ,
    max_participants    INT DEFAULT 10000,
    entry_fee_points    INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_contest_registration (
    id                  BIGSERIAL PRIMARY KEY,
    contest_id          BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    status              VARCHAR(32) DEFAULT 'registered',
    rank_number         INT,
    score               INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(contest_id, user_id)
);

CREATE TABLE IF NOT EXISTS poemaster_contest_question (
    id                  BIGSERIAL PRIMARY KEY,
    contest_id          BIGINT NOT NULL,
    stage               VARCHAR(32) NOT NULL,
    question_type       VARCHAR(32) NOT NULL,
    content             TEXT NOT NULL,
    options             JSONB,
    answer              TEXT NOT NULL,
    score               INT DEFAULT 10,
    time_limit_seconds  INT DEFAULT 30,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_contest_answer (
    id                  BIGSERIAL PRIMARY KEY,
    contest_id          BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    question_id         BIGINT NOT NULL,
    user_answer         TEXT,
    is_correct          BOOLEAN,
    score               INT DEFAULT 0,
    answer_time_ms      INT,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 地图模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_city_poetry (
    id                  BIGSERIAL PRIMARY KEY,
    city_name           VARCHAR(64) NOT NULL,
    city_code           VARCHAR(16) NOT NULL UNIQUE,
    latitude            DECIMAL(10, 7) NOT NULL,
    longitude           DECIMAL(10, 7) NOT NULL,
    poetry_id           BIGINT NOT NULL,
    description         TEXT,
    unlock_radius_meters INT DEFAULT 5000,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_city_occupation (
    id                  BIGSERIAL PRIMARY KEY,
    city_poetry_id      BIGINT NOT NULL,
    user_id             BIGINT,
    team_id             BIGINT,
    occupied_at         TIMESTAMPTZ DEFAULT NOW(),
    points_earned       INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_team (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(64) NOT NULL,
    leader_id           BIGINT NOT NULL,
    max_members         INT DEFAULT 5,
    total_points        INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_team_member (
    id                  BIGSERIAL PRIMARY KEY,
    team_id             BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    role                VARCHAR(16) DEFAULT 'member',
    joined_at           TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(team_id, user_id)
);

CREATE TABLE IF NOT EXISTS poemaster_scenic_spot (
    id                  BIGSERIAL PRIMARY KEY,
    name                VARCHAR(128) NOT NULL,
    city_name           VARCHAR(64) NOT NULL,
    location            VARCHAR(256),
    poetry_ids          JSONB,
    tasks               JSONB,
    claimed_status      VARCHAR(32) DEFAULT 'ready',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_free_ticket_claim (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    spot_id             BIGINT NOT NULL,
    status              VARCHAR(32) DEFAULT 'claimed',
    claimed_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(user_id, spot_id)
);

-- ==================== 学习模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_learning_plan (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    title               VARCHAR(128) NOT NULL,
    freq                VARCHAR(32) NOT NULL,
    remind_time         TIME,
    done                INT DEFAULT 0,
    total               INT DEFAULT 1,
    enabled             BOOLEAN DEFAULT TRUE,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_learning_record (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    module              VARCHAR(32) NOT NULL,
    title               VARCHAR(128) NOT NULL,
    description         TEXT,
    icon                VARCHAR(16),
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 等级模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_level_exam (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    level               SMALLINT NOT NULL,
    level_type          VARCHAR(16) NOT NULL,
    status              VARCHAR(32) DEFAULT 'in_progress',
    total_score         INT DEFAULT 0,
    passing_score       INT NOT NULL,
    started_at          TIMESTAMPTZ DEFAULT NOW(),
    finished_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_question_bank (
    id                  BIGSERIAL PRIMARY KEY,
    level               SMALLINT NOT NULL,
    level_type          VARCHAR(16) NOT NULL,
    question_type       VARCHAR(32) NOT NULL,
    category            VARCHAR(32) NOT NULL,
    content             TEXT NOT NULL,
    options             JSONB,
    answer              TEXT NOT NULL,
    score               INT DEFAULT 10,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 互动模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_post (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    post_type           VARCHAR(32) NOT NULL,
    title               VARCHAR(128),
    content             TEXT,
    media_urls          JSONB,
    tags                VARCHAR(256),
    view_count          INT DEFAULT 0,
    like_count          INT DEFAULT 0,
    comment_count       INT DEFAULT 0,
    status              VARCHAR(32) DEFAULT 'pending',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_comment (
    id                  BIGSERIAL PRIMARY KEY,
    post_id             BIGINT NOT NULL,
    user_id             BIGINT NOT NULL,
    parent_id           BIGINT DEFAULT 0,
    content             TEXT NOT NULL,
    like_count          INT DEFAULT 0,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_like (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    target_type         VARCHAR(32) NOT NULL,
    target_id           BIGINT NOT NULL,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0,
    UNIQUE(user_id, target_type, target_id)
);

-- ==================== 积分商城模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_shop_item (
    id                  BIGSERIAL PRIMARY KEY,
    category            VARCHAR(32) NOT NULL,
    name                VARCHAR(128) NOT NULL,
    description         TEXT,
    rule                VARCHAR(256),
    points              INT NOT NULL,
    icon                VARCHAR(16),
    stock               INT DEFAULT -1,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_exchange_record (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    item_id             BIGINT NOT NULL,
    points              INT NOT NULL,
    status              VARCHAR(32) DEFAULT 'completed',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 积分与通知模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_point_log (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    points              INT NOT NULL,
    source_type         VARCHAR(32) NOT NULL,
    source_id           BIGINT,
    description         VARCHAR(256),
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

CREATE TABLE IF NOT EXISTS poemaster_notification (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    type                VARCHAR(32) NOT NULL,
    title               VARCHAR(128) NOT NULL,
    content             TEXT,
    target_type         VARCHAR(32),
    target_id           BIGINT,
    is_read             BOOLEAN DEFAULT FALSE,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 私信模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_private_message (
    id                  BIGSERIAL PRIMARY KEY,
    from_user_id        BIGINT NOT NULL,
    to_user_id          BIGINT NOT NULL,
    content             TEXT NOT NULL,
    content_type        VARCHAR(16) DEFAULT 'text',
    is_read             BOOLEAN DEFAULT FALSE,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 搜索模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_search_history (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    keyword             VARCHAR(128) NOT NULL,
    search_type         VARCHAR(32) DEFAULT 'all',
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 反馈模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_feedback (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL,
    content             TEXT NOT NULL,
    status              VARCHAR(32) DEFAULT 'submitted',
    reply               TEXT,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 实名认证模块 ====================

CREATE TABLE IF NOT EXISTS poemaster_identity_verify (
    id                  BIGSERIAL PRIMARY KEY,
    user_id             BIGINT NOT NULL UNIQUE,
    real_name           VARCHAR(64) NOT NULL,
    id_card             VARCHAR(32) NOT NULL,
    phone               VARCHAR(20) NOT NULL,
    status              VARCHAR(32) DEFAULT 'pending',
    verified_at         TIMESTAMPTZ,
    created_at          TIMESTAMPTZ DEFAULT NOW(),
    updated_at          TIMESTAMPTZ DEFAULT NOW(),
    deleted             SMALLINT DEFAULT 0
);

-- ==================== 索引 ====================

CREATE INDEX IF NOT EXISTS idx_user_phone ON poemaster_user(phone) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_user_status ON poemaster_user(status) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_follow_follower ON poemaster_user_follow(follower_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_favorite_user ON poemaster_user_favorite(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_poetry_dynasty ON poemaster_poetry(dynasty) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_poetry_author ON poemaster_poetry(author) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_flower_user ON poemaster_flower_command(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_contest_stage ON poemaster_contest(stage) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_registration_contest ON poemaster_contest_registration(contest_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_registration_user ON poemaster_contest_registration(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_city_code ON poemaster_city_poetry(city_code) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_occupation_city ON poemaster_city_occupation(city_poetry_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_scenic_city ON poemaster_scenic_spot(city_name) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_plan_user ON poemaster_learning_plan(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_record_user ON poemaster_learning_record(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_post_user ON poemaster_post(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_post_status ON poemaster_post(status) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_comment_post ON poemaster_comment(post_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_like_user ON poemaster_like(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_notification_user_read ON poemaster_notification(user_id, is_read) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_shop_cat ON poemaster_shop_item(category) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_exchange_user ON poemaster_exchange_record(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_message_users ON poemaster_private_message(from_user_id, to_user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_search_user ON poemaster_search_history(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_flower_room_status ON poemaster_flower_room(status) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_flower_room_player ON poemaster_flower_room_player(room_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_feedback_user ON poemaster_feedback(user_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_identity_user ON poemaster_identity_verify(user_id) WHERE deleted = 0;
