-- ============================================================
-- V6: 补齐缺失的数据库列，修复 INSERT 字段不匹配问题
-- 来源: 实体类与 init.sql 对比后的差异分析
-- ============================================================

-- 1. 诗词创作表：补充点赞/评论数字段（实体有但表缺）
ALTER TABLE poemaster_poetry_creation
    ADD COLUMN IF NOT EXISTS like_count    INT DEFAULT 0,
    ADD COLUMN IF NOT EXISTS comment_count INT DEFAULT 0;

-- 2. 飞花令记录表：补充 AI 判诗元数字段（实体有但表缺）
ALTER TABLE poemaster_flower_command
    ADD COLUMN IF NOT EXISTS ai_validated     BOOLEAN DEFAULT FALSE,
    ADD COLUMN IF NOT EXISTS ai_source        VARCHAR(32),
    ADD COLUMN IF NOT EXISTS ai_model         VARCHAR(64),
    ADD COLUMN IF NOT EXISTS keyword_matched  BOOLEAN DEFAULT FALSE;

-- 3. 用户表：补充游戏化字段（DemoOverviewResponse 展示所需）
ALTER TABLE poemaster_user
    ADD COLUMN IF NOT EXISTS exp                       INT DEFAULT 0,
    ADD COLUMN IF NOT EXISTS consecutive_check_in_days INT DEFAULT 0;

-- 4. 帖子表：修正 status 默认值（init.sql 为 'pending'，实体缺省 'submitted'）
-- 注意：已有数据保持原样，新数据默认 submitted
ALTER TABLE poemaster_post
    ALTER COLUMN status SET DEFAULT 'submitted';

-- 5. 用户设置表：重建以匹配最新实体（V4_personal_center_gamification.sql 与 init.sql 结构不一致）
-- V4 版字段更丰富，init.sql 字段较少；统一为 V4 版
DROP TABLE IF EXISTS poemaster_user_settings;
CREATE TABLE poemaster_user_settings (
    id                          BIGSERIAL PRIMARY KEY,
    user_id                     BIGINT NOT NULL UNIQUE,
    notification_comment        BOOLEAN DEFAULT TRUE,
    notification_like           BOOLEAN DEFAULT TRUE,
    notification_system         BOOLEAN DEFAULT TRUE,
    notification_message        BOOLEAN DEFAULT TRUE,
    privacy_profile_visible     BOOLEAN DEFAULT TRUE,
    privacy_follow_list_visible BOOLEAN DEFAULT TRUE,
    privacy_record_visible      BOOLEAN DEFAULT TRUE,
    theme                       VARCHAR(32) DEFAULT 'light',
    font_size                   VARCHAR(32) DEFAULT 'medium',
    language                    VARCHAR(16) DEFAULT 'zh-CN',
    created_at                  TIMESTAMPTZ DEFAULT NOW(),
    updated_at                  TIMESTAMPTZ DEFAULT NOW(),
    deleted                     SMALLINT DEFAULT 0
);

CREATE INDEX idx_user_settings_user_id ON poemaster_user_settings(user_id);

-- 6. 赛事阶段日志表（p8_scheduler_leaderboard_archive.sql 所需，补建）
CREATE TABLE IF NOT EXISTS poemaster_contest_stage_log (
    id           BIGSERIAL PRIMARY KEY,
    contest_id   BIGINT NOT NULL,
    from_stage   VARCHAR(32),
    to_stage     VARCHAR(32) NOT NULL,
    triggered_by VARCHAR(32) COMMENT 'scheduler|manual|system',
    created_at   TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_contest_stage_log_contest ON poemaster_contest_stage_log(contest_id);

-- 7. 榜单历史归档表（p8_scheduler_leaderboard_archive.sql 所需，补建）
CREATE TABLE IF NOT EXISTS poemaster_leaderboard_history (
    id           BIGSERIAL PRIMARY KEY,
    type         VARCHAR(32) NOT NULL COMMENT 'contest|flower|creation|map',
    period       VARCHAR(32) NOT NULL COMMENT 'daily|weekly|monthly|season',
    data         JSONB NOT NULL,
    archived_at  TIMESTAMPTZ DEFAULT NOW(),
    created_at   TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_leaderboard_type_period ON poemaster_leaderboard_history(type, period, archived_at);
