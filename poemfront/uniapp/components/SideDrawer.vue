<template>
  <view class="drawer-overlay" :class="{ open: visible }" @click="close">
    <view class="drawer-panel" :class="{ open: visible }" @click.stop>
      <view class="drawer-head">
        <text class="drawer-title">更多功能</text>
        <text class="drawer-close" @click="close">✕</text>
      </view>
      <view class="drawer-body">
        <slot />
      </view>
    </view>
  </view>
</template>

<script setup>
defineProps({
  visible: { type: Boolean, default: false }
})
const emit = defineEmits(['close'])
const close = () => emit('close')
</script>

<style lang="scss" scoped>
.drawer-overlay {
  position: fixed;
  inset: 0;
  z-index: 100;
  background: transparent;
  pointer-events: none;
  transition: background 0.3s ease;
}
.drawer-overlay.open {
  background: rgba(0,0,0,0.4);
  pointer-events: auto;
}
.drawer-panel {
  position: fixed;
  top: 0;
  right: 0;
  bottom: 0;
  width: 560rpx;
  max-width: 85vw;
  background: #F5F0E8;
  transform: translateX(100%);
  transition: transform 0.3s ease;
  display: flex;
  flex-direction: column;
}
.drawer-panel.open {
  transform: translateX(0);
}
.drawer-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 36rpx 28rpx 20rpx;
}
.drawer-title {
  font-size: 32rpx;
  font-weight: 900;
  color: #4A3B32;
}
.drawer-close {
  width: 56rpx;
  height: 56rpx;
  border-radius: 50%;
  background: #fff;
  text-align: center;
  line-height: 56rpx;
  font-size: 28rpx;
  color: #7A6E64;
}
.drawer-body {
  flex: 1;
  overflow-y: auto;
  padding: 0 28rpx 40rpx;
}
</style>
