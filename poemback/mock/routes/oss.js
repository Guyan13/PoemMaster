const express = require('express');
const router = express.Router();

router.get('/presigned-url', (req, res) => {
  const { fileType, ext } = req.query;
  const objectKey = `${fileType}/1/202406/${Date.now()}.${ext}`;
  res.json({
    code: 200, message: 'success',
    data: { objectKey, presignedUrl: `https://poemaster-dev.oss-cn-beijing.aliyuncs.com/${objectKey}?OSSAccessKeyId=xxx`, cdnUrl: `https://poemaster-dev.oss-cn-beijing.aliyuncs.com/${objectKey}`, expireSeconds: 300 },
    timestamp: Date.now()
  });
});

module.exports = router;
