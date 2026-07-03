import { get, post } from './request'

// ==================== 飞花令 (Flower Command) ====================

/**
 * 获取飞花令关键字
 */
export const getFlowerKeyword = () => {
  return get('/poetry-games/flower-command/keyword')
}

/**
 * 提交飞花令诗句
 * @param {string} content 诗句内容
 * @param {string} keyword 关键字
 */
export const submitFlowerPoem = (content, keyword) => {
  return post('/poetry-games/flower-command/submit', { inputPoetry: content, content, keyword })
}

/**
 * 发起飞花令在线匹配（快速匹配队列）
 */
export const startFlowerMatch = (data) => {
  return post('/poetry-games/flower-command/rooms/match', data)
}

/**
 * 查询飞花令匹配状态
 */
export const getFlowerMatch = (matchId) => {
  if (String(matchId).startsWith('match-')) {
    return get(`/poetry-games/flower-command/rooms/match/${matchId}`)
  }
  return get(`/poetry-games/flower-command/rooms/${matchId}`)
}

/**
 * 取消飞花令匹配
 * @param {string} matchId 匹配ID
 */
export const cancelFlowerMatch = (matchId) => {
  return post(`/poetry-games/flower-command/rooms/match/${matchId}/cancel`)
}

/**
 * 获取飞花令历史记录
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getFlowerHistory = (page = 1, size = 20) => {
  return get('/poetry-games/flower-command/history', { page, size })
}

/**
 * 获取飞花令排行榜
 */
export const getFlowerRanking = () => {
  return get('/poetry-games/flower-command/ranking')
}

/**
 * 创建飞花令房间
 * 注意：此接口 API 文档缺失，待后端补充。
 * @param {string} keyword 关键字
 * @param {object} [options] 房间配置
 */
export const createGameRoom = (keyword, options = {}) => {
  return post('/poetry-games/flower-command/rooms', { keyword, ...options })
}

/**
 * 加入房间
 * @param {string} roomId 房间ID
 */
export const joinRoom = (roomId) => {
  return post(`/poetry-games/flower-command/rooms/${roomId}/join`)
}

/**
 * 获取房间状态
 * @param {string} roomId 房间ID
 */
export const getRoomState = (roomId) => {
  return get(`/poetry-games/flower-command/rooms/${roomId}`)
}

/**
 * 准备就绪
 * @param {string} roomId 房间ID
 */
export const readyRoom = (roomId) => {
  return post(`/poetry-games/flower-command/rooms/${roomId}/ready`, {})
}

/**
 * 在房间内提交诗句
 * @param {string} roomId 房间ID
 * @param {string} content 诗句内容
 */
export const submitRoomPoem = (roomId, content) => {
  return post(`/poetry-games/flower-command/rooms/${roomId}/submit`, { content })
}

/**
 * 退出房间（扣分）
 * @param {string} roomId 房间ID
 */
export const forfeitRoom = (roomId) => {
  return post(`/poetry-games/flower-command/rooms/${roomId}/forfeit`, {})
}

/**
 * 获取房间比赛结果
 * @param {string} roomId 房间ID
 */
export const getGameResult = (roomId) => {
  return get(`/poetry-games/flower-command/rooms/${roomId}/result`)
}

/**
 * 启动 AI 飞花令对战
 * @param {object} data { keyword, difficulty, nickname }
 */
export const startAiBattle = (data = {}) => {
  return post('/poetry-games/flower-command/ai-battle/start', data, { timeout: 120000, loading: false, showError: false })
}

/**
 * 查询 AI 飞花令对战状态
 * @param {string} battleId 对战ID
 */
export const getAiBattle = (battleId) => {
  return get(`/poetry-games/flower-command/ai-battle/${battleId}`, {}, { timeout: 30000, loading: false, showError: false })
}

/**
 * 提交玩家诗句并触发 AI 大模型应答
 * @param {string} battleId 对战ID
 * @param {string} content 诗句内容
 */
export const submitAiBattlePoem = (battleId, content) => {
  return post(`/poetry-games/flower-command/ai-battle/${battleId}/submit`, { content, raceMode: true }, { timeout: 70000, loading: false, showError: false })
}

/**
 * 触发 AI 独立出手，用于竞速对战
 * @param {string} battleId 对战ID
 * @param {number} round 当前轮次
 */
export const submitAiBattleTurn = (battleId, round) => {
  return post(`/poetry-games/flower-command/ai-battle/${battleId}/ai-turn?round=${round}`, {}, { timeout: 70000, loading: false, showError: false })
}

/**
 * 获取大模型接入状态
 */
export const getAiProviderStatus = () => {
  return get('/poetry-games/ai/status', {}, { loading: false, showError: false })
}

// ==================== 诗词创作 ====================

/**
 * 获取创作主题列表
 */
export const getCreationThemes = () => {
  return get('/poetry-games/creation/themes')
}

/**
 * AI 生成创作灵感
 * @param {object} data { theme, templateName, mode }
 */
export const generateCreationWithAI = (data = {}) => {
  return post('/poetry-games/creation/generate', data, { timeout: 70000, loading: false, showError: false })
}

/**
 * AI 初评创作
 * @param {object} data { theme, title, content, templateName }
 */
export const reviewCreationWithAI = (data = {}) => {
  return post('/poetry-games/creation/review', data, { timeout: 70000, loading: false, showError: false })
}

/**
 * 提交创作
 * @param {object} data 创作内容
 */
export const submitCreation = (data) => {
  return post('/poetry-games/creation', data, { showError: false })
}

/**
 * 获取创作详情
 * @param {string} id 创作ID
 */
export const getCreationDetail = (id) => {
  return get(`/poetry-games/creation/${id}`)
}

/**
 * 发布创作
 * @param {string} id 创作ID
 */
export const publishCreation = (id) => {
  return post(`/poetry-games/creation/${id}/publish`)
}

/**
 * AI 点评创作
 * @param {string} id 创作ID
 */
export const aiReviewCreation = (id) => {
  return post(`/poetry-games/creation/${id}/ai-review`)
}

/**
 * 获取创作年度榜单
 */
export const getCreationRankings = () => {
  return get('/poetry-games/creation/rankings')
}

// ==================== 猜诗词 ====================

/**
 * 获取猜诗词题库列表
 */
export const getGuessQuestions = () => {
  return get('/poetry-games/guess-poem/questions')
}

/**
 * 获取单道猜诗词题目
 */
export const getGuessQuestion = () => {
  return get('/poetry-games/guess-poem/question')
}

/**
 * 生成看图猜诗图片
 * @param {object} data { questionId, style, scenes }
 */
export const generateGuessImages = (data = {}) => {
  return post('/poetry-games/guess-poem/images', data, { timeout: 180000, loading: false, showError: false })
}

/**
 * 回答猜诗词题目
 * @param {string} questionId 题目ID
 * @param {string} answer 答案
 */
export const answerGuessQuestion = (questionId, answer) => {
  return post(`/poetry-games/guess-poem/${questionId}/answer`, { answer })
}

/**
 * 获取猜诗词错题本
 */
export const getGuessWrongBook = () => {
  return get('/poetry-games/guess-poem/wrong-book')
}

/**
 * 获取猜诗词历史记录
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getGuessHistory = (page = 1, size = 20) => {
  return get('/poetry-games/guess-poem/history', { page, size })
}

// ========== 旧接口别名（兼容层） ==========

/**
 * @deprecated 请使用 submitRoomPoem
 */
export const submitPoem = submitRoomPoem

/**
 * @deprecated 请使用 getFlowerHistory
 */
export const getHistoryBattles = getFlowerHistory

/**
 * @deprecated 飞花令房间列表功能已合并到 getFlowerHistory
 */
export const getRoomList = () => {
  return get('/poetry-games/flower-command/history')
}

/**
 * @deprecated 房间详情：新系统中由 WebSocket 管理
 */
export const getRoomDetail = (roomId) => {
  return getGameResult(roomId)
}

/**
 * @deprecated 请使用 forfeitRoom
 */
export const leaveRoom = forfeitRoom

/**
 * @deprecated 战斗详情请使用 getGameResult
 */
export const getBattleDetail = (battleId) => {
  return get(`/poetry-games/flower-command/rooms/${battleId}/result`)
}
