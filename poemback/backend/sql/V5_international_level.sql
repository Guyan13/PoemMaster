-- ============================================================
-- P5 留学生版过级双版本进度独立迁移脚本
-- ============================================================

-- 1. 用户表扩展双版本等级字段
ALTER TABLE poemaster_user
    ADD COLUMN IF NOT EXISTS professional_level  SMALLINT DEFAULT 1,
    ADD COLUMN IF NOT EXISTS international_level SMALLINT DEFAULT 1;

-- 2. 迁移现有数据（根据当前 level_type 回填）
UPDATE poemaster_user
SET professional_level = level
WHERE level_type = 'professional' OR level_type IS NULL;

UPDATE poemaster_user
SET international_level = level
WHERE level_type = 'international';

-- 3. 题库表已有 level_type / question_type 字段，无需改动
-- 4. 等级考试表已有 level_type 字段，无需改动
