-- ============================================================
-- V8: 飞花令房间表添加对战开始时间字段
-- 用途：计算 elapsedSeconds，驱动前端倒计时与状态流转
-- ============================================================

ALTER TABLE poemaster_flower_room
    ADD COLUMN IF NOT EXISTS started_at TIMESTAMPTZ;
