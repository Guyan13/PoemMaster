import { get, post } from './request'

export const DEFAULT_CONTEST_ID = 1

/**
 * 获取选拔首页聚合数据
 * @param {string} [status] 赛事状态过滤 (upcoming/ongoing/finished)
 */
export const getContestList = (status) => {
  return get('/contests', { stage: status }, { loading: false, showError: false })
}

/**
 * 获取赛事详情
 * @param {string|number} contestId 赛事ID
 */
export const getContestDetail = (contestId = DEFAULT_CONTEST_ID) => {
  return get(`/contests/${contestId}`, {}, { loading: false, showError: false })
}

/**
 * 赛事报名
 * @param {string|number} contestId 赛事ID
 * @param {object} data 报名信息
 */
export const registerContest = (contestId = DEFAULT_CONTEST_ID, data) => {
  return post(`/contests/${contestId}/register`, data, { timeout: 15000, loading: false })
}

/**
 * 获取赛事排行榜
 * @param {string|number} contestId 赛事ID
 */
export const getContestRanking = (contestId = DEFAULT_CONTEST_ID) => {
  return get(`/contests/${contestId}/ranking`, {}, { loading: false, showError: false })
}

/**
 * 获取历史赛事列表
 */
export const getContestHistory = () => {
  return get('/contests/history', {}, { loading: false, showError: false })
}

/**
 * 获取历史赛事获奖者
 * @param {string|number} contestId 赛事ID
 */
export const getWinners = (contestId = DEFAULT_CONTEST_ID) => {
  return get(`/contests/history/${contestId}/winners`, {}, { loading: false, showError: false })
}

/**
 * 获取模拟训练题目
 * @param {string|number} contestId 赛事ID
 * @param {object} params 训练参数
 */
export const getContestQuestions = (contestId = DEFAULT_CONTEST_ID, params = {}) => {
  return get(`/contests/${contestId}/questions`, params, { loading: false, showError: false })
}

/**
 * 提交赛事题目答案
 * @param {string|number} contestId 赛事ID
 * @param {string|number} questionId 题目ID
 * @param {string} answer 答案
 * @param {object} extra 正式海选附加字段，例如 timeUsedMs
 */
export const submitContestAnswer = (contestId = DEFAULT_CONTEST_ID, questionId, answer, extra = {}) => {
  return post(`/contests/${contestId}/questions/${questionId}/answer`, { answer, ...extra }, { loading: false, showError: false })
}

/**
 * 开始练习
 * @param {string|number} contestId 赛事ID
 */
export const startPractice = (contestId = DEFAULT_CONTEST_ID, data = {}) => {
  return post(`/contests/${contestId}/practice/start`, data, { loading: false, showError: false })
}

/**
 * 提交练习答案
 * @param {string} practiceId 练习ID
 * @param {string|number} questionId 题目ID
 * @param {string} answer 答案
 */
export const submitPracticeAnswer = (practiceId, questionId, answer) => {
  return post('/contests/practice/submit', { practiceId, questionId, answer }, { loading: false, showError: false })
}

/**
 * 完成练习
 * @param {string} practiceId 练习ID
 */
export const finishPractice = (practiceId) => {
  return post(`/contests/practice/${practiceId}/finish`, {}, { loading: false, showError: false })
}

/**
 * 获取练习结果
 * @param {string} practiceId 练习ID
 */
export const getPracticeResult = (practiceId) => {
  return get(`/contests/practice/${practiceId}/result`, {}, { loading: false, showError: false })
}

/**
 * 获取练习历史
 */
export const getPracticeHistory = () => {
  return get('/contests/practice/history', {}, { loading: false, showError: false })
}

// ========== 旧接口别名（兼容层） ==========

/**
 * @deprecated 请使用 registerContest
 */
export const signupContest = (contestId, realName, idCard, phone) => {
  return registerContest(contestId, { realName, idCard, phone })
}

/**
 * @deprecated 请使用 getContestHistory
 */
export const getPastContests = getContestHistory
