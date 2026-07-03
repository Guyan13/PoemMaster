const STORAGE_PREFIX = 'poem_'

const getKey = (key) => `${STORAGE_PREFIX}${key}`

export const cache = {
  set(key, value, expireMinutes = 60) {
    const data = {
      value,
      expire: expireMinutes ? Date.now() + expireMinutes * 60 * 1000 : null
    }
    try {
      uni.setStorageSync(getKey(key), JSON.stringify(data))
      return true
    } catch (e) {
      console.error('cache set error:', e)
      return false
    }
  },

  get(key) {
    try {
      const data = uni.getStorageSync(getKey(key))
      if (!data) return null
      
      const parsed = JSON.parse(data)
      if (parsed.expire && Date.now() > parsed.expire) {
        uni.removeStorageSync(getKey(key))
        return null
      }
      return parsed.value
    } catch (e) {
      console.error('cache get error:', e)
      return null
    }
  },

  remove(key) {
    try {
      uni.removeStorageSync(getKey(key))
      return true
    } catch (e) {
      console.error('cache remove error:', e)
      return false
    }
  },

  clear() {
    try {
      const keys = uni.getStorageInfoSync().keys || []
      keys.forEach(key => {
        if (key.startsWith(STORAGE_PREFIX)) {
          uni.removeStorageSync(key)
        }
      })
      return true
    } catch (e) {
      console.error('cache clear error:', e)
      return false
    }
  },

  has(key) {
    try {
      const data = uni.getStorageSync(getKey(key))
      return !!data
    } catch (e) {
      return false
    }
  }
}

export default cache