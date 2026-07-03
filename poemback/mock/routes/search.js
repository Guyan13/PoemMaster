const express = require('express');
const router = express.Router();

const searchHistory = [];

router.get('/', (req, res) => {
  const { keyword, type } = req.query;
  const result = {
    poetryList: [{ id: 1, title: '春望', author: '杜甫', content: '国破山河在...' }],
    userList: [{ id: 1, username: 'poet001', nickname: '诗词小达人' }],
    postList: [{ id: 1, title: '读诗有感', content: '今天读了...' }]
  };
  if (keyword) searchHistory.push({ keyword, searchType: type || 'all', createdAt: new Date().toISOString() });
  res.json({ code: 200, message: 'success', data: result, timestamp: Date.now() });
});

router.get('/suggest', (req, res) => {
  res.json({ code: 200, message: 'success', data: ['春望', '杜甫', '春晓'], timestamp: Date.now() });
});

router.get('/history', (req, res) => {
  res.json({ code: 200, message: 'success', data: searchHistory.slice().reverse(), timestamp: Date.now() });
});

router.delete('/history', (req, res) => {
  searchHistory.length = 0;
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

module.exports = router;
