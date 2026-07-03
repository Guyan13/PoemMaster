<template>
  <view class="page-state" :class="[`state-${status}`, { compact }]">
    <view v-if="status === 'loading'" class="state-skeleton">
      <view class="skeleton-hero"></view>
      <view v-for="item in skeletonItems" :key="item" class="skeleton-card">
        <view class="skeleton-icon"></view>
        <view class="skeleton-lines">
          <view class="skeleton-line wide"></view>
          <view class="skeleton-line"></view>
        </view>
      </view>
    </view>

    <view v-else class="state-card">
      <view class="state-icon">{{ resolvedIcon }}</view>
      <text class="state-title">{{ resolvedTitle }}</text>
      <text v-if="resolvedDescription" class="state-desc">{{ resolvedDescription }}</text>
      <view v-if="shouldShowAction" class="state-action tap-feedback" @click="emit('action')">
        {{ resolvedActionText }}
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  status: {
    type: String,
    default: 'empty'
  },
  title: {
    type: String,
    default: ''
  },
  description: {
    type: String,
    default: ''
  },
  icon: {
    type: String,
    default: ''
  },
  actionText: {
    type: String,
    default: ''
  },
  showAction: {
    type: Boolean,
    default: true
  },
  skeletonCount: {
    type: Number,
    default: 3
  },
  compact: {
    type: Boolean,
    default: false
  }
})

const emit = defineEmits(['action'])

const stateMap = {
  empty: {
    icon: '📭',
    title: '暂无内容',
    description: '当前没有可展示的数据。',
    actionText: '刷新试试'
  },
  error: {
    icon: '⚠️',
    title: '加载失败',
    description: '请检查网络连接后重试。',
    actionText: '重新加载'
  },
  offline: {
    icon: '📡',
    title: '当前无网络',
    description: '请检查网络连接，恢复后再试。',
    actionText: '重试'
  }
}

const currentState = computed(() => stateMap[props.status] || stateMap.empty)
const resolvedIcon = computed(() => props.icon || currentState.value.icon)
const resolvedTitle = computed(() => props.title || currentState.value.title)
const resolvedDescription = computed(() => props.description || currentState.value.description)
const resolvedActionText = computed(() => props.actionText || currentState.value.actionText)
const shouldShowAction = computed(() => props.showAction && props.status !== 'loading')
const skeletonItems = computed(() => Array.from({ length: props.skeletonCount }, (_, index) => index))
</script>

<style lang="scss" scoped>
.page-state {
  padding: 28rpx 32rpx;
  box-sizing: border-box;
}

.page-state.compact {
  padding: 24rpx 0;
}

.state-card {
  min-height: 420rpx;
  border: 1rpx solid rgba(224, 216, 205, 0.78);
  border-radius: 32rpx;
  background: rgba(255, 251, 245, 0.94);
  box-shadow: 0 14rpx 38rpx rgba(74, 59, 50, 0.08);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 56rpx 40rpx;
  text-align: center;
}

.compact .state-card {
  min-height: 280rpx;
  box-shadow: none;
}

.state-icon {
  font-size: 74rpx;
  margin-bottom: 20rpx;
}

.state-title {
  color: #4A3B32;
  font-size: 34rpx;
  font-weight: 900;
}

.state-desc {
  margin-top: 12rpx;
  color: #7A6E64;
  font-size: 26rpx;
  line-height: 1.6;
}

.state-action {
  margin-top: 34rpx;
  min-width: 180rpx;
  height: 72rpx;
  padding: 0 34rpx;
  border-radius: 999rpx;
  background: #C84A31;
  color: #FFFBF5;
  line-height: 72rpx;
  font-size: 27rpx;
  font-weight: 800;
}

.state-skeleton {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
}

.skeleton-hero,
.skeleton-card,
.skeleton-line,
.skeleton-icon {
  background: linear-gradient(100deg, #ECE3D8 8%, #FAF5ED 18%, #ECE3D8 33%);
  background-size: 200% 100%;
  animation: skeleton-shimmer 1.2s linear infinite;
}

.skeleton-hero {
  height: 260rpx;
  border-radius: 34rpx;
}

.skeleton-card {
  height: 142rpx;
  border-radius: 28rpx;
  display: flex;
  align-items: center;
  padding: 28rpx;
  box-sizing: border-box;
}

.skeleton-icon {
  width: 84rpx;
  height: 84rpx;
  border-radius: 26rpx;
  flex-shrink: 0;
}

.skeleton-lines {
  flex: 1;
  margin-left: 24rpx;
}

.skeleton-line {
  height: 24rpx;
  border-radius: 999rpx;
  margin-top: 18rpx;
  opacity: 0.78;
}

.skeleton-line:first-child {
  margin-top: 0;
}

.skeleton-line.wide {
  width: 62%;
}

.skeleton-line:not(.wide) {
  width: 86%;
}

@keyframes skeleton-shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}
</style>
