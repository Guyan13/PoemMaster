const express = require('express');
const router = express.Router();

router.get('/health', (req, res) => {
  res.json({ status: 'UP', components: { db: { status: 'UP' }, redis: { status: 'UP' } } });
});

router.get('/info', (req, res) => {
  res.json({ app: { name: 'poemaster-backend', version: '1.0.0', description: 'Mock actuator info' } });
});

router.get('/metrics', (req, res) => {
  res.json({
    names: [
      'jvm.memory.used',
      'jvm.memory.max',
      'jvm.threads.live',
      'jvm.threads.peak',
      'cache.hit',
      'cache.miss',
      'cache.penetration.blocked',
      'cache.access',
      'http.server.requests',
    ],
  });
});

router.get('/prometheus', (req, res) => {
  res.set('Content-Type', 'text/plain; version=0.0.4; charset=utf-8');
  res.send(`# HELP jvm_memory_used_bytes The amount of used memory
# TYPE jvm_memory_used_bytes gauge
jvm_memory_used_bytes{area="heap",application="poemaster-backend"} 12345678
# HELP cache_hit_total Cache hit count
# TYPE cache_hit_total counter
cache_hit_total{cache="ranking",application="poemaster-backend"} 42
# HELP cache_miss_total Cache miss count
# TYPE cache_miss_total counter
cache_miss_total{cache="ranking",application="poemaster-backend"} 5
# HELP cache_penetration_blocked_total Cache penetration blocked count
# TYPE cache_penetration_blocked_total counter
cache_penetration_blocked_total{cache="ranking",application="poemaster-backend"} 1
`);
});

module.exports = router;
