<template>
  <view class="countdown" :class="{ urgent: remaining <= 10 }">
    <view class="countdown-ring">
      <svg class="ring-svg" viewBox="0 0 100 100">
        <circle class="ring-bg" cx="50" cy="50" r="45" />
        <circle 
          class="ring-progress" 
          cx="50" cy="50" r="45"
          :style="ringStyle"
        />
      </svg>
      <view class="countdown-content">
        <text class="countdown-number">{{ formatTime(remaining) }}</text>
        <text class="countdown-label">{{ label }}</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  total: {
    type: Number,
    default: 30
  },
  label: {
    type: String,
      default: '倒计时'
  },
  autoStart: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['tick', 'end'])

const remaining = ref(props.total)
let timer = null

const ringStyle = computed(() => {
  const percent = (remaining.value / props.total) * 100
  const circumference = 2 * Math.PI * 45
  const offset = circumference - (percent / 100) * circumference
  return {
    strokeDasharray: `${circumference} ${circumference}`,
    strokeDashoffset: offset
  }
})

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  if (mins > 0) {
    return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
  }
  return String(secs).padStart(2, '0')
}

const start = () => {
  if (timer) return
  timer = setInterval(() => {
    if (remaining.value > 0) {
      remaining.value--
      emit('tick', remaining.value)
    } else {
      stop()
      emit('end')
    }
  }, 1000)
}

const stop = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

const reset = () => {
  stop()
  remaining.value = props.total
}

watch(() => props.total, (val) => {
  remaining.value = val
})

onMounted(() => {
  if (props.autoStart) {
    start()
  }
})

onUnmounted(() => {
  stop()
})

defineExpose({ start, stop, reset, remaining })
</script>

<style lang="scss" scoped>
.countdown {
  .countdown-ring {
    position: relative;
    display: inline-flex;
    align-items: center;
    justify-content: center;

    .ring-svg {
      width: 120rpx;
      height: 120rpx;
      transform: rotate(-90deg);
    }

    .ring-bg {
      fill: none;
      stroke: #f0f0f0;
      stroke-width: 6;
    }

    .ring-progress {
      fill: none;
      stroke: #6B5B45;
      stroke-width: 6;
      stroke-linecap: round;
      transition: stroke-dashoffset 1s linear;
    }

    .countdown-content {
      position: absolute;
      display: flex;
      flex-direction: column;
      align-items: center;

      .countdown-number {
        font-size: 36rpx;
        font-weight: 700;
        color: #333;
        font-family: monospace;
      }

      .countdown-label {
        font-size: 20rpx;
        color: #999;
        margin-top: 4rpx;
      }
    }
  }

  &.urgent {
    .ring-progress {
      stroke: #FF4D4F;
      animation: pulse 0.5s ease infinite;
    }

    .countdown-number {
      color: #FF4D4F;
    }
  }
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}
</style>
