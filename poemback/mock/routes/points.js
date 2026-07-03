const express = require('express');
const router = express.Router();

const pointLogs = [
  { id: 1, points: 10, sourceType: 'game', sourceId: 1, description: '答题奖励', createdAt: new Date().toISOString() },
  { id: 2, points: -5, sourceType: 'exchange', sourceId: 1, description: '兑换消耗', createdAt: new Date().toISOString() },
];

router.get('/balance', (req, res) => {
  res.json({ code: 200, message: 'success', data: 100, timestamp: Date.now() });
});

router.get('/logs', (req, res) => {
  const { page, size } = req.query;
  const start = ((page || 1) - 1) * (size || 10);
  const end = start + (size || 10);
  res.json({
    code: 200, message: 'success',
    data: { list: pointLogs.slice(start, end), total: pointLogs.length, page: parseInt(page) || 1, size: parseInt(size) || 10, pages: Math.ceil(pointLogs.length / (size || 10)) },
    timestamp: Date.now()
  });
});

module.exports = router;
