<template>
  <view v-if="visible" class="image-preview" @click="handleClose">
    <swiper 
      class="preview-swiper" 
      :current="currentIndex"
      @change="handleSwiperChange"
      @click.stop
    >
      <swiper-item v-for="(image, index) in images" :key="index">
        <image 
          class="preview-image" 
          :src="image" 
          mode="aspectFit"
          @load="handleImageLoad"
        />
      </swiper-item>
    </swiper>
    <view class="preview-indicators" v-if="images.length > 1">
      <text class="indicator">{{ currentIndex + 1 }}/{{ images.length }}</text>
    </view>
    <view class="preview-clue" v-if="showClue && clue">
      <text class="clue-icon">💡</text>
      <text class="clue-text">{{ clue }}</text>
    </view>
    <view class="preview-close" @click="handleClose">
      <text></text>
    </view>
  </view>
</template>

<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  images: {
    type: Array,
    default: () => []
  },
  current: {
    type: Number,
    default: 0
  },
  showClue: {
    type: Boolean,
    default: false
  },
  clue: {
    type: String,
    default: ''
  }
})

const emit = defineEmits(['close', 'change'])

const currentIndex = ref(props.current)

const handleClose = () => {
  emit('close')
}

const handleSwiperChange = (e) => {
  currentIndex.value = e.detail.current
  emit('change', e.detail.current)
}

const handleImageLoad = () => {
  
}

watch(() => props.current, (val) => {
  currentIndex.value = val
})

watch(() => props.visible, (val) => {
  if (val) {
    currentIndex.value = props.current
  }
})
</script>

<style lang="scss" scoped>
.image-preview {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.9);
  z-index: 1000;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  animation: fadeIn 0.3s ease;

  .preview-swiper {
    width: 100%;
    height: 100%;
  }

  .preview-image {
    width: 100%;
    height: 100%;
    background: #1a1a1a;
  }

  .preview-indicators {
    position: absolute;
    bottom: 120rpx;
    background: rgba(0, 0, 0, 0.6);
    padding: 8rpx 24rpx;
    border-radius: 20rpx;

    .indicator {
      font-size: 26rpx;
      color: #fff;
    }
  }

  .preview-clue {
    position: absolute;
    bottom: 180rpx;
    left: 50%;
    transform: translateX(-50%);
    background: rgba(255, 255, 255, 0.95);
    padding: 16rpx 32rpx;
    border-radius: 40rpx;
    display: flex;
    align-items: center;
    gap: 12rpx;
    animation: slideUp 0.3s ease;

    .clue-icon {
      font-size: 32rpx;
    }

    .clue-text {
      font-size: 28rpx;
      color: #333;
      max-width: 500rpx;
    }
  }

  .preview-close {
    position: absolute;
    top: 80rpx;
    right: 40rpx;
    width: 72rpx;
    height: 72rpx;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 50%;
    display: flex;
    align-items: center;
    justify-content: center;

    text {
      font-size: 36rpx;
      color: #fff;
    }
  }
}

@keyframes fadeIn {
  from { opacity: 0; }
  to { opacity: 1; }
}

@keyframes slideUp {
  from { 
    opacity: 0;
    transform: translateX(-50%) translateY(40rpx);
  }
  to { 
    opacity: 1;
    transform: translateX(-50%) translateY(0);
  }
}
</style>
