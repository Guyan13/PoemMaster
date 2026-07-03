const express = require('express');
const router = express.Router();

const banners = [
  {
    id: 1,
    title: '端午诗词大会',
    imageUrl: 'https://example.com/banner1.jpg',
    linkUrl: '/contests/dragon-boat',
    position: 'home',
    sortOrder: 1
  },
  {
    id: 2,
    title: '暑期过级特训营',
    imageUrl: 'https://example.com/banner2.jpg',
    linkUrl: '/levels/summer-camp',
    position: 'home',
    sortOrder: 2
  },
  {
    id: 3,
    title: '个人中心活动',
    imageUrl: 'https://example.com/banner3.jpg',
    linkUrl: '/activity/center',
    position: 'profile',
    sortOrder: 1
  }
];

// GET /api/v1/banners
router.get('/', (req, res) => {
  const position = req.query.position;
  let list = banners.filter(b => b.status !== 0);
  if (position) {
    list = list.filter(b => b.position === position);
  }
  res.json({ code: 200, message: 'success', data: list, timestamp: Date.now() });
});

module.exports = router;
