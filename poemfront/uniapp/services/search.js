import { del, get } from './request'

/**
 * 全站搜索
 * @param {string} keyword 关键词
 * @param {object} [options] 选项 { type: 'poetry'|'user'|'post'|'all', page, size }
 */
export const searchAll = (keyword, options = {}) => {
  return get('/search', { keyword, ...options }, { loading: false, showError: false })
}

/**
 * 获取搜索建议（自动补全）
 * 注意：此接口 API 文档未定义，待后端确认。
 * @param {string} keyword 关键词
 */
export const getSearchSuggestions = (keyword) => {
  return get('/search/suggest', { keyword }, { loading: false, showError: false })
}

/**
 * 获取热门搜索
 * 注意：此接口 API 文档未定义，待后端确认。
 */
export const getHotSearch = () => {
  return get('/search/hot', {}, { loading: false, showError: false })
}

/**
 * 获取搜索历史（本地缓存，仅供前端使用）
 * 注意：此接口 API 文档未定义，待后端确认。
 * @param {number} [limit=10] 返回条数
 */
export const getSearchHistory = (limit = 10) => {
  return get('/search/history', { limit }, { loading: false, showError: false })
}

/**
 * 清除搜索历史
 * 注意：此接口 API 文档未定义，待后端确认。
 */
export const clearSearchHistory = () => {
  return del('/search/history', {}, { loading: false, showError: false })
}
