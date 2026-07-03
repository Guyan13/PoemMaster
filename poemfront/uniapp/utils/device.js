export const isIOS = () => {
  const platform = uni.getSystemInfoSync().platform
  return platform === 'ios'
}

export const isAndroid = () => {
  const platform = uni.getSystemInfoSync().platform
  return platform === 'android'
}

export const isH5 = () => {
  #ifdef H5
  return true
  #endif
  return false
}

export const isWeChat = () => {
  #ifdef MP-WEIXIN
  return true
  #endif
  return false
}

export const getSystemInfo = () => {
  try {
    return uni.getSystemInfoSync()
  } catch (e) {
    return {}
  }
}

export const getScreenWidth = () => {
  const info = getSystemInfo()
  return info.windowWidth || 375
}

export const getScreenHeight = () => {
  const info = getSystemInfo()
  return info.windowHeight || 667
}

export const getStatusBarHeight = () => {
  const info = getSystemInfo()
  return info.statusBarHeight || 44
}

export const getSafeAreaInset = () => {
  const info = getSystemInfo()
  return info.safeAreaInsets || { top: 0, right: 0, bottom: 0, left: 0 }
}

export const getBottomSafeHeight = () => {
  const inset = getSafeAreaInset()
  return inset.bottom || 0
}

export const getNavigationBarHeight = () => {
  return getStatusBarHeight() + 44
}

export const getDevicePixelRatio = () => {
  const info = getSystemInfo()
  return info.pixelRatio || 2
}

export const setNavigationBarColor = (bgColor, frontColor = 'white') => {
  if (typeof uni.setNavigationBarColor !== 'function') return
  try {
    const result = uni.setNavigationBarColor({
      frontColor,
      backgroundColor: bgColor,
      fail: () => {}
    })
    if (result && typeof result.catch === 'function') result.catch(() => {})
  } catch (e) {}
}

export const showToast = (title, icon = 'none', duration = 2000) => {
  uni.showToast({
    title,
    icon,
    duration
  })
}

export const showLoading = (title = '加载中') => {
  uni.showLoading({
    title,
    mask: true
  })
}

export const hideLoading = () => {
  uni.hideLoading()
}

export const showModal = (title, content, options = {}) => {
  return new Promise((resolve) => {
    uni.showModal({
      title,
      content,
      confirmText: options.confirmText || '确定',
      cancelText: options.cancelText || '取消',
      confirmColor: options.confirmColor || '#8B4513',
      success: (res) => {
        resolve(res.confirm)
      }
    })
  })
}

export const copyText = (text, successMsg = '复制成功') => {
  uni.setClipboardData({
    data: text,
    success: () => {
      showToast(successMsg)
    }
  })
}
