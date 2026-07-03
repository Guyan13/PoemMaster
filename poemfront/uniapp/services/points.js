import { get, post } from './request'

// ==================== 积分 ====================

/**
 * 获取积分余额
 */
export const getPointsBalance = () => {
  return get('/points/balance', {}, { loading: false, showError: false })
}

/**
 * 获取积分变动日志
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getPointsLogs = (page = 1, size = 20) => {
  return get('/points/logs', { page, size }, { loading: false, showError: false })
}

/**
 * 获取积分任务
 */
export const getPointTasks = () => {
  return get('/points/tasks', {}, { loading: false, showError: false })
}

/**
 * 领取积分任务奖励
 * @param {string|number} taskId 任务ID
 */
export const claimPointTask = (taskId) => {
  return post(`/points/tasks/${taskId}/claim`, {}, { loading: false, showError: false })
}

/**
 * 同步本地积分到后端
 * @param {number} points 积分数
 */
export const syncPoints = (points) => {
  return post(`/points/sync?points=${encodeURIComponent(points)}`, {}, { loading: false, showError: false })
}

// ==================== 商城 ====================

/**
 * 获取商城商品列表
 * @param {object} [params] 筛选参数 { category, page, size }
 */
export const getShopItems = (params = {}) => {
  return get('/shop/items', params, { loading: false, showError: false })
}

/**
 * 兑换商品
 * @param {string} itemId 商品ID
 * @param {object} [data] 兑换附加信息
 */
export const exchangeItem = (itemId, data = {}) => {
  return post(`/shop/items/${itemId}/exchange`, data, { loading: false, showError: false })
}

/**
 * 获取兑换记录
 */
export const getExchangeRecords = (page = 1, size = 20) => {
  return get('/shop/exchange-records', { page, size }, { loading: false, showError: false })
}
