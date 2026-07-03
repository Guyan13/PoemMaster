const express = require('express');
const router = express.Router();

const reports = [];
let reportIdSeq = 1;

// POST /api/v1/reports (general report submission)
router.post('/', (req, res) => {
  const { targetType, targetId, reasonType, description } = req.body;
  const report = {
    id: reportIdSeq++,
    reporterId: 1,
    targetType,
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

// GET /api/v1/admin/reports
router.get('/', (req, res) => {
  const { status, targetType, page, size } = req.query;
  let list = reports.slice();
  if (status) list = list.filter(r => r.status === status);
  if (targetType) list = list.filter(r => r.targetType === targetType);
  const total = list.length;
  const p = parseInt(page) || 1;
  const s = parseInt(size) || 20;
  const pages = Math.ceil(total / s) || 1;
  const start = (p - 1) * s;
  const end = start + s;
  res.json({
    code: 200, message: 'success',
    data: { list: list.slice(start, end), total, page: p, size: s, pages },
    timestamp: Date.now()
  });
});

// PUT /api/v1/admin/reports/:reportId/handle
router.put('/:reportId/handle', (req, res) => {
  const report = reports.find(r => r.id === parseInt(req.params.reportId));
  if (!report) return res.status(404).json({ code: 404, message: '举报不存在', data: null, timestamp: Date.now() });
  report.status = req.body.status;
  report.result = req.body.result;
  report.handlerId = 1;
  report.resolvedAt = new Date().toISOString();
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

module.exports = router;
