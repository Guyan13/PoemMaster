<template>
  <view class="error-page">
    <view class="ink-mark">{{ type === '404' ? '404' : '!' }}</view>
    <text class="title">{{ title }}</text>
    <text class="desc">{{ message }}</text>
    <view class="actions">
      <view class="primary-action tap-feedback" @click="goHome">回到首页</view>
      <view class="secondary-action tap-feedback" @click="goBack">返回上一页</view>
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'

const type = ref('error')
const title = ref('页面暂时不可用')
const message = ref('页面发生异常，请返回首页或稍后重试。')

const decode = (value, fallback) => {
  if (!value) return fallback
  try {
    return decodeURIComponent(value)
  } catch (e) {
    return fallback
  }
}

onLoad((query = {}) => {
  type.value = query.type || 'error'
  title.value = decode(query.title, type.value === '404' ? '页面走丢了' : '页面暂时不可用')
  message.value = decode(query.message, type.value === '404' ? '该功能正在建设或页面地址无效。' : '页面发生异常，请返回首页或稍后重试。')
})

const goHome = () => {
  uni.switchTab({ url: '/pages/home/index' })
}

const goBack = () => {
  if (getCurrentPages().length > 1) {
    uni.navigateBack()
    return
  }
  goHome()
}
</script>

<style lang="scss" scoped>
.error-page {
  min-height: 100vh;
  padding: 120rpx 44rpx;
  box-sizing: border-box;
  background: radial-gradient(circle at 24% 12%, rgba(200, 74, 49, 0.16), transparent 32%), #F5F0E8;
  color: #4A3B32;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.ink-mark {
  width: 190rpx;
  height: 190rpx;
  border-radius: 60rpx;
  background: #4A3B32;
  color: #F5EDE0;
  line-height: 190rpx;
  font-size: 58rpx;
  font-weight: 900;
  box-shadow: 0 28rpx 60rpx rgba(74, 59, 50, 0.18);
}

.title,
.desc {
  display: block;
}

.title {
  margin-top: 46rpx;
  font-size: 42rpx;
  font-weight: 900;
}

.desc {
  margin-top: 18rpx;
  color: #7A6E64;
  font-size: 27rpx;
  line-height: 1.7;
}

.actions {
  width: 100%;
  display: flex;
  gap: 18rpx;
  margin-top: 54rpx;
}

.primary-action,
.secondary-action {
  flex: 1;
  height: 82rpx;
  border-radius: 999rpx;
  line-height: 82rpx;
  font-size: 28rpx;
  font-weight: 800;
}

.primary-action {
  background: #C84A31;
  color: #FFFBF5;
}

.secondary-action {
  background: rgba(255, 251, 245, 0.9);
  color: #4A3B32;
  border: 1rpx solid #E0D8CD;
}
</style>
