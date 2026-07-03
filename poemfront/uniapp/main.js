import { createSSRApp } from 'vue'
import { createPinia } from 'pinia'
import App from './App.vue'

let isRoutingToError = false

const getErrorMessage = (error) => error?.message || error?.errMsg || String(error || '')

const isIgnorableUniError = (error) => {
  const message = getErrorMessage(error)
  return [
    'setNavigationBarColor:fail page not found',
    'setBackgroundColor:fail page not found',
    'pauseBackgroundAudio is not a function'
  ].some(item => message.includes(item))
}

const routeToErrorPage = (error, info = '') => {
  if (isRoutingToError || typeof uni === 'undefined' || isIgnorableUniError(error)) return
  isRoutingToError = true

  const message = encodeURIComponent(getErrorMessage(error) || '页面发生异常，请返回首页或稍后重试。')
  const title = encodeURIComponent(info ? '页面运行异常' : '页面暂时不可用')

  setTimeout(() => {
    const url = `/pages/error?type=error&title=${title}&message=${message}`
    uni.navigateTo({
      url,
      fail: () => uni.reLaunch({ url }),
      complete: () => {
        isRoutingToError = false
      }
    })
  }, 0)
}

export function createApp() {
  const app = createSSRApp(App)
  const pinia = createPinia()
  app.use(pinia)

  app.config.errorHandler = (error, instance, info) => {
    if (isIgnorableUniError(error)) return
    console.error('Global Vue error:', error, info)
    routeToErrorPage(error, info)
  }

  // #ifdef H5
  if (typeof window !== 'undefined' && !window.__poemmasterUnhandledRejection__) {
    window.__poemmasterUnhandledRejection__ = true
    window.addEventListener('unhandledrejection', (event) => {
      if (isIgnorableUniError(event.reason)) {
        event.preventDefault()
        return
      }
      console.error('Unhandled promise rejection:', event.reason)
      routeToErrorPage(event.reason)
    })
  }
  // #endif

  return { app }
}
