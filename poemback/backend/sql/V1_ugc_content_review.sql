-- ============================================================
-- UGC内容审核状态机迁移脚本
-- 来源: 需求-UGC审核流主线A
-- ============================================================

-- 1. 帖子表扩展审核字段
ALTER TABLE poemaster_post
    ADD COLUMN IF NOT EXISTS review_count   INT DEFAULT 0 COMMENT '重提次数 0-2',
    ADD COLUMN IF NOT EXISTS rejected_at    TIMESTAMPTZ COMMENT '最后一次驳回时间',
    ADD COLUMN IF NOT EXISTS reviewed_by    BIGINT COMMENT '审核人ID（0表示机审）',
    ADD COLUMN IF NOT EXISTS review_remark  VARCHAR(512) COMMENT '审核备注/驳回原因',
    ADD COLUMN IF NOT EXISTS original_content TEXT COMMENT '提交时的原始内容，用于相似度检测';

-- 帖子状态兼容：现有approved保持不变，其他视为submitted
UPDATE poemaster_post SET status = 'approved' WHERE status = 'pending';

-- 2. 评论表扩展审核字段（评论此前无status）
ALTER TABLE poemaster_comment
    ADD COLUMN IF NOT EXISTS status         VARCHAR(32) DEFAULT 'approved' COMMENT 'approved|submitted|rejected|locked',
    ADD COLUMN IF NOT EXISTS review_count   INT DEFAULT 0 COMMENT '重提次数 0-2',
    ADD COLUMN IF NOT EXISTS rejected_at    TIMESTAMPTZ COMMENT '最后一次驳回时间',
    ADD COLUMN IF NOT EXISTS reviewed_by    BIGINT COMMENT '审核人ID（0表示机审）',
    ADD COLUMN IF NOT EXISTS review_remark  VARCHAR(512) COMMENT '审核备注/驳回原因',
    ADD COLUMN IF NOT EXISTS original_content TEXT COMMENT '提交时的原始内容，用于相似度检测';

-- 3. 诗词创作表扩展审核字段
ALTER TABLE poemaster_poetry_creation
    ADD COLUMN IF NOT EXISTS status         VARCHAR(32) DEFAULT 'approved' COMMENT 'approved|submitted|rejected|locked',
    ADD COLUMN IF NOT EXISTS review_count   INT DEFAULT 0 COMMENT '重提次数 0-2',
    ADD COLUMN IF NOT EXISTS rejected_at    TIMESTAMPTZ COMMENT '最后一次驳回时间',
    ADD COLUMN IF NOT EXISTS reviewed_by    BIGINT COMMENT '审核人ID（0表示机审）',
    ADD COLUMN IF NOT EXISTS review_remark  VARCHAR(512) COMMENT '审核备注/驳回原因',
    ADD COLUMN IF NOT EXISTS original_content TEXT COMMENT '提交时的原始内容，用于相似度检测';

-- 4. 审核记录表
CREATE TABLE IF NOT EXISTS poemaster_content_review_log (
    id              BIGSERIAL PRIMARY KEY,
    target_type     VARCHAR(32) NOT NULL COMMENT 'post|comment|poetry_creation',
    target_id       BIGINT NOT NULL,
    action          VARCHAR(32) NOT NULL COMMENT 'submit|machine_review|manual_review|reject|resubmit|approve|lock',
    from_status     VARCHAR(32),
    to_status       VARCHAR(32),
    reviewer_id     BIGINT COMMENT '0表示系统/机审',
    remark          VARCHAR(512),
    similarity      DECIMAL(5,2) COMMENT '重提时与原文相似度百分比',
    created_at      TIMESTAMPTZ DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_review_log_target ON poemaster_content_review_log(target_type, target_id);
CREATE INDEX IF NOT EXISTS idx_review_log_action ON poemaster_content_review_log(action);
CREATE INDEX IF NOT EXISTS idx_review_log_created ON poemaster_content_review_log(created_at);

-- 5. 互动模块索引补充
CREATE INDEX IF NOT EXISTS idx_post_status ON poemaster_post(status) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_comment_status ON poemaster_comment(status) WHERE deleted = 0;
CREATE INDEX IF NOT EXISTS idx_creation_status ON poemaster_poetry_creation(status) WHERE deleted = 0;
