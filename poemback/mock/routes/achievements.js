const express = require('express');
const router = express.Router();

const achievements = [
  { id: 1, code: 'FIRST_POST', name: '初出茅庐', description: '发布第一条帖子', category: 'social', iconUrl: '', conditionDesc: '发布1条帖子', points: 10 },
  { id: 2, code: 'STREAK_7', name: '持之以恒', description: '连续打卡7天', category: 'learning', iconUrl: '', conditionDesc: '连续7天学习', points: 20 },
  { id: 3, code: 'LEVEL_PASS', name: '初露锋芒', description: '通过任意等级考试', category: 'learning', iconUrl: '', conditionDesc: '通过L1考试', points: 30 },
  { id: 4, code: 'POPULAR', name: '万众瞩目', description: '获得100个赞', category: 'social', iconUrl: '', conditionDesc: '累计获赞100', points: 50 }
];

const userAchievements = [
  { id: 1, userId: 1, achievementId: 1, grantedAt: new Date().toISOString() }
];

// GET /api/v1/users/me/achievements
router.get('/achievements', (req, res) => {
  const list = achievements.map(ach => {
    const ua = userAchievements.find(u => u.userId === 1 && u.achievementId === ach.id);
    return {
      ...ach,
      obtained: !!ua,
      grantedAt: ua ? ua.grantedAt : null
    };
  });
  res.json({ code: 200, message: 'success', data: list, timestamp: Date.now() });
});

// GET /api/v1/users/me/achievements/summary
router.get('/achievements/summary', (req, res) => {
  const obtained = userAchievements.filter(u => u.userId === 1);
  const totalPoints = obtained.reduce((sum, u) => {
    const ach = achievements.find(a => a.id === u.achievementId);
    return sum + (ach ? ach.points : 0);
  }, 0);
  const latestUa = obtained.sort((a, b) => new Date(b.grantedAt) - new Date(a.grantedAt))[0];
  const latestAch = latestUa ? achievements.find(a => a.id === latestUa.achievementId) : null;
  const latest = latestAch ? { ...latestAch, obtained: true, grantedAt: latestUa.grantedAt } : null;

  res.json({
    code: 200, message: 'success',
    data: { total: achievements.length, obtained: obtained.length, totalPoints, latest },
    timestamp: Date.now()
  });
});

module.exports = router;
