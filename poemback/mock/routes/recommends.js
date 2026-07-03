const express = require('express');
const router = express.Router();

const recommends = [
  {
    id: 1,
    poetryId: 101,
    recommendType: 'solar_term',
    recommendDate: '2026-06-10',
    title: '夏至推荐',
    description: '今日夏至，推荐一首唐诗',
    coverUrl: 'https://example.com/cover1.jpg',
    sortOrder: 1
  },
  {
    id: 2,
    poetryId: 102,
    recommendType: 'history_today',
    recommendDate: '2026-06-10',
    title: '历史上的今天',
    description: '1284年前的今天，李白写下了...',
    coverUrl: 'https://example.com/cover2.jpg',
    sortOrder: 2
  },
  {
    id: 3,
    poetryId: 103,
    recommendType: 'hot',
    recommendDate: '2026-06-10',
    title: '本周热门',
    description: '用户最喜爱的五首宋词',
    coverUrl: 'https://example.com/cover3.jpg',
    sortOrder: 3
  }
];

// GET /api/v1/recommends/daily
router.get('/daily', (req, res) => {
  const date = req.query.date || new Date().toISOString().split('T')[0];
  const list = recommends.filter(r => r.recommendDate === date);
  res.json({ code: 200, message: 'success', data: list, timestamp: Date.now() });
});

module.exports = router;
