const express = require('express');
const router = express.Router();

// 模拟用户内存存储
const users = [];
let userIdSeq = 1;

// POST /api/v1/auth/register
router.post('/register', (req, res) => {
  const { username, password, nickname, phone } = req.body;
  if (users.find(u => u.username === username)) {
    return res.status(409).json({ code: 1002, message: '用户名已存在', data: null, timestamp: Date.now() });
  }
  const user = {
    id: userIdSeq++,
    username,
    nickname: nickname || username,
    phone,
    avatarUrl: '',
    level: 1,
    totalPoints: 0
  };
  users.push({ ...user, password });
  res.json({
    code: 200,
    message: 'success',
    data: {
      accessToken: 'mock_token_' + user.id,
      refreshToken: 'mock_refresh_' + user.id,
      expiresIn: 86400,
      user
    },
    timestamp: Date.now()
  });
});

// POST /api/v1/auth/login
router.post('/login', (req, res) => {
  const { username, password } = req.body;
  const found = users.find(u => u.username === username && u.password === password);
  if (!found) {
    return res.status(401).json({ code: 401, message: '用户名或密码错误', data: null, timestamp: Date.now() });
  }
  const user = { ...found };
  delete user.password;
  res.json({
    code: 200,
    message: 'success',
    data: {
      accessToken: 'mock_token_' + user.id,
      refreshToken: 'mock_refresh_' + user.id,
      expiresIn: 86400,
      user
    },
    timestamp: Date.now()
  });
});

// POST /api/v1/auth/refresh
router.post('/refresh', (req, res) => {
  res.json({
    code: 200,
    message: 'success',
    data: {
      accessToken: 'mock_new_token',
      refreshToken: 'mock_new_refresh',
      expiresIn: 86400
    },
    timestamp: Date.now()
  });
});

// POST /api/v1/auth/logout
router.post('/logout', (req, res) => {
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

module.exports = router;
