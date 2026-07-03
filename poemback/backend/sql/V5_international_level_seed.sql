-- ============================================================
-- P5 留学生版过级题库种子数据（international L1-L3）
-- ============================================================

-- ==================== L1 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(1, 'international', 'choice', 'author', '《静夜思》的作者是谁？', '["李白","杜甫","白居易","王维"]'::jsonb, '李白', 10),
(1, 'international', 'choice', 'dynasty', '李白是哪个朝代的诗人？', '["唐","宋","明","清"]'::jsonb, '唐', 10),
(1, 'international', 'choice', 'content', '床前明月光，疑是地上霜"的下一句是？', '["举头望明月","低头思故乡","海上生明月","唯见江心月"]'::jsonb, '举头望明月', 10),
(1, 'international', 'choice', 'author', '《春晓》的作者是谁？', '["孟浩然","王维","李白","杜甫"]'::jsonb, '孟浩然', 10),
(1, 'international', 'choice', 'author', '《登鹳雀楼》的作者是谁？', '["王之涣","王维","李白","孟浩然"]'::jsonb, '王之涣', 10),
(1, 'international', 'choice', 'content', '白日依山尽的下一句是？', '["黄河入海流","欲穷千里目","更上一层楼","唯见长江流"]'::jsonb, '黄河入海流', 10),
(1, 'international', 'match', 'title_author', '请将诗作与作者连线', '{"left":["静夜思","春晓","登鹳雀楼"],"right":["李白","孟浩然","王之涣"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(1, 'international', 'match', 'poet_title', '请将诗人与其称号连线', '{"left":["李白","杜甫","苏轼"],"right":["诗仙","诗圣","东坡居士"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(1, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：床前明月光', '{"characters":["床","前","明","月","光"],"candidates":["chuáng","qián","míng","yuè","guāng","fáng","jiàn"]}'::jsonb, '["chuáng","qián","míng","yuè","guāng"]', 10),
(1, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：白日依山尽', '{"characters":["白","日","依","山","尽"],"candidates":["bái","rì","yī","shān","jìn","hào","shí"]}'::jsonb, '["bái","rì","yī","shān","jìn"]', 10),
(1, 'international', 'translation', 'translation', '请将"床前明月光"翻译成英文', '{"lines":["床前明月光"],"keywords":["moonlight","bed","before"]}'::jsonb, '["moonlight","bed","before"]', 10),
(1, 'international', 'translation', 'translation', '请将"春眠不觉晓"翻译成英文', '{"lines":["春眠不觉晓"],"keywords":["spring","sleep","dawn"]}'::jsonb, '["spring","sleep","dawn"]', 10);

-- ==================== L2 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(2, 'international', 'choice', 'author', '《望庐山瀑布》的作者是谁？', '["李白","杜甫","白居易","王维"]'::jsonb, '李白', 10),
(2, 'international', 'choice', 'content', '飞流直下三千尺，疑是银河落九天"描写的是哪座山？', '["庐山","黄山","泰山","华山"]'::jsonb, '庐山', 10),
(2, 'international', 'choice', 'geography', '《早发白帝城》中，白帝城位于现在的哪个省市？', '["四川","重庆","湖北","湖南"]'::jsonb, '重庆', 10),
(2, 'international', 'choice', 'content', '两岸猿声啼不住，轻舟已过万重山"描写的是哪条江？', '["长江","黄河","湘江","汉江"]'::jsonb, '长江', 10),
(2, 'international', 'match', 'title_author', '请将诗作与作者连线', '{"left":["望庐山瀑布","早发白帝城","赠汪伦"],"right":["李白","李白","李白"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(2, 'international', 'match', 'poet_title', '请将诗人与其称号连线', '{"left":["诗仙","诗圣","诗佛","诗鬼"],"right":["李白","杜甫","王维","李贺"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(2, 'international', 'match', 'dynasty_poet', '请将朝代与代表诗人连线', '{"left":["唐","宋","元","明"],"right":["李白","苏轼","马致远","唐寅"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(2, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：日照香炉生紫烟', '{"characters":["日","照","香","炉","生","紫","烟"],"candidates":["rì","zhào","xiāng","lú","shēng","zǐ","yān","yáng","fēi"]}'::jsonb, '["rì","zhào","xiāng","lú","shēng","zǐ","yān"]', 10),
(2, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：两岸猿声啼不住', '{"characters":["两","岸","猿","声","啼","不","住"],"candidates":["liǎng","àn","yuán","shēng","tí","bù","zhù","hǎi","liú"]}'::jsonb, '["liǎng","àn","yuán","shēng","tí","bù","zhù"]', 10),
(2, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：孤帆远影碧空尽', '{"characters":["孤","帆","远","影","碧","空","尽"],"candidates":["gū","fān","yuǎn","yǐng","bì","kōng","jìn","hé","liú"]}'::jsonb, '["gū","fān","yuǎn","yǐng","bì","kōng","jìn"]', 10),
(2, 'international', 'translation', 'translation', '请将"飞流直下三千尺"翻译成英文', '{"lines":["飞流直下三千尺"],"keywords":["waterfall","fall","three","thousand","feet"]}'::jsonb, '["waterfall","fall","three","thousand","feet"]', 10),
(2, 'international', 'translation', 'translation', '请将"早发白帝城"翻译成英文', '{"lines":["早发白帝城"],"keywords":["early","morning","depart","Baidi","city"]}'::jsonb, '["early","morning","depart","Baidi","city"]', 10);

-- ==================== L3 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(3, 'international', 'choice', 'author', '《将进酒》的作者是谁？', '["李白","杜甫","白居易","苏轼"]'::jsonb, '李白', 10),
(3, 'international', 'choice', 'content', '君不见黄河之水天上来"的下一句是？', '["奔流到海不复回","欲穷千里目","更上一层楼","唯见长江天际流"]'::jsonb, '奔流到海不复回', 10),
(3, 'international', 'choice', 'author', '《茅屋为秋风所破歌》的作者是谁？', '["杜甫","李白","白居易","王维"]'::jsonb, '杜甫', 10),
(3, 'international', 'choice', 'content', '安得广厦千万间，大庇天下寒士俱欢颜"的作者是谁？', '["杜甫","李白","白居易","苏轼"]'::jsonb, '杜甫', 10),
(3, 'international', 'match', 'title_author', '请将诗作与作者连线', '{"left":["将进酒","茅屋为秋风所破歌","琵琶行"],"right":["李白","杜甫","白居易"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(3, 'international', 'match', 'poet_style', '请将诗人与其流派连线', '{"left":["李白","杜甫","白居易","苏轼"],"right":["浪漫主义","现实主义","新乐府","豪放派"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(3, 'international', 'match', 'phrase_meaning', '请将诗句中的词语与其释义连线', '{"left":["五花马","千金裘","呼儿将出换美酒"],"right":["名贵马","珍贵皮衣","换酒喝"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(3, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：君不见黄河之水天上来', '{"characters":["君","不","见","黄","河","之","水","天","上","来"],"candidates":["jūn","bù","jiàn","huáng","hé","zhī","shuǐ","tiān","shàng","lái","bái","dì"]}'::jsonb, '["jūn","bù","jiàn","huáng","hé","zhī","shuǐ","tiān","shàng","lái"]', 10),
(3, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：天生我材必有用', '{"characters":["天","生","我","材","必","有","用"],"candidates":["tiān","shēng","wǒ","cái","bì","yǒu","yòng","qiān","jīn"]}'::jsonb, '["tiān","shēng","wǒ","cái","bì","yǒu","yòng"]', 10),
(3, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：大庇天下寒士俱欢颜', '{"characters":["大","庇","天","下","寒","士","俱","欢","颜"],"candidates":["dà","bì","tiān","xià","hán","shì","jù","huān","yán","guǎng","shà"]}'::jsonb, '["dà","bì","tiān","xià","hán","shì","jù","huān","yán"]', 10),
(3, 'international', 'translation', 'translation', '请将"人生得意须尽欢"翻译成英文', '{"lines":["人生得意须尽欢"],"keywords":["life","happy","must","enjoy","fully"]}'::jsonb, '["life","happy","must","enjoy","fully"]', 10),
(3, 'international', 'translation', 'translation', '请将"天生我材必有用"翻译成英文', '{"lines":["天生我材必有用"],"keywords":["born","talent","must","useful"]}'::jsonb, '["born","talent","must","useful"]', 10);
