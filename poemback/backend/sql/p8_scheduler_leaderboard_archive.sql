-- P8 DDL: 赛事定时任务与自动推进系统
-- 创建时间: 2026-06-05

-- 0. 扩展 poemaster_contest 表：增加半决赛/总决赛时间字段
ALTER TABLE poemaster_contest
    ADD COLUMN IF NOT EXISTS semifinal_start TIMESTAMP,
    ADD COLUMN IF NOT EXISTS semifinal_end   TIMESTAMP,
    ADD COLUMN IF NOT EXISTS final_start     TIMESTAMP,
    ADD COLUMN IF NOT EXISTS final_end       TIMESTAMP;

COMMENT ON COLUMN poemaster_contest.semifinal_start IS '半决赛开始时间';
COMMENT ON COLUMN poemaster_contest.semifinal_end   IS '半决赛结束时间';
COMMENT ON COLUMN poemaster_contest.final_start     IS '总决赛开始时间';
COMMENT ON COLUMN poemaster_contest.final_end       IS '总决赛结束时间';

-- 1. 赛事阶段推进日志表
CREATE TABLE IF NOT EXISTS poemaster_contest_stage_log (
    id              BIGSERIAL PRIMARY KEY,
    contest_id      BIGINT      NOT NULL,
    old_stage       VARCHAR(32) NOT NULL,
    new_stage       VARCHAR(32) NOT NULL,
    triggered_by    VARCHAR(32) NOT NULL DEFAULT 'scheduler',
    reason          VARCHAR(255),
    created_at      TIMESTAMP   NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE poemaster_contest_stage_log IS '赛事阶段推进日志';
COMMENT ON COLUMN poemaster_contest_stage_log.contest_id IS '赛事ID';
COMMENT ON COLUMN poemaster_contest_stage_log.old_stage IS '原阶段';
COMMENT ON COLUMN poemaster_contest_stage_log.new_stage IS '新阶段';
COMMENT ON COLUMN poemaster_contest_stage_log.triggered_by IS '触发方式: scheduler/manual';
COMMENT ON COLUMN poemaster_contest_stage_log.reason IS '推进原因/备注';

CREATE INDEX idx_contest_stage_log_contest_id ON poemaster_contest_stage_log(contest_id);
CREATE INDEX idx_contest_stage_log_created_at ON poemaster_contest_stage_log(created_at);

-- 2. 排行榜历史归档表
CREATE TABLE IF NOT EXISTS poemaster_leaderboard_history (
    id              BIGSERIAL PRIMARY KEY,
    board_type      VARCHAR(32)  NOT NULL,
    period_type     VARCHAR(32)  NOT NULL,
    period_start    DATE         NOT NULL,
    period_end      DATE         NOT NULL,
    user_id         BIGINT       NOT NULL,
    nickname        VARCHAR(64),
    avatar_url      VARCHAR(255),
    level_type      VARCHAR(32),
    level_value     INT,
    rank_number     INT          NOT NULL,
    score           INT,
    created_at      TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

COMMENT ON TABLE poemaster_leaderboard_history IS '排行榜历史归档';
COMMENT ON COLUMN poemaster_leaderboard_history.board_type IS '榜单类型: level/contest/map';
COMMENT ON COLUMN poemaster_leaderboard_history.period_type IS '周期类型: daily/weekly/season';
COMMENT ON COLUMN poemaster_leaderboard_history.period_start IS '周期开始日期';
COMMENT ON COLUMN poemaster_leaderboard_history.period_end IS '周期结束日期';
COMMENT ON COLUMN poemaster_leaderboard_history.rank_number IS '排名';

CREATE INDEX idx_leaderboard_history_type_period ON poemaster_leaderboard_history(board_type, period_type, period_start);
CREATE INDEX idx_leaderboard_history_user_id ON poemaster_leaderboard_history(user_id);
