const express = require('express');
const router = express.Router();
const { completeJson, getConfig } = require('../services/aiClient');
const { generateImage, getImageConfig } = require('../services/imageClient');

const keywords = ['花', '月', '春', '山', '水', '风', '雨', '雪', '人', '天'];

const poetryDB = [
  { id: 1, title: '春望', author: '杜甫', dynasty: '唐', content: '国破山河在，城春草木深。感时花溅泪，恨别鸟惊心。', tags: '花,春', imageUrl: '' },
  { id: 2, title: '静夜思', author: '李白', dynasty: '唐', content: '床前明月光，疑是地上霜。举头望明月，低头思故乡。', tags: '月', imageUrl: '' },
  { id: 3, title: '登鹳雀楼', author: '王之涣', dynasty: '唐', content: '白日依山尽，黄河入海流。欲穷千里目，更上一层楼。', tags: '山', imageUrl: '' },
  { id: 4, title: '春晓', author: '孟浩然', dynasty: '唐', content: '春眠不觉晓，处处闻啼鸟。夜来风雨声，花落知多少。', tags: '春', imageUrl: '' }
];

const creations = [];
let creationIdSeq = 1;

const guessQuestions = new Map();
let guessQidSeq = 1;

const normalizeText = (value) => String(value || '').replace(/\r\n/g, '\n').trim();
const normalizeWords = (value) => {
  if (Array.isArray(value)) return value.map(normalizeText).filter(Boolean).slice(0, 6);
  return normalizeText(value).split(/[、,，\s]+/).filter(Boolean).slice(0, 6);
};
const splitPoemLines = (poem) => normalizeText(poem).split(/\n+/).map(line => line.trim()).filter(Boolean);
const cleanPoemLine = (line) => normalizeText(line).replace(/[，。！？；：、,.!?;:\s]/g, '');
const getStrictLineLength = (payload) => {
  if (payload.templateName.includes('七言')) return 7;
  if (payload.templateName.includes('五言')) return 5;
  return null;
};
const validatePoem = (poem, payload) => {
  const lines = splitPoemLines(poem);
  const strictLineLength = getStrictLineLength(payload);
  const lineCountOk = !payload.lines || lines.length === payload.lines;
  const lineLengthOk = strictLineLength
    ? lines.every(line => cleanPoemLine(line).length === strictLineLength)
    : lines.length > 0;
  return {
    ok: lineCountOk && lineLengthOk,
    lines,
    expectedLines: payload.lines,
    strictLineLength,
    lineCountOk,
    lineLengthOk
  };
};
const buildCreationPrompts = (payload, repairNote = '') => {
  const strictLineLength = getStrictLineLength(payload);
  const formRule = strictLineLength
    ? `必须写成 ${payload.lines} 行，每行严格 ${strictLineLength} 个汉字；每行可在句末加标点，但除标点外必须正好 ${strictLineLength} 字。`
    : `必须写成 ${payload.lines} 行，遵守 ${payload.templateName} 的长短句节奏。`;
  const system = [
    '你是专业的中文古典诗词创作助手，擅长把现代主题转化为古典意象。',
    '必须生成完整成篇作品，不要只给片段、草稿、口号、解释或模板占位。',
    '必须围绕用户主题原创，不得忽略主题，不得套用固定春月山水示例。',
    '主题若是现代词汇或情感词，如“爱人”“孤独”“毕业”，要转为含蓄古典表达，避免直白口语。',
    formRule,
    '语言要有画面、有转折、有余味，避免“照窗前、入梦边”这类松散直白拼接。',
    '只返回 JSON，不要 Markdown，不要解释。JSON 结构为 {"poem":"多行完整诗作","words":["意象词"],"tip":"一句具体炼字建议"}。'
  ].join('\n');
  const user = [
    repairNote ? `修订要求：${repairNote}` : '',
    `主题：${payload.theme}`,
    `标题：${payload.title || '未定'}`,
    `创作模式：${payload.mode}`,
    `体裁模板：${payload.templateName}（${payload.genre}）`,
    `格式硬性要求：${formRule}`,
    `格律/章法参考：${payload.pattern.join(' / ') || '按模板自然成篇'}`,
    `已有草稿：${payload.draft || '无'}`,
    '请输出一版可以直接放入作品框的高质量成篇作品。'
  ].filter(Boolean).join('\n');
  return { system, user };
};
const clampScore = (value) => Math.min(100, Math.max(0, Math.round(Number(value) || 0)));
const normalizeReviewItems = (items) => {
  const source = Array.isArray(items) ? items : [];
  return source.slice(0, 4).map(item => ({
    label: normalizeText(item?.label || item?.name || '评分项'),
    value: clampScore(item?.value || item?.score),
    message: normalizeText(item?.message || item?.comment || item?.suggestion)
  })).filter(item => item.label && item.value > 0);
};
const styleLabels = {
  cartoon: '精致儿童绘本漫画，色彩明快，线索清楚',
  classic: '古风工笔插画，温润设色，人物与场景细节清晰',
  ink: '水墨国风插画，留白充足，墨色层次丰富',
  storyboard: '四格分镜漫画质感，镜头叙事清楚，适合猜诗线索'
};
const buildGuessImagePrompt = (payload, scene) => [
  styleLabels[payload.style] || styleLabels.classic,
  '用于“看图猜诗”的单幅线索图，画面必须可读、完整、高清。',
  `诗题：${payload.title || '未知'}`,
  `作者：${payload.author || '未知'}`,
  `诗文：${payload.fullText || payload.prompt || ''}`,
  `当前画面主题：${normalizeText(scene.title)}`,
  `画面说明：${normalizeText(scene.subtitle)}`,
  `必须体现的线索：${normalizeText(scene.clue || scene.tags?.join('、'))}`,
  '画面中可以出现古代人物、自然场景、器物、楼阁、舟船等视觉线索。',
  '不要出现任何文字、汉字、诗名、作者姓名、题字、字幕、水印、印章或二维码。',
  '不要现代建筑、现代服装、照片质感、低清晰度、畸形手指、额外肢体。'
].filter(Boolean).join('\n');
const guessImageNegativePrompt = '文字，汉字，诗名，作者姓名，题字，字幕，水印，签名，印章，二维码，现代建筑，现代服装，照片，低清晰度，模糊，畸形手指，额外肢体';

// ==================== 飞花令 ====================

router.get('/flower-command/keyword', (req, res) => {
  const keyword = keywords[Math.floor(Math.random() * keywords.length)];
  res.json({ code: 200, message: 'success', data: keyword, timestamp: Date.now() });
});

router.post('/flower-command/submit', (req, res) => {
  const { keyword, inputPoetry } = req.body;
  const matched = poetryDB.find(p => p.content.includes(keyword) && p.content.includes(inputPoetry.substring(0, 2)));
  const isValid = !!matched;
  res.json({
    code: 200, message: 'success',
    data: { isValid, matchedPoetry: matched || null, score: isValid ? 10 : 0, timeUsedSeconds: 2.5 },
    timestamp: Date.now()
  });
});

// ==================== 诗词创作 ====================

router.get('/creation/themes', (req, res) => {
  res.json({ code: 200, message: 'success', data: ['春', '夏', '秋', '冬', '花', '月', '山水', '送别', '思乡', '咏史'], timestamp: Date.now() });
});

router.get('/ai/status', (req, res) => {
  const config = getConfig();
  const imageConfig = getImageConfig();
  res.json({
    code: 200,
    message: 'success',
    data: {
      configured: Boolean(config.apiKey) && !config.disabled,
      disabled: config.disabled,
      model: config.model,
      provider: 'chat-completions',
      imageConfigured: Boolean(imageConfig.apiKey) && !imageConfig.disabled,
      imageModel: imageConfig.model,
      imageProvider: 'dashscope-image'
    },
    timestamp: Date.now()
  });
});

router.post('/creation/generate', async (req, res) => {
  const theme = normalizeText(req.body.theme);
  if (!theme) {
    return res.status(400).json({ code: 400, message: '请先输入创作主题', data: null, timestamp: Date.now() });
  }

  const payload = {
    theme,
    title: normalizeText(req.body.title),
    draft: normalizeText(req.body.draft),
    mode: normalizeText(req.body.mode || 'free'),
    templateName: normalizeText(req.body.templateName || '五言绝句'),
    genre: normalizeText(req.body.genre || '近体'),
    lines: Number(req.body.lines || 4),
    wordsPerLine: Number(req.body.wordsPerLine || req.body.words || 5),
    pattern: Array.isArray(req.body.pattern) ? req.body.pattern : []
  };

  const prompts = buildCreationPrompts(payload);
  let result = await completeJson({ ...prompts, temperature: 0.62, maxTokens: 900, timeoutMs: 60000 });
  if (result.meta.source !== 'ai') {
    return res.status(503).json({
      code: 503,
      message: 'AI 大模型暂不可用，请检查服务配置后重试',
      data: { aiMeta: result.meta },
      timestamp: Date.now()
    });
  }

  let poem = normalizeText(result.data?.poem || result.data?.content);
  if (!poem) {
    return res.status(502).json({ code: 502, message: 'AI 未返回可用诗句', data: { aiMeta: result.meta }, timestamp: Date.now() });
  }

  let validation = validatePoem(poem, payload);
  let repairUsed = false;
  if (!validation.ok) {
    const repairNote = [
      `上一版格式不合格，实际 ${validation.lines.length} 行，要求 ${validation.expectedLines} 行。`,
      validation.strictLineLength ? `每行除标点外必须正好 ${validation.strictLineLength} 个汉字。` : '',
      `上一版内容：\n${poem}`,
      '请保留主题和意境，重写为严格合格的完整作品。'
    ].filter(Boolean).join('\n');
    const repairPrompts = buildCreationPrompts(payload, repairNote);
    const repaired = await completeJson({ ...repairPrompts, temperature: 0.38, maxTokens: 900, timeoutMs: 60000 });
    if (repaired.meta.source === 'ai') {
      const repairedPoem = normalizeText(repaired.data?.poem || repaired.data?.content);
      const repairedValidation = validatePoem(repairedPoem, payload);
      if (repairedPoem && repairedValidation.ok) {
        result = repaired;
        poem = repairedPoem;
        validation = repairedValidation;
        repairUsed = true;
      }
    }
  }

  if (!validation.ok) {
    return res.status(502).json({
      code: 502,
      message: 'AI 未按所选体裁生成合格作品，请重新生成',
      data: { aiMeta: { ...result.meta, validation } },
      timestamp: Date.now()
    });
  }

  res.json({
    code: 200,
    message: 'success',
    data: {
      poem,
      words: normalizeWords(result.data?.words || result.data?.keywords),
      tip: normalizeText(result.data?.tip || result.data?.technique || result.data?.comment),
      aiMeta: { ...result.meta, validated: true, repairUsed }
    },
    timestamp: Date.now()
  });
});

router.post('/creation/review', async (req, res) => {
  const content = normalizeText(req.body.content || req.body.poem);
  if (!content) {
    return res.status(400).json({ code: 400, message: '请先提交作品内容', data: null, timestamp: Date.now() });
  }

  const payload = {
    theme: normalizeText(req.body.theme),
    title: normalizeText(req.body.title),
    content,
    mode: normalizeText(req.body.mode || 'free'),
    templateName: normalizeText(req.body.templateName || '五言绝句'),
    genre: normalizeText(req.body.genre || '近体'),
    lines: Number(req.body.lines || 4),
    wordsPerLine: Number(req.body.wordsPerLine || req.body.words || 5),
    pattern: Array.isArray(req.body.pattern) ? req.body.pattern : []
  };

  const system = [
    '你是严格但鼓励型的中文诗词评审专家。',
    '必须基于用户提交的真实作品评分，不得给固定分，不得凭空替用户改写全文。',
    '评分范围 0 到 100，四项为格律、用词、内容、意境。',
    '只返回 JSON，不要 Markdown，不要解释。JSON 结构为 {"total":88,"overall":"总评一句话","items":[{"label":"格律","value":88,"message":"建议"},{"label":"用词","value":88,"message":"建议"},{"label":"内容","value":88,"message":"建议"},{"label":"意境","value":88,"message":"建议"}]}。'
  ].join('\n');
  const user = [
    `主题：${payload.theme || '未填写'}`,
    `标题：${payload.title || '未定'}`,
    `创作模式：${payload.mode}`,
    `体裁模板：${payload.templateName}（${payload.genre}）`,
    `行数参考：${payload.lines}`,
    `每行字数或总字数参考：${payload.wordsPerLine}`,
    `格律/章法参考：${payload.pattern.join(' / ') || '按模板判断'}`,
    `作品内容：\n${payload.content}`,
    '请给出客观评分和可执行修改建议。'
  ].join('\n');

  const result = await completeJson({ system, user, temperature: 0.35, maxTokens: 700, timeoutMs: 60000 });
  if (result.meta.source !== 'ai') {
    return res.status(503).json({
      code: 503,
      message: 'AI 大模型暂不可用，请检查服务配置后重试',
      data: { aiMeta: result.meta },
      timestamp: Date.now()
    });
  }

  const items = normalizeReviewItems(result.data?.items || result.data?.scores);
  if (!items.length) {
    return res.status(502).json({ code: 502, message: 'AI 未返回可用评分', data: { aiMeta: result.meta }, timestamp: Date.now() });
  }

  const total = clampScore(result.data?.total || result.data?.score || items.reduce((sum, item) => sum + item.value, 0) / items.length);
  res.json({
    code: 200,
    message: 'success',
    data: {
      total,
      overall: normalizeText(result.data?.overall || result.data?.comment || result.data?.summary),
      items,
      aiMeta: result.meta
    },
    timestamp: Date.now()
  });
});

router.post('/creation', (req, res) => {
  const { theme, content } = req.body;
  const creation = { id: creationIdSeq++, theme, content, aiScore: null, aiComment: null, isPublished: false, createdAt: new Date().toISOString() };
  creations.push(creation);
  res.json({ code: 200, message: 'success', data: creation, timestamp: Date.now() });
});

router.get('/creation/:id', (req, res) => {
  const c = creations.find(x => x.id === parseInt(req.params.id));
  if (!c) return res.status(404).json({ code: 404, message: '创作不存在', data: null, timestamp: Date.now() });
  res.json({ code: 200, message: 'success', data: c, timestamp: Date.now() });
});

router.post('/creation/:id/publish', (req, res) => {
  const c = creations.find(x => x.id === parseInt(req.params.id));
  if (!c) return res.status(404).json({ code: 404, message: '创作不存在', data: null, timestamp: Date.now() });
  c.isPublished = true;
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

router.post('/creation/:id/ai-review', (req, res) => {
  const c = creations.find(x => x.id === parseInt(req.params.id));
  if (!c) return res.status(404).json({ code: 404, message: '创作不存在', data: null, timestamp: Date.now() });
  c.aiScore = 88;
  c.aiComment = '意境优美，用词精当。';
  res.json({ code: 200, message: 'success', data: null, timestamp: Date.now() });
});

// ==================== 看图猜诗 ====================

router.get('/guess-poem/question', (req, res) => {
  const target = poetryDB[Math.floor(Math.random() * poetryDB.length)];
  const opts = new Set([target.title]);
  while (opts.size < 4) {
    opts.add(poetryDB[Math.floor(Math.random() * poetryDB.length)].title);
  }
  const qid = guessQidSeq++;
  guessQuestions.set(qid, target.title);
  res.json({
    code: 200, message: 'success',
    data: { questionId: qid, imageUrl: target.imageUrl, hint: target.tags, options: Array.from(opts).sort(() => Math.random() - 0.5) },
    timestamp: Date.now()
  });
});

router.post('/guess-poem/images', async (req, res) => {
  const scenes = Array.isArray(req.body.scenes) ? req.body.scenes.slice(0, 4) : [];
  if (!scenes.length) {
    return res.status(400).json({ code: 400, message: '缺少图片场景配置', data: null, timestamp: Date.now() });
  }

  const payload = {
    title: normalizeText(req.body.title),
    author: normalizeText(req.body.author),
    dynasty: normalizeText(req.body.dynasty),
    fullText: normalizeText(req.body.fullText),
    prompt: normalizeText(req.body.prompt),
    style: normalizeText(req.body.style || 'classic')
  };

  const generated = await Promise.all(scenes.map(async (scene) => {
    const prompt = buildGuessImagePrompt(payload, scene);
    const result = await generateImage({ prompt, negativePrompt: guessImageNegativePrompt });
    return {
      id: scene.id,
      imageUrl: result.imageUrl,
      prompt,
      meta: result.meta
    };
  }));

  const images = generated
    .filter(item => item.meta?.source === 'ai' && item.imageUrl)
    .map(item => ({ id: item.id, imageUrl: item.imageUrl, provider: 'ai', prompt: item.prompt }));

  if (!images.length) {
    return res.status(503).json({
      code: 503,
      message: 'AI 图片生成失败，请检查文生图模型配置后重试',
      data: { meta: generated[0]?.meta || { source: 'fallback', reason: 'image provider unavailable' } },
      timestamp: Date.now()
    });
  }

  const firstMeta = generated.find(item => item.meta?.source === 'ai')?.meta || {};
  res.json({
    code: 200,
    message: 'success',
    data: {
      images,
      meta: {
        source: 'ai',
        provider: firstMeta.provider || 'dashscope-image',
        model: firstMeta.model,
        generatedCount: images.length,
        requestedCount: scenes.length
      }
    },
    timestamp: Date.now()
  });
});

router.get('/guess-poem/questions', (req, res) => {
  const questions = poetryDB.map((p, idx) => ({
    questionId: idx + 1,
    imageUrl: p.imageUrl,
    hint: p.tags,
    options: poetryDB.map(x => x.title).sort(() => Math.random() - 0.5).slice(0, 4)
  }));
  res.json({ code: 200, message: 'success', data: questions, timestamp: Date.now() });
});

const guessSessions = new Map();
let guessSessionIdSeq = 1;

router.post('/guess-poem/session/start', (req, res) => {
  const sessionId = 'session-' + guessSessionIdSeq++;
  const questions = poetryDB.slice(0, 5).map((p, idx) => {
    const qid = guessQidSeq++;
    guessQuestions.set(qid, p.title);
    return {
      questionId: qid,
      imageUrl: p.imageUrl,
      hint: p.tags,
      options: Array.from(new Set([p.title, ...poetryDB.map(x => x.title)])).sort(() => Math.random() - 0.5).slice(0, 4)
    };
  });
  guessSessions.set(sessionId, { questions, startedAt: Date.now() });
  res.json({ code: 200, message: 'success', data: { sessionId, questions, total: questions.length }, timestamp: Date.now() });
});

router.post('/guess-poem/session/finish', (req, res) => {
  const session = guessSessions.get(req.body.sessionId);
  if (!session) return res.status(404).json({ code: 404, message: '会话已过期', data: null, timestamp: Date.now() });
  const answers = req.body.answers || [];
  const correctCount = answers.filter(a => a.correct).length;
  guessSessions.delete(req.body.sessionId);
  res.json({
    code: 200, message: 'success',
    data: { totalQuestions: session.questions.length, correctCount, score: correctCount * 20, earnedPoints: correctCount * 5 },
    timestamp: Date.now()
  });
});

router.post('/guess-poem/:questionId/answer', (req, res) => {
  const correct = guessQuestions.get(parseInt(req.params.questionId));
  if (!correct) return res.status(404).json({ code: 404, message: '题目已过期', data: null, timestamp: Date.now() });
  const isCorrect = req.body.answer === correct;
  res.json({ code: 200, message: 'success', data: isCorrect, timestamp: Date.now() });
});

router.get('/guess-poem/wrong-book', (req, res) => {
  res.json({ code: 200, message: 'success', data: [], timestamp: Date.now() });
});

router.get('/guess-poem/history', (req, res) => {
  res.json({
    code: 200, message: 'success',
    data: { list: [], total: 0, page: 1, size: 20, pages: 0 },
    timestamp: Date.now()
  });
});

// ==================== 飞花令多人房间 ====================

const flowerRooms = new Map();
const flowerRoomPlayers = new Map();
let flowerRoomIdSeq = 1;

router.post('/flower-command/rooms', (req, res) => {
  const roomId = flowerRoomIdSeq++;
  const room = {
    roomId,
    keyword: req.body.keyword || keywords[Math.floor(Math.random() * keywords.length)],
    mode: req.body.mode || 'duel',
    status: 'waiting',
    maxPlayers: req.body.maxPlayers || 10,
    hostId: req.user?.id || 1,
    players: []
  };
  flowerRooms.set(roomId, room);
  flowerRoomPlayers.set(roomId, new Map());
  const hostPlayer = {
    userId: req.user?.id || 1,
    nickname: req.user?.nickname || '房主',
    isReady: false,
    score: 0,
    eliminated: false,
    forfeited: false
  };
  flowerRoomPlayers.get(roomId).set(hostPlayer.userId, hostPlayer);
  room.players.push(hostPlayer);
  res.json({ code: 200, message: 'success', data: room, timestamp: Date.now() });
});

router.post('/flower-command/rooms/:roomId/join', (req, res) => {
  const room = flowerRooms.get(parseInt(req.params.roomId));
  if (!room) return res.status(404).json({ code: 404, message: '房间不存在', data: null, timestamp: Date.now() });
  if (room.status !== 'waiting') return res.status(409).json({ code: 409, message: '房间已开始或已结束', data: null, timestamp: Date.now() });
  if (room.players.length >= room.maxPlayers) return res.status(409).json({ code: 409, message: '房间已满', data: null, timestamp: Date.now() });
  const userId = req.user?.id || 2;
  const playersMap = flowerRoomPlayers.get(room.id);
  if (!playersMap.has(userId)) {
    const player = {
      userId,
      nickname: req.user?.nickname || '玩家' + userId,
      isReady: false,
      score: 0,
      eliminated: false,
      forfeited: false
    };
    playersMap.set(userId, player);
    room.players.push(player);
  }
  res.json({ code: 200, message: 'success', data: room, timestamp: Date.now() });
});

router.post('/flower-command/rooms/:roomId/ready', (req, res) => {
  const room = flowerRooms.get(parseInt(req.params.roomId));
  if (!room) return res.status(404).json({ code: 404, message: '房间不存在', data: null, timestamp: Date.now() });
  const userId = req.user?.id || 1;
  const player = flowerRoomPlayers.get(room.roomId)?.get(userId);
  if (!player) return res.status(404).json({ code: 404, message: '不在房间中', data: null, timestamp: Date.now() });
  player.isReady = true;
  const allReady = room.players.length >= 2 && room.players.every(p => p.isReady);
  if (allReady) room.status = 'playing';
  res.json({ code: 200, message: 'success', data: room, timestamp: Date.now() });
});

router.post('/flower-command/rooms/:roomId/submit', (req, res) => {
  const room = flowerRooms.get(parseInt(req.params.roomId));
  if (!room) return res.status(404).json({ code: 404, message: '房间不存在', data: null, timestamp: Date.now() });
  if (room.status !== 'playing') return res.status(409).json({ code: 409, message: '房间未开始对战', data: null, timestamp: Date.now() });
  const userId = req.user?.id || 1;
  const player = flowerRoomPlayers.get(room.roomId)?.get(userId);
  if (!player) return res.status(404).json({ code: 404, message: '不在房间中', data: null, timestamp: Date.now() });
  if (player.eliminated || player.forfeited) return res.status(409).json({ code: 409, message: '已淘汰或已退出', data: null, timestamp: Date.now() });
  const valid = req.body.content && req.body.content.includes(room.keyword);
  if (valid) {
    player.score += 10;
  } else {
    player.eliminated = true;
  }
  const remaining = room.players.filter(p => !p.eliminated && !p.forfeited);
  if (remaining.length <= 1) {
    room.status = 'finished';
  }
  res.json({ code: 200, message: 'success', data: room, timestamp: Date.now() });
});

router.post('/flower-command/rooms/:roomId/forfeit', (req, res) => {
  const room = flowerRooms.get(parseInt(req.params.roomId));
  if (!room) return res.status(404).json({ code: 404, message: '房间不存在', data: null, timestamp: Date.now() });
  const userId = req.user?.id || 1;
  const player = flowerRoomPlayers.get(room.roomId)?.get(userId);
  if (!player) return res.status(404).json({ code: 404, message: '不在房间中', data: null, timestamp: Date.now() });
  player.forfeited = true;
  player.eliminated = true;
  const remaining = room.players.filter(p => !p.eliminated && !p.forfeited);
  if (remaining.length <= 1) {
    room.status = 'finished';
  }
  res.json({ code: 200, message: 'success', data: room, timestamp: Date.now() });
});

router.get('/flower-command/rooms/:roomId/result', (req, res) => {
  const room = flowerRooms.get(parseInt(req.params.roomId));
  if (!room) return res.status(404).json({ code: 404, message: '房间不存在', data: null, timestamp: Date.now() });
  const winner = room.players
    .filter(p => !p.eliminated)
    .sort((a, b) => b.score - a.score)[0] || null;
  res.json({
    code: 200, message: 'success',
    data: {
      roomId: room.roomId,
      keyword: room.keyword,
      status: room.status,
      players: room.players,
      winnerId: winner ? winner.userId : null
    },
    timestamp: Date.now()
  });
});

router.get('/flower-command/rooms/:roomId', (req, res) => {
  const room = flowerRooms.get(parseInt(req.params.roomId));
  if (!room) return res.status(404).json({ code: 404, message: '房间不存在', data: null, timestamp: Date.now() });
  res.json({ code: 200, message: 'success', data: room, timestamp: Date.now() });
});

module.exports = router;
