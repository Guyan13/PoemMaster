import { cache } from '../utils/cache'

// 全量 Spring 模式：所有接口统一请求 ECS Spring 后端
const ECS_HOST = '8.141.96.143'
const DEFAULT_SPRING_BASE_URL = `http://${ECS_HOST}/api/v1`
const PRODUCTION_BASE_URL = DEFAULT_SPRING_BASE_URL

const getSpringBaseUrl = () => {
  try {
    const customBaseUrl = uni.getStorageSync('springBaseUrl')
    if (customBaseUrl) return String(customBaseUrl).replace(/\/$/, '')
  } catch (e) {}

  return DEFAULT_SPRING_BASE_URL
}

const getDevBaseUrl = (url, method = 'GET') => {
  return getSpringBaseUrl()
}

const TIMEOUT = 10000

const getRequestErrorMessage = (err, statusCode) => {
  const rawMessage = err?.message || err?.errMsg || ''

  if (statusCode === 401) return '登录已过期，请重新登录'
  if (statusCode === 404) return '内容不存在或已下线，请返回上一页'
  if (statusCode >= 500) return '服务暂时不可用，请稍后重试'
  if (rawMessage.includes('timeout')) return '请求超时，请检查网络后重试'
  if (rawMessage.includes('fail') || rawMessage.includes('abort')) return '网络连接异常，请检查网络后重试'
  return rawMessage || '请求失败，请稍后重试'
}

const showRequestError = (message, showError) => {
  if (!showError) return
  uni.showToast({ title: message, icon: 'none', duration: 2600 })
}

const getCurrentUserInfo = () => {
  return cache.get('userInfo') || {}
}

const request = async (options) => {
  const {
    url,
    method = 'GET',
    data = {},
    header = {},
    timeout = TIMEOUT,
    loading = true,
    showError = true
  } = options

  const token = cache.get('token')
  const isGuest = cache.get('isGuest') === 'true'
  const userInfo = getCurrentUserInfo()

  const defaultHeader = {
    'Content-Type': 'application/json',
    ...(token && !isGuest ? { Authorization: `Bearer ${token}` } : {})
  }

  const baseUrl = getSpringBaseUrl()

  if (loading) {
    uni.showLoading({ title: '加载中', mask: true })
  }

  return new Promise((resolve, reject) => {
    const reqHeader = { ...defaultHeader, ...header }
    const reqData = (reqHeader['Content-Type'] === 'application/json' && typeof data === 'object')
      ? JSON.stringify(data)
      : data
    uni.request({
      url: baseUrl + url,
      method,
      data: reqData,
      header: reqHeader,
      timeout,
      success: (res) => {
        if (loading) {
          uni.hideLoading()
        }

        if (res.statusCode === 200) {
          const { code, message, data } = res.data
          if (code === 200) {
            resolve(data)
          } else if (code === 401) {
            cache.remove('token')
            cache.remove('userInfo')
            uni.navigateTo({ url: '/pages/login/index' })
            const errorMessage = getRequestErrorMessage(null, 401)
            showRequestError(errorMessage, showError)
            reject(new Error(errorMessage))
          } else {
            const errorMessage = getRequestErrorMessage(new Error(message), res.statusCode)
            showRequestError(errorMessage, showError)
            reject(new Error(errorMessage))
          }
        } else {
          let serverMsg = ''
          try {
            const body = typeof res.data === 'string' ? JSON.parse(res.data) : res.data
            serverMsg = body?.message || body?.msg || ''
          } catch (e) {}
          const errorMessage = serverMsg || getRequestErrorMessage(null, res.statusCode)
          showRequestError(errorMessage, showError)
          reject(new Error(errorMessage))
        }
      },
      fail: (err) => {
        if (loading) {
          uni.hideLoading()
        }
        const errorMessage = getRequestErrorMessage(err)
        showRequestError(errorMessage, showError)
        reject(new Error(errorMessage))
      }
    })
  })
}

export const get = (url, data = {}, options = {}) => {
  return request({ url, method: 'GET', data, ...options })
}

export const post = (url, data = {}, options = {}) => {
  return request({ url, method: 'POST', data, ...options })
}

export const put = (url, data = {}, options = {}) => {
  return request({ url, method: 'PUT', data, ...options })
}

export const del = (url, data = {}, options = {}) => {
  return request({ url, method: 'DELETE', data, ...options })
}

export const upload = (url, filePath, name = 'file') => {
  const token = cache.get('token')
  const isGuest = cache.get('isGuest') === 'true'

  const baseUrl = getSpringBaseUrl()

  return new Promise((resolve, reject) => {
    uni.uploadFile({
      url: baseUrl + url,
      filePath,
      name,
      header: {
        ...(token && !isGuest ? { Authorization: `Bearer ${token}` } : {})
      },
      success: (res) => {
        try {
          const result = JSON.parse(res.data)
          if (result.code === 200) {
            resolve(result.data)
          } else {
            reject(new Error(result.message || '上传失败'))
          }
        } catch (e) {
          reject(new Error('上传失败'))
        }
      },
      fail: (err) => {
        reject(new Error(err.errMsg || '上传失败'))
      }
    })
  })
}

export default request
