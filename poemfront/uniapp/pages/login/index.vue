<template>
  <view class="login-page">
    <view class="brand">
      <view class="brand-icon">📜</view>
      <text class="brand-name">诗达人</text>
      <text class="brand-desc">让诗词学习成为一场优雅的修行</text>
    </view>

    <view class="form-card">
      <view class="mode-tabs">
        <view
          :class="{ active: loginMode === 'password' }"
          @click="loginMode = 'password'; clearError()"
        >密码登录</view>
        <view
          :class="{ active: loginMode === 'sms' }"
          @click="loginMode = 'sms'; clearError()"
        >验证码登录</view>
      </view>

      <view class="input-wrap">
        <text class="input-prefix">📱</text>
        <input
          v-model="phone"
          class="form-input"
          type="number"
          maxlength="11"
          :adjust-position="true"
          :cursor-spacing="120"
          confirm-type="next"
          placeholder="请输入手机号"
        />
      </view>

      <view v-if="loginMode === 'password'" class="input-wrap">
        <text class="input-prefix">🔒</text>
        <input
          v-model="password"
          class="form-input"
          :password="!showPwd"
          :adjust-position="true"
          :cursor-spacing="120"
          confirm-type="done"
          placeholder="请输入密码"
          @confirm="onSubmit"
        />
        <text class="input-suffix" @click="showPwd = !showPwd">{{ showPwd ? '🙈' : '👁' }}</text>
      </view>

      <view v-else class="input-wrap">
        <text class="input-prefix">✉️</text>
        <input
          v-model="smsCode"
          class="form-input"
          type="number"
          maxlength="6"
          :adjust-position="true"
          :cursor-spacing="120"
          confirm-type="done"
          placeholder="请输入验证码"
          @confirm="onSubmit"
        />
        <text class="sms-btn" :class="{ disabled: smsCountdown > 0 }" @click="onSendSms">
          {{ smsCountdown > 0 ? smsCountdown + 's' : '获取验证码' }}
        </text>
      </view>

      <text v-if="errorText" class="error-text">{{ errorText }}</text>

      <view class="submit-btn" :class="{ disabled: loading }" @click="onSubmit">
        {{ loading ? '登录中...' : '登 录' }}
      </view>

      <view class="extra-row">
        <text @click="goRegister">注册账号</text>
        <text @click="onForgotPwd">忘记密码</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { onUnmounted, ref } from 'vue'
import { login as loginApi, sendSmsCode, smsLogin } from '../../services/auth'
import { useUserStore } from '../../store/user'
import { cache } from '../../utils/cache'

const userStore = useUserStore()

const loginMode = ref('password')
const phone = ref('')
const password = ref('')
const smsCode = ref('')
const showPwd = ref(false)
const errorText = ref('')
const loading = ref(false)
const smsCountdown = ref(0)
let smsTimer = null
let smsCountdownEndAt = 0

const stopSmsTimer = () => {
  if (smsTimer) {
    clearInterval(smsTimer)
    smsTimer = null
  }
}

const syncSmsCountdown = () => {
  if (!smsCountdownEndAt) {
    smsCountdown.value = 0
    return
  }

  const remaining = Math.max(0, Math.ceil((smsCountdownEndAt - Date.now()) / 1000))
  smsCountdown.value = remaining
  if (remaining <= 0) {
    smsCountdownEndAt = 0
    stopSmsTimer()
  }
}

const startSmsCountdown = (seconds = 60) => {
  smsCountdownEndAt = Date.now() + seconds * 1000
  syncSmsCountdown()
  stopSmsTimer()
  smsTimer = setInterval(syncSmsCountdown, 250)
}

const clearError = () => {
  errorText.value = ''
}

const onSendSms = async () => {
  if (smsCountdown.value > 0) return
  if (!/^1\d{10}$/.test(phone.value)) {
    errorText.value = '请输入正确的手机号'
    return
  }
  try {
    await sendSmsCode(phone.value)
    uni.showToast({ title: '验证码已发送', icon: 'success' })
    startSmsCountdown(60)
  } catch (e) {
    errorText.value = e.message || '发送验证码失败，请稍后重试'
  }
}

const onSubmit = async () => {
  if (loading.value) return
  clearError()
  if (!/^1\d{10}$/.test(phone.value)) {
    errorText.value = '请输入正确的手机号'
    return
  }

  if (loginMode.value === 'password' && !password.value) {
    errorText.value = '请输入密码'
    return
  }

  if (loginMode.value === 'sms' && !smsCode.value) {
    errorText.value = '请输入验证码'
    return
  }

  if (loginMode.value === 'sms' && !/^\d{4,6}$/.test(smsCode.value)) {
    errorText.value = '请输入正确的验证码'
    return
  }

  loading.value = true
  try {
    const result = loginMode.value === 'sms'
      ? await smsLogin(phone.value, smsCode.value)
      : await loginApi(phone.value, password.value)
    userStore.token = result.token || result.accessToken
    userStore.userInfo = result.user || { phone: phone.value }
    cache.set('token', userStore.token, 720)
    if (result.refreshToken) cache.set('refreshToken', result.refreshToken, 24 * 30)
    cache.set('userInfo', userStore.userInfo)
    cache.set('isGuest', 'false')
    uni.showToast({ title: '登录成功', icon: 'success' })
    setTimeout(() => {
      uni.switchTab({ url: '/pages/home/index' })
    }, 600)
  } catch (e) {
    errorText.value = e.message || '登录失败，请检查手机号和密码'
  } finally {
    loading.value = false
  }
}

const goRegister = () => {
  uni.navigateTo({ url: '/pages/login/register' })
}

const onForgotPwd = () => {
  uni.navigateTo({ url: '/pages/login/forgot' })
}

const onSkipLogin = () => {
  userStore.setGuestMode()
  uni.showToast({ title: '已进入体验模式', icon: 'none' })
  setTimeout(() => {
    uni.switchTab({ url: '/pages/home/index' })
  }, 600)
}

onUnmounted(() => {
  stopSmsTimer()
})
</script>

<style lang="scss" scoped>
.login-page {
  min-height: 100vh;
  padding: 80rpx 40rpx 60rpx;
  background: #F5F0E8;
  box-sizing: border-box;
}

.brand {
  text-align: center;
  margin-bottom: 48rpx;
}

.brand-icon {
  font-size: 96rpx;
  line-height: 1;
  margin-bottom: 16rpx;
}

.brand-name {
  display: block;
  font-size: 48rpx;
  font-weight: 900;
  color: #6b5b45;
  letter-spacing: 4rpx;
}

.brand-desc {
  display: block;
  margin-top: 12rpx;
  font-size: 26rpx;
  color: #A09387;
}

.form-card {
  background: #fff;
  border: 1rpx solid #E0D8CD;
  border-radius: 28rpx;
  padding: 36rpx;
  box-shadow: 0 10rpx 26rpx rgba(74,59,50,.06);
}

.mode-tabs {
  display: flex;
  margin-bottom: 32rpx;
  background: #EDE8E0;
  border-radius: 18rpx;
  padding: 6rpx;
}

.mode-tabs view {
  flex: 1;
  height: 68rpx;
  border-radius: 16rpx;
  text-align: center;
  line-height: 68rpx;
  font-size: 28rpx;
  color: #A09387;
}

.mode-tabs .active {
  background: #6b5b45;
  color: #F5EDE0;
  font-weight: 800;
}

.input-wrap {
  display: flex;
  align-items: center;
  height: 88rpx;
  margin-bottom: 20rpx;
  background: #F5F0E8;
  border-radius: 22rpx;
  padding: 0 20rpx;
}

.input-prefix {
  font-size: 32rpx;
  margin-right: 12rpx;
  flex-shrink: 0;
}

.form-input {
  flex: 1;
  height: 100%;
  font-size: 28rpx;
}

.input-suffix {
  flex-shrink: 0;
  font-size: 32rpx;
  padding: 0 8rpx;
}

.sms-btn {
  flex-shrink: 0;
  padding: 10rpx 18rpx;
  border-radius: 999rpx;
  background: #6b5b45;
  color: #F5EDE0;
  font-size: 23rpx;
  font-weight: 800;
}

.sms-btn.disabled {
  background: #c5bfb2;
  color: #F5EDE0;
}

.error-text {
  display: block;
  margin-bottom: 20rpx;
  color: #9a5a4f;
  font-size: 24rpx;
  text-align: center;
}

.submit-btn {
  height: 88rpx;
  border-radius: 22rpx;
  background: #6b5b45;
  color: #F5EDE0;
  text-align: center;
  line-height: 88rpx;
  font-size: 32rpx;
  font-weight: 900;
  letter-spacing: 8rpx;
}

.submit-btn.disabled {
  opacity: 0.6;
}

.submit-btn:active {
  background: #4A3B32;
}

.extra-row {
  display: flex;
  justify-content: space-between;
  margin-top: 24rpx;
  padding: 0 8rpx;
}

.extra-row text {
  color: #A09387;
  font-size: 25rpx;
}

.footer {
  margin-top: 36rpx;
  text-align: center;
}

.footer text {
  color: #A09387;
  font-size: 25rpx;
  text-decoration: underline;
  text-underline-offset: 4rpx;
}
</style>
