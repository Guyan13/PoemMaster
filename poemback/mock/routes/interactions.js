const express = require('express');
const router = express.Router();

const posts = [];
let postIdSeq = 1;

const comments = [];
let commentIdSeq = 1;

const likes = [];

// GET /api/v1/interactions/posts
router.get('/posts', (req, res) => {
  const { sortBy, page, size } = req.query;
  let list = posts.filter(p => p.status === 'approved');
  if (sortBy === 'hot') {
    list.sort((a, b) => (b.likeCount + b.commentCount) - (a.likeCount + a.commentCount));
  } else {
    list.sort((a, b) => new Date(b.createdAt) - new Date(a.createdAt));
  }
  const start = ((page || 1) - 1) * (size || 10);
  const end = start + (size || 10);
  res.json({
    code: 200, message: 'success',
    data: { list: list.slice(start, end), total: list.length, page: parseInt(page) || 1, size: parseInt(size) || 10, pages: Math.ceil(list.length / (size || 10)) },
    timestamp: Date.now()
  });
});

// GET /api/v1/interactions/posts/:postId
router.get('/posts/:postId', (req, res) => {
  const post = posts.find(p => p.id === parseInt(req.params.postId));
  if (!post) return res.status(404).json({ code: 404, message: '帖子不存在', data: null, timestamp: Date.now() });
  post.viewCount++;
  res.json({ code: 200, message: 'success', data: post, timestamp: Date.now() });
});

// POST /api/v1/interactions/posts
router.post('/posts', (req, res) => {
  const { postType, title, content, tags, mediaUrls } = req.body;
  const post = { id: postIdSeq++, postType, title, content, tags, mediaUrls, viewCount: 0, likeCount: 0, commentCount: 0, status: 'approved', createdAt: new Date().toISOString() };
  posts.push(post);
  res.json({ code: 200, message: 'success', data: post, timestamp: Date.now() });
});

// DELETE /api/v1/interactions/posts/:postId
router.delete('/posts/:postId', (req, res) => {
  const idx = posts.findIndex(p => p.id === parseInt(req.params.postId));
  if (idx === -1) return res.status(404).json({ code: 404, message: '帖子不存在', data: null, timestamp: Date.now() });
  posts.splice(idx, 1);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/interactions/posts/:postId/comments
router.get('/posts/:postId/comments', (req, res) => {
  const list = comments.filter(c => c.postId === parseInt(req.params.postId));
  res.json({ code: 200, message: 'success', data: { list, total: list.length, page: 1, size: 10, pages: 1 }, timestamp: Date.now() });
});

// POST /api/v1/interactions/posts/:postId/comments
router.post('/posts/:postId/comments', (req, res) => {
  const { content } = req.body;
  const comment = { id: commentIdSeq++, postId: parseInt(req.params.postId), content, likeCount: 0, createdAt: new Date().toISOString() };
  comments.push(comment);
  const post = posts.find(p => p.id === parseInt(req.params.postId));
  if (post) post.commentCount++;
  res.json({ code: 200, message: 'success', data: comment, timestamp: Date.now() });
});

// POST /api/v1/interactions/posts/:postId/likes
router.post('/posts/:postId/likes', (req, res) => {
  const postId = parseInt(req.params.postId);
  const post = posts.find(p => p.id === postId);
  if (post) post.likeCount++;
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// DELETE /api/v1/interactions/posts/:postId/likes
router.delete('/posts/:postId/likes', (req, res) => {
  const postId = parseInt(req.params.postId);
  const post = posts.find(p => p.id === postId);
  if (post && post.likeCount > 0) post.likeCount--;
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

const reposts = [];
let repostIdSeq = 1;

const reports = [];
let reportIdSeq = 1;

const notifications = [];
let notifIdSeq = 1;

// GET /api/v1/interactions/notifications
router.get('/notifications', (req, res) => {
  const list = notifications.slice().reverse();
  res.json({ code: 200, message: 'success', data: { list, total: list.length, page: 1, size: 10, pages: 1 }, timestamp: Date.now() });
});

// PUT /api/v1/interactions/notifications/:id/read
router.put('/notifications/:id/read', (req, res) => {
  const n = notifications.find(x => x.id === parseInt(req.params.id));
  if (n) n.isRead = true;
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// PUT /api/v1/interactions/notifications/read-all
router.put('/notifications/read-all', (req, res) => {
  notifications.forEach(n => n.isRead = true);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/interactions/notifications/unread-count
router.get('/notifications/unread-count', (req, res) => {
  const count = notifications.filter(n => !n.isRead).length;
  res.json({ code: 200, message: 'success', data: count, timestamp: Date.now() });
});

// ---------- Reposts ----------

// POST /api/v1/interactions/reposts
router.post('/reposts', (req, res) => {
  const { originalPostId, comment } = req.body;
  const repost = { id: repostIdSeq++, originalPostId, userId: 1, comment, createdAt: new Date().toISOString() };
  reposts.push(repost);
  const post = posts.find(p => p.id === originalPostId);
  if (post) post.shares = (post.shares || 0) + 1;
  res.json({ code: 200, message: 'success', data: repost, timestamp: Date.now() });
});

// DELETE /api/v1/interactions/reposts/:repostId
router.delete('/reposts/:repostId', (req, res) => {
  const idx = reposts.findIndex(r => r.id === parseInt(req.params.repostId));
  if (idx > -1) {
    const repost = reposts[idx];
    const post = posts.find(p => p.id === repost.originalPostId);
    if (post && post.shares > 0) post.shares--;
    reposts.splice(idx, 1);
  }
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/interactions/reposts/posts/:postId
router.get('/reposts/posts/:postId', (req, res) => {
  const postId = parseInt(req.params.postId);
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 10;
  const list = reposts.filter(r => r.originalPostId === postId);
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

// GET /api/v1/interactions/reposts/me
router.get('/reposts/me', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 10;
  const list = reposts.filter(r => r.userId === 1);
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

// ---------- Reports ----------

// POST /api/v1/interactions/posts/:postId/report
router.post('/posts/:postId/report', (req, res) => {
  const targetId = parseInt(req.params.postId);
  const { reasonType, description } = req.body;
  const report = {
    id: reportIdSeq++,
    reporterId: 1,
    targetType: 'post',
    targetId,
    reasonType,
    description,
    status: 'pending',
    handlerId: null,
    result: null,
    createdAt: new Date().toISOString(),
    resolvedAt: null
  };
  reports.push(report);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// POST /api/v1/interactions/posts/:postId/comments/:commentId/report
router.post('/posts/:postId/comments/:commentId/report', (req, res) => {
  const targetId = parseInt(req.params.commentId);
  const { reasonType, description } = req.body;
  const report = {
    id: reportIdSeq++,
    reporterId: 1,
    targetType: 'comment',
    targetId,
    reasonType,
    description,
    status: 'pending',
    handlerId: null,
    result: null,
    createdAt: new Date().toISOString(),
    resolvedAt: null
  };
  reports.push(report);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

module.exports = router;
