<template>
  <view class="fold-section" :class="{ expanded: isOpen }">
    <view class="fold-header" @click="toggle">
      <text class="fold-icon">{{ icon }}</text>
      <view class="fold-title-wrap">
        <text class="fold-title">{{ title }}</text>
        <text class="fold-summary">{{ summary }}</text>
      </view>
      <text class="fold-arrow">{{ isOpen ? '▲' : '▼' }}</text>
    </view>
    <view class="fold-body" v-if="isOpen">
      <slot />
    </view>
  </view>
</template>

<script setup>
import { ref } from 'vue'

const props = defineProps({
  id: { type: String, required: true },
  title: { type: String, default: '' },
  icon: { type: String, default: '' },
  summary: { type: String, default: '' },
  defaultOpen: { type: Boolean, default: false }
})

const isOpen = ref(props.defaultOpen)

const toggle = () => {
  isOpen.value = !isOpen.value
}
</script>

<style lang="scss" scoped>
.fold-section {
  margin-bottom: 18rpx;
  border-radius: 28rpx;
  background: rgba(255,255,255,.94);
  box-shadow: 0 12rpx 32rpx rgba(74,59,50,.05);
  overflow: hidden;
}
.fold-header {
  display: flex;
  align-items: center;
  padding: 24rpx 28rpx;
  gap: 16rpx;
}
.fold-icon {
  font-size: 36rpx;
  flex-shrink: 0;
}
.fold-title-wrap {
  flex: 1;
  min-width: 0;
}
.fold-title {
  display: block;
  font-size: 28rpx;
  font-weight: 900;
  color: #4A3B32;
}
.fold-summary {
  display: block;
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #7A6E64;
}
.fold-arrow {
  font-size: 22rpx;
  color: #7A6E64;
  flex-shrink: 0;
  transition: transform 0.3s ease;
}
.fold-body {
  padding: 0 28rpx 28rpx;
  transition: opacity 0.3s ease;
}
</style>
