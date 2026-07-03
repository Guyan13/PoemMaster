const express = require('express');
const router = express.Router();

const contests = [
  { id: 1, name: '2024春季诗词大会', season: '2024春', stage: 'registration', description: '年度诗词盛典', registrationStart: '2024-03-01T00:00:00Z', registrationEnd: '2024-03-31T23:59:59Z', contestStart: '2024-04-01T00:00:00Z', contestEnd: '2024-04-30T23:59:59Z', maxParticipants: 10000, entryFeePoints: 0 },
];

const registrations = [];

const questions = [
  { id: 1, contestId: 1, stage: 'preliminary', questionType: 'choice', content: '"春眠不觉晓"的作者是谁？', options: '李白,杜甫,孟浩然,王维', answer: '孟浩然', score: 10, timeLimitSeconds: 30 },
  { id: 2, contestId: 1, stage: 'preliminary', questionType: 'fill_blank', content: '床前明月光，____。', options: '', answer: '疑是地上霜', score: 10, timeLimitSeconds: 30 },
];

const answers = [];

// GET /api/v1/contests
router.get('/', (req, res) => {
  const { stage } = req.query;
  let list = contests;
  if (stage) list = list.filter(c => c.stage === stage);
  res.json({ code: 200, message: 'success', data: list.map(c => ({ ...c, isRegistered: registrations.some(r => r.contestId === c.id && r.userId === 1) })), timestamp: Date.now() });
});

// GET /api/v1/contests/:contestId
router.get('/:contestId', (req, res) => {
  const contest = contests.find(c => c.id === parseInt(req.params.contestId));
  if (!contest) return res.status(404).json({ code: 404, message: '赛事不存在', data: null, timestamp: Date.now() });
  res.json({ code: 200, message: 'success', data: { ...contest, isRegistered: registrations.some(r => r.contestId === contest.id && r.userId === 1) }, timestamp: Date.now() });
});

// POST /api/v1/contests/:contestId/register
router.post('/:contestId/register', (req, res) => {
  const contestId = parseInt(req.params.contestId);
  const contest = contests.find(c => c.id === contestId);
  if (!contest) return res.status(404).json({ code: 404, message: '赛事不存在', data: null, timestamp: Date.now() });
  registrations.push({ contestId, userId: 1, status: 'registered', score: 0 });
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/contests/:contestId/questions
router.get('/:contestId/questions', (req, res) => {
  const contestId = parseInt(req.params.contestId);
  const list = questions.filter(q => q.contestId === contestId);
  res.json({ code: 200, message: 'success', data: list.map(q => ({ questionId: q.id, questionType: q.questionType, content: q.content, options: q.options ? q.options.split(',') : [], timeLimitSeconds: q.timeLimitSeconds })), timestamp: Date.now() });
});

// POST /api/v1/contests/:contestId/questions/:questionId/answer
router.post('/:contestId/questions/:questionId/answer', (req, res) => {
  const question = questions.find(q => q.id === parseInt(req.params.questionId));
  if (!question) return res.status(404).json({ code: 404, message: '题目不存在', data: null, timestamp: Date.now() });
  const isCorrect = req.body.answer === question.answer;
  answers.push({ contestId: parseInt(req.params.contestId), userId: 1, questionId: question.id, answer: req.body.answer, isCorrect, score: isCorrect ? question.score : 0 });
  if (isCorrect) {
    const reg = registrations.find(r => r.contestId === parseInt(req.params.contestId) && r.userId === 1);
    if (reg) reg.score += question.score;
  }
  res.json({ code: 200, message: 'success', data: isCorrect, timestamp: Date.now() });
});

// GET /api/v1/contests/:contestId/ranking
router.get('/:contestId/ranking', (req, res) => {
  const contestId = parseInt(req.params.contestId);
  const ranking = registrations
    .filter(r => r.contestId === contestId)
    .sort((a, b) => b.score - a.score)
    .map((r, i) => ({ userId: r.userId, nickname: '参赛者' + r.userId, score: r.score, correctCount: answers.filter(a => a.contestId === contestId && a.userId === r.userId && a.isCorrect).length, totalTimeMs: 0, rank: i + 1 }));
  res.json({ code: 200, message: 'success', data: ranking, timestamp: Date.now() });
});

module.exports = router;
