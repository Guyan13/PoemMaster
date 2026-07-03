<script>
import { verifyToken as verifyAuthToken } from './services/auth'
import { useAppStore } from './store/app'
import { cache } from './utils/cache'

export default {
  onLaunch() {
    this.initAppShell()
    this.checkLoginStatus()
    this.setupNetworkListener()
  },
  onShow() {
    this.updateOnlineStatus()
  },
  onHide() {
    this.pauseAudio()
  },
  methods: {
    initAppShell() {
      const appStore = useAppStore()
      appStore.initApp()
      this.setupThemeListener(appStore)
    },
    checkLoginStatus() {
      const token = cache.get('token')
      if (token) {
        this.verifyToken(token)
      }
    },
    async verifyToken(token) {
      try {
        await verifyAuthToken()
      } catch (e) {
        cache.remove('token')
        cache.remove('userInfo')
        cache.remove('refreshToken')
      }
    },
    setupNetworkListener() {
      const appStore = useAppStore()
      uni.onNetworkStatusChange((res) => {
        appStore.updateNetworkStatus(res.isConnected ? 'connected' : 'offline')
        if (!res.isConnected) {
          uni.showToast({ title: '网络连接已断开', icon: 'none' })
        }
      })
    },
    setupThemeListener(appStore) {
      if (typeof uni.onThemeChange !== 'function') return

      uni.onThemeChange(({ theme }) => {
        appStore.setSystemTheme(theme)
        appStore.applyTheme()
      })
    },
    updateOnlineStatus() {
      const appStore = useAppStore()
      uni.getNetworkType({
        success: (res) => {
          const isOffline = res.networkType === 'none'
          appStore.updateNetworkStatus(isOffline ? 'offline' : 'connected')
          if (isOffline) {
            uni.showToast({ title: '当前无网络', icon: 'none' })
          }
        }
      })
    },
    pauseAudio() {
      if (typeof uni.pauseBackgroundAudio === 'function') {
        uni.pauseBackgroundAudio()
      }
    }
  }
}
</script>

<style lang="scss">
@import './uni.scss';

page {
  --app-bg: #F5F0E8;
  --app-surface: #FFFBF5;
  --app-surface-muted: #EDE8E0;
  --app-text: #4A3B32;
  --app-text-secondary: #7A6E64;
  --app-primary: #C84A31;
  --app-border: #E0D8CD;
  background: var(--app-bg);
  font-family: $font-family-sans;
  color: var(--app-text);
  font-size: $font-size-base;
  line-height: 1.6;
}

[data-theme="dark"] page,
page.theme-dark {
  --app-bg: #1F1A16;
  --app-surface: #2B241F;
  --app-surface-muted: #372E27;
  --app-text: #F5EDE0;
  --app-text-secondary: #C7B8A8;
  --app-primary: #E07A5F;
  --app-border: #4D4037;
}

[data-theme="dark"] .page,
[data-theme="dark"] .login-page,
[data-theme="dark"] .social-page,
[data-theme="dark"] .post-page,
[data-theme="dark"] .profile-page,
[data-theme="dark"] .level-page,
[data-theme="dark"] .map-page {
  background: var(--app-bg) !important;
  color: var(--app-text) !important;
}

[data-theme="dark"] .card,
[data-theme="dark"] .form-card,
[data-theme="dark"] .daily-card,
[data-theme="dark"] .post-card,
[data-theme="dark"] .feature-card,
[data-theme="dark"] .nav-item,
[data-theme="dark"] .input-wrap {
  background: var(--app-surface) !important;
  border-color: var(--app-border) !important;
}

.container {
  padding: $spacing-md;
}

.card {
  background: var(--app-surface);
  border: 1rpx solid var(--app-border);
  border-radius: $radius-xl;
  padding: $spacing-md;
  margin-bottom: $spacing-md;
  box-shadow: $shadow-sm;
}

.btn-primary {
  background: var(--app-primary);
  color: $text-white;
  border: none;
  border-radius: $radius-sm;
  padding: $spacing-sm $spacing-lg;
  font-size: $font-size-base;

  &:active {
    opacity: 0.85;
  }
}

.tap-feedback,
button,
.btn-primary,
.submit,
.submit-btn,
.save,
.code-btn,
.sms-btn,
.feature-card,
.nav-item,
.setting-row,
.empty-action {
  transition: transform 80ms ease, opacity 80ms ease, background-color 120ms ease;
}

.tap-feedback:active,
button:active,
.btn-primary:active,
.submit:active,
.submit-btn:active,
.save:active,
.code-btn:active,
.sms-btn:active,
.feature-card:active,
.nav-item:active,
.setting-row:active,
.empty-action:active {
  transform: scale(0.98);
  opacity: 0.88;
}

.disabled,
button[disabled] {
  opacity: 0.56;
  pointer-events: none;
}

input,
textarea {
  caret-color: var(--app-primary);
}

.text-primary { color: $primary-color; }
.text-secondary { color: $text-secondary; }
.text-muted { color: $text-muted; }
.flex { display: flex; }
.flex-col { flex-direction: column; }
.items-center { align-items: center; }
.justify-between { justify-content: space-between; }
.justify-center { justify-content: center; }
.flex-1 { flex: 1; }
.text-center { text-align: center; }
.mt-sm { margin-top: $spacing-sm; }
.mt-md { margin-top: $spacing-md; }
.mt-lg { margin-top: $spacing-lg; }
.mb-sm { margin-bottom: $spacing-sm; }
.mb-md { margin-bottom: $spacing-md; }
.mb-lg { margin-bottom: $spacing-lg; }
.ml-sm { margin-left: $spacing-sm; }
.mr-sm { margin-right: $spacing-sm; }
</style>
