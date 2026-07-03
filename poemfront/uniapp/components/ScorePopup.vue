<template>
  <view v-if="visible" class="score-popup" @click="handleOverlayClick">
    <view class="popup-content" @click.stop>
      <view class="score-animation">
        <text class="score-icon">{{ icon }}</text>
        <view class="score-text">
          <text class="score-value" :class="{ positive: amount > 0, negative: amount < 0 }">
            {{ amount > 0 ? '+' : '' }}{{ amount }}
          </text>
          <text class="score-label">{{ label }}</text>
        </view>
        <view v-if="combo > 1" class="combo-badge">
          <text>{{ combo }}杩炲嚮!</text>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { watch, ref } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  amount: {
    type: Number,
    default: 0
  },
  label: {
    type: String,
      default: '积分'
  },
  icon: {
    type: String,
      default: '★'
  },
  combo: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['close'])

const handleOverlayClick = () => {
  emit('close')
}

watch(() => props.visible, (val) => {
  if (val) {
    setTimeout(() => {
      emit('close')
    }, 2000)
  }
})
</script>

<style lang="scss" scoped>
.score-popup {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.3);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  animation: fadeIn 0.3s ease;

  .popup-content {
    background: #fff;
    border-radius: 24rpx;
    padding: 48rpx 64rpx;
    box-shadow: 0 8rpx 32rpx rgba(0, 0, 0, 0.15);
    animation: scaleIn 0.4s ease;
  }

  .score-animation {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 16rpx;

    .score-icon {
      font-size: 80rpx;
      animation: bounce 0.5s ease;
    }

    .score-text {
      text-align: center;

      .score-value {
        display: block;
        font-size: 56rpx;
        font-weight: 700;
        margin-bottom: 8rpx;

        &.positive { color: #52C41A; }
        &.negative { color: #FF4D4F; }
      }

      .score-label {
        font-size: 28rpx;
        color: #666;
      }
    }

    .combo-badge {
      background: #6B5B45;
      padding: 8rpx 24rpx;
      border-radius: 20rpx;
      margin-top: 8rpx;
      animation: pulse 0.3s ease infinite;

      text {
        font-size: 28rpx;
        font-weight: 600;
        color: #fff;
      }
    }
  }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes scaleIn {
  from { transform: scale(0.5); opacity: 0; }
  to { transform: scale(1); opacity: 1; }
}

@keyframes bounce {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.2); }
}

@keyframes pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.05); }
}
</style>
