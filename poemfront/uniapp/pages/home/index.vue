<template>
  <scroll-view scroll-y class="page" :style="{ height: scrollHeight + 'px' }">
    <PageState v-if="pageStatus === 'loading'" status="loading" title="正在铺展今日诗卷" :skeleton-count="4" />
    <PageState
      v-else-if="pageStatus === 'error'"
      status="error"
      title="首屏加载失败"
      :description="pageError"
      action-text="重新加载"
      @action="loadHomeData"
    />

    <template v-else>
      <!-- 顶部用户区域 · 深褐渐变 -->
      <view class="hero">
      <view class="hero-top">
        <view class="hero-avatar" @click="goProfile">
          <text class="hero-avatar-text">{{ avatarText }}</text>
          <view class="hero-level">Lv.{{ userLevel }}</view>
        </view>
        <view class="hero-info">
          <text class="hero-name">{{ nickname }}</text>
          <view class="hero-meta">
            <text>积分 {{ points }}</text>
            <text>区域第 42</text>
          </view>
        </view>
        <view class="hero-rank" @click="goRank">🏆</view>
      </view>
      <!-- 过级进度 -->
      <view class="hero-progress" @click="goLevel">
        <view class="hero-progress-head">
          <text>过级进度</text>
          <text>{{ progressCurrent }}/{{ progressTotal }}</text>
        </view>
        <view class="hero-progress-track">
          <view class="hero-progress-fill" :style="{ width: progressPercent + '%' }"></view>
        </view>
      </view>
      </view>

      <!-- 三大功能入口 -->
      <view class="feature-list">
      <view class="feature-card" @click="goToFeihualing">
        <view class="feature-icon feihua">🌸</view>
        <view class="feature-body">
          <text class="feature-title">今日来飞花</text>
          <text class="feature-desc">以字引诗，你来我往，感受诗词交锋乐</text>
        </view>
      </view>

      <view class="feature-card" @click="goToCreation">
        <view class="feature-icon create">✍️</view>
        <view class="feature-body">
          <text class="feature-title">诗词创作</text>
          <text class="feature-desc">AI 辅助创作，体验古典诗词之美</text>
        </view>
      </view>

      <view class="feature-card" @click="goToGuess">
        <view class="feature-icon guess">🖼</view>
        <view class="feature-body">
          <text class="feature-title">看图品一品</text>
          <text class="feature-desc">AI 漫画双线索，辨诗人、猜诗句、闯五题</text>
        </view>
      </view>
      </view>

    </template>

    <MobileShell :show-float="false" />
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { onPullDownRefresh } from '@dcloudio/uni-app'
import MobileShell from '../../components/MobileShell.vue'
import PageState from '../../components/PageState.vue'
import { useUserStore } from '../../store/user'
import { getDailyPoetry } from '../../services/poetry'
import { getLevelProfile } from '../../services/level'
import { openSection } from '../../utils/navigation'

const userStore = useUserStore()
const scrollHeight = ref(0)
const pageStatus = ref('loading')
const pageError = ref('')

const dailyPoem = ref({ line: '', author: '', title: '' })
const progressCurrent = ref(0)
const progressTotal = ref(100)

const user = computed(() => userStore.userInfo || {})
const avatarText = computed(() => user.value.avatarText || user.value.emoji || '')
const nickname = computed(() => user.value.nickname || '')
const userLevel = computed(() => user.value.level || 1)
const points = computed(() => user.value.totalPoints || user.value.points || user.value.score || 0)
const progressPercent = computed(() => (progressCurrent.value / progressTotal.value) * 100)

const loadHomeData = async () => {
  pageStatus.value = 'loading'
  pageError.value = ''

  await userStore.refreshUserInfo({ loading: false, showError: false })

  try {
    const [poemResult, levelResult] = await Promise.allSettled([
      getDailyPoetry({ loading: false, showError: false }),
      getLevelProfile({ loading: false, showError: false })
    ])

    const poem = poemResult.status === 'fulfilled' ? poemResult.value : null
    if (poem) dailyPoem.value = { line: poem.content?.split('。')[0] || poem.content, author: poem.author, title: poem.title }

    const lp = levelResult.status === 'fulfilled' ? levelResult.value : null
    if (lp) {
      progressCurrent.value = lp.passedExams || 0
      progressTotal.value = lp.totalExams || 100
    }

    pageStatus.value = 'ready'
  } catch (e) {
    console.error('Home init error:', e)
    pageStatus.value = 'ready'
  }
}

onMounted(async () => {
  scrollHeight.value = uni.getSystemInfoSync().windowHeight
  
  if (!userStore.isLoggedIn) {
    uni.reLaunch({ url: '/pages/login/index' })
    return
  }

  await loadHomeData()
})

onPullDownRefresh(async () => {
  await loadHomeData()
  uni.stopPullDownRefresh()
})

const goProfile = () => openSection('profile')
const goRank = () => openSection('rank')
const goToFeihualing = () => openSection('feihualing')
const goToCreation = () => openSection('creation')
const goToGuess = () => openSection('guess')
const goLevel = () => openSection('level')
</script>

<style lang="scss" scoped>
.page {
  background: #F5F0E8;
  min-height: 100vh;
  padding-bottom: 128rpx;
  box-sizing: border-box;
}

/* 顶部深褐渐变区域 */
.hero {
  margin: 28rpx 32rpx 0;
  padding: 40rpx 36rpx;
  border-radius: 32rpx;
  background: linear-gradient(160deg, #6B4F3A 0%, #4A3B32 100%);
  color: #F5EDE0;
  box-shadow: 0 6rpx 24rpx rgba(74, 59, 50, 0.18);
}

.hero-top {
  display: flex;
  align-items: center;
}

.hero-avatar {
  position: relative;
  width: 108rpx;
  height: 108rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.18);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.hero-avatar-text {
  font-size: 46rpx;
  color: #F5EDE0;
}

.hero-level {
  position: absolute;
  right: -10rpx;
  bottom: -10rpx;
  min-width: 48rpx;
  height: 40rpx;
  border-radius: 999rpx;
  background: #C84A31;
  color: #FFFBF5;
  text-align: center;
  line-height: 40rpx;
  font-size: 20rpx;
  font-weight: 700;
  padding: 0 10rpx;
  box-shadow: 0 3rpx 8rpx rgba(200, 74, 49, 0.3);
}

.hero-info {
  flex: 1;
  margin-left: 28rpx;
}

.hero-name {
  font-size: 36rpx;
  font-weight: 700;
  color: #F5EDE0;
}

.hero-meta {
  display: flex;
  gap: 20rpx;
  margin-top: 8rpx;
}

.hero-meta text {
  font-size: 24rpx;
  color: rgba(245, 237, 224, 0.72);
}

.hero-rank {
  font-size: 44rpx;
  flex-shrink: 0;
}

/* 过级进度 */
.hero-progress {
  margin-top: 32rpx;
  padding: 24rpx;
  border-radius: 20rpx;
  background: rgba(255, 255, 255, 0.12);
}

.hero-progress-head {
  display: flex;
  justify-content: space-between;
  margin-bottom: 12rpx;
}

.hero-progress-head text {
  font-size: 24rpx;
  color: rgba(245, 237, 224, 0.8);
}

.hero-progress-head text:last-child {
  font-weight: 700;
}

.hero-progress-track {
  height: 10rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.16);
  overflow: hidden;
}

.hero-progress-fill {
  height: 100%;
  border-radius: 999rpx;
  background: #C84A31;
}

/* 功能卡片 */
.feature-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  padding: 28rpx 32rpx 0;
}

.feature-card {
  display: flex;
  align-items: center;
  padding: 36rpx 32rpx;
  border-radius: 24rpx;
  background: #FFFBF5;
  box-shadow: 0 2rpx 12rpx rgba(74, 59, 50, 0.06);
}

.feature-card:active {
  transform: scale(0.99);
  background: #F8F3EA;
}

.feature-icon {
  width: 116rpx;
  height: 116rpx;
  border-radius: 24rpx;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 56rpx;
  margin-right: 28rpx;
  flex-shrink: 0;
}

.feature-icon.feihua {
  background: #E8DFD3;
}

.feature-icon.create {
  background: #DCE2E0;
}

.feature-icon.guess {
  background: #E0DCD8;
}

.feature-body {
  flex: 1;
  min-width: 0;
}

.feature-title {
  display: block;
  font-size: 34rpx;
  font-weight: 700;
  color: #4A3B32;
  font-family: 'Noto Serif SC', serif;
}

.feature-desc {
  display: block;
  margin-top: 8rpx;
  font-size: 24rpx;
  color: #7A6E64;
  line-height: 1.45;
}

/* 每日推荐 */
.daily-card {
  margin: 28rpx 32rpx 0;
  padding: 32rpx;
  border-radius: 24rpx;
  background: #FFFBF5;
  box-shadow: 0 2rpx 12rpx rgba(74, 59, 50, 0.06);
}

.daily-head {
  display: flex;
  align-items: center;
  gap: 12rpx;
  margin-bottom: 20rpx;
}

.daily-head text:first-child {
  font-size: 36rpx;
}

.daily-head text:last-child {
  font-size: 28rpx;
  font-weight: 600;
  color: #4A3B32;
  font-family: 'Noto Serif SC', serif;
}

.daily-poem {
  padding: 24rpx;
  border-radius: 18rpx;
  background: #F5F0E8;
}

.daily-line {
  display: block;
  font-size: 32rpx;
  font-weight: 600;
  color: #4A3B32;
  font-family: 'Noto Serif SC', serif;
  line-height: 1.7;
}

.daily-author {
  display: block;
  margin-top: 12rpx;
  font-size: 24rpx;
  color: #7A6E64;
}

</style>
