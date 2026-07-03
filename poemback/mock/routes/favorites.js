const express = require('express');
const router = express.Router();
const store = require('../store');

// POST /api/v1/favorites
router.post('/', (req, res) => {
  const { targetType, targetId } = req.body;
  const favorite = {
    id: store.nextFavoriteId++,
    userId: 1,
    targetType,
    targetId,
    targetTitle: '示例标题-' + targetId,
    createdAt: new Date().toISOString()
  };
  store.favorites.push(favorite);
  res.json({ code: 200, message: 'success', data: favorite, timestamp: Date.now() });
});

// DELETE /api/v1/favorites/:favoriteId
router.delete('/:favoriteId', (req, res) => {
  const idx = store.favorites.findIndex(f => f.id === parseInt(req.params.favoriteId));
  if (idx > -1) store.favorites.splice(idx, 1);
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

module.exports = router;
