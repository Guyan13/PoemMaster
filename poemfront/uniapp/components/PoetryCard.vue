<template>
  <view class="poetry-card" @click="handleClick">
    <view class="card-header">
      <view class="title-row">
        <text class="title">{{ poetry.title }}</text>
        <view class="type-tag" :style="{ backgroundColor: typeColor }">
          {{ formatType(poetry.type) }}
        </view>
      </view>
      <text class="author">{{ formatAuthor(poetry.author, poetry.dynasty) }}</text>
    </view>
    <view class="content">
      <text class="poem-text">{{ formatContent(poetry.content) }}</text>
    </view>
    <view class="card-footer">
      <view class="tags">
        <view v-for="tag in poetry.tags.slice(0, 3)" :key="tag" class="tag">
          {{ tag }}
        </view>
      </view>
      <view class="stats">
        <view class="stat-item">
          <text class="stat-icon">👁</text>
          <text class="stat-value">{{ formatNumber(poetry.readCount) }}</text>
        </view>
        <view class="stat-item">
          <text class="stat-icon">❤️</text>
          <text class="stat-value">{{ formatNumber(poetry.likeCount) }}</text>
        </view>
        <view class="stat-item">
          <text class="stat-icon">📖</text>
          <text class="stat-value">{{ formatNumber(poetry.collectCount) }}</text>
        </view>
      </view>
    </view>
    <view v-if="showDifficulty" class="difficulty-badge" :style="{ color: difficultyColor }">
      {{ formatDifficulty(poetry.difficulty) }}
    </view>
  </view>
</template>

<script setup>
import { computed } from 'vue'

const props = defineProps({
  poetry: {
    type: Object,
    required: true
  },
  showDifficulty: {
    type: Boolean,
    default: true
  }
})

const emit = defineEmits(['click'])

const typeColor = computed(() => {
  const colors = { shi: '#6B5B45', ci: '#1890FF', qu: '#52C41A', fu: '#FAAD14' }
  return colors[props.poetry.type] || '#6B5B45'
})

const difficultyColor = computed(() => {
  const colors = ['#52C41A', '#1890FF', '#FAAD14', '#FF6B6B', '#722ED1']
  return colors[props.poetry.difficulty] || colors[0]
})

const formatType = (type) => {
  const types = { shi: '', ci: '', qu: '', fu: ''}
  return types[type] || type
}

const formatAuthor = (author, dynasty) => {
  if (!author) return ''
  if (!dynasty) return author
  return `${dynasty}·${author}`
}

const formatContent = (content) => {
  if (!content) return ''
  const lines = content.split(/[，。！？；：]/).filter(line => line.trim())
  return lines.map(line => line.trim()).join('\n')
}

const formatNumber = (num) => {
  if (!num && num !== 0) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + ''}
  return Number(num).toLocaleString()
}

const formatDifficulty = (level) => {
  const levels = ['简', '普', '困难', '挑战', '地狱']
  return levels[level] || levels[0]
}

const handleClick = () => {
  emit('click', props.poetry)
}
</script>

<style lang="scss" scoped>
.poetry-card {
  background: #fff;
  border-radius: 16rpx;
  padding: 24rpx;
  margin-bottom: 20rpx;
  box-shadow: 0 2rpx 12rpx rgba(0, 0, 0, 0.06);
  position: relative;
  overflow: hidden;

  .card-header {
    margin-bottom: 16rpx;

    .title-row {
      display: flex;
      align-items: center;
      justify-content: space-between;
      margin-bottom: 8rpx;

      .title {
        font-size: 32rpx;
        font-weight: 600;
        color: #333;
        flex: 1;
        margin-right: 12rpx;
      }

      .type-tag {
        padding: 4rpx 12rpx;
        border-radius: 8rpx;
        font-size: 22rpx;
        color: #fff;
      }
    }

    .author {
      font-size: 24rpx;
      color: #999;
    }
  }

  .content {
    margin-bottom: 16rpx;

    .poem-text {
      font-size: 28rpx;
      color: #555;
      line-height: 1.8;
      white-space: pre-wrap;
      font-family: 'Noto Serif SC', 'STSong', serif;
    }
  }

  .card-footer {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding-top: 16rpx;
    border-top: 1rpx solid #f0f0f0;

    .tags {
      display: flex;
      flex-wrap: wrap;
      gap: 8rpx;

      .tag {
        padding: 4rpx 12rpx;
        background: #f5f5dc;
        border-radius: 8rpx;
        font-size: 22rpx;
        color: #6B5B45;
      }
    }

    .stats {
      display: flex;
      gap: 24rpx;

      .stat-item {
        display: flex;
        align-items: center;
        gap: 4rpx;

        .stat-icon {
          font-size: 24rpx;
        }

        .stat-value {
          font-size: 22rpx;
          color: #999;
        }
      }
    }
  }

  .difficulty-badge {
    position: absolute;
    top: 24rpx;
    right: 24rpx;
    font-size: 22rpx;
    font-weight: 500;
    padding: 4rpx 12rpx;
    background: rgba(255, 255, 255, 0.9);
    border-radius: 8rpx;
  }
}
</style>
