import { post, get } from './request'
import { cache } from '../utils/cache'

/**
 * 用户注册
 * @param {string} phone 手机号
 * @param {string} password 密码
 * @param {string} nickname 昵称
 * @param {string} captchaCode 短信验证码
 */
export const register = (phone, password, nickname, captchaCode) => {
  return post('/auth/register', {
    username: `user_${phone}`,
    phone,
    password,
    nickname,
    captchaCode
  })
}

/**
 * 用户登录
 * @param {string} phone 手机号
 * @param {string} password 密码
 */
export const login = (phone, password) => {
  const username = /^1[3-9]\d{9}$/.test(phone) ? `user_${phone}` : phone
  return post('/auth/login', { username, password })
}

/**
 * 手机验证码登录
 * @param {string} phone 手机号
 * @param {string} code 短信验证码
 */
export const smsLogin = (phone, code) => {
  return post('/auth/sms-login', { phone, code })
}

/**
 * 刷新 Token
 */
export const refreshToken = () => {
  return post('/auth/refresh', {}, {
    header: {
      'X-Refresh-Token': cache.get('refreshToken') || ''
    }
  })
}

/**
 * 退出登录
 */
export const logout = () => {
  return post('/auth/logout')
}

/**
 * 验证 Token 有效性
 * 注意：API 文档未定义此接口，待后端确认。
 */
export const verifyToken = () => {
  return post('/auth/verify')
}

/**
 * 获取图形验证码
 */
export const getCaptcha = () => {
  return get('/auth/captcha')
}

/**
 * 发送短信验证码
 * @param {string} phone 手机号
 */
export const sendSmsCode = (phone) => {
  return post('/auth/sms-code', { phone })
}

/**
 * 重置密码
 * 注意：API 文档未定义此接口，待后端确认。
 * @param {string} phone 手机号
 * @param {string} captcha 验证码
 * @param {string} password 新密码
 */
export const resetPassword = (phone, captcha, password) => {
  return post('/auth/reset-password', { phone, captcha, password })
}
