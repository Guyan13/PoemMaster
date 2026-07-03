const express = require('express');
const router = express.Router();

const plans = [];
let planIdSeq = 1;

const records = [
  { id: 1, module: 'flower_command', title: '飞花令对战', description: '完成3场对战', icon: 'game', createdAt: new Date().toISOString() },
];

router.get('/plans', (req, res) => {
  res.json({ code: 200, message: 'success', data: plans, timestamp: Date.now() });
});

router.post('/plans', (req, res) => {
  const { title, freq } = req.query;
  const plan = { id: planIdSeq++, title, freq: freq || 'daily', done: 0, total: 1, enabled: true, createdAt: new Date().toISOString() };
  plans.push(plan);
  res.json({ code: 200, message: 'success', data: plan, timestamp: Date.now() });
});

router.put('/plans/:planId', (req, res) => {
  const plan = plans.find(p => p.id === parseInt(req.params.planId));
  if (plan) {
    const { title, freq, enabled } = req.query;
    if (title) plan.title = title;
    if (freq) plan.freq = freq;
    if (enabled !== undefined) plan.enabled = enabled === 'true';
  }
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

router.delete('/plans/:planId', (req, res) => {
  const idx = plans.findIndex(p => p.id === parseInt(req.params.planId));
  if (idx > -1) plans.splice(idx, 1);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

router.get('/records', (req, res) => {
  const { page, size } = req.query;
  const start = ((page || 1) - 1) * (size || 10);
  const end = start + (size || 10);
  res.json({
    code: 200, message: 'success',
    data: { list: records.slice(start, end), total: records.length, page: parseInt(page) || 1, size: parseInt(size) || 10, pages: Math.ceil(records.length / (size || 10)) },
    timestamp: Date.now()
  });
});

router.get('/records/stats', (req, res) => {
  const totalDays = new Set(records.map(r => r.createdAt.split('T')[0])).size;
  const moduleCounts = records.reduce((acc, r) => {
    acc[r.module] = (acc[r.module] || 0) + 1;
    return acc;
  }, {});
  res.json({
    code: 200, message: 'success',
    data: { totalDays, currentStreak: 1, totalRecords: records.length, moduleCounts },
    timestamp: Date.now()
  });
});

module.exports = router;
