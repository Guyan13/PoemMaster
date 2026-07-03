-- 专业版进阶题库（可直接开始考试）
-- Professional L1：fill_blank(8) + recite(8) + appreciation(4) = 20题

-- fill_blank L1
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(1,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：床前明__光，疑是地上霜。作者：李白，出处：《静夜思》','["A.月","B.日","C.灯","D.星"]','A',10),
(1,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：举头望__月，低头思故乡。作者：李白，出处：《静夜思》','["A.明","B.圆","C.新","D.残"]','A',10),
(1,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：春眠不觉__，处处闻啼鸟。作者：孟浩然，出处：《春晓》','["A.晓","B.夜","C.晚","D.晨"]','A',10),
(1,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：夜来风__声，花落知多少。作者：孟浩然，出处：《春晓》','["A.雨","B.雪","C.雷","D.云"]','A',10),
(1,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：白日依__尽，黄河入海流。作者：王之涣，出处：《登鹳雀楼》','["A.山","B.水","C.天","D.云"]','A',10),
(1,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：欲穷__里目，更上一层楼。作者：王之涣，出处：《登鹳雀楼》','["A.千","B.万","C.百","D.十"]','A',10),
(1,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：__禾日当午，汗滴禾下土。作者：李绅，出处：《悯农》','["A.锄","B.耕","C.种","D.犁"]','A',10),
(1,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：谁知盘中__，粒粒皆辛苦。作者：李绅，出处：《悯农》','["A.餐","B.食","C.饭","D.粮"]','A',10);

-- recite L1
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, answer, score) VALUES
(1,'professional','recite','唐诗','请默写诗句的下半句：床前明月光（李白《静夜思》）','疑是地上霜',10),
(1,'professional','recite','唐诗','请默写诗句的上半句：（李白《静夜思》）低头思故乡','举头望明月',10),
(1,'professional','recite','唐诗','请默写诗句的下半句：春眠不觉晓（孟浩然《春晓》）','处处闻啼鸟',10),
(1,'professional','recite','唐诗','请默写诗句的下半句：夜来风雨声（孟浩然《春晓》）','花落知多少',10),
(1,'professional','recite','唐诗','请默写诗句的下半句：白日依山尽（王之涣《登鹳雀楼》）','黄河入海流',10),
(1,'professional','recite','唐诗','请默写诗句的下半句：锄禾日当午（李绅《悯农》）','汗滴禾下土',10),
(1,'professional','recite','唐诗','请默写诗句的下半句：离离原上草（白居易《赋得古原草送别》）','一岁一枯荣',10),
(1,'professional','recite','唐诗','请默写诗句的上半句：（李白《望庐山瀑布》）疑是银河落九天','飞流直下三千尺',10);

-- appreciation L1
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(1,'professional','appreciation','唐诗','赏析诗句：床前明月光，疑是地上霜（李白《静夜思》）\n问题：这两句诗运用了什么修辞手法？','["A.比喻","B.拟人","C.夸张","D.对偶"]','A',10),
(1,'professional','appreciation','唐诗','赏析诗句：飞流直下三千尺，疑是银河落九天（李白《望庐山瀑布》）\n问题：此句主要运用了什么修辞手法？','["A.夸张","B.拟人","C.对比","D.借代"]','A',10),
(1,'professional','appreciation','唐诗','赏析诗句：春眠不觉晓，处处闻啼鸟（孟浩然《春晓》）\n问题：这首诗表达的情感基调是什么？','["A.闲适愉悦","B.悲愤抑郁","C.慷慨激昂","D.孤独寂寞"]','A',10),
(1,'professional','appreciation','唐诗','赏析诗句：谁知盘中餐，粒粒皆辛苦（李绅《悯农》）\n问题：诗人借此句表达的核心思想是什么？','["A.珍惜粮食","B.赞美劳动","C.讽刺权贵","D.感叹人生"]','A',10);

-- ====== Professional L2 ======
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(2,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：远上寒__石径斜，白云生处有人家。作者：杜牧，出处：《山行》','["A.山","B.水","C.林","D.峰"]','A',10),
(2,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：停车坐爱__林晚，霜叶红于二月花。作者：杜牧，出处：《山行》','["A.枫","B.松","C.竹","D.梅"]','A',10),
(2,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：两个黄鹂鸣__柳，一行白鹭上青天。作者：杜甫，出处：《绝句》','["A.翠","B.绿","C.碧","D.垂"]','A',10),
(2,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：窗含西岭千__雪，门泊东吴万里船。作者：杜甫，出处：《绝句》','["A.秋","B.冬","C.春","D.夏"]','A',10),
(2,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：独在异乡为异__，每逢佳节倍思亲。作者：王维，出处：《九月九日忆山东兄弟》','["A.客","B.人","C.地","D.处"]','A',10),
(2,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：遥知兄弟登高处，遍插__萸少一人。作者：王维，出处：《九月九日忆山东兄弟》','["A.茱","B.菊","C.艾","D.兰"]','A',10),
(2,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：千山鸟飞__，万径人踪灭。作者：柳宗元，出处：《江雪》','["A.绝","B.尽","C.散","D.去"]','A',10),
(2,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：孤舟蓑笠翁，独__寒江雪。作者：柳宗元，出处：《江雪》','["A.钓","B.看","C.望","D.守"]','A',10);

INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, answer, score) VALUES
(2,'professional','recite','唐诗','请默写诗句的下半句：远上寒山石径斜（杜牧《山行》）','白云生处有人家',10),
(2,'professional','recite','唐诗','请默写诗句的下半句：两个黄鹂鸣翠柳（杜甫《绝句》）','一行白鹭上青天',10),
(2,'professional','recite','唐诗','请默写诗句的上半句：（杜甫《绝句》）门泊东吴万里船','窗含西岭千秋雪',10),
(2,'professional','recite','唐诗','请默写诗句的下半句：独在异乡为异客（王维《九月九日忆山东兄弟》）','每逢佳节倍思亲',10),
(2,'professional','recite','唐诗','请默写诗句的下半句：千山鸟飞绝（柳宗元《江雪》）','万径人踪灭',10),
(2,'professional','recite','唐诗','请默写诗句的下半句：好雨知时节（杜甫《春夜喜雨》）','当春乃发生',10),
(2,'professional','recite','唐诗','请默写诗句的上半句：（杜甫《春望》）恨别鸟惊心','感时花溅泪',10),
(2,'professional','recite','唐诗','请默写诗句的下半句：月落乌啼霜满天（张继《枫桥夜泊》）','江枫渔火对愁眠',10);

INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(2,'professional','appreciation','唐诗','赏析诗句：停车坐爱枫林晚，霜叶红于二月花（杜牧《山行》）\n问题：诗人通过此句表达了对什么的热爱？','["A.秋天景色","B.春花盛景","C.山间清泉","D.田园生活"]','A',10),
(2,'professional','appreciation','唐诗','赏析诗句：独在异乡为异客，每逢佳节倍思亲（王维《九月九日忆山东兄弟》）\n问题：此句主要表达了什么情感？','["A.思乡之情","B.爱国之情","C.友情之深","D.失意之悲"]','A',10),
(2,'professional','appreciation','唐诗','赏析诗句：孤舟蓑笠翁，独钓寒江雪（柳宗元《江雪》）\n问题：这首诗营造了怎样的意境？','["A.孤寂清冷","B.热闹欢快","C.雄浑壮阔","D.明丽清新"]','A',10),
(2,'professional','appreciation','唐诗','赏析诗句：感时花溅泪，恨别鸟惊心（杜甫《春望》）\n问题：诗人运用了什么手法来表达情感？','["A.移情于景","B.直抒胸臆","C.借古讽今","D.象征隐喻"]','A',10);

-- ====== Professional L3 ======
INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(3,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：海内__知己，天涯若比邻。作者：王勃，出处：《送杜少府之任蜀州》','["A.存","B.有","C.为","D.遇"]','A',10),
(3,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：落霞与孤__齐飞，秋水共长天一色。作者：王勃，出处：《滕王阁序》','["A.鹜","B.雁","C.鹰","D.鹤"]','A',10),
(3,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：忽如一__春风来，千树万树梨花开。作者：岑参，出处：《白雪歌送武判官归京》','["A.夜","B.阵","C.日","D.朝"]','A',10),
(3,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：醉卧沙场君莫__，古来征战几人回。作者：王翰，出处：《凉州词》','["A.笑","B.问","C.泣","D.叹"]','A',10),
(3,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：劝君更__一杯酒，西出阳关无故人。作者：王维，出处：《送元二使安西》','["A.尽","B.饮","C.添","D.斟"]','A',10),
(3,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：忽如一夜春风来，千树万树__花开。作者：岑参，出处：《白雪歌送武判官归京》','["A.梨","B.桃","C.梅","D.杏"]','A',10),
(3,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：但使龙城飞将在，不教__马度阴山。作者：王昌龄，出处：《出塞》','["A.胡","B.战","C.铁","D.敌"]','A',10),
(3,'professional','fill_blank','唐诗','请填写诗句中的空缺。诗句：春风又__江南岸，明月何时照我还。作者：王安石，出处：《泊船瓜洲》','["A.绿","B.到","C.过","D.拂"]','A',10);

INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, answer, score) VALUES
(3,'professional','recite','唐诗','请默写诗句的下半句：海内存知己（王勃《送杜少府之任蜀州》）','天涯若比邻',10),
(3,'professional','recite','唐诗','请默写诗句的下半句：落霞与孤鹜齐飞（王勃《滕王阁序》）','秋水共长天一色',10),
(3,'professional','recite','唐诗','请默写诗句的下半句：忽如一夜春风来（岑参《白雪歌送武判官归京》）','千树万树梨花开',10),
(3,'professional','recite','唐诗','请默写诗句的下半句：醉卧沙场君莫笑（王翰《凉州词》）','古来征战几人回',10),
(3,'professional','recite','唐诗','请默写诗句的上半句：（王维《送元二使安西》）西出阳关无故人','劝君更尽一杯酒',10),
(3,'professional','recite','唐诗','请默写诗句的下半句：但使龙城飞将在（王昌龄《出塞》）','不教胡马度阴山',10),
(3,'professional','recite','唐诗','请默写诗句的下半句：春风又绿江南岸（王安石《泊船瓜洲》）','明月何时照我还',10),
(3,'professional','recite','唐诗','请默写诗句的下半句：欲把西湖比西子（苏轼《饮湖上初晴后雨》）','淡妆浓抹总相宜',10);

INSERT INTO poemaster_question_bank (level, level_type, question_type, category, content, options, answer, score) VALUES
(3,'professional','appreciation','唐诗','赏析诗句：海内存知己，天涯若比邻（王勃《送杜少府之任蜀州》）\n问题：此句表达了怎样的情怀？','["A.豁达乐观的离别之情","B.悲伤沉痛的离别之情","C.无奈惆怅的感伤","D.激愤慷慨的壮志"]','A',10),
(3,'professional','appreciation','唐诗','赏析诗句：忽如一夜春风来，千树万树梨花开（岑参《白雪歌送武判官归京》）\n问题：此句运用了什么修辞手法描写雪景？','["A.比喻","B.拟人","C.对仗","D.排比"]','A',10),
(3,'professional','appreciation','唐诗','赏析诗句：醉卧沙场君莫笑，古来征战几人回（王翰《凉州词》）\n问题：此句反映了怎样的战争观？','["A.悲壮豪放","B.厌战反战","C.乐观骄傲","D.麻木冷漠"]','A',10),
(3,'professional','appreciation','唐诗','赏析诗句：春风又绿江南岸（王安石《泊船瓜洲》）\n问题："绿"字在此句中起到了什么作用？','["A.形容词活用为动词，生动描绘春回大地","B.仅作为颜色词使用","C.表示江河的碧绿","D.暗喻离别的忧伤"]','A',10);
