const express = require('express');
const router = express.Router();

const cities = [
  { id: 1, cityName: '杭州', cityCode: '330100', latitude: 30.2741, longitude: 120.1551, poetryId: 1, description: '苏轼《饮湖上初晴后雨》', unlockRadiusMeters: 5000 },
  { id: 2, cityName: '西安', cityCode: '610100', latitude: 34.3416, longitude: 108.9398, poetryId: 2, description: '李白《送友人入蜀》', unlockRadiusMeters: 5000 },
  { id: 3, cityName: '苏州', cityCode: '320500', latitude: 31.2989, longitude: 120.5853, poetryId: 3, description: '张继《枫桥夜泊》', unlockRadiusMeters: 5000 },
];

const occupations = [];

// GET /api/v1/map/cities
router.get('/cities', (req, res) => {
  res.json({ code: 200, message: 'success', data: cities.map(c => ({ ...c, isUnlocked: false })), timestamp: Date.now() });
});

// GET /api/v1/map/cities/:cityId
router.get('/cities/:cityId', (req, res) => {
  const city = cities.find(c => c.id === parseInt(req.params.cityId));
  if (!city) return res.status(404).json({ code: 404, message: '城市不存在', data: null, timestamp: Date.now() });
  res.json({ code: 200, message: 'success', data: { ...city, isUnlocked: false }, timestamp: Date.now() });
});

// POST /api/v1/map/cities/:cityId/unlock
router.post('/cities/:cityId/unlock', (req, res) => {
  const cityId = parseInt(req.params.cityId);
  const city = cities.find(c => c.id === cityId);
  if (!city) return res.status(404).json({ code: 404, message: '城市不存在', data: null, timestamp: Date.now() });
  occupations.push({ cityPoetryId: cityId, userId: 1, occupiedAt: new Date().toISOString(), pointsEarned: 10 });
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/map/rankings
router.get('/rankings', (req, res) => {
  const ranking = [
    { userId: 1, nickname: '诗词小达人', occupiedCount: 2, totalPoints: 20 },
    { userId: 2, nickname: '李白再世', occupiedCount: 1, totalPoints: 10 },
  ];
  res.json({ code: 200, message: 'success', data: { list: ranking, total: 2, page: 1, size: 10, pages: 1 }, timestamp: Date.now() });
});

const teams = [];
let teamIdSeq = 1;

// GET /api/v1/map/teams
router.get('/teams', (req, res) => {
  res.json({ code: 200, message: 'success', data: { list: teams, total: teams.length, page: 1, size: 10, pages: 1 }, timestamp: Date.now() });
});

// POST /api/v1/map/teams
router.post('/teams', (req, res) => {
  const { name } = req.query;
  const team = { id: teamIdSeq++, name, inviteCode: 'T' + Math.random().toString(36).substr(2, 7).toUpperCase(), leaderId: 1, maxMembers: 5, totalPoints: 0, createdAt: new Date().toISOString() };
  teams.push(team);
  res.json({ code: 200, message: 'success', data: team, timestamp: Date.now() });
});

// POST /api/v1/map/teams/:teamId/join
router.post('/teams/:teamId/join', (req, res) => {
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// POST /api/v1/map/teams/leave
router.post('/teams/leave', (req, res) => {
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// GET /api/v1/map/teams/my
router.get('/teams/my', (req, res) => {
  const team = teams.find(t => t.leaderId === 1);
  res.json({ code: 200, message: 'success', data: team || null, timestamp: Date.now() });
});

module.exports = router;
