const express = require('express');
const router = express.Router();

const settingsMap = new Map();

function getDefaultSettings() {
  return {
    notificationComment: true,
    notificationLike: true,
    notificationSystem: true,
    notificationMessage: true,
    privacyProfileVisible: true,
    privacyFollowListVisible: true,
    privacyRecordVisible: true,
    theme: 'light',
    fontSize: 'medium',
    language: 'zh-CN'
  };
}

// GET /api/v1/users/me/settings
router.get('/settings', (req, res) => {
  const settings = settingsMap.get(1) || getDefaultSettings();
  res.json({ code: 200, message: 'success', data: settings, timestamp: Date.now() });
});

// PUT /api/v1/users/me/settings
router.put('/settings', (req, res) => {
  const current = settingsMap.get(1) || getDefaultSettings();
  const updated = { ...current, ...req.body };
  settingsMap.set(1, updated);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

module.exports = router;
