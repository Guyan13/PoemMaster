import { get, post } from './request'

/**
 * 获取过级个人信息（等级、进度等）
 */
export const getLevelProfile = (options = {}) => {
  return get('/levels/profile', {}, options)
}

/**
 * 获取过级模块配置（诗词/诗文/留学生版）
 */
export const getLevelModules = () => {
  return get('/levels/modules')
}

/**
 * 获取过级教材列表
 * @param {object} [params] 筛选参数 { moduleId }
 */
export const getLevelTextbooks = (params = {}) => {
  return get('/levels/textbooks', params)
}

/**
 * 获取考级列表
 * @param {object} [params] 筛选参数 { level, version }
 */
export const getExamList = (params = {}) => {
  return get('/levels/exams', params)
}

/**
 * 开始考试
 * @param {object} data { level, version }
 */
export const startExam = (data) => {
  const level = data.level || data.targetLevel || 1
  const levelType = data.levelType || data.version || data.mode || 'professional'
  return post(`/levels/exams/start?level=${encodeURIComponent(level)}&levelType=${encodeURIComponent(levelType)}`, { ...data, level, levelType })
}

/**
 * 获取考卷题目列表
 * @param {string} examId 考试ID
 */
export const getExamQuestions = (examId) => {
  return get(`/levels/exams/${examId}/questions`)
}

/**
 * 提交考试答案（逐题）
 * @param {string} examId 考试ID
 * @param {object} data { questionId, answer }
 */
export const submitAnswer = (examId, data) => {
  const answers = data.answers || { [data.questionId]: data.answer }
  return post(`/levels/exams/${examId}/submit`, { answers })
}

/**
 * 获取考试结果
 * @param {string} examId 考试ID
 */
export const getExamResult = (examId, params = {}) => {
  return get(`/levels/exams/${examId}/result`, params)
}

/**
 * 获取复习列表
 */
export const getReviewList = () => {
  return get('/levels/review')
}

/**
 * 添加题目到复习列表
 * @param {string} questionId 题目ID
 */
export const addToReview = (questionId) => {
  return post('/levels/review/add', { questionId })
}

/**
 * 从复习列表移除题目
 * @param {string} questionId 题目ID
 */
export const removeFromReview = (questionId) => {
  return post('/levels/review/remove', { questionId })
}

/**
 * 获取学习进度
 */
export const getLevelProgress = (params = {}) => {
  return get('/levels/progress', params)
}

/**
 * 获取过级排行榜
 */
export const getLevelLeaderboard = (options = {}) => {
  return get('/levels/leaderboard', {}, { loading: false, showError: false, ...options })
}

// ========== 旧接口别名（兼容层） ==========

/**
 * @deprecated 请使用 getLevelProfile
 */
export const getLevelInfo = (level) => {
  return get('/levels/profile', { level })
}

/**
 * @deprecated 请使用 getExamQuestions
 */
export const getQuestionList = (level, type) => {
  return get('/levels/exams', { level, type })
}

/**
 * @deprecated 请使用 getExamList
 */
export const getHistoryResults = () => {
  return get('/levels/exams')
}

/**
 * @deprecated 请使用 getExamList
 */
export const getExamHistory = (params = {}) => {
  return get('/levels/exams', params)
}

/**
 * 取消进行中的考试
 * @param {string} examId 考试ID
 */
export const cancelExam = (examId) => {
  return post(`/levels/exams/${examId}/cancel`)
}
