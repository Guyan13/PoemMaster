const express = require('express');
const router = express.Router();

const scenicSpots = [
  {
    id: 1,
    name: '黄鹤楼',
    cityName: '武汉',
    location: '武昌区蛇山西坡',
    poetryIds: '[101,102]',
    tasks: '{"type":"recite","content":"背诵《黄鹤楼送孟浩然之广陵》","answer":"故人西辞黄鹤楼烟花三月下扬州孤帆远影碧空尽唯见长江天际流"}',
    claimedStatus: 'ready'
  },
  {
    id: 2,
    name: '岳阳楼',
    cityName: '岳阳',
    location: '岳阳楼区洞庭北路',
    poetryIds: '[103]',
    tasks: '{"type":"fill_blank","content":"先天下之忧而忧，____。","answer":"后天下之乐而乐"}',
    claimedStatus: 'ready'
  },
  {
    id: 3,
    name: '滕王阁',
    cityName: '南昌',
    location: '东湖区仿古街58号',
    poetryIds: '[104]',
    tasks: '{"type":"recite","content":"背诵《滕王阁序》名句","answer":"落霞与孤鹜齐飞秋水共长天一色"}',
    claimedStatus: 'ready'
  }
];

const claims = [];

// GET /api/v1/map/free-tickets
router.get('/', (req, res) => {
  const page = parseInt(req.query.page) || 1;
  const size = parseInt(req.query.size) || 20;
  const cityName = req.query.cityName;
  let list = scenicSpots;
  if (cityName) {
    list = list.filter(s => s.cityName === cityName);
  }
  const total = list.length;
  const pages = Math.ceil(total / size) || 1;
  const start = (page - 1) * size;
  const end = start + size;
  res.json({
    code: 200,
    message: 'success',
    data: { list: list.slice(start, end), total, page, size, pages },
    timestamp: Date.now()
  });
});

// GET /api/v1/map/free-tickets/:spotId
router.get('/:spotId', (req, res) => {
  const spot = scenicSpots.find(s => s.id === parseInt(req.params.spotId));
  if (!spot) {
    return res.status(404).json({ code: 404, message: '景点不存在', data: null, timestamp: Date.now() });
  }
  res.json({ code: 200, message: 'success', data: spot, timestamp: Date.now() });
});

// POST /api/v1/map/free-tickets/:spotId/claim
router.post('/:spotId/claim', (req, res) => {
  const spotId = parseInt(req.params.spotId);
  const spot = scenicSpots.find(s => s.id === spotId);
  if (!spot) {
    return res.status(404).json({ code: 404, message: '景点不存在', data: null, timestamp: Date.now() });
  }
  const userId = 1; // mock 用户
  const existing = claims.find(c => c.userId === userId && c.spotId === spotId);
  if (existing) {
    return res.status(400).json({ code: 400, message: '已领取过该景点免票', data: null, timestamp: Date.now() });
  }
  claims.push({ userId, spotId, status: 'claimed', claimedAt: new Date().toISOString() });
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

module.exports = router;
