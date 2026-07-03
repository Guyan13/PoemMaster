<template>
  <scroll-view scroll-y class="page">
    <view class="hero">
      <text class="seal">诗</text>
      <text class="title">注册诗达人账号</text>
      <text class="desc">建立你的过级进度、创作档案与互动身份</text>
    </view>

    <view class="form-card">
      <view class="input-wrap"><text>昵称</text><input v-model="nickname" :adjust-position="true" :cursor-spacing="120" confirm-type="next" placeholder="请输入昵称" /></view>
      <view class="input-wrap"><text>手机号</text><input v-model="phone" type="number" maxlength="11" :adjust-position="true" :cursor-spacing="120" confirm-type="next" placeholder="请输入手机号" /></view>
      <view class="input-wrap code-wrap"><text>验证码</text><input v-model="smsCode" type="number" maxlength="6" :adjust-position="true" :cursor-spacing="120" confirm-type="next" placeholder="请输入验证码" /><view :class="['code-btn',{disabled:smsCountdown>0}]" @click="onSendSms">{{ smsCountdown>0?smsCountdown+'s':'获取验证码' }}</view></view>
      <view class="input-wrap"><text>密码</text><input v-model="password" :password="!showPwd" :adjust-position="true" :cursor-spacing="120" confirm-type="next" placeholder="6-32位密码" /><view class="eye" @click="showPwd=!showPwd">{{ showPwd?'隐藏':'显示' }}</view></view>
      <view class="input-wrap"><text>确认密码</text><input v-model="confirmPassword" :password="!showPwd" :adjust-position="true" :cursor-spacing="120" confirm-type="done" placeholder="请再次输入密码" @confirm="onRegister" /></view>
      <text v-if="errorText" class="error">{{ errorText }}</text>
      <view :class="['submit',{disabled:loading}]" @click="onRegister">{{ loading?'注册中...':'注册并登录' }}</view>
      <view class="back" @click="goLogin">已有账号，返回登录</view>
    </view>
  </scroll-view>
</template>

<script setup>
import { onUnmounted, ref } from 'vue'
import { register, sendSmsCode } from '../../services/auth'
import { useUserStore } from '../../store/user'
import { cache } from '../../utils/cache'

const userStore = useUserStore()
const nickname = ref('')
const phone = ref('')
const smsCode = ref('')
const password = ref('')
const confirmPassword = ref('')
const showPwd = ref(false)
const loading = ref(false)
const errorText = ref('')
const smsCountdown = ref(0)
let smsTimer = null
let smsCountdownEndAt = 0

const stopSmsTimer = () => { if (smsTimer) { clearInterval(smsTimer); smsTimer = null } }
const syncSmsCountdown = () => { const left = Math.max(0, Math.ceil((smsCountdownEndAt - Date.now()) / 1000)); smsCountdown.value = left; if (left <= 0) stopSmsTimer() }
const startSmsCountdown = () => { smsCountdownEndAt = Date.now() + 60000; syncSmsCountdown(); stopSmsTimer(); smsTimer = setInterval(syncSmsCountdown, 250) }
const validatePhone = () => /^1\d{10}$/.test(phone.value)

const onSendSms = async () => {
  if (smsCountdown.value > 0) return
  if (!validatePhone()) { errorText.value = '请输入正确的手机号'; return }
  try {
    await sendSmsCode(phone.value)
    uni.showToast({ title: '验证码已发送', icon: 'none' })
    startSmsCountdown()
  } catch (e) {
    errorText.value = e.message || '验证码发送失败'
  }
}

const onRegister = async () => {
  if (loading.value) return
  errorText.value = ''
  if (!nickname.value.trim()) { errorText.value = '请输入昵称'; return }
  if (!validatePhone()) { errorText.value = '请输入正确的手机号'; return }
  if (!smsCode.value) { errorText.value = '请输入验证码'; return }
  if (password.value.length < 6 || password.value.length > 32) { errorText.value = '密码长度需为6-32位'; return }
  if (password.value !== confirmPassword.value) { errorText.value = '两次输入的密码不一致'; return }
  loading.value = true
  try {
    const result = await register(phone.value, password.value, nickname.value.trim(), smsCode.value)
    userStore.token = result.token || result.accessToken || ''
    userStore.userInfo = result.user
    cache.set('token', userStore.token, 720)
    if (result.refreshToken) cache.set('refreshToken', result.refreshToken, 24 * 30)
    cache.set('userInfo', result.user)
    uni.showToast({ title: '注册成功', icon: 'success' })
    setTimeout(() => uni.switchTab({ url: '/pages/home/index' }), 600)
  } catch (e) {
    errorText.value = e.message || '注册失败'
  } finally {
    loading.value = false
  }
}

const goLogin = () => uni.navigateBack()
onUnmounted(stopSmsTimer)
</script>

<style lang="scss" scoped>
.page{min-height:100vh;background:#F5F0E8;padding:60rpx 36rpx;box-sizing:border-box;color:#4A3B32}.hero{text-align:center;margin-bottom:34rpx}.seal{display:inline-block;width:108rpx;height:108rpx;border-radius:34rpx;background:#4A3B32;color:#F5EDE0;line-height:108rpx;font-size:50rpx;font-weight:900}.title,.desc{display:block}.title{margin-top:22rpx;font-size:44rpx;font-weight:900}.desc{margin-top:10rpx;color:#7A6E64;font-size:25rpx}.form-card{background:#fff;border:1rpx solid #E0D8CD;border-radius:30rpx;padding:30rpx;box-shadow:0 12rpx 30rpx rgba(74,59,50,.07)}.input-wrap{position:relative;margin-bottom:18rpx;background:#F5F0E8;border-radius:22rpx;padding:16rpx 20rpx}.input-wrap text{display:block;color:#7A6E64;font-size:22rpx;margin-bottom:8rpx}.input-wrap input{height:48rpx;font-size:29rpx}.code-wrap input{padding-right:190rpx}.code-btn,.eye{position:absolute;right:18rpx;bottom:16rpx;color:#C84A31;font-size:24rpx;font-weight:800}.code-btn.disabled{color:#A09387}.error{display:block;color:#C84A31;font-size:24rpx;margin:8rpx 4rpx 18rpx}.submit{height:86rpx;border-radius:999rpx;background:#C84A31;color:#F5EDE0;text-align:center;line-height:86rpx;font-weight:900;font-size:30rpx}.submit.disabled{opacity:.65}.back{text-align:center;margin-top:24rpx;color:#7A6E64;font-size:25rpx}
</style>
