const express = require('express');
const cors = require('cors');
const path = require('path');

const app = express();
const PORT = process.env.MOCK_PORT || 3000;

app.use(cors());
app.use(express.json());

// Health check
app.get('/health', (req, res) => {
  res.json({ status: 'UP', service: 'poemaster-mock', timestamp: new Date().toISOString() });
});

// API Routes
app.use('/api/v1/auth', require('./routes/auth'));
// 精确路由必须放在动态路由之前，避免 /users/me/* 被 /users/:userId 截获
app.use('/api/v1/users/me', require('./routes/learning'));
app.use('/api/v1/users/me', require('./routes/identity-verify'));
app.use('/api/v1/users/me', require('./routes/achievements'));
app.use('/api/v1/users/me', require('./routes/user-settings'));
app.use('/api/v1/users', require('./routes/users'));
app.use('/api/v1/favorites', require('./routes/favorites'));
app.use('/api/v1/poetry-games', require('./routes/poetry-games'));
app.use('/api/v1/contests', require('./routes/contests'));
app.use('/api/v1/map', require('./routes/map'));
app.use('/api/v1/levels', require('./routes/levels'));
app.use('/api/v1/interactions', require('./routes/interactions'));
app.use('/api/v1/points', require('./routes/points'));
app.use('/api/v1/search', require('./routes/search'));
app.use('/api/v1/oss', require('./routes/oss'));
app.use('/api/v1/shop', require('./routes/shop'));
app.use('/api/v1/messages', require('./routes/messages'));
app.use('/api/v1/feedback', require('./routes/feedback'));
app.use('/api/v1/reports', require('./routes/reports'));
app.use('/api/v1/admin/reports', require('./routes/reports'));
app.use('/api/v1/admin', require('./routes/admin'));
app.use('/api/v1/recommends', require('./routes/recommends'));
app.use('/api/v1/banners', require('./routes/banners'));
app.use('/api/v1/demo', require('./routes/demo'));
app.use('/api/v1/map/free-tickets', require('./routes/free-tickets'));
app.use('/actuator', require('./routes/actuator'));

app.listen(PORT, '0.0.0.0', () => {
  console.log(`[Poemaster Mock] Server running at http://0.0.0.0:${PORT}`);
  console.log(`[Poemaster Mock] LAN access: http://10.101.151.50:${PORT}`);
  console.log(`[Poemaster Mock] Health check: http://10.101.151.50:${PORT}/health`);
});
