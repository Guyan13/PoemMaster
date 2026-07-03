import { cache } from './cache'

const hasValue = (value) => value !== '' && value !== null && value !== undefined

const pickUserId = (user = {}) => user.id ?? user.userId ?? user.phone ?? user.mobile ?? user.username ?? user.nickname

export const getCurrentUserId = () => {
  const user = cache.get('userInfo')
  const id = pickUserId(user || {})
  if (id === 0 || id === '0') return 'guest'
  return hasValue(id) ? String(id) : 'guest'
}

export const userStorageKey = (key) => `${key}__u_${getCurrentUserId()}`

export const getUserStorage = (key, fallback = null) => {
  try {
    const userId = getCurrentUserId()
    const scopedKey = `${key}__u_${userId}`
    const scoped = uni.getStorageSync(scopedKey)
    if (hasValue(scoped)) return scoped

    const legacyOwnerKey = `${key}__legacy_owner`
    const legacyOwner = uni.getStorageSync(legacyOwnerKey)
    const legacy = uni.getStorageSync(key)
    if (hasValue(legacy) && (!hasValue(legacyOwner) || legacyOwner === userId)) {
      uni.setStorageSync(scopedKey, legacy)
      uni.setStorageSync(legacyOwnerKey, userId)
      return legacy
    }
  } catch (e) {}

  return fallback
}

export const setUserStorage = (key, value) => {
  try {
    uni.setStorageSync(userStorageKey(key), value)
    return true
  } catch (e) {
    return false
  }
}

export const getUserArrayStorage = (key) => {
  const value = getUserStorage(key, [])
  return Array.isArray(value) ? value : []
}

export const addUserPoints = (points, record = {}) => {
  const delta = Number(points || 0)
  const balance = Number(getUserStorage('pointsBalance', 0) || 0) + delta
  const records = getUserArrayStorage('pointsRecords')
  setUserStorage('pointsBalance', balance)
  if (record.title || record.id) {
    setUserStorage('pointsRecords', [{ id: record.id || `points-${Date.now()}`, points: delta, type: delta >= 0 ? 'earn' : 'spend', createdAt: Date.now(), ...record }, ...records].slice(0, 100))
  }
  return balance
}
