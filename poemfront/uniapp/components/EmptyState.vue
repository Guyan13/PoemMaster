<template>
  <view class="empty-state">
    <view class="empty-icon">{{ icon }}</view>
    <text class="empty-title">{{ title }}</text>
    <text class="empty-desc">{{ description }}</text>
    <view v-if="showAction" class="empty-action" @click="handleAction">
      <text>{{ actionText }}</text>
    </view>
  </view>
</template>

<script setup>
const props = defineProps({
  icon: {
    type: String,
    default: '📭'
  },
  title: {
    type: String,
    default: '暂无数据'
  },
  description: {
    type: String,
    default: ''
  },
  showAction: {
    type: Boolean,
    default: false
  },
  actionText: {
    type: String,
    default: '点击重试'
  }
})

const emit = defineEmits(['action'])

const handleAction = () => {
  emit('action')
}
</script>

<style lang="scss" scoped>
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 120rpx 40rpx;

  .empty-icon {
    font-size: 120rpx;
    margin-bottom: 32rpx;
    opacity: 0.6;
  }

  .empty-title {
    font-size: 32rpx;
    font-weight: 500;
    color: #666;
    margin-bottom: 16rpx;
  }

  .empty-desc {
    font-size: 26rpx;
    color: #999;
    text-align: center;
    margin-bottom: 40rpx;
  }

  .empty-action {
    background: #6B5B45;
    color: #fff;
    padding: 16rpx 48rpx;
    border-radius: 40rpx;
    font-size: 28rpx;

    &:active {
      opacity: 0.8;
    }
  }
}
</style>
