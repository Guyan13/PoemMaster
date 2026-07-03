const express = require('express');
const router = express.Router();

const feedbacks = [];
let feedbackIdSeq = 1;

router.post('/', (req, res) => {
  const { content } = req.query;
  const fb = { id: feedbackIdSeq++, content, status: 'submitted', reply: null, createdAt: new Date().toISOString() };
  feedbacks.push(fb);
  res.json({ code: 200, message: 'success', data: fb, timestamp: Date.now() });
});

router.get('/', (req, res) => {
  const { page, size } = req.query;
  const start = ((page || 1) - 1) * (size || 10);
  const end = start + (size || 10);
  res.json({
    code: 200, message: 'success',
    data: { list: feedbacks.slice(start, end), total: feedbacks.length, page: parseInt(page) || 1, size: parseInt(size) || 10, pages: Math.ceil(feedbacks.length / (size || 10)) },
    timestamp: Date.now()
  });
});

module.exports = router;
