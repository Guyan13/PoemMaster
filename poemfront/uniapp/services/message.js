import { get, post, del } from './request'

/**
 * 获取私信会话列表
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getConversations = (page = 1, size = 20) => {
  return get('/messages/conversations', { page, size }, { loading: false, showError: false })
}

/**
 * 获取私信详情（与某用户的聊天记录）
 * @param {string} targetUserId 对方用户ID
 * @param {number} [page=1] 页码
 * @param {number} [size=50] 每页数量
 */
export const getMessages = (targetUserId, page = 1, size = 50) => {
  return get(`/messages/conversation/${targetUserId}`, { page, size }, { loading: false, showError: false })
}

/**
 * 发送私信
 * @param {string} targetUserId 对方用户ID
 * @param {string} content 消息内容
 * @param {string} [type='text'] 消息类型 (text/image/audio)
 */
export const sendMessage = (targetUserId, content, type = 'text') => {
  return post('/messages', { toUserId: Number(targetUserId), content }, { loading: false, showError: false })
}

/**
 * 删除私信会话
 * @param {string} targetUserId 对方用户ID
 */
export const deleteConversation = (targetUserId) => {
  return del(`/messages/conversations/${targetUserId}`, {}, { loading: false, showError: false })
}

/**
 * 获取未读私信总数
 */
export const getUnreadMessageCount = () => {
  return get('/messages/unread-count', {}, { loading: false, showError: false })
}

/**
 * 标记会话已读
 * @param {string} targetUserId 对方用户ID
 */
export const markConversationRead = (messageId) => {
  return post(`/messages/${messageId}/read`, {}, { loading: false, showError: false })
}

export const markMessageRead = markConversationRead
