const express = require('express');
const router = express.Router();
const store = require('../store');

const users = [
  { id: 1, username: 'poet001', nickname: '诗词小达人', phone: '13800138000', avatarUrl: '', gender: 1, birthday: '2000-01-01', level: 3, levelType: 'professional', totalPoints: 1280, createdAt: '2024-01-15T08:00:00Z' }
];

// GET /api/v1/users/me
router.get('/me', (req, res) => {
  res.json({ code: 200, message: 'success', data: users[0], timestamp: Date.now() });
});

// PUT /api/v1/users/me
router.put('/me', (req, res) => {
  Object.assign(users[0], req.body);
  res.json({ code: 200, message: 'success', data: users[0], timestamp: Date.now() });
});

// GET /api/v1/users/:userId
router.get('/:userId', (req, res) => {
  const user = users.find(u => u.id === parseInt(req.params.userId));
  if (!user) return res.status(404).json({ code: 404, message: '用户不存在', data: null, timestamp: Date.now() });
  res.json({ code: 200, message: 'success', data: user, timestamp: Date.now() });
});

// POST /api/v1/users/:userId/follow
router.post('/:userId/follow', (req, res) => {
  const followingId = parseInt(req.params.userId);
  const follow = { id: store.nextFollowId++, followerId: 1, followingId, createdAt: new Date().toISOString() };
  store.follows.push(follow);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// DELETE /api/v1/users/:userId/follow
router.delete('/:userId/follow', (req, res) => {
  const followingId = parseInt(req.params.userId);
  const idx = store.follows.findIndex(f => f.followerId === 1 && f.followingId === followingId);
  if (idx > -1) store.follows.splice(idx, 1);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/users/me/followers
router.get('/me/followers', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 10;
  const list = store.follows
    .filter(f => f.followingId === 1)
    .map(f => ({
      userId: f.followerId,
      nickname: '粉丝用户' + f.followerId,
      avatarUrl: '',
      level: 1,
      followedAt: f.createdAt
    }));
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

// GET /api/v1/users/me/following
router.get('/me/following', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 10;
  const list = store.follows
    .filter(f => f.followerId === 1)
    .map(f => ({
      userId: f.followingId,
      nickname: '关注用户' + f.followingId,
      avatarUrl: '',
      level: 2,
      followedAt: f.createdAt
    }));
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

// GET /api/v1/users/me/favorites
router.get('/me/favorites', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 10;
  const targetType = req.query.targetType;
  let list = store.favorites.filter(f => f.userId === 1);
  if (targetType) {
    list = list.filter(f => f.targetType === targetType);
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

// POST /api/v1/users/me/identity-verify
router.post('/me/identity-verify', (req, res) => {
  const { realName, idCard, phone } = req.body;
  if (!realName || !idCard || !phone) {
    return res.status(400).json({ code: 400, message: '参数不完整', data: null, timestamp: Date.now() });
  }
  store.identityVerify = {
    id: 1,
    userId: 1,
    realName,
    idCard: idCard.substring(0, 3) + '************' + idCard.substring(idCard.length - 4),
    phone,
    status: 'pending',
    verifiedAt: null,
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString()
  };
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/users/me/identity-verify/status
router.get('/me/identity-verify/status', (req, res) => {
  if (!store.identityVerify) {
    return res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
  }
  res.json({ code: 200, message: 'success', data: store.identityVerify, timestamp: Date.now() });
});

module.exports = router;
