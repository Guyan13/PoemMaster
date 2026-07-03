import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

const THEME_MODE_KEY = 'themeMode'

const normalizeThemeMode = (mode) => {
  return ['light', 'dark', 'system'].includes(mode) ? mode : 'system'
}

const getSystemTheme = () => {
  try {
    return uni.getSystemInfoSync()?.theme === 'dark' ? 'dark' : 'light'
  } catch (e) {
    return 'light'
  }
}

const themePalettes = {
  light: {
    page: '#F5F0E8',
    nav: '#4A3B32',
    front: '#ffffff'
  },
  dark: {
    page: '#1F1A16',
    nav: '#1F1A16',
    front: '#ffffff'
  }
}

const safeUniCall = (api, options = {}) => {
  if (typeof api !== 'function') return
  try {
    const result = api({ ...options, fail: () => {} })
    if (result && typeof result.catch === 'function') result.catch(() => {})
  } catch (e) {}
}

export const useAppStore = defineStore('app', () => {
  const systemNotice = ref('')
  const networkStatus = ref('connected')
  const themeMode = ref('system')
  const systemTheme = ref(getSystemTheme())
  const isNotificationEnabled = ref(true)
  const language = ref('zh-CN')

  const isOnline = computed(() => networkStatus.value === 'connected')
  const activeTheme = computed(() => themeMode.value === 'system' ? systemTheme.value : themeMode.value)

  const setSystemNotice = (notice) => {
    systemNotice.value = notice
  }

  const updateNetworkStatus = (status) => {
    networkStatus.value = status
  }

  const toggleTheme = () => {
    themeMode.value = activeTheme.value === 'light' ? 'dark' : 'light'
    saveSettings()
    applyTheme()
  }

  const setTheme = (mode) => {
    themeMode.value = normalizeThemeMode(mode)
    saveSettings()
    applyTheme()
  }

  const setSystemTheme = (mode) => {
    systemTheme.value = mode === 'dark' ? 'dark' : 'light'
  }

  const toggleNotification = () => {
    isNotificationEnabled.value = !isNotificationEnabled.value
  }

  const setLanguage = (lang) => {
    language.value = lang
  }

  const initApp = () => {
    systemTheme.value = getSystemTheme()
    const savedTheme = uni.getStorageSync(THEME_MODE_KEY)
    const savedLang = uni.getStorageSync('language')
    const savedNotification = uni.getStorageSync('notificationEnabled')
    
    themeMode.value = normalizeThemeMode(savedTheme || 'system')
    if (savedLang) language.value = savedLang
    if (savedNotification !== undefined && savedNotification !== '') isNotificationEnabled.value = savedNotification
    applyTheme()
  }

  const saveSettings = () => {
    uni.setStorageSync(THEME_MODE_KEY, themeMode.value)
    uni.setStorageSync('language', language.value)
    uni.setStorageSync('notificationEnabled', isNotificationEnabled.value)
  }

  const applyTheme = () => {
    const theme = activeTheme.value
    const palette = themePalettes[theme]

    safeUniCall(uni.setBackgroundColor, {
      backgroundColor: palette.page,
      backgroundColorTop: palette.page,
      backgroundColorBottom: palette.page
    })

    safeUniCall(uni.setNavigationBarColor, {
      frontColor: palette.front,
      backgroundColor: palette.nav
    })

    // #ifdef H5
    if (typeof document !== 'undefined') {
      document.documentElement.setAttribute('data-theme', theme)
    }
    // #endif
  }

  return {
    systemNotice,
    networkStatus,
    themeMode,
    systemTheme,
    isNotificationEnabled,
    language,
    isOnline,
    activeTheme,
    setSystemNotice,
    updateNetworkStatus,
    toggleTheme,
    setTheme,
    setSystemTheme,
    toggleNotification,
    setLanguage,
    initApp,
    saveSettings,
    applyTheme
  }
})
