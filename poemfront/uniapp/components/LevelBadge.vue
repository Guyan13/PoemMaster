<template>
  <view class="level-badge" :style="badgeStyle">
    <view class="badge-icon">{{ levelIcon }}</view>
    <view class="badge-info">
      <text class="level-name">{{ levelName }}</text>
      <text class="level-number">Lv.{{ level + 1 }}</text>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  level: {
    type: Number,
    default: 0
  },
  size: {
    type: String,
    default: 'normal'
  }
})

const levelNames = ['童生', '秀', '举人', '进士', '状元']
const levelIcons = ['📚', '📖', '📜', '🏆', '👑']
const levelColors = ['#8B857B', '#5F755F', '#8A6A3C', '#8A5A4E', '#6B5B45']

const levelName = computed(() => levelNames[props.level] || levelNames[0])
const levelIcon = computed(() => levelIcons[props.level] || levelIcons[0])
const levelColor = computed(() => levelColors[props.level] || levelColors[0])

const badgeStyle = computed(() => {
  const sizeStyles = {
    small: {
      padding: '4rpx 12rpx',
      borderRadius: '8rpx'
    },
    normal: {
      padding: '8rpx 20rpx',
      borderRadius: '12rpx'
    },
    large: {
      padding: '16rpx 32rpx',
      borderRadius: '16rpx'
    }
  }
  
  return {
    ...sizeStyles[props.size],
    background: '#F7F4EE',
    color: levelColor.value,
    borderColor: levelColor.value
  }
})
</script>

<style lang="scss" scoped>
.level-badge {
  display: inline-flex;
  align-items: center;
  gap: 12rpx;
  border: 2rpx solid;

  .badge-icon {
    font-size: 36rpx;
  }

  .badge-info {
    display: flex;
    flex-direction: column;
    align-items: flex-start;

    .level-name {
      font-size: 28rpx;
      font-weight: 600;
      color: inherit;
    }

    .level-number {
      font-size: 22rpx;
      color: #999;
    }
  }

  &.small {
    .badge-icon { font-size: 24rpx; }
    .badge-info .level-name { font-size: 22rpx; }
    .badge-info .level-number { font-size: 18rpx; }
  }

  &.large {
    .badge-icon { font-size: 48rpx; }
    .badge-info .level-name { font-size: 36rpx; }
    .badge-info .level-number { font-size: 28rpx; }
  }
}
</style>
