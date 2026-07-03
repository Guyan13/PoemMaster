const express = require('express');
const router = express.Router();

const items = [
  { id: 1, category: 'permission', name: 'VIP会员7天', description: '解锁全部高级功能', rule: '7天内有效', points: 100, icon: 'vip', stock: 100 },
  { id: 2, category: 'resource', name: '诗词典藏包', description: '解锁万首诗词库', rule: '永久有效', points: 200, icon: 'book', stock: -1 },
  { id: 3, category: 'permission', name: 'VIP会员30天', description: '解锁全部高级功能', rule: '30天内有效', points: 350, icon: 'vip', stock: 50 },
  { id: 4, category: 'resource', name: '书法字帖包', description: '名家书法临摹字帖', rule: '永久有效', points: 150, icon: 'brush', stock: -1 },
  { id: 5, category: 'event', name: '春季大会报名券', description: '2024春季诗词大会直通', rule: '大会前有效', points: 50, icon: 'ticket', stock: 200 },
  { id: 6, category: 'resource', name: '古音吟诵包', description: '古汉语发音教学音频', rule: '永久有效', points: 120, icon: 'audio', stock: -1 },
  { id: 7, category: 'permission', name: '去广告特权', description: '移除全部广告', rule: '永久有效', points: 500, icon: 'clean', stock: -1 },
  { id: 8, category: 'event', name: '名家讲座券', description: '古典文学名家线上讲座', rule: '讲座前有效', points: 80, icon: 'lecture', stock: 30 },
];

const exchangeRecords = [];
const userPrivileges = [];
let exchangeIdSeq = 1;
let privilegeIdSeq = 1;

router.get('/items', (req, res) => {
  const { page, size, category } = req.query;
  let list = items;
  if (category) {
    list = items.filter(i => i.category === category);
  }
  const start = ((page || 1) - 1) * (size || 10);
  const end = start + (size || 10);
  res.json({
    code: 200, message: 'success',
    data: { list: list.slice(start, end), total: list.length, page: parseInt(page) || 1, size: parseInt(size) || 10, pages: Math.ceil(list.length / (size || 10)) },
    timestamp: Date.now()
  });
});

router.post('/items/:itemId/exchange', (req, res) => {
  const itemId = parseInt(req.params.itemId);
  const userId = req.headers['x-user-id'] ? parseInt(req.headers['x-user-id']) : 1;
  const item = items.find(i => i.id === itemId);
  if (!item) return res.status(404).json({ code: 404, message: '商品不存在', data: null, timestamp: Date.now() });
  if (item.stock === 0) return res.status(400).json({ code: 400, message: '商品库存不足', data: null, timestamp: Date.now() });

  // 非资源类商品检查是否已兑换
  if (item.category !== 'resource') {
    const hasPrivilege = userPrivileges.some(p => p.userId === userId && p.itemId === itemId && (p.expireAt === null || new Date(p.expireAt) > new Date()));
    if (hasPrivilege) return res.status(400).json({ code: 2006, message: '已兑换过该商品', data: null, timestamp: Date.now() });
  }

  if (item.stock > 0) {
    item.stock -= 1;
  }

  const record = { id: exchangeIdSeq++, userId, itemId, itemName: item.name, points: item.points, status: 'completed', createdAt: new Date().toISOString() };
  exchangeRecords.push(record);

  // 发放权益
  let expireAt = null;
  const daysMatch = item.rule.match(/(\d+)天/);
  if (daysMatch) {
    const d = new Date();
    d.setDate(d.getDate() + parseInt(daysMatch[1]));
    expireAt = d.toISOString();
  }
  userPrivileges.push({ id: privilegeIdSeq++, userId, itemId, privilegeType: item.category, expireAt });

  res.json({ code: 200, message: 'success', data: record, timestamp: Date.now() });
});

router.get('/exchange-records', (req, res) => {
  const { page, size } = req.query;
  const start = ((page || 1) - 1) * (size || 10);
  const end = start + (size || 10);
  res.json({
    code: 200, message: 'success',
    data: { list: exchangeRecords.slice(start, end), total: exchangeRecords.length, page: parseInt(page) || 1, size: parseInt(size) || 10, pages: Math.ceil(exchangeRecords.length / (size || 10)) },
    timestamp: Date.now()
  });
});

module.exports = router;
