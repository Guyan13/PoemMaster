import { get, post, put, del } from './request'

// ==================== 帖子 ====================

/**
 * 获取帖子列表（全站动态/广场）
 * @param {object} [params] 筛选参数 { type, page, size }
 */
export const getPostList = (params = {}, options = {}) => {
  const { type, ...rest } = params
  return get('/interactions/posts', { sortBy: params.sortBy || type || 'time', ...rest }, options)
}

/**
 * 获取帖子详情
 * @param {string} postId 帖子ID
 */
export const getPostDetail = (postId) => {
  return get(`/interactions/posts/${postId}`, {}, { loading: false, showError: false })
}

/**
 * 发布帖子
 * @param {object} data 帖子内容
 */
export const createPost = (data) => {
  return post('/interactions/posts', {
    postType: data.postType || data.type || 'share',
    title: data.title,
    content: data.content,
    tags: Array.isArray(data.tags) ? data.tags.join(',') : data.tags,
    mediaUrls: Array.isArray(data.mediaUrls || data.images) ? JSON.stringify(data.mediaUrls || data.images) : data.mediaUrls
  }, { loading: false, showError: false })
}

/**
 * 删除帖子
 * @param {string} postId 帖子ID
 */
export const deletePost = (postId) => {
  return del(`/interactions/posts/${postId}`, {}, { loading: false, showError: false })
}

/**
 * 帖子点赞
 * @param {string} postId 帖子ID
 */
export const likePost = (postId) => {
  return post(`/interactions/posts/${postId}/likes`, {}, { loading: false, showError: false })
}

/**
 * 取消帖子点赞
 * @param {string} postId 帖子ID
 */
export const unlikePost = (postId) => {
  return del(`/interactions/posts/${postId}/likes`, {}, { loading: false, showError: false })
}

/**
 * 分享帖子
 * @param {string} postId 帖子ID
 */
export const sharePost = (postId) => {
  return post(`/interactions/posts/${postId}/share`, {}, { loading: false, showError: false })
}

/**
 * 举报帖子
 * 注意：此接口 API 文档缺失，待后端补充。
 * @param {string} postId 帖子ID
 * @param {object} data 举报信息 { reason, description }
 */
export const reportPost = (postId, data) => {
  return post(`/interactions/posts/${postId}/report`, data, { loading: false, showError: false })
}

// ==================== 评论 ====================

/**
 * 发表评论
 * @param {string} postId 帖子ID
 * @param {string} content 评论内容
 * @param {string} [replyTo] 回复目标评论ID
 */
export const createComment = (postId, content, replyTo) => {
  return post(`/interactions/posts/${postId}/comments`, { content, replyTo }, { loading: false, showError: false })
}

/**
 * 获取评论列表
 * @param {string} postId 帖子ID
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getComments = (postId, page = 1, size = 20) => {
  return get(`/interactions/posts/${postId}/comments`, { page, size }, { loading: false, showError: false })
}

/**
 * 评论点赞
 * @param {string} commentId 评论ID
 */
export const likeComment = (commentId) => {
  return post(`/interactions/comments/${commentId}/likes`, {}, { loading: false, showError: false })
}

/**
 * 删除评论
 * @param {string} commentId 评论ID
 */
export const deleteComment = (commentId) => {
  return del(`/interactions/comments/${commentId}`, {}, { loading: false, showError: false })
}

// ==================== 搜索 ====================

/**
 * 社区搜索
 * @param {string} keyword 关键词
 */
export const searchPosts = (keyword) => {
  return get('/interactions/search', { keyword }, { loading: false, showError: false })
}

// ==================== 通知 ====================

/**
 * 获取通知列表
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getNotifications = (page = 1, size = 20) => {
  return get('/interactions/notifications', { page, size }, { loading: false, showError: false })
}

/**
 * 标记单条通知已读
 * @param {string} id 通知ID
 */
export const markNotificationRead = (id) => {
  return put(`/interactions/notifications/${id}/read`, {}, { loading: false, showError: false })
}

/**
 * 标记全部通知已读
 */
export const markAllNotificationsRead = () => {
  return put('/interactions/notifications/read-all', {}, { loading: false, showError: false })
}

/**
 * 获取未读通知数
 */
export const getUnreadCount = (options = {}) => {
  return get('/interactions/notifications/unread-count', {}, options)
}

// ========== 旧接口别名（兼容层） ==========

/**
 * @deprecated 请使用 getPostList
 */
export const getFeedList = (page = 1, size = 20) => {
  return getPostList({ type: 'hot', page, size })
}

/**
 * @deprecated 请使用 createComment
 */
export const commentPost = createComment

/**
 * @deprecated 请使用 getPostList
 */
export const getSocialContent = ({ type = 'hot', page = 1, size = 20 } = {}) => {
  return getPostList({ type, page, size })
}

/**
 * @deprecated 请使用 likePost / unlikePost
 */
export const likeContent = likePost

/**
 * @deprecated 请使用 sharePost
 */
export const shareContent = sharePost
