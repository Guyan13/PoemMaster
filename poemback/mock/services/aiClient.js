const fs = require('fs');
const path = require('path');

const DEFAULT_BASE_URL = 'https://api.openai.com/v1';
const DEFAULT_MODEL = 'gpt-4o-mini';

const loadLocalEnv = () => {
  const envFiles = ['.env.local', '.env'];
  envFiles.forEach((file) => {
    const filePath = path.resolve(process.cwd(), file);
    if (!fs.existsSync(filePath)) return;

    fs.readFileSync(filePath, 'utf8')
      .split(/\r?\n/)
      .map(line => line.trim())
      .filter(line => line && !line.startsWith('#') && line.includes('='))
      .forEach((line) => {
        const index = line.indexOf('=');
        const key = line.slice(0, index).trim();
        const value = line.slice(index + 1).trim().replace(/^['"]|['"]$/g, '');
        if (key && process.env[key] === undefined) process.env[key] = value;
      });
  });
};

loadLocalEnv();

const getConfig = () => ({
  apiKey: process.env.AI_API_KEY || process.env.OPENAI_API_KEY || '',
  baseUrl: process.env.AI_BASE_URL || process.env.OPENAI_BASE_URL || DEFAULT_BASE_URL,
  model: process.env.AI_MODEL || process.env.OPENAI_MODEL || DEFAULT_MODEL,
  timeoutMs: Number(process.env.AI_TIMEOUT_MS || 15000),
  maxTokens: Number(process.env.AI_MAX_TOKENS || 180),
  disabled: process.env.AI_DISABLED === 'true',
  jsonMode: process.env.AI_JSON_MODE !== 'false',
  enableThinking: process.env.AI_ENABLE_THINKING
});

const getChatEndpoint = (baseUrl) => {
  const normalized = String(baseUrl || DEFAULT_BASE_URL).replace(/\/+$/, '');
  if (normalized.endsWith('/chat/completions')) return normalized;
  return `${normalized}/chat/completions`;
};

const extractJson = (content) => {
  if (!content) return null;
  const text = String(content).trim();
  const fenced = text.match(/```(?:json)?\s*([\s\S]*?)```/i);
  const source = fenced ? fenced[1].trim() : text;

  try {
    return JSON.parse(source);
  } catch (e) {
    const start = source.indexOf('{');
    const end = source.lastIndexOf('}');
    if (start === -1 || end === -1 || end <= start) return null;
    return JSON.parse(source.slice(start, end + 1));
  }
};

const completeJson = async ({ system, user, temperature = 0.7, maxTokens, timeoutMs }) => {
  const config = getConfig();
  if (config.disabled || !config.apiKey || typeof fetch !== 'function') {
    return { data: null, meta: { source: 'fallback', reason: 'AI provider not configured' } };
  }

  const controller = new AbortController();
  const timer = setTimeout(() => controller.abort(), Number(timeoutMs || config.timeoutMs));

  try {
    const requestBody = {
      model: config.model,
      temperature,
      max_tokens: Number(maxTokens || config.maxTokens),
      messages: [
        { role: 'system', content: system },
        { role: 'user', content: user }
      ]
    };

    if (config.jsonMode) {
      requestBody.response_format = { type: 'json_object' };
    }

    if (config.enableThinking !== undefined) {
      requestBody.extra_body = { enable_thinking: config.enableThinking === 'true' };
    }

    const response = await fetch(getChatEndpoint(config.baseUrl), {
      method: 'POST',
      headers: {
        Authorization: `Bearer ${config.apiKey}`,
        'Content-Type': 'application/json'
      },
      body: JSON.stringify(requestBody),
      signal: controller.signal
    });

    if (!response.ok) {
      const detail = await response.text().catch(() => '');
      throw new Error(`AI provider error ${response.status}: ${detail.slice(0, 160)}`);
    }

    const payload = await response.json();
    const content = payload?.choices?.[0]?.message?.content;
    const data = extractJson(content);
    if (!data) throw new Error('AI provider returned non-JSON content');

    return { data, meta: { source: 'ai', model: config.model } };
  } catch (error) {
    return { data: null, meta: { source: 'fallback', reason: error.message } };
  } finally {
    clearTimeout(timer);
  }
};

module.exports = {
  completeJson,
  getConfig
};
