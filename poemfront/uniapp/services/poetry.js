import { get, post, del } from './request'

/**
 * 获取诗词库列表（支持筛选/分页）
 * @param {object} [params] 筛选参数
 */
export const getPoetryList = (params = {}) => {
  return get('/poetry', params)
}

/**
 * 获取诗词详情
 * @param {string} id 诗词ID
 */
export const getPoetryDetail = (id) => {
  return get(`/poetry/${id}`)
}

/**
 * 搜索诗词
 * @param {string} keyword 关键词
 */
export const searchPoetry = (keyword) => {
  return get('/poetry/search', { keyword })
}

/**
 * 获取每日推荐诗词
 */
export const getDailyPoetry = (options = {}) => {
  return get('/recommends/daily', {}, options)
}

/**
 * 获取推荐诗词列表
 */
export const getRecommendedPoetry = () => {
  return get('/poetry/recommend')
}

/**
 * 收藏诗词
 * @param {number} poetryId
 */
export const collectPoetry = (poetryId) => {
  return post('/favorites', { targetType: 'poetry', targetId: poetryId })
}

/**
 * 取消收藏诗词
 * @param {number} favoriteId
 */
export const cancelCollectPoetry = (favoriteId) => {
  return del(`/favorites/${favoriteId}`)
}

/**
 * 点赞诗词
 * @param {number} poetryId
 */
export const likePoetry = (poetryId) => {
  return post(`/poetry/${poetryId}/like`)
}

/**
 * 取消点赞诗词
 * @param {number} poetryId
 */
export const unlikePoetry = (poetryId) => {
  return del(`/poetry/${poetryId}/like`)
}

/**
 * 按朝代获取诗词
 * @param {string} dynasty 朝代
 */
export const getPoetryByDynasty = (dynasty) => {
  return get(`/poetry/dynasty/${dynasty}`)
}

/**
 * 按标签获取诗词
 * @param {string} tag 标签
 */
export const getPoetryByTag = (tag) => {
  return get(`/poetry/tag/${tag}`)
}

/**
 * 随机获取一首诗词
 */
export const getRandomPoetry = () => {
  return get('/poetry/random')
}
