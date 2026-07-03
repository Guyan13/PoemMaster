import { get, post, put, del, upload } from './request'

/**
 * 获取当前用户信息
 */
export const getMyInfo = (options = {}) => {
  return get('/users/me', {}, options)
}

/**
 * 获取指定用户信息（无 userId 时返回当前用户）
 * @param {string} [userId] 用户ID
 */
export const getUserInfo = (userId) => {
  if (!userId) {
    return getMyInfo()
  }
  return get(`/users/${userId}`)
}

/**
 * 更新当前用户资料
 * @param {object} data 要更新的字段
 */
export const updateProfile = (data) => {
  return put('/users/me', data)
}

/**
 * 关注用户
 * @param {string} userId 用户ID
 */
export const followUser = (userId) => {
  return post(`/users/${userId}/follow`, {}, { loading: false, showError: false })
}

/**
 * 取消关注用户
 * @param {string} userId 用户ID
 */
export const unfollowUser = (userId) => {
  return del(`/users/${userId}/follow`, {}, { loading: false, showError: false })
}

/**
 * 获取我的关注列表
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getFollowing = (page = 1, size = 20) => {
  return get('/users/me/following', { page, size }, { loading: false, showError: false })
}

/**
 * 获取我的粉丝列表
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getFollowers = (page = 1, size = 20) => {
  return get('/users/me/followers', { page, size }, { loading: false, showError: false })
}

/**
 * 获取我的收藏列表
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getFavorites = (page = 1, size = 20, targetType) => {
  return get('/users/me/favorites', { page, size, targetType }, { loading: false, showError: false })
}

/**
 * 删除收藏
 * @param {string|number} favoriteId 收藏ID
 */
export const removeFavorite = (favoriteId) => {
  return del(`/favorites/${favoriteId}`, {}, { loading: false, showError: false })
}

/**
 * 获取我的创作列表
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getCreations = (page = 1, size = 20) => {
  return get('/users/me/creations', { page, size }, { loading: false, showError: false })
}

/**
 * 创建我的创作
 * @param {object} data 创作数据
 */
export const createCreation = (data) => {
  return post('/users/me/creations', data, { loading: false, showError: false })
}

/**
 * 更新我的创作
 * @param {string|number} creationId 创作ID
 * @param {object} data 更新数据
 */
export const updateCreation = (creationId, data) => {
  return put(`/users/me/creations/${creationId}`, data, { loading: false, showError: false })
}

/**
 * 删除我的创作
 * @param {string|number} creationId 创作ID
 */
export const deleteCreation = (creationId) => {
  return del(`/users/me/creations/${creationId}`, {}, { loading: false, showError: false })
}

/**
 * 获取我的帖子列表
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getMyPosts = (page = 1, size = 20) => {
  return get('/users/me/posts', { page, size }, { loading: false, showError: false })
}

/**
 * 获取我的学习记录
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getRecords = (page = 1, size = 20) => {
  return get('/users/me/records', { page, size }, { loading: false, showError: false })
}

/**
 * 获取我的学习计划列表
 */
export const getPlanList = () => {
  return get('/users/me/plans', {}, { loading: false, showError: false })
}

/**
 * 创建学习计划
 * @param {object} data 计划数据
 */
export const createPlan = (data) => {
  return post('/users/me/plans', data, { loading: false, showError: false })
}

/**
 * 更新学习计划
 * @param {string} planId 计划ID
 * @param {object} data 更新数据
 */
export const updatePlan = (planId, data) => {
  return put(`/users/me/plans/${planId}`, data, { loading: false, showError: false })
}

/**
 * 删除学习计划
 * @param {string} planId 计划ID
 */
export const deletePlan = (planId) => {
  return del(`/users/me/plans/${planId}`, {}, { loading: false, showError: false })
}

/**
 * 获取我的排行榜信息
 * @param {object} [params] 筛选参数 { level, regionType, regionCode }
 */
export const getRankings = (params = {}, options = {}) => {
  return get('/users/me/rankings', params, { loading: false, showError: false, ...options })
}

/**
 * 获取我的成就列表
 */
export const getAchievements = () => {
  return get('/users/me/achievements', {}, { loading: false, showError: false })
}

/**
 * 领取成就奖励
 * @param {string} achievementId 成就ID
 */
export const claimAchievement = (achievementId) => {
  return post(`/users/me/achievements/${achievementId}/claim`, {}, { loading: false, showError: false })
}

/**
 * 获取我的近期动态
 */
export const getRecentActivity = () => {
  return get('/users/me/recent-activity', {}, { loading: false, showError: false })
}

/**
 * 实名认证
 * @param {string} realName 真实姓名
 * @param {string} idCard 身份证号
 * @param {string} phone 手机号
 */
export const identityVerify = (realName, idCard, phone) => {
  return post('/users/me/identity-verify', { realName, idCard, phone })
}

/**
 * 获取实名认证状态
 */
export const getIdentityVerifyStatus = () => {
  return get('/users/me/identity-verify/status')
}

/**
 * 获取用户设置（消息推送开关、字体大小等）
 */
export const getUserSettings = () => {
  return get('/users/me/settings')
}

/**
 * 更新用户设置
 * @param {object} settings 设置对象
 */
export const updateUserSettings = (settings) => {
  return put('/users/me/settings', settings)
}

/**
 * 上传头像
 * @param {string} filePath 图片临时路径
 */
export const uploadAvatar = (filePath) => {
  return upload('/users/me/avatar', filePath, 'avatar')
}

// ========== 旧接口别名（兼容层） ==========

/**
 * @deprecated 请使用 getFollowing
 */
export const getFollowList = getFollowing

/**
 * @deprecated 请使用 getFollowers
 */
export const getFanList = getFollowers

/**
 * @deprecated 请使用 getFavorites
 */
export const getFavoritePoems = getFavorites

/**
 * @deprecated 请使用 getRecords
 */
export const getStudyHistory = getRecords

/**
 * @deprecated 请使用 getRankings({ level, regionType, regionCode })
 */
export const getRegionalRanking = (level, regionType, regionCode) => {
  return getRankings({ level, regionType, regionCode })
}

/**
 * @deprecated 请使用 getRankings({ type: 'global' })
 */
export const getGlobalRanking = (type) => {
  return getRankings({ type: 'global', subtype: type })
}
