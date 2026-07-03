-- International L1-L3 题库种子（追加，不删除已有数据）
DELETE FROM poemaster_question_bank WHERE level_type='international';

-- ====== International L1 ======
-- choice L1 (5+ needed)
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(1,'international','choice','唐诗','What is the meaning of "床前明月光"?\n"床前明月光"的意思是？','["A.Moonlight before my bed","B.Sunlight on the floor","C.Stars in the sky","D.Lamp on the table"]','A',10),
(1,'international','choice','唐诗','Who wrote "静夜思" (Quiet Night Thoughts)?\n《静夜思》的作者是谁？','["A.Li Bai","B.Du Fu","C.Wang Wei","D.Bai Juyi"]','A',10),
(1,'international','choice','唐诗','Which season is described in "春晓" (Spring Morning)?\n《春晓》描写的是什么季节？','["A.Spring","B.Summer","C.Autumn","D.Winter"]','A',10),
(1,'international','choice','唐诗','"举头望明月" means:\n"举头望明月"的意思是：','["A.I raise my head and look at the bright moon","B.I lower my head and think of home","C.I close my eyes and dream","D.I walk under the moonlight"]','A',10),
(1,'international','choice','唐诗','"低头思故乡" means:\n"低头思故乡"的意思是：','["A.I lower my head and miss my hometown","B.I look down at the ground","C.I bow to the moon","D.I think about my friends"]','A',10),
(1,'international','choice','唐诗','Which poem contains "床前明月光"?\n"床前明月光"出自哪首诗？','["A.静夜思","B.春晓","C.登鹳雀楼","D.悯农"]','A',10),
(1,'international','choice','唐诗','What animal is mentioned in "春晓"?\n《春晓》中提到了什么动物？','["A.Birds","B.Fish","C.Dogs","D.Butterflies"]','A',10);

-- match L1 (3+ needed)
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(1,'international','match','诗人','Match the poet with their famous work.\n将诗人与其名作连线','{"left":["李白","杜甫","孟浩然"],"right":["静夜思","春望","春晓"]}','{"李白":"静夜思","杜甫":"春望","孟浩然":"春晓"}',10),
(1,'international','match','唐诗','Match the poem line with its translation.\n将诗句与翻译连线','{"left":["床前明月光","举头望明月","低头思故乡"],"right":["Moonlight before my bed","Raise head, look at moon","Lower head, miss hometown"]}','{"床前明月光":"Moonlight before my bed","举头望明月":"Raise head, look at moon","低头思故乡":"Lower head, miss hometown"}',10),
(1,'international','match','唐诗','Match the image with the poem.\n将意象与诗句连线','{"left":["明月","飞鸟","风雨"],"right":["举头望明月","处处闻啼鸟","夜来风雨声"]}','{"明月":"举头望明月","飞鸟":"处处闻啼鸟","风雨":"夜来风雨声"}',10),
(1,'international','match','诗人','Match the poet with their nickname.\n将诗人与称号连线','{"left":["李白","杜甫"],"right":["诗仙","诗圣"]}','{"李白":"诗仙","杜甫":"诗圣"}',10);

-- pinyin L1 (2+ needed)
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(1,'international','pinyin','拼音','Choose the correct pinyin for these characters.\n为以下汉字选择正确拼音','{"characters":["床","明","月"],"candidates":["chuáng","míng","yuè","qián","sī"]}','{"床":"chuáng","明":"míng","月":"yuè"}',10),
(1,'international','pinyin','拼音','Choose the correct pinyin.\n选择正确拼音','{"characters":["春","鸟","花"],"candidates":["chūn","niǎo","huā","fēng","yǔ"]}','{"春":"chūn","鸟":"niǎo","花":"huā"}',10),
(1,'international','pinyin','拼音','Choose the correct pinyin for the poem title.\n为诗名选择正确拼音','{"characters":["静","夜","思"],"candidates":["jìng","yè","sī","chūn","xiǎo"]}','{"静":"jìng","夜":"yè","思":"sī"}',10);

-- ====== International L2 ======
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(2,'international','choice','唐诗','"白日依山尽" is from which poem?\n"白日依山尽"出自哪首诗？','["A.登鹳雀楼","B.静夜思","C.春晓","D.江雪"]','A',10),
(2,'international','choice','唐诗','"欲穷千里目" means:\n"欲穷千里目"的意思是：','["A.To see a thousand miles further","B.To climb a tall mountain","C.To look at the ocean","D.To travel far away"]','A',10),
(2,'international','choice','唐诗','Who wrote "登鹳雀楼"?\n《登鹳雀楼》的作者是谁？','["A.王之涣","B.李白","C.杜甫","D.孟浩然"]','A',10),
(2,'international','choice','唐诗','"锄禾日当午" is about:\n"锄禾日当午"描写的是：','["A.Farming at noon","B.Sleeping at night","C.Walking in rain","D.Flying in sky"]','A',10),
(2,'international','choice','唐诗','Which poem teaches us to cherish food?\n哪首诗教导我们珍惜粮食？','["A.悯农","B.静夜思","C.春晓","D.登鹳雀楼"]','A',10),
(2,'international','choice','唐诗','"千山鸟飞绝" describes which season?\n"千山鸟飞绝"描写的是什么季节？','["A.Winter","B.Spring","C.Summer","D.Autumn"]','A',10);

INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(2,'international','match','唐诗','Match the poem with its English name.\n将诗名与英文名连线','{"left":["静夜思","春晓","登鹳雀楼"],"right":["Quiet Night Thoughts","Spring Morning","On the Stork Tower"]}','{"静夜思":"Quiet Night Thoughts","春晓":"Spring Morning","登鹳雀楼":"On the Stork Tower"}',10),
(2,'international','match','唐诗','Match the poet with the poem.\n将诗人与作品连线','{"left":["王之涣","孟浩然","柳宗元"],"right":["登鹳雀楼","春晓","江雪"]}','{"王之涣":"登鹳雀楼","孟浩然":"春晓","柳宗元":"江雪"}',10),
(2,'international','match','唐诗','Match the line with its meaning.\n将诗句与释义连线','{"left":["更上一层楼","谁知盘中餐","万径人踪灭"],"right":["Go up one more floor","Who knows the food on plate","All paths without footprints"]}','{"更上一层楼":"Go up one more floor","谁知盘中餐":"Who knows the food on plate","万径人踪灭":"All paths without footprints"}',10),
(2,'international','match','诗人','Match the poet with their style.\n将诗人与风格连线','{"left":["李白","杜甫","柳宗元"],"right":["Romantic","Realistic","Lonely"]}','{"李白":"Romantic","杜甫":"Realistic","柳宗元":"Lonely"}',10);

INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(2,'international','pinyin','拼音','Choose the correct pinyin.\n选择正确拼音','{"characters":["山","河","海"],"candidates":["shān","hé","hǎi","liú","rù"]}','{"山":"shān","河":"hé","海":"hǎi"}',10),
(2,'international','pinyin','拼音','Pinyin for the poem title.\n诗名拼音','{"characters":["登","鹳","雀","楼"],"candidates":["dēng","guàn","què","lóu","gāo"]}','{"登":"dēng","鹳":"guàn","雀":"què","楼":"lóu"}',10),
(2,'international','pinyin','拼音','Pinyin for nature words.\n自然词汇拼音','{"characters":["风","雨","雪"],"candidates":["fēng","yǔ","xuě","yún","wù"]}','{"风":"fēng","雨":"yǔ","雪":"xuě"}',10),
(2,'international','pinyin','拼音','Pinyin challenge.\n拼音挑战','{"characters":["千","万","百"],"candidates":["qiān","wàn","bǎi","shí","yì"]}','{"千":"qiān","万":"wàn","百":"bǎi"}',10);

-- ====== International L3 ======
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(3,'international','choice','唐诗','"海内存知己" means:\n"海内存知己"的意思是：','["A.A bosom friend afar brings a distant land near","B.Go to the ocean to find friends","C.The sea holds many secrets","D.Travel across the world"]','A',10),
(3,'international','choice','唐诗','Who wrote "送杜少府之任蜀州"?\n"送杜少府之任蜀州"的作者是谁？','["A.王勃","B.李白","C.杜甫","D.王维"]','A',10),
(3,'international','choice','宋词','"但愿人长久" is from which poem?\n"但愿人长久"出自哪首词？','["A.水调歌头","B.静夜思","C.春晓","D.登鹳雀楼"]','A',10),
(3,'international','choice','唐诗','"劝君更尽一杯酒" expresses:\n"劝君更尽一杯酒"表达的是：','["A.Farewell to a friend","B.Celebration of victory","C.Love for nature","D.Anger at injustice"]','A',10),
(3,'international','choice','唐诗','"春风又绿江南岸" uses "绿" to describe:\n"春风又绿江南岸"中"绿"描写的是：','["A.Spring turning the river banks green","B.Green water in the river","C.Green mountains far away","D.Green clothes of people"]','A',10),
(3,'international','choice','唐诗','"但使龙城飞将在" refers to which general?\n"但使龙城飞将在"指的是哪位将军？','["A.Li Guang","B.Yue Fei","C.Guan Yu","D.Zhao Yun"]','A',10),
(3,'international','choice','唐诗','Which dynasty is Wang Wei from?\n王维是哪个朝代的诗人？','["A.Tang Dynasty","B.Song Dynasty","C.Ming Dynasty","D.Qing Dynasty"]','A',10);

INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(3,'international','match','唐诗','Match the poem with its dynasty.\n将诗歌与朝代连线','{"left":["静夜思","水调歌头","泊船瓜洲"],"right":["唐代","宋代","宋代"]}','{"静夜思":"唐代","水调歌头":"宋代","泊船瓜洲":"宋代"}',10),
(3,'international','match','唐诗','Match the poet with their poem line.\n将诗人与诗句连线','{"left":["王勃","王维","王安石"],"right":["海内存知己","劝君更尽一杯酒","春风又绿江南岸"]}','{"王勃":"海内存知己","王维":"劝君更尽一杯酒","王安石":"春风又绿江南岸"}',10),
(3,'international','match','宋词','Match the emotion with the poem.\n将情感与诗词连线','{"left":["思乡","送别","怀古"],"right":["明月何时照我还","劝君更尽一杯酒","大江东去浪淘尽"]}','{"思乡":"明月何时照我还","送别":"劝君更尽一杯酒","怀古":"大江东去浪淘尽"}',10),
(3,'international','match','唐诗','Match the key word with its poem.\n将关键词与诗句连线','{"left":["飞将","知己","春风"],"right":["但使龙城飞将在","海内存知己","春风又绿江南岸"]}','{"飞将":"但使龙城飞将在","知己":"海内存知己","春风":"春风又绿江南岸"}',10);

INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(3,'international','pinyin','拼音','Pinyin for farewell words.\n送别词汇拼音','{"characters":["劝","君","更","尽"],"candidates":["quàn","jūn","gèng","jìn","jiǔ"]}','{"劝":"quàn","君":"jūn","更":"gèng","尽":"jìn"}',10),
(3,'international','pinyin','拼音','Pinyin for advanced characters.\n高级汉字拼音','{"characters":["塞","鹳","阙"],"candidates":["sài","guàn","quē","sāi","què"]}','{"塞":"sài","鹳":"guàn","阙":"quē"}',10),
(3,'international','pinyin','拼音','Pinyin for the title.\n标题拼音','{"characters":["送","杜","少","府"],"candidates":["sòng","dù","shào","fǔ","zhōu"]}','{"送":"sòng","杜":"dù","少":"shào","府":"fǔ"}',10),
(3,'international','pinyin','拼音','Pinyin challenge for L3.\nL3 拼音挑战','{"characters":["赋","滕","序"],"candidates":["fù","téng","xù","gé","wáng"]}','{"赋":"fù","滕":"téng","序":"xù"}',10);
