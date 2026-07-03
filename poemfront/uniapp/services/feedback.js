import { get, post } from './request'

/**
 * 提交反馈
 * @param {object} data 反馈内容 { type, title, content, images, contact }
 */
export const submitFeedback = (data) => {
  const content = typeof data === 'string' ? data : data.content
  return post('/feedback', { content: content || '' })
}

/**
 * 获取我的反馈列表
 * @param {number} [page=1] 页码
 * @param {number} [size=20] 每页数量
 */
export const getMyFeedback = (page = 1, size = 20) => {
  return get('/feedback', { page, size })
}

/**
 * 获取反馈详情
 * @param {string} feedbackId 反馈ID
 */
export const getFeedbackDetail = (feedbackId) => {
  return get(`/feedback/${feedbackId}`)
}

/**
 * 获取常见问题列表
 * 注意：此接口 API 文档未定义，待后端确认。
 */
export const getFAQ = () => {
  return get('/feedback/faq')
}

/**
 * 获取客服联系方式
 * 注意：此接口 API 文档未定义，待后端确认。
 */
export const getServiceContact = () => {
  return get('/feedback/contact')
}
