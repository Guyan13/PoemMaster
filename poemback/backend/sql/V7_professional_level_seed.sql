-- ============================================================
-- P7 专业版过级题库种子数据（professional L1-L3）
-- ============================================================

-- ==================== L1 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(1, 'professional', 'choice', 'author', '《静夜思》的作者是谁？', '["李白","杜甫","白居易","王维"]'::jsonb, '李白', 10),
(1, 'professional', 'choice', 'dynasty', '李白是哪个朝代的诗人？', '["唐","宋","明","清"]'::jsonb, '唐', 10),
(1, 'professional', 'choice', 'content', '床前明月光，疑是地上霜"的下一句是？', '["举头望明月","低头思故乡","海上生明月","唯见江心月"]'::jsonb, '举头望明月', 10),
(1, 'professional', 'choice', 'author', '《春晓》的作者是谁？', '["孟浩然","王维","李白","杜甫"]'::jsonb, '孟浩然', 10),
(1, 'professional', 'choice', 'author', '《登鹳雀楼》的作者是谁？', '["王之涣","王维","李白","孟浩然"]'::jsonb, '王之涣', 10),
(1, 'professional', 'choice', 'content', '白日依山尽的下一句是？', '["黄河入海流","欲穷千里目","更上一层楼","唯见长江流"]'::jsonb, '黄河入海流', 10),
(1, 'professional', 'fill_blank', 'content', '床前明月光，____。', '[]'::jsonb, '疑是地上霜', 10),
(1, 'professional', 'fill_blank', 'content', '春眠不觉晓，____。', '[]'::jsonb, '处处闻啼鸟', 10),
(1, 'professional', 'judge', 'content', '"床前明月光"的作者是杜甫。', '["对","错"]'::jsonb, '错', 10),
(1, 'professional', 'judge', 'content', '"春眠不觉晓"出自《春晓》。', '["对","错"]'::jsonb, '对', 10);

-- ==================== L2 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(2, 'professional', 'choice', 'author', '《望庐山瀑布》的作者是谁？', '["李白","杜甫","白居易","王维"]'::jsonb, '李白', 10),
(2, 'professional', 'choice', 'content', '飞流直下三千尺，疑是银河落九天"描写的是哪座山？', '["庐山","黄山","泰山","华山"]'::jsonb, '庐山', 10),
(2, 'professional', 'choice', 'content', '两岸猿声啼不住，轻舟已过万重山"描写的是哪条江？', '["长江","黄河","湘江","汉江"]'::jsonb, '长江', 10),
(2, 'professional', 'fill_blank', 'content', '飞流直下三千尺，____。', '[]'::jsonb, '疑是银河落九天', 10),
(2, 'professional', 'fill_blank', 'content', '日照香炉生紫烟，____。', '[]'::jsonb, '遥看瀑布挂前川', 10),
(2, 'professional', 'judge', 'content', '"望庐山瀑布"的作者是杜甫。', '["对","错"]'::jsonb, '错', 10),
(2, 'professional', 'judge', 'content', '"早发白帝城"描写的是长江三峡的景色。', '["对","错"]'::jsonb, '对', 10),
(2, 'professional', 'match', 'title_author', '请将诗作与作者连线', '{"left":["望庐山瀑布","早发白帝城","赠汪伦"],"right":["李白","李白","李白"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(2, 'professional', 'match', 'poet_title', '请将诗人与其称号连线', '{"left":["诗仙","诗圣","诗佛","诗鬼"],"right":["李白","杜甫","王维","李贺"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(2, 'professional', 'choice', 'author', '《茅屋为秋风所破歌》的作者是谁？', '["杜甫","李白","白居易","苏轼"]'::jsonb, '杜甫', 10);

-- ==================== L3 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(3, 'professional', 'choice', 'author', '《将进酒》的作者是谁？', '["李白","杜甫","白居易","苏轼"]'::jsonb, '李白', 10),
(3, 'professional', 'choice', 'content', '君不见黄河之水天上来"的下一句是？', '["奔流到海不复回","欲穷千里目","更上一层楼","唯见长江天际流"]'::jsonb, '奔流到海不复回', 10),
(3, 'professional', 'choice', 'author', '《茅屋为秋风所破歌》的作者是谁？', '["杜甫","李白","白居易","王维"]'::jsonb, '杜甫', 10),
(3, 'professional', 'fill_blank', 'content', '君不见黄河之水天上来，____。', '[]'::jsonb, '奔流到海不复回', 10),
(3, 'professional', 'fill_blank', 'content', '天生我材必有用，____。', '[]'::jsonb, '千金散尽还复来', 10),
(3, 'professional', 'judge', 'content', '"将进酒"的作者是杜甫。', '["对","错"]'::jsonb, '错', 10),
(3, 'professional', 'judge', 'content', '"茅屋为秋风所破歌"反映了杜甫忧国忧民的情怀。', '["对","错"]'::jsonb, '对', 10),
(3, 'professional', 'match', 'title_author', '请将诗作与作者连线', '{"left":["将进酒","茅屋为秋风所破歌","琵琶行"],"right":["李白","杜甫","白居易"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(3, 'professional', 'match', 'poet_style', '请将诗人与其流派连线', '{"left":["李白","杜甫","白居易","苏轼"],"right":["浪漫主义","现实主义","新乐府","豪放派"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(3, 'professional', 'choice', 'content', '安得广厦千万间，大庇天下寒士俱欢颜"的作者是谁？', '["杜甫","李白","白居易","苏轼"]'::jsonb, '杜甫', 10);
