<template>
  <view class="audio-player">
    <view class="player-container">
      <view class="album-cover">
        <view class="wave-animation" :class="{ playing: isPlaying }">
          <view class="wave" v-for="i in 5" :key="i" :style="{ animationDelay: `${i * 0.1}s` }"></view>
        </view>
      </view>
      <view class="player-info">
        <text class="title">{{ title }}</text>
        <text class="artist">{{ artist }}</text>
      </view>
      <view class="player-controls">
        <view class="control-btn" @click="handlePrev">
          <text>‹</text>
        </view>
        <view class="control-btn play-btn" @click="togglePlay">
          <text>{{ isPlaying ? '暂停' : '播放' }}</text>
        </view>
        <view class="control-btn" @click="handleNext">
          <text>›</text>
        </view>
      </view>
    </view>
    <view class="progress-container">
      <text class="time">{{ formatTime(currentTime) }}</text>
      <view class="progress-bar">
        <view class="progress-fill" :style="{ width: progressPercent + '%' }"></view>
        <view class="progress-thumb" :style="{ left: progressPercent + '%' }" @click="handleProgressClick"></view>
      </view>
      <text class="time">{{ formatTime(duration) }}</text>
    </view>
    <view class="speed-control">
      <text class="speed-label">倍速</text>
      <view class="speed-options">
        <view 
          v-for="speed in speeds" 
          :key="speed" 
          class="speed-option"
          :class="{ active: currentSpeed === speed }"
          @click="setSpeed(speed)"
        >
          {{ speed }}x
        </view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'

const props = defineProps({
  src: {
    type: String,
    required: true
  },
  title: {
    type: String,
    default: ''
  },
  artist: {
    type: String,
    default: ''
  },
  duration: {
    type: Number,
    default: 0
  }
})

const emit = defineEmits(['play', 'pause', 'ended', 'timeupdate'])

const isPlaying = ref(false)
const currentTime = ref(0)
const currentSpeed = ref(1)
const speeds = [0.5, 0.75, 1, 1.25, 1.5, 2]

const progressPercent = computed(() => {
  if (!props.duration) return 0
  return Math.round((currentTime.value / props.duration) * 100)
})

const formatTime = (seconds) => {
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${String(mins).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

const togglePlay = () => {
  if (isPlaying.value) {
    pause()
  } else {
    play()
  }
}

const play = () => {
  isPlaying.value = true
  emit('play')
}

const pause = () => {
  isPlaying.value = false
  emit('pause')
}

const handlePrev = () => {
  currentTime.value = Math.max(0, currentTime.value - 10)
  emit('timeupdate', currentTime.value)
}

const handleNext = () => {
  currentTime.value = Math.min(props.duration, currentTime.value + 10)
  emit('timeupdate', currentTime.value)
}

const setSpeed = (speed) => {
  currentSpeed.value = speed
}

const handleProgressClick = (e) => {
  const rect = e.currentTarget.getBoundingClientRect?.()
  if (rect) {
    const percent = (e.clientX - rect.left) / rect.width
    currentTime.value = percent * props.duration
    emit('timeupdate', currentTime.value)
  }
}

const updateTime = (time) => {
  currentTime.value = time
}

watch(() => props.src, () => {
  isPlaying.value = false
  currentTime.value = 0
})

defineExpose({ play, pause, updateTime })
</script>

<style lang="scss" scoped>
.audio-player {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);

  .player-container {
    display: flex;
    align-items: center;
    gap: 20rpx;
    margin-bottom: 24rpx;

    .album-cover {
      width: 100rpx;
      height: 100rpx;
      border-radius: 12rpx;
      background: #6B5B45;
      display: flex;
      align-items: center;
      justify-content: center;
      position: relative;
      overflow: hidden;

      .wave-animation {
        display: flex;
        gap: 6rpx;
        align-items: center;

        .wave {
          width: 6rpx;
          height: 40rpx;
          background: rgba(255, 255, 255, 0.8);
          border-radius: 3rpx;
          transition: height 0.3s ease;

          &:nth-child(1) { height: 20rpx; }
          &:nth-child(2) { height: 40rpx; }
          &:nth-child(3) { height: 30rpx; }
          &:nth-child(4) { height: 40rpx; }
          &:nth-child(5) { height: 25rpx; }
        }

        &.playing .wave {
          animation: wave 0.8s ease-in-out infinite;
        }
      }
    }

    .player-info {
      flex: 1;

      .title {
        display: block;
        font-size: 28rpx;
        font-weight: 600;
        color: #333;
        margin-bottom: 4rpx;
      }

      .artist {
        font-size: 24rpx;
        color: #999;
      }
    }

    .player-controls {
      display: flex;
      align-items: center;
      gap: 24rpx;

      .control-btn {
        width: 64rpx;
        height: 64rpx;
        border-radius: 50%;
        background: #f5f5dc;
        display: flex;
        align-items: center;
        justify-content: center;
        font-size: 28rpx;

        &.play-btn {
          width: 80rpx;
          height: 80rpx;
          background: #6B5B45;
          color: #fff;
          font-size: 32rpx;
        }

        &:active {
          opacity: 0.8;
        }
      }
    }
  }

  .progress-container {
    display: flex;
    align-items: center;
    gap: 16rpx;
    margin-bottom: 20rpx;

    .time {
      font-size: 22rpx;
      color: #999;
      width: 80rpx;
    }

    .progress-bar {
      flex: 1;
      height: 8rpx;
      background: #f0f0f0;
      border-radius: 4rpx;
      position: relative;
      cursor: pointer;

      .progress-fill {
        height: 100%;
        background: #6B5B45;
        border-radius: 4rpx;
        transition: width 0.1s linear;
      }

      .progress-thumb {
        position: absolute;
        top: 50%;
        width: 20rpx;
        height: 20rpx;
        background: #6B5B45;
        border-radius: 50%;
        transform: translate(-50%, -50%);
        transition: left 0.1s linear;
      }
    }
  }

  .speed-control {
    display: flex;
    align-items: center;
    gap: 16rpx;

    .speed-label {
      font-size: 24rpx;
      color: #999;
    }

    .speed-options {
      display: flex;
      gap: 12rpx;

      .speed-option {
        padding: 8rpx 16rpx;
        border-radius: 8rpx;
        font-size: 24rpx;
        color: #666;
        background: #f5f5f5;

        &.active {
          background: #6B5B45;
          color: #fff;
        }
      }
    }
  }
}

@keyframes wave {
  0%, 100% { transform: scaleY(1); }
  50% { transform: scaleY(0.5); }
}
</style>
