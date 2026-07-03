import { get, post, put } from './request'

// ==================== 城市探索 ====================

/**
 * 获取城市列表
 */
export const getCityList = () => {
  return get('/map/cities', {}, { loading: false, showError: false })
}

/**
 * 获取城市详情
 * @param {string} cityCode 城市编码
 */
export const getCityDetail = (cityCode) => {
  return get(`/map/cities/${cityCode}`, {}, { loading: false, showError: false })
}

/**
 * 解锁城市
 * @param {string} cityCode 城市编码
 */
export const unlockCity = (cityCode, location = {}) => {
  return post(`/map/cities/${cityCode}/unlock`, {
    latitude: location.latitude,
    longitude: location.longitude
  }, { loading: false, showError: false })
}

/**
 * 开始城市挑战
 * @param {string} cityCode 城市代码
 */
export const startCityChallenge = (cityCode, data = {}) => {
  return post(`/map/cities/${cityCode}/challenge/start`, data, { loading: false, showError: false })
}

/**
 * 提交挑战答案
 * @param {string} challengeId 挑战ID
 * @param {string} answer 答案
 */
export const submitChallengeAnswer = (challengeId, answer, questionId) => {
  const payload = typeof answer === 'object' ? { challengeId, ...answer } : { challengeId, questionId, answer }
  return post('/map/challenge/submit', payload, { loading: false, showError: false })
}

/**
 * 完成挑战
 * @param {string} challengeId 挑战ID
 */
export const finishChallenge = (challengeId, data = {}) => {
  return post(`/map/challenge/${challengeId}/finish`, data, { loading: false, showError: false })
}

/**
 * 获取挑战结果
 * @param {string} challengeId 挑战ID
 */
export const getChallengeResult = (challengeId) => {
  return get(`/map/challenge/${challengeId}/result`, {}, { loading: false, showError: false })
}

// ==================== 组队 ====================

/**
 * 获取队伍列表
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getTeamList = (page = 1, size = 20) => {
  return get('/map/teams', { page, size }, { loading: false, showError: false })
}

/**
 * 创建队伍
 * @param {object} data 队伍信息 { name, ... }
 */
export const createTeam = (data) => {
  const name = data.name || data.teamName || '诗词小队'
  return post(`/map/teams?name=${encodeURIComponent(name)}`, {}, { loading: false, showError: false })
}

/**
 * 加入队伍
 * @param {string} teamId 队伍ID
 * @param {string} [inviteCode] 邀请码
 */
export const joinTeam = (teamId, inviteCode) => {
  return post(`/map/teams/${teamId}/join?inviteCode=${encodeURIComponent(inviteCode || '')}`, {}, { loading: false, showError: false })
}

/**
 * 通过邀请码加入队伍
 * @param {string} inviteCode 邀请码
 */
export const joinTeamByCode = (inviteCode) => {
  return post('/map/teams/join-by-code', { inviteCode }, { loading: false, showError: false })
}

/**
 * 离开队伍
 */
export const leaveTeam = () => {
  return post('/map/teams/leave', {}, { loading: false, showError: false })
}

/**
 * 获取我的队伍
 */
export const getMyTeam = () => {
  return get('/map/teams/my', {}, { loading: false, showError: false })
}

/**
 * 更新队伍信息
 * @param {object} data 队伍数据
 */
export const updateTeam = (data) => {
  const teamId = data.teamId || data.id
  const name = data.name || data.teamName || ''
  return put(`/map/teams?teamId=${encodeURIComponent(teamId)}&name=${encodeURIComponent(name)}`, {}, { loading: false, showError: false })
}

/**
 * 邀请成员
 * @param {string} userId 用户ID
 */
export const inviteMember = (userId) => {
  return post('/map/teams/invite', { userId }, { loading: false, showError: false })
}

/**
 * 移除成员
 * @param {string} userId 用户ID
 */
export const removeMember = (teamId, memberUserId, action) => {
  if (action === 'leave') return post('/map/teams/leave', {}, { loading: false, showError: false })
  if (action === 'disband') return post(`/map/teams/${teamId}/dissolve`, {}, { loading: false, showError: false })
  return post(`/map/teams/remove?teamId=${encodeURIComponent(teamId)}&memberUserId=${encodeURIComponent(memberUserId || teamId)}`, {}, { loading: false, showError: false })
}

// ==================== 排行榜 ====================

/**
 * 获取地图排行榜
 */
export const getMapRankings = () => {
  return get('/map/rankings', {}, { loading: false, showError: false })
}

/**
 * 匹配地图攻城对局
 * @param {object} data 匹配配置 { cityId, teamId, mode, matchType }
 */
export const createMapRoom = (data = {}) => {
  return post('/map/rooms', data, { loading: false, showError: false })
}

/**
 * 获取我的房间状态
 */
export const getMyRoom = () => {
  return get('/map/rooms/my', {}, { loading: false, showError: false })
}

/**
 * 准备
 */
export const readyMapRoom = () => {
  return post('/map/rooms/ready', {}, { loading: false, showError: false })
}

// ==================== 免票景点 ====================

/**
 * 获取免票景点列表
 */
export const getFreeTickets = () => {
  return get('/map/free-tickets', {}, { loading: false, showError: false })
}

/**
 * 获取免票景点详情
 * @param {string} spotId 景点ID
 */
export const getFreeTicketDetail = (spotId) => {
  return get(`/map/free-tickets/${spotId}`, {}, { loading: false, showError: false })
}

/**
 * 提交免票景点背诵填空答案
 * @param {string} spotId 景点ID
 * @param {object} data 答题数据 { taskId, answer }
 */
export const submitFreeTicketTask = (spotId, data) => {
  return post(`/map/free-tickets/${spotId}/submit`, data, { loading: false, showError: false })
}

/**
 * 领取免票
 * @param {string} spotId 景点ID
 */
export const claimFreeTicket = (spotId) => {
  return post(`/map/free-tickets/${spotId}/claim`, {}, { loading: false, showError: false })
}

// ========== 旧接口别名（兼容层） ==========

/**
 * @deprecated 请使用 getCityList
 */
export const getMapCities = getCityList

/**
 * @deprecated 请使用 getMyTeam
 */
export const getTeamInfo = getMyTeam

/**
 * @deprecated 请使用 getMapRankings
 */
export const getTeamRanking = getMapRankings

/**
 * @deprecated 城市诗词数据请调用 getCityDetail
 */
export const getCityPoems = getCityDetail
