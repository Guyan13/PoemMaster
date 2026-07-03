const express = require('express');
const router = express.Router();

router.get('/overview', (req, res) => {
  res.json({
    code: 200,
    message: 'success',
    data: {
      demo: true,
      userInfo: {
        id: 0,
        username: 'demo_user',
        nickname: '诗词小达人',
        avatarUrl: '',
        gender: 0,
        birthday: null,
        level: 1,
        levelType: 'professional',
        totalPoints: 120
      },
      learningPlans: [
        { id: 1, title: '每日背诵《春晓》', progress: 60, total: 100, status: 'in_progress' },
        { id: 2, title: '学习唐诗三百首', progress: 15, total: 300, status: 'in_progress' },
        { id: 3, title: '完成初级过级考试', progress: 0, total: 1, status: 'pending' }
      ],
      achievements: [
        { id: 1, name: '初出茅庐', description: '完成首次登录', iconUrl: '', achievedAt: '2026-06-01T10:00:00' },
        { id: 2, name: '诗词小达人', description: '累计背诵10首诗', iconUrl: '', achievedAt: '2026-06-02T14:30:00' },
        { id: 3, name: '过级新秀', description: '通过专业一级考试', iconUrl: '', achievedAt: null }
      ],
      pointLogs: [
        { id: 1, action: '每日签到', points: 10, createdAt: '2026-06-10T08:00:00' },
        { id: 2, action: '完成练习', points: 20, createdAt: '2026-06-10T09:30:00' },
        { id: 3, action: '分享创作', points: 30, createdAt: '2026-06-09T20:00:00' }
      ],
      creations: [
        { id: 1, title: '夏日闲吟', content: '蝉鸣高树 Summer长，荷风送香气满堂。', author: '诗词小达人', aiScore: 85, likes: 12 },
        { id: 2, title: '秋思', content: '落叶纷飞秋意浓，远山如黛暮云重。', author: '诗词小达人', aiScore: 78, likes: 8 }
      ],
      levelRecords: [
        { id: 1, levelType: 'professional', level: 1, score: 92, status: 'passed', examDate: '2026-06-05' },
        { id: 2, levelType: 'professional', level: 2, score: 0, status: 'pending', examDate: null }
      ],
      stats: {
        totalPoints: 120,
        consecutiveCheckInDays: 3,
        totalPoemsLearned: 15,
        totalCreations: 2,
        currentLevel: 1,
        nextLevelProgress: 60,
        reviewCount: 2,
        mapOwnedCount: 3,
        certificateCount: 1,
        followersCount: 5,
        followingCount: 8,
        favoritesCount: 12
      }
    },
    timestamp: Date.now()
  });
});

module.exports = router;
