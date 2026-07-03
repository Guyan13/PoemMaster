const express = require('express');
const router = express.Router();

const verifications = new Map();

router.post('/identity-verify', (req, res) => {
  const { realName, idCard, phone } = req.body;
  const userId = req.headers['x-user-id'] || '1';
  const verify = {
    id: Date.now(),
    userId: parseInt(userId),
    realName: realName || '',
    idCard: idCard ? idCard.substring(0, 3) + '************' + idCard.substring(idCard.length - 4) : '',
    phone: phone || '',
    status: 'pending',
    verifiedAt: null,
    createdAt: new Date().toISOString(),
    updatedAt: new Date().toISOString()
  };
  verifications.set(parseInt(userId), verify);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

router.get('/identity-verify/status', (req, res) => {
  const userId = req.headers['x-user-id'] || '1';
  const verify = verifications.get(parseInt(userId));
  if (!verify) {
    return res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
  }
  res.json({ code: 200, message: 'success', data: verify, timestamp: Date.now() });
});

module.exports = router;
