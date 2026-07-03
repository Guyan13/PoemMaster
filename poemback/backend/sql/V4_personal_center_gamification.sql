-- P4 个人中心与游戏化体系 DDL
-- 执行顺序：先执行本文件，再插入徽章种子数据

-- ==================== 成就徽章 ====================
CREATE TABLE IF NOT EXISTS poemaster_achievement (
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(64) NOT NULL UNIQUE,
    name            VARCHAR(128) NOT NULL,
    description     VARCHAR(512),
    category        VARCHAR(32) NOT NULL,
    icon_url        VARCHAR(512),
    condition_desc  VARCHAR(256),
    points          INT DEFAULT 0,
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE IF NOT EXISTS poemaster_user_achievement (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    achievement_id  BIGINT NOT NULL,
    granted_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted         INT DEFAULT 0,
    CONSTRAINT uk_user_achievement UNIQUE (user_id, achievement_id)
);

CREATE INDEX idx_user_achievement_user_id ON poemaster_user_achievement(user_id);
CREATE INDEX idx_user_achievement_achievement_id ON poemaster_user_achievement(achievement_id);

-- ==================== 用户设置 ====================
CREATE TABLE IF NOT EXISTS poemaster_user_settings (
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
    created_at                  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at                  TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_user_settings_user_id ON poemaster_user_settings(user_id);

-- ==================== 错题本 ====================
CREATE TABLE IF NOT EXISTS poemaster_wrong_book (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL,
    question_id     BIGINT NOT NULL,
    question_content TEXT,
    correct_answer  VARCHAR(512),
    user_answer     VARCHAR(512),
    created_at      TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted         INT DEFAULT 0
);

CREATE INDEX idx_wrong_book_user_id ON poemaster_wrong_book(user_id);

-- ==================== 复习清单 ====================
CREATE TABLE IF NOT EXISTS poemaster_review_list (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT NOT NULL,
    question_id BIGINT NOT NULL,
    note        VARCHAR(512),
    created_at  TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted     INT DEFAULT 0,
    CONSTRAINT uk_user_review_question UNIQUE (user_id, question_id)
);

CREATE INDEX idx_review_list_user_id ON poemaster_review_list(user_id);

-- ==================== 徽章种子数据 ====================
INSERT INTO poemaster_achievement (code, name, description, category, condition_desc, points) VALUES
('FIRST_POST', '初出茅庐', '发布第一条帖子', 'social', '发布1条帖子', 10),
('STREAK_7', '持之以恒', '连续打卡7天', 'learning', '连续7天学习', 20),
('LEVEL_PASS', '初露锋芒', '通过任意等级考试', 'learning', '通过L1考试', 30),
('POPULAR', '万众瞩目', '获得100个赞', 'social', '累计获赞100', 50),
('FAN_10', '小有名气', '拥有10个粉丝', 'social', '粉丝数达到10', 20),
('GAME_MASTER', '游戏达人', '飞花令连胜5场', 'game', '飞花令连胜5场', 30)
ON CONFLICT (code) DO NOTHING;
