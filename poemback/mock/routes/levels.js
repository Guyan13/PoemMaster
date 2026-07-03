const express = require('express');
const router = express.Router();

const questions = [
  // professional L1-L3
  { id: 1, level: 1, levelType: 'professional', questionType: 'fill_blank', category: 'tang', content: '床前明月光，____。', answer: '疑是地上霜', score: 10 },
  { id: 2, level: 1, levelType: 'professional', questionType: 'recite', category: 'tang', content: '请默写《静夜思》全诗。', answer: '床前明月光疑是地上霜举头望明月低头思故乡', score: 10 },
  { id: 3, level: 1, levelType: 'professional', questionType: 'appreciation', category: 'tang', content: '赏析《静夜思》的意境与情感。', answer: '["意境","比喻","思乡","孤独","月光"]', score: 10 },
  { id: 4, level: 2, levelType: 'professional', questionType: 'fill_blank', category: 'song', content: '大江东去，浪淘尽，____。', answer: '千古风流人物', score: 10 },
  { id: 5, level: 2, levelType: 'professional', questionType: 'recite', category: 'song', content: '请默写苏轼《念奴娇·赤壁怀古》上阕。', answer: '大江东去浪淘尽千古风流人物故垒西边人道是三国周郎赤壁乱石穿空惊涛拍岸卷起千堆雪江山如画一时多少豪杰', score: 10 },
  { id: 6, level: 3, levelType: 'professional', questionType: 'creation', category: 'tang', content: '以“秋夜”为主题创作一首五言绝句。', answer: '任意', score: 10 },
  // professional L4-L10（占位，用于验证上限扩展）
  { id: 7, level: 4, levelType: 'professional', questionType: 'fill_blank', category: 'tang', content: 'professional L4 填空题。', answer: '答案', score: 10 },
  { id: 8, level: 5, levelType: 'professional', questionType: 'appreciation', category: 'song', content: 'professional L5 赏析题。', answer: '["意境","情感"]', score: 10 },
  { id: 9, level: 10, levelType: 'professional', questionType: 'creation', category: 'tang', content: 'professional L10 创作题。', answer: '任意', score: 10 },
  // international L1-L3
  { id: 101, level: 1, levelType: 'international', questionType: 'choice', category: 'tang', content: '"春眠不觉晓"的作者是谁？', options: ['李白', '杜甫', '孟浩然', '王维'], answer: '孟浩然', score: 10 },
  { id: 102, level: 1, levelType: 'international', questionType: 'match', category: 'tang', content: '将诗人与称号连线。', options: '{"left":["李白","杜甫"],"right":["诗仙","诗圣"]}', answer: '{"0":"0","1":"1"}', score: 10 },
  { id: 103, level: 1, levelType: 'international', questionType: 'pinyin', category: 'tang', content: '标注拼音：床前明月光。', options: '{"characters":["床","前","明","月","光"]}', answer: '["chuáng","qián","míng","yuè","guāng"]', score: 10 },
  { id: 104, level: 2, levelType: 'international', questionType: 'translation', category: 'tang', content: '翻译：床前明月光，疑是地上霜。', answer: '["moonlight","bed","before","frost","ground"]', score: 10 },
  { id: 105, level: 2, levelType: 'international', questionType: 'choice', category: 'song', content: '"大江东去"的作者是谁？', options: ['李白', '苏轼', '辛弃疾', '陆游'], answer: '苏轼', score: 10 },
  { id: 106, level: 3, levelType: 'international', questionType: 'pinyin', category: 'song', content: '标注拼音：大江东去。', options: '{"characters":["大","江","东","去"]}', answer: '["dà","jiāng","dōng","qù"]', score: 10 },
  // international L4-L10（占位）
  { id: 107, level: 4, levelType: 'international', questionType: 'choice', category: 'tang', content: 'international L4 选择题。', options: ['A','B','C','D'], answer: 'A', score: 10 },
  { id: 108, level: 5, levelType: 'international', questionType: 'translation', category: 'song', content: 'international L5 翻译题。', answer: '["keyword"]', score: 10 },
  { id: 109, level: 10, levelType: 'international', questionType: 'match', category: 'tang', content: 'international L10 连线题。', options: '{"left":["A"],"right":["B"]}', answer: '{"0":"0"}', score: 10 }
];

const exams = [];
let examIdSeq = 1;

const wrongBooks = [];
let wrongBookIdSeq = 1;

const reviewList = [];
let reviewIdSeq = 1;

// GET /api/v1/levels/profile
router.get('/profile', (req, res) => {
  res.json({
    code: 200,
    message: 'success',
    data: {
      currentLevel: 2,
      levelType: 'professional',
      totalExams: 5,
      passedExams: 3,
      nextExamLevel: 2
    },
    timestamp: Date.now()
  });
});

// POST /api/v1/levels/exams/start
router.post('/exams/start', (req, res) => {
  const { level, levelType } = req.body;
  const examQuestions = questions.filter(q => q.level === level && q.levelType === levelType);
  const examId = examIdSeq++;
  exams.push({ id: examId, level, levelType, status: 'in_progress', questions: examQuestions });
  res.json({ code: 200, message: 'success', data: examId, timestamp: Date.now() });
});

// GET /api/v1/levels/exams/:examId/questions
router.get('/exams/:examId/questions', (req, res) => {
  const exam = exams.find(e => e.id === parseInt(req.params.examId));
  if (!exam) return res.status(404).json({ code: 404, message: '考试不存在', data: null, timestamp: Date.now() });
  res.json({ code: 200, message: 'success', data: exam.questions, timestamp: Date.now() });
});

// GET /api/v1/levels/questions/wrong
router.get('/questions/wrong', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 10;
  const list = wrongBooks.filter(w => w.userId === 1);
  const total = list.length;
  const pages = Math.ceil(total / size) || 1;
  const start = (page - 1) * size;
  const end = start + size;
  res.json({
    code: 200, message: 'success',
    data: { list: list.slice(start, end), total, page, size, pages },
    timestamp: Date.now()
  });
});

// DELETE /api/v1/levels/questions/wrong/:wrongBookId
router.delete('/questions/wrong/:wrongBookId', (req, res) => {
  const idx = wrongBooks.findIndex(w => w.id === parseInt(req.params.wrongBookId));
  if (idx > -1) wrongBooks.splice(idx, 1);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/levels/review
router.get('/review', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 10;
  const list = reviewList.filter(r => r.userId === 1);
  const total = list.length;
  const pages = Math.ceil(total / size) || 1;
  const start = (page - 1) * size;
  const end = start + size;
  res.json({
    code: 200, message: 'success',
    data: { list: list.slice(start, end), total, page, size, pages },
    timestamp: Date.now()
  });
});

// POST /api/v1/levels/review/add
router.post('/review/add', (req, res) => {
  const { questionId, note } = req.query;
  reviewList.push({ id: reviewIdSeq++, userId: 1, questionId: parseInt(questionId), note: note || '', createdAt: new Date().toISOString() });
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// POST /api/v1/levels/review/remove
router.post('/review/remove', (req, res) => {
  const reviewId = parseInt(req.query.reviewId);
  const idx = reviewList.findIndex(r => r.id === reviewId);
  if (idx > -1) reviewList.splice(idx, 1);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

module.exports = router;
