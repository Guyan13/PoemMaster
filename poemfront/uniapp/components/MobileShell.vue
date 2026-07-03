<template>
  <view>
    <view v-if="showFloat" class="float-avatar" @click="goProfile">
      <text class="float-avatar-text">👤</text>
    </view>

    <view class="bottom-nav">
      <view
        v-for="item in navItems"
        :key="item.path"
        class="nav-item"
        :class="{ active: activePath === item.path }"
        @click="goPage(item.path)"
      >
        <view v-if="item.special" class="special-icon">
          <text class="special-icon-text">{{ item.icon }}</text>
        </view>
        <text v-else class="nav-icon">{{ item.icon }}</text>
        <text class="nav-text">{{ item.name }}</text>
        <view v-if="activePath === item.path && !item.special" class="active-dot"></view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'

defineProps({
  showFloat: {
    type: Boolean,
    default: true
  }
})

const activePath = ref('')

const navItems = [
  { path: 'pages/contest/index', name: '选拔', icon: '🎭' },
  { path: 'pages/map/index', name: '地图', icon: '🗺' },
  { path: 'pages/home/index', name: '通关', icon: '🏆', special: true },
  { path: 'pages/level/index', name: '过级', icon: '📚' },
  { path: 'pages/social/index', name: '互动', icon: '💬' }
]

const syncActivePath = () => {
  const pages = getCurrentPages()
  activePath.value = pages.length ? pages[pages.length - 1].route : ''
}

const hideNativeTabBar = () => {
  uni.hideTabBar({ animation: false, fail: () => {} })
}

const goPage = (path) => {
  if (activePath.value === path) return
  uni.switchTab({
    url: `/${path}`,
    success: () => {
      activePath.value = path
      setTimeout(syncActivePath, 0)
    }
  })
}

const goProfile = () => {
  uni.switchTab({ url: '/pages/profile/index' })
}

onMounted(() => {
  hideNativeTabBar()
  syncActivePath()
})

onShow(() => {
  hideNativeTabBar()
  syncActivePath()
})
</script>

<style lang="scss" scoped>
.float-avatar {
  position: fixed;
  top: 32rpx;
  right: 32rpx;
  z-index: 80;
  width: 96rpx;
  height: 96rpx;
  border-radius: 50%;
  border: 4rpx solid rgba(245, 237, 224, 0.5);
  background: rgba(107, 79, 58, 0.85);
  box-shadow: 0 6rpx 20rpx rgba(74, 59, 50, 0.2);
  display: flex;
  align-items: center;
  justify-content: center;
}

.float-avatar:active {
  transform: scale(0.92);
}

.float-avatar-text {
  font-size: 40rpx;
  color: #F5EDE0;
  line-height: 1;
}

.bottom-nav {
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 90;
  height: 150rpx;
  padding-bottom: env(safe-area-inset-bottom);
  background: #FFFBF5;
  border-top: 1rpx solid #E0D8CD;
  box-shadow: 0 -3rpx 16rpx rgba(74, 59, 50, 0.06);
  display: flex;
  align-items: center;
  justify-content: space-around;
}

.nav-item {
  flex: 1;
  height: 100%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: #7A6E64;
  position: relative;
}

.nav-item.active {
  color: #4A3B32;
}

.nav-icon {
  font-size: 40rpx;
  line-height: 1;
  margin-bottom: 6rpx;
}

.nav-text {
  font-size: 20rpx;
  line-height: 1;
}

.active-dot {
  position: absolute;
  bottom: 8rpx;
  width: 10rpx;
  height: 10rpx;
  border-radius: 50%;
  background: #C84A31;
}

.special-icon {
  width: 88rpx;
  height: 88rpx;
  margin-bottom: 4rpx;
  border-radius: 50%;
  background: linear-gradient(160deg, #6B4F3A, #4A3B32);
  box-shadow: 0 6rpx 18rpx rgba(107, 79, 58, 0.25);
  display: flex;
  align-items: center;
  justify-content: center;
}

.special-icon:active {
  transform: scale(0.9);
}

.special-icon-text {
  font-size: 42rpx;
  color: #F5EDE0;
  line-height: 1;
}
</style>
