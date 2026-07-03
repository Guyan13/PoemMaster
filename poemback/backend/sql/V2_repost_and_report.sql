-- ============================================================
-- P3 社交闭环迭代：转发与举报模块迁移脚本
-- ============================================================

-- 1. 帖子表增加转发数字段
ALTER TABLE poemaster_post
    ADD COLUMN IF NOT EXISTS shares INT DEFAULT 0 COMMENT '转发数';

-- 2. 转发记录表
CREATE TABLE IF NOT EXISTS poemaster_post_repost (
    id              BIGSERIAL PRIMARY KEY,
    original_post_id BIGINT NOT NULL COMMENT '原帖ID',
    user_id         BIGINT NOT NULL COMMENT '转发用户ID',
    comment         VARCHAR(512) COMMENT '转发评论（可选）',
    created_at      TIMESTAMPTZ DEFAULT NOW(),
    deleted         INT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_repost_post ON poemaster_post_repost(original_post_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_repost_user ON poemaster_post_repost(user_id) WHERE deleted = 0;

-- 3. 举报记录表
CREATE TABLE IF NOT EXISTS poemaster_report (
    id              BIGSERIAL PRIMARY KEY,
    reporter_id     BIGINT NOT NULL COMMENT '举报人ID',
    target_type     VARCHAR(32) NOT NULL COMMENT 'post|comment|poetry_creation|user',
    target_id       BIGINT NOT NULL COMMENT '被举报对象ID',
    reason_type     VARCHAR(32) NOT NULL COMMENT 'spam|harassment|illegal|other',
    description     VARCHAR(512) COMMENT '补充描述',
    status          VARCHAR(32) DEFAULT 'pending' COMMENT 'pending|reviewing|resolved|rejected',
    handler_id      BIGINT COMMENT '处理人ID',
    result          VARCHAR(512) COMMENT '处理结果说明',
    created_at      TIMESTAMPTZ DEFAULT NOW(),
    resolved_at     TIMESTAMPTZ COMMENT '处理完成时间',
    deleted         INT DEFAULT 0
);

CREATE INDEX IF NOT EXISTS idx_report_reporter ON poemaster_report(reporter_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_report_target ON poemaster_report(target_type, target_id) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_report_status ON poemaster_report(status) WHERE deleted = 0;
