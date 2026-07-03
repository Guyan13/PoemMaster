const { getConfig } = require('./aiClient');

const DEFAULT_IMAGE_ENDPOINT = 'https://dashscope.aliyuncs.com/api/v1/services/aigc/text2image/image-synthesis';
const DEFAULT_TASK_ENDPOINT = 'https://dashscope.aliyuncs.com/api/v1/tasks';
const DEFAULT_IMAGE_MODEL = 'wanx2.1-t2i-turbo';

const sleep = (ms) => new Promise(resolve => setTimeout(resolve, ms));

const getImageConfig = () => {
  const chatConfig = getConfig();
  return {
    apiKey: process.env.IMAGE_API_KEY || process.env.AI_IMAGE_API_KEY || chatConfig.apiKey,
    endpoint: process.env.IMAGE_BASE_URL || process.env.AI_IMAGE_BASE_URL || DEFAULT_IMAGE_ENDPOINT,
    taskEndpoint: process.env.IMAGE_TASK_BASE_URL || process.env.AI_IMAGE_TASK_BASE_URL || DEFAULT_TASK_ENDPOINT,
    model: process.env.IMAGE_MODEL || process.env.AI_IMAGE_MODEL || DEFAULT_IMAGE_MODEL,
    size: process.env.IMAGE_SIZE || process.env.AI_IMAGE_SIZE || '1024*1024',
    timeoutMs: Number(process.env.IMAGE_TIMEOUT_MS || process.env.AI_IMAGE_TIMEOUT_MS || 120000),
    pollIntervalMs: Number(process.env.IMAGE_POLL_INTERVAL_MS || 2500),
    disabled: process.env.IMAGE_DISABLED === 'true' || chatConfig.disabled
  };
};

const pickImageUrl = (payload) => {
  const output = payload?.output || {};
  const result = output.results?.[0] || output.result || payload?.data?.[0];
  return result?.url || result?.image_url || output.url || output.image_url || '';
};

const createTask = async (config, prompt, negativePrompt) => {
  const response = await fetch(config.endpoint, {
    method: 'POST',
    headers: {
      Authorization: `Bearer ${config.apiKey}`,
      'Content-Type': 'application/json',
      'X-DashScope-Async': 'enable'
    },
    body: JSON.stringify({
      model: config.model,
      input: {
        prompt,
        negative_prompt: negativePrompt
      },
      parameters: {
        size: config.size,
        n: 1
      }
    })
  });

  if (!response.ok) {
    const detail = await response.text().catch(() => '');
    throw new Error(`image provider error ${response.status}: ${detail.slice(0, 180)}`);
  }

  return response.json();
};

const pollTask = async (config, taskId, startedAt) => {
  while (Date.now() - startedAt < config.timeoutMs) {
    await sleep(config.pollIntervalMs);
    const response = await fetch(`${config.taskEndpoint.replace(/\/+$/, '')}/${taskId}`, {
      headers: { Authorization: `Bearer ${config.apiKey}` }
    });

    if (!response.ok) {
      const detail = await response.text().catch(() => '');
      throw new Error(`image task error ${response.status}: ${detail.slice(0, 180)}`);
    }

    const payload = await response.json();
    const status = payload?.output?.task_status || payload?.task_status;
    if (status === 'SUCCEEDED') return payload;
    if (status === 'FAILED' || status === 'CANCELED') {
      throw new Error(payload?.output?.message || `image task ${status.toLowerCase()}`);
    }
  }

  throw new Error('image generation timed out');
};

const generateImage = async ({ prompt, negativePrompt = '' }) => {
  const config = getImageConfig();
  if (config.disabled || !config.apiKey || typeof fetch !== 'function') {
    return { imageUrl: '', meta: { source: 'fallback', reason: 'image provider not configured' } };
  }

  try {
    const startedAt = Date.now();
    const created = await createTask(config, prompt, negativePrompt);
    const directUrl = pickImageUrl(created);
    if (directUrl) {
      return { imageUrl: directUrl, meta: { source: 'ai', provider: 'dashscope-image', model: config.model } };
    }

    const taskId = created?.output?.task_id || created?.task_id;
    if (!taskId) throw new Error('image provider did not return task id');

    const completed = await pollTask(config, taskId, startedAt);
    const imageUrl = pickImageUrl(completed);
    if (!imageUrl) throw new Error('image provider did not return image url');

    return { imageUrl, meta: { source: 'ai', provider: 'dashscope-image', model: config.model, taskId } };
  } catch (error) {
    return { imageUrl: '', meta: { source: 'fallback', reason: error.message } };
  }
};

module.exports = {
  generateImage,
  getImageConfig
};
