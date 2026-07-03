import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { cache } from '../utils/cache'
import { login as loginApi } from '../services/auth'
import { getMyInfo } from '../services/profile'

export const useUserStore = defineStore('user', () => {
  const token = ref(cache.get('token') || '')
  const userInfo = ref(cache.get('userInfo') || null)
  const isGuest = ref(cache.get('isGuest') === 'true')
  const isLoggedIn = computed(() => !!token.value || isGuest.value)
  const levelName = computed(() => {
    const names = ['童生', '秀才', '举人', '进士', '状元']
    return names[userInfo.value?.level || 0] || names[0]
  })

  const login = async (phone, password) => {
    const result = await loginApi(phone, password)
    token.value = result.token || result.accessToken || ''
    userInfo.value = result.user
    isGuest.value = false
    cache.set('token', token.value, 720)
    if (result.refreshToken) cache.set('refreshToken', result.refreshToken, 24 * 30)
    cache.set('userInfo', result.user)
    cache.set('isGuest', 'false')
    return result
  }

  const logout = () => {
    token.value = ''
    userInfo.value = null
    isGuest.value = false
    cache.remove('token')
    cache.remove('refreshToken')
    cache.remove('userInfo')
    cache.remove('isGuest')
  }

  const setGuestMode = () => {
    token.value = ''
    userInfo.value = null
    isGuest.value = false
    cache.remove('token')
    cache.remove('userInfo')
    cache.remove('isGuest')
    uni.navigateTo({ url: '/pages/login/index' })
  }

  const refreshUserInfo = async (options = {}) => {
    if (!token.value) return userInfo.value
    try {
      const result = await getMyInfo(options)
      userInfo.value = result
      cache.set('userInfo', result)
      return result
    } catch (e) {
      console.error('refreshUserInfo error:', e)
      return userInfo.value
    }
  }

  const updateUserInfo = (info) => {
    userInfo.value = { ...userInfo.value, ...info }
    cache.set('userInfo', userInfo.value)
  }

  return {
    token,
    userInfo,
    isLoggedIn,
    isGuest,
    levelName,
    login,
    logout,
    setGuestMode,
    refreshUserInfo,
    updateUserInfo
  }
})
