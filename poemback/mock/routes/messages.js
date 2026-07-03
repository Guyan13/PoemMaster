const express = require('express');
const router = express.Router();

const messages = [];
let msgIdSeq = 1;

router.post('/', (req, res) => {
  const { toUserId, content } = req.body;
  const msg = {
    id: msgIdSeq++,
    fromUserId: 1,
    toUserId: parseInt(toUserId),
    content,
    contentType: 'text',
    isRead: false,
    createdAt: new Date().toISOString()
  };
  messages.push(msg);
  res.json({ code: 200, message: 'success', data: msg, timestamp: Date.now() });
});

router.get('/conversation/:peerUserId', (req, res) => {
  const peerUserId = parseInt(req.params.peerUserId);
  const { page = 1, size = 20 } = req.query;
  const list = messages.filter(m =>
    (m.fromUserId === 1 && m.toUserId === peerUserId) ||
    (m.fromUserId === peerUserId && m.toUserId === 1)
  ).sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));

  const start = (page - 1) * size;
  const end = start + parseInt(size);
  const pageList = list.slice(start, end);

  res.json({
    code: 200, message: 'success',
    data: {
      records: pageList,
      total: list.length,
      page: parseInt(page),
      size: parseInt(size),
      pages: Math.ceil(list.length / parseInt(size))
    },
    timestamp: Date.now()
  });
});

router.get('/conversations', (req, res) => {
  const list = messages
    .filter(m => m.fromUserId === 1 || m.toUserId === 1)
    .sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));

  const seen = new Set();
  const conversations = [];
  for (const m of list) {
    const peerId = m.fromUserId === 1 ? m.toUserId : m.fromUserId;
    if (!seen.has(peerId)) {
      seen.add(peerId);
      conversations.push(m);
    }
  }

  res.json({ code: 200, message: 'success', data: conversations, timestamp: Date.now() });
});

router.post('/:messageId/read', (req, res) => {
  const msg = messages.find(m => m.id === parseInt(req.params.messageId));
  if (msg) msg.isRead = true;
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

router.get('/unread-count', (req, res) => {
  const count = messages.filter(m => m.toUserId === 1 && !m.isRead).length;
  res.json({ code: 200, message: 'success', data: count, timestamp: Date.now() });
});

module.exports = router;
