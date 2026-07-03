const express = require('express');
const router = express.Router();
const store = require('../store');

const users = require('../data/users.json');

const posts = [
  { id: 1, userId: 1, username: 'poet001', nickname: '诗词小达人', title: '今日诗作', content: '春风又绿江南岸，明月何时照我还。', mediaUrls: '', status: 'submitted', reviewCount: 0, rejectedAt: null, reviewRemark: '', createdAt: '2024-06-01T10:00:00Z' },
  { id: 2, userId: 1, username: 'poet001', nickname: '诗词小达人', title: '秋夜思', content: '银烛秋光冷画屏，轻罗小扇扑流萤。', mediaUrls: '', status: 'approved', reviewCount: 0, rejectedAt: null, reviewRemark: '', createdAt: '2024-06-02T11:00:00Z' },
  { id: 3, userId: 1, username: 'poet001', nickname: '诗词小达人', title: '被驳回的帖子', content: '测试内容', mediaUrls: '', status: 'rejected', reviewCount: 1, rejectedAt: '2024-06-03T12:00:00Z', reviewRemark: '内容不符合规范', createdAt: '2024-06-03T09:00:00Z' }
];

const questions = [
  { id: 1, level: 1, levelType: 'professional', questionType: 'fill_blank', category: 'tang', content: '床前明月光，____。', options: '', answer: '疑是地上霜', score: 10, createdAt: '2024-01-10T08:00:00Z' },
  { id: 2, level: 1, levelType: 'professional', questionType: 'choice', category: 'tang', content: '"春眠不觉晓"的作者是谁？', options: 'A.李白,B.杜甫,C.孟浩然,D.王维', answer: 'C', score: 10, createdAt: '2024-01-11T08:00:00Z' },
  { id: 3, level: 2, levelType: 'professional', questionType: 'recite', category: 'song', content: '请默写《水调歌头·明月几时有》开头两句。', options: '', answer: '明月几时有，把酒问青天', score: 10, createdAt: '2024-01-12T08:00:00Z' },
  { id: 4, level: 2, levelType: 'professional', questionType: 'appreciation', category: 'tang', content: '请赏析"大漠孤烟直，长河落日圆"的意境。', options: '', answer: '["壮阔","孤寂","边塞","对比","线条美"]', score: 10, createdAt: '2024-01-13T08:00:00Z' },
  { id: 5, level: 3, levelType: 'professional', questionType: 'creation', category: 'creation', content: '请以"春雨"为主题创作一首七言绝句。', options: '', answer: '任意', score: 10, createdAt: '2024-01-14T08:00:00Z' }
];

let nextQuestionId = 6;

// ================== 用户管理 ==================

// GET /api/v1/admin/users
router.get('/users', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 20;
  const keyword = (req.query.keyword || '').toLowerCase();
  const status = req.query.status !== undefined ? parseInt(req.query.status) : null;

  let list = users.map(u => ({
    id: u.id,
    username: u.username,
    nickname: u.nickname,
    avatarUrl: u.avatarUrl,
    phone: u.phone,
    email: u.email || '',
    gender: u.gender,
    status: u.status,
    professionalLevel: u.level,
    internationalLevel: 1,
    totalPoints: u.totalPoints,
    createdAt: u.createdAt
  }));

  if (keyword) {
    list = list.filter(u => (u.username && u.username.toLowerCase().includes(keyword))
      || (u.nickname && u.nickname.toLowerCase().includes(keyword))
      || (u.phone && u.phone.includes(keyword)));
  }
  if (status !== null) {
    list = list.filter(u => u.status === status);
  }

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

// PUT /api/v1/admin/users/:userId/status
router.put('/users/:userId/status', (req, res) => {
  const userId = parseInt(req.params.userId);
  const status = parseInt(req.query.status);
  const user = users.find(u => u.id === userId);
  if (!user) {
    return res.status(404).json({ code: 404, message: '用户不存在', data: null, timestamp: Date.now() });
  }
  user.status = status;
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/admin/users/:userId
router.get('/users/:userId', (req, res) => {
  const userId = parseInt(req.params.userId);
  const user = users.find(u => u.id === userId);
  if (!user) {
    return res.status(404).json({ code: 404, message: '用户不存在', data: null, timestamp: Date.now() });
  }
  res.json({
    code: 200, message: 'success',
    data: {
      id: user.id,
      username: user.username,
      nickname: user.nickname,
      avatarUrl: user.avatarUrl,
      phone: user.phone,
      email: user.email || '',
      gender: user.gender,
      status: user.status,
      professionalLevel: user.level,
      internationalLevel: 1,
      totalPoints: user.totalPoints,
      createdAt: user.createdAt
    },
    timestamp: Date.now()
  });
});

// ================== 内容审核 ==================

// GET /api/v1/admin/posts
router.get('/posts', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 20;
  const status = req.query.status;

  let list = [...posts];
  if (status) {
    list = list.filter(p => p.status === status);
  }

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

// PUT /api/v1/admin/posts/:postId/review
router.put('/posts/:postId/review', (req, res) => {
  const postId = parseInt(req.params.postId);
  const action = req.query.action;
  const remark = req.query.remark || '';
  const post = posts.find(p => p.id === postId);
  if (!post) {
    return res.status(404).json({ code: 404, message: '帖子不存在', data: null, timestamp: Date.now() });
  }
  if (action === 'approve') {
    post.status = 'approved';
    post.reviewRemark = remark;
  } else if (action === 'reject') {
    post.status = 'rejected';
    post.reviewRemark = remark;
    post.rejectedAt = new Date().toISOString();
    post.reviewCount = (post.reviewCount || 0) + 1;
  } else {
    return res.status(400).json({ code: 400, message: '审核操作无效', data: null, timestamp: Date.now() });
  }
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// ================== 题库管理 ==================

// GET /api/v1/admin/questions
router.get('/questions', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 20;
  const level = req.query.level !== undefined ? parseInt(req.query.level) : null;
  const levelType = req.query.levelType;
  const questionType = req.query.questionType;

  let list = [...questions];
  if (level !== null) {
    list = list.filter(q => q.level === level);
  }
  if (levelType) {
    list = list.filter(q => q.levelType === levelType);
  }
  if (questionType) {
    list = list.filter(q => q.questionType === questionType);
  }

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

// GET /api/v1/admin/questions/:id
router.get('/questions/:id', (req, res) => {
  const id = parseInt(req.params.id);
  const q = questions.find(item => item.id === id);
  if (!q) {
    return res.status(404).json({ code: 404, message: '题目不存在', data: null, timestamp: Date.now() });
  }
  res.json({ code: 200, message: 'success', data: q, timestamp: Date.now() });
});

// POST /api/v1/admin/questions
router.post('/questions', (req, res) => {
  const dto = req.body;
  const q = {
    id: nextQuestionId++,
    level: dto.level,
    levelType: dto.levelType,
    questionType: dto.questionType,
    category: dto.category || '',
    content: dto.content,
    options: dto.options || '',
    answer: dto.answer,
    score: dto.score || 10,
    createdAt: new Date().toISOString()
  };
  questions.push(q);
  res.json({ code: 200, message: 'success', data: { id: q.id }, timestamp: Date.now() });
});

// PUT /api/v1/admin/questions/:id
router.put('/questions/:id', (req, res) => {
  const id = parseInt(req.params.id);
  const q = questions.find(item => item.id === id);
  if (!q) {
    return res.status(404).json({ code: 404, message: '题目不存在', data: null, timestamp: Date.now() });
  }
  const dto = req.body;
  Object.assign(q, dto);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// DELETE /api/v1/admin/questions/:id
router.delete('/questions/:id', (req, res) => {
  const id = parseInt(req.params.id);
  const idx = questions.findIndex(item => item.id === id);
  if (idx === -1) {
    return res.status(404).json({ code: 404, message: '题目不存在', data: null, timestamp: Date.now() });
  }
  questions.splice(idx, 1);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

module.exports = router;
