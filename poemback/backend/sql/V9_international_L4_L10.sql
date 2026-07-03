-- ============================================================
-- V9 留学生版过级题库种子数据（international L4-L10）
-- L4-L6: 唐诗山水 → 唐诗人生 → 唐诗情感
-- L7-L8: 宋词入门 → 宋词名家
-- L9-L10: 唐宋对比 → 综合进阶
-- ============================================================

-- ==================== L4 唐诗山水 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(4, 'international', 'choice', 'author', '王维在唐代被誉为什么？', '["诗佛","诗仙","诗圣","诗鬼"]'::jsonb, '诗佛', 10),
(4, 'international', 'choice', 'content', '空山不见人，但闻人语响"出自哪首诗？', '["鹿柴","山居秋暝","鸟鸣涧","竹里馆"]'::jsonb, '鹿柴', 10),
(4, 'international', 'choice', 'content', '明月松间照，清泉石上流"描绘了怎样的画面？', '["月夜山水","清晨日出","黄昏落日","雨后天空"]'::jsonb, '月夜山水', 10),
(4, 'international', 'match', 'title_author', '请将诗作与作者连线', '{"left":["鹿柴","山居秋暝","过故人庄","登鹳雀楼"],"right":["王维","王维","孟浩然","王之涣"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(4, 'international', 'match', 'poet_style', '请将诗人与其风格连线', '{"left":["王维","孟浩然","陶渊明","李白"],"right":["山水田园","山水田园","隐逸自然","浪漫豪放"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(4, 'international', 'match', 'phrase_meaning', '请将诗句与其含义连线', '{"left":["空山不见人","返景入深林","悠然见南山"],"right":["山中寂静无人","夕阳照进森林","悠闲望见南山"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(4, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：空山不见人但闻人语响', '{"characters":["空","山","不","见","人","但","闻","人","语","响"],"candidates":["kōng","shān","bù","jiàn","rén","dàn","wén","yǔ","xiǎng","huán","zài"]}'::jsonb, '["kōng","shān","bù","jiàn","rén","dàn","wén","rén","yǔ","xiǎng"]', 10),
(4, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：采菊东篱下悠然见南山', '{"characters":["采","菊","东","篱","下","悠","然","见","南","山"],"candidates":["cǎi","jú","dōng","lí","xià","yōu","rán","jiàn","nán","shān","lái","bù"]}'::jsonb, '["cǎi","jú","dōng","lí","xià","yōu","rán","jiàn","nán","shān"]', 10),
(4, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：春眠不觉晓处处闻啼鸟', '{"characters":["春","眠","不","觉","晓","处","处","闻","啼","鸟"],"candidates":["chūn","mián","bù","jué","xiǎo","chù","wén","tí","niǎo","cháng","rì"]}'::jsonb, '["chūn","mián","bù","jué","xiǎo","chù","chù","wén","tí","niǎo"]', 10),
(4, 'international', 'translation', 'translation', '请将"空山不见人，但闻人语响"翻译成英文', '{"lines":["空山不见人","但闻人语响"],"keywords":["empty","mountain","person","hear","voice","echo"]}'::jsonb, '["empty","mountain","hear","voice"]', 10),
(4, 'international', 'translation', 'translation', '请将"采菊东篱下，悠然见南山"翻译成英文', '{"lines":["采菊东篱下","悠然见南山"],"keywords":["chrysanthemum","east","fence","see","south","mountain","leisurely"]}'::jsonb, '["chrysanthemum","fence","mountain","leisurely"]', 10);

-- ==================== L5 唐诗人生 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(5, 'international', 'choice', 'author', '《琵琶行》描写的是谁的故事？', '["琵琶女","杨贵妃","王昭君","李清照"]'::jsonb, '琵琶女', 10),
(5, 'international', 'choice', 'content', '同是天涯沦落人，相逢何必曾相识"表达了什么情感？', '["漂泊共鸣","爱国情怀","思乡之情","友情深厚"]'::jsonb, '漂泊共鸣', 10),
(5, 'international', 'choice', 'content', '白居易的诗风以什么著称？', '["通俗易懂","华丽典雅","雄浑豪放","含蓄婉约"]'::jsonb, '通俗易懂', 10),
(5, 'international', 'match', 'title_theme', '请将诗作与其主题连线', '{"left":["琵琶行","长恨歌","卖炭翁","赋得古原草送别"],"right":["人生际遇","爱情悲剧","民生疾苦","送别友谊"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(5, 'international', 'match', 'phrase_meaning', '请将诗句中的词语与其释义连线', '{"left":["沦落","天涯","曾","相识"],"right":["失意漂泊","天边远方","曾经","认识"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(5, 'international', 'match', 'poet_work', '请将诗人与其代表作连线', '{"left":["白居易","杜甫","刘禹锡","柳宗元"],"right":["琵琶行","登高","乌衣巷","江雪"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(5, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：同是天涯沦落人', '{"characters":["同","是","天","涯","沦","落","人"],"candidates":["tóng","shì","tiān","yá","lún","luò","rén","hé","cèng"]}'::jsonb, '["tóng","shì","tiān","yá","lún","luò","rén"]', 10),
(5, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：相逢何必曾相识', '{"characters":["相","逢","何","必","曾","相","识"],"candidates":["xiāng","féng","hé","bì","céng","shí","bú","huì"]}'::jsonb, '["xiāng","féng","hé","bì","céng","xiāng","shí"]', 10),
(5, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：千山鸟飞绝万径人踪灭', '{"characters":["千","山","鸟","飞","绝","万","径","人","踪","灭"],"candidates":["qiān","shān","niǎo","fēi","jué","wàn","jìng","rén","zōng","miè","lái","qù"]}'::jsonb, '["qiān","shān","niǎo","fēi","jué","wàn","jìng","rén","zōng","miè"]', 10),
(5, 'international', 'translation', 'translation', '请将"同是天涯沦落人，相逢何必曾相识"翻译成英文', '{"lines":["同是天涯沦落人","相逢何必曾相识"],"keywords":["both","far","end","earth","fallen","meet","know","before"]}'::jsonb, '["far","earth","fallen","meet","know"]', 10),
(5, 'international', 'translation', 'translation', '请将"野火烧不尽，春风吹又生"翻译成英文', '{"lines":["野火烧不尽","春风吹又生"],"keywords":["wildfire","burn","finish","spring","wind","blow","grow","again"]}'::jsonb, '["wildfire","burn","spring","wind","grow","again"]', 10);

-- ==================== L6 唐诗情感 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(6, 'international', 'choice', 'content', '相见时难别亦难，东风无力百花残"表达的是什么情感？', '["离别相思","欢聚喜悦","壮志豪情","人生无常"]'::jsonb, '离别相思', 10),
(6, 'international', 'choice', 'poet', '被称为"小李杜"的是哪两位诗人？', '["李商隐和杜牧","李白和杜甫","李清照和杜牧","李贺和杜甫"]'::jsonb, '李商隐和杜牧', 10),
(6, 'international', 'choice', 'content', '春蚕到死丝方尽，蜡炬成灰泪始干"中的"丝"谐音什么字？', '["思","诗","斯","私"]'::jsonb, '思', 10),
(6, 'international', 'match', 'title_author', '请将诗作与作者连线', '{"left":["无题","山行","泊秦淮","夜雨寄北"],"right":["李商隐","杜牧","杜牧","李商隐"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(6, 'international', 'match', 'phrase_meaning', '请将诗句中的词语与其释义连线', '{"left":["东风","百花残","丝方尽","泪始干"],"right":["春风","百花凋谢","丝（思）吐尽","蜡烛燃尽"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(6, 'international', 'match', 'poet_dynasty', '请将诗人与其朝代连线', '{"left":["李商隐","杜牧","王维","孟浩然"],"right":["唐","唐","唐","唐"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(6, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：相见时难别亦难', '{"characters":["相","见","时","难","别","亦","难"],"candidates":["xiāng","jiàn","shí","nán","bié","yì","sī","xiàn","shān"]}'::jsonb, '["xiāng","jiàn","shí","nán","bié","yì","nán"]', 10),
(6, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：春蚕到死丝方尽', '{"characters":["春","蚕","到","死","丝","方","尽"],"candidates":["chūn","cán","dào","sǐ","sī","fāng","jìn","xiāng","zhī"]}'::jsonb, '["chūn","cán","dào","sǐ","sī","fāng","jìn"]', 10),
(6, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：何当共剪西窗烛', '{"characters":["何","当","共","剪","西","窗","烛"],"candidates":["hé","dāng","gòng","jiǎn","xī","chuāng","zhú","dōng","huā"]}'::jsonb, '["hé","dāng","gòng","jiǎn","xī","chuāng","zhú"]', 10),
(6, 'international', 'translation', 'translation', '请将"春蚕到死丝方尽，蜡炬成灰泪始干"翻译成英文', '{"lines":["春蚕到死丝方尽","蜡炬成灰泪始干"],"keywords":["silkworm","die","silk","end","candle","ash","tears","dry"]}'::jsonb, '["silkworm","silk","candle","tears"]', 10),
(6, 'international', 'translation', 'translation', '请将"停车坐爱枫林晚，霜叶红于二月花"翻译成英文', '{"lines":["停车坐爱枫林晚","霜叶红于二月花"],"keywords":["stop","maple","evening","frost","red","flower"]}'::jsonb, '["maple","frost","red","flower"]', 10);

-- ==================== L7 宋词入门 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(7, 'international', 'choice', 'author', '苏轼的词风属于什么流派？', '["豪放派","婉约派","花间派","格律派"]'::jsonb, '豪放派', 10),
(7, 'international', 'choice', 'content', '但愿人长久，千里共婵娟"中的婵娟指的是什么？', '["月亮","美人","家乡","花朵"]'::jsonb, '月亮', 10),
(7, 'international', 'choice', 'author', '《声声慢》的作者是谁？', '["李清照","苏轼","柳永","辛弃疾"]'::jsonb, '李清照', 10),
(7, 'international', 'match', 'title_author', '请将词作与作者连线', '{"left":["水调歌头","声声慢","雨霖铃","念奴娇"],"right":["苏轼","李清照","柳永","苏轼"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(7, 'international', 'match', 'style_poet', '请将词风与代表词人连线', '{"left":["豪放","婉约","慢词","爱国词"],"right":["苏轼","李清照","柳永","辛弃疾"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(7, 'international', 'match', 'phrase_meaning', '请将词句与其含义连线', '{"left":["人有悲欢离合","月有阴晴圆缺","此事古难全"],"right":["人生有悲有欢","月亮有圆有缺","自古难以两全"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(7, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：明月几时有把酒问青天', '{"characters":["明","月","几","时","有","把","酒","问","青","天"],"candidates":["míng","yuè","jǐ","shí","yǒu","bǎ","jiǔ","wèn","qīng","tiān","huā","lái"]}'::jsonb, '["míng","yuè","jǐ","shí","yǒu","bǎ","jiǔ","wèn","qīng","tiān"]', 10),
(7, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：但愿人长久千里共婵娟', '{"characters":["但","愿","人","长","久","千","里","共","婵","娟"],"candidates":["dàn","yuàn","rén","cháng","jiǔ","qiān","lǐ","gòng","chán","juān","gū","xiǎng"]}'::jsonb, '["dàn","yuàn","rén","cháng","jiǔ","qiān","lǐ","gòng","chán","juān"]', 10),
(7, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：大江东去浪淘尽千古风流人物', '{"characters":["大","江","东","去","浪","淘","尽","千","古","风","流","人","物"],"candidates":["dà","jiāng","dōng","qù","làng","táo","jìn","qiān","gǔ","fēng","liú","rén","wù","xī","hǎi"]}'::jsonb, '["dà","jiāng","dōng","qù","làng","táo","jìn","qiān","gǔ","fēng","liú","rén","wù"]', 10),
(7, 'international', 'translation', 'translation', '请将"明月几时有，把酒问青天"翻译成英文', '{"lines":["明月几时有","把酒问青天"],"keywords":["bright","moon","exist","wine","ask","sky"]}'::jsonb, '["bright","moon","wine","sky"]', 10),
(7, 'international', 'translation', 'translation', '请将"但愿人长久，千里共婵娟"翻译成英文', '{"lines":["但愿人长久","千里共婵娟"],"keywords":["wish","people","live","long","thousand","miles","share","moon"]}'::jsonb, '["wish","live","long","share","moon"]', 10);

-- ==================== L8 宋词名家 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(8, 'international', 'choice', 'author', '《满江红》的作者是谁？', '["岳飞","辛弃疾","陆游","文天祥"]'::jsonb, '岳飞', 10),
(8, 'international', 'choice', 'content', '醉里挑灯看剑，梦回吹角连营"的作者是谁？', '["辛弃疾","陆游","岳飞","苏轼"]'::jsonb, '辛弃疾', 10),
(8, 'international', 'choice', 'content', '零落成泥碾作尘，只有香如故"描写的是什么花？', '["梅花","菊花","兰花","荷花"]'::jsonb, '梅花', 10),
(8, 'international', 'match', 'title_author', '请将诗/词作与作者连线', '{"left":["满江红","永遇乐","卜算子","天净沙"],"right":["岳飞","辛弃疾","陆游","马致远"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(8, 'international', 'match', 'poet_era', '请将诗人与其时代连线', '{"left":["苏轼","辛弃疾","陆游","岳飞"],"right":["北宋","南宋","南宋","南宋"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(8, 'international', 'match', 'style_poet', '请将词人与其词风连线', '{"left":["辛弃疾","陆游","岳飞","李清照"],"right":["悲愤豪放","爱国深情","慷慨激昂","婉约凄美"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(8, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：醉里挑灯看剑', '{"characters":["醉","里","挑","灯","看","剑"],"candidates":["zuì","lǐ","tiǎo","dēng","kàn","jiàn","jǐng","míng"]}'::jsonb, '["zuì","lǐ","tiǎo","dēng","kàn","jiàn"]', 10),
(8, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：莫等闲白了少年头', '{"characters":["莫","等","闲","白","了","少","年","头"],"candidates":["mò","děng","xián","bái","le","shào","nián","tóu","kōng","bēi"]}'::jsonb, '["mò","děng","xián","bái","le","shào","nián","tóu"]', 10),
(8, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：众里寻他千百度', '{"characters":["众","里","寻","他","千","百","度"],"candidates":["zhòng","lǐ","xún","tā","qiān","bǎi","dù","dēng","huǒ"]}'::jsonb, '["zhòng","lǐ","xún","tā","qiān","bǎi","dù"]', 10),
(8, 'international', 'translation', 'translation', '请将"莫等闲，白了少年头，空悲切"翻译成英文', '{"lines":["莫等闲","白了少年头","空悲切"],"keywords":["wait","idle","young","head","white","empty","sorrow"]}'::jsonb, '["wait","young","white","sorrow"]', 10),
(8, 'international', 'translation', 'translation', '请将"零落成泥碾作尘，只有香如故"翻译成英文', '{"lines":["零落成泥碾作尘","只有香如故"],"keywords":["fall","dust","ground","only","fragrance","remain"]}'::jsonb, '["fall","dust","fragrance","remain"]', 10);

-- ==================== L9 唐宋对比 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(9, 'international', 'choice', 'dynasty', '唐诗和宋词在文学史上分别代表了什么？', '["不同时代的最高文学成就","同一时代的不同文体","散文和韵文的区别","官方文学和民间文学"]'::jsonb, '不同时代的最高文学成就', 10),
(9, 'international', 'choice', 'content', '人生自古谁无死，留取丹心照汗青"的作者是谁？', '["文天祥","陆游","岳飞","辛弃疾"]'::jsonb, '文天祥', 10),
(9, 'international', 'choice', 'author', '马致远以哪种文体最为著名？', '["散曲","词","诗","赋"]'::jsonb, '散曲', 10),
(9, 'international', 'match', 'dynasty_genre', '请将朝代与其代表文体连线', '{"left":["唐","宋","元","明"],"right":["诗","词","曲","小说"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(9, 'international', 'match', 'poet_dynasty', '请将诗人与其朝代连线', '{"left":["文天祥","关汉卿","于谦","纳兰性德"],"right":["南宋","元","明","清"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(9, 'international', 'match', 'phrase_style', '请将名句与其风格连线', '{"left":["人生自古谁无死","枯藤老树昏鸦","落红不是无情物"],"right":["慷慨就义","羁旅愁思","奉献精神"]}'::jsonb, '{"0":"0","1":"1","2":"2"}', 10),
(9, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：人生自古谁无死', '{"characters":["人","生","自","古","谁","无","死"],"candidates":["rén","shēng","zì","gǔ","shuí","wú","sǐ","dān","xīn"]}'::jsonb, '["rén","shēng","zì","gǔ","shuí","wú","sǐ"]', 10),
(9, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：枯藤老树昏鸦', '{"characters":["枯","藤","老","树","昏","鸦"],"candidates":["kū","téng","lǎo","shù","hūn","yā","xiǎo","qiáo"]}'::jsonb, '["kū","téng","lǎo","shù","hūn","yā"]', 10),
(9, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：留取丹心照汗青', '{"characters":["留","取","丹","心","照","汗","青"],"candidates":["liú","qǔ","dān","xīn","zhào","hàn","qīng","rén","shēng"]}'::jsonb, '["liú","qǔ","dān","xīn","zhào","hàn","qīng"]', 10),
(9, 'international', 'translation', 'translation', '请将"人生自古谁无死，留取丹心照汗青"翻译成英文', '{"lines":["人生自古谁无死","留取丹心照汗青"],"keywords":["life","since","ancient","die","leave","loyalty","history"]}'::jsonb, '["life","die","loyalty","history"]', 10),
(9, 'international', 'translation', 'translation', '请将"枯藤老树昏鸦，小桥流水人家"翻译成英文', '{"lines":["枯藤老树昏鸦","小桥流水人家"],"keywords":["withered","vine","old","tree","crow","bridge","water","home"]}'::jsonb, '["vine","tree","crow","bridge","water","home"]', 10);

-- ==================== L10 综合进阶 ====================
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(10, 'international', 'choice', 'literature', '中国古代最早的诗歌总集是什么？', '["诗经","楚辞","乐府诗集","古诗十九首"]'::jsonb, '诗经', 10),
(10, 'international', 'choice', 'poet', '下列哪位诗人不属于唐宋八大家？', '["李白","苏轼","欧阳修","王安石"]'::jsonb, '李白', 10),
(10, 'international', 'choice', 'content', '落红不是无情物，化作春泥更护花"蕴含了什么思想？', '["奉献与传承","感伤与离别","爱国与牺牲","自由与洒脱"]'::jsonb, '奉献与传承', 10),
(10, 'international', 'match', 'author_masterpiece', '请将作者与其代表作连线', '{"left":["诗经","屈原","李白","苏轼"],"right":["关雎","离骚","蜀道难","赤壁赋"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(10, 'international', 'match', 'genre_period', '请将文学体裁与其兴盛时代连线', '{"left":["唐诗","宋词","元曲","明清小说"],"right":["唐","宋","元","明清"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(10, 'international', 'match', 'poet_title', '请将诗人与其后世称号连线', '{"left":["屈原","李白","杜甫","苏轼"],"right":["诗魂","诗仙","诗圣","词圣"]}'::jsonb, '{"0":"0","1":"1","2":"2","3":"3"}', 10),
(10, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：关关雎鸠在河之洲', '{"characters":["关","关","雎","鸠","在","河","之","洲"],"candidates":["guān","jū","jiū","zài","hé","zhī","zhōu","yǎo","tiǎo"]}'::jsonb, '["guān","guān","jū","jiū","zài","hé","zhī","zhōu"]', 10),
(10, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：落红不是无情物', '{"characters":["落","红","不","是","无","情","物"],"candidates":["luò","hóng","bù","shì","wú","qíng","wù","huà","chūn"]}'::jsonb, '["luò","hóng","bù","shì","wú","qíng","wù"]', 10),
(10, 'international', 'pinyin', 'pinyin', '请为以下汉字标注拼音：窈窕淑女君子好逑', '{"characters":["窈","窕","淑","女","君","子","好","逑"],"candidates":["yǎo","tiǎo","shū","nǚ","jūn","zǐ","hǎo","qiú","guān","jiū"]}'::jsonb, '["yǎo","tiǎo","shū","nǚ","jūn","zǐ","hǎo","qiú"]', 10),
(10, 'international', 'translation', 'translation', '请将"落红不是无情物，化作春泥更护花"翻译成英文', '{"lines":["落红不是无情物","化作春泥更护花"],"keywords":["fallen","red","heartless","become","spring","mud","protect","flower"]}'::jsonb, '["fallen","spring","mud","protect","flower"]', 10),
(10, 'international', 'translation', 'translation', '请概括中国古典诗词从唐诗到宋词的发展变化，用英文写一段简要说明（50词以上）。', '{"lines":["请概括中国古典诗词从唐诗到宋词的发展变化","用英文写一段简要说明（50词以上）"],"keywords":["Tang","Song","poetry","ci","lyric","romantic","realistic","graceful","bold"]}'::jsonb, '["Tang","Song","poetry","ci","lyric","bold"]', 10);
