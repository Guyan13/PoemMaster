<template>
  <view class="bottom-nav">
    <view 
      v-for="item in navItems" 
      :key="item.path" 
      class="nav-item"
      :class="{ active: currentPath === item.path }"
      @click="handleNavClick(item)"
    >
      <view class="icon-wrapper">
        <text class="icon">{{ item.icon }}</text>
        <view v-if="item.badge && item.badge > 0" class="badge">{{ item.badge > 99 ? '99+' : item.badge }}</view>
      </view>
      <text class="label">{{ item.label }}</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  current: {
    type: String,
    default: '/pages/home/index'
  },
  badges: {
    type: Object,
    default: () => ({})
  }
})

const emit = defineEmits(['navigate'])

const navItems = [
  { path: '/pages/home/index', label: '通关', icon: '🏠' },
  { path: '/pages/contest/index', label: '选拔', icon: '🏆' },
  { path: '/pages/map/index', label: '地图', icon: '🗺'},
  { path: '/pages/level/index', label: '过级', icon: '📊' },
  { path: '/pages/social/index', label: '互动', icon: '💬' },
  { path: '/pages/profile/index', label: '我的', icon: '👤' }
]

const currentPath = computed(() => props.current)

const navItemsWithBadges = computed(() => {
  return navItems.map(item => ({
    ...item,
    badge: props.badges[item.path] || 0
  }))
})

const handleNavClick = (item) => {
  if (item.path === currentPath.value) return
  emit('navigate', item.path)
  uni.switchTab({ url: item.path })
}
</script>

<style lang="scss" scoped>
.bottom-nav {
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: 100rpx;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-around;
  box-shadow: 0 -2rpx 12rpx rgba(0, 0, 0, 0.06);
  padding-bottom: constant(safe-area-inset-bottom);
  padding-bottom: env(safe-area-inset-bottom);
  z-index: 999;

  .nav-item {
    flex: 1;
    display: flex;
    flex-direction: column;
    align-items: center;
    justify-content: center;
    padding: 8rpx 0;
    transition: all 0.3s ease;

    .icon-wrapper {
      position: relative;
      margin-bottom: 4rpx;

      .icon {
        font-size: 44rpx;
        transition: transform 0.3s ease;
      }

      .badge {
        position: absolute;
        top: -8rpx;
        right: -16rpx;
        min-width: 32rpx;
        height: 32rpx;
        background: #FF4D4F;
        color: #fff;
        border-radius: 16rpx;
        font-size: 20rpx;
        display: flex;
        align-items: center;
        justify-content: center;
        padding: 0 8rpx;
      }
    }

    .label {
      font-size: 22rpx;
      color: #999;
      transition: color 0.3s ease;
    }

    &.active {
      .icon-wrapper .icon {
        transform: scale(1.1);
      }

      .label {
        color: #6B5B45;
        font-weight: 500;
      }
    }
  }
}
</style>
