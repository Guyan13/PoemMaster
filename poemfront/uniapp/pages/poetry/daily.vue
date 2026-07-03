<template>
  <scroll-view scroll-y class="page">
    <view class="hero card">
      <view class="hero-head">
        <view>
          <text class="eyebrow">今日推荐 · {{ today.dateText }}</text>
          <text class="title">{{ today.title }}</text>
          <text class="meta">{{ today.dynasty }} · {{ today.author }}</text>
        </view>
        <text class="daily-badge">{{ today.levelTag }}</text>
      </view>
      <text class="content">{{ today.content }}</text>
      <view class="tag-row">
        <text v-for="tag in today.tags" :key="tag" class="tag">{{ tag }}</text>
      </view>
      <view class="hero-actions">
        <view @click="goDetail(today.id)">查看详情</view>
        <view @click="addTodayToReview">加入复习</view>
      </view>
    </view>

    <view class="section">
      <text class="section-title">节气解读</text>
      <view class="card info-card">
        <text class="info-title">{{ season.title }}</text>
        <text class="info-text">{{ season.desc }}</text>
      </view>
    </view>

    <view class="section">
      <view class="section-head">
        <text class="section-title">今日任务</text>
        <text class="section-action">已完成 {{ completedCount }}/{{ tasks.length }}</text>
      </view>
      <view class="task-list">
        <view v-for="task in tasks" :key="task.id" class="card task-item" :class="{ done: isTaskDone(task.id) }" @click="finishTask(task)">
          <text class="task-icon">{{ task.icon }}</text>
          <view class="task-body">
            <text class="task-title">{{ task.title }}</text>
            <text class="task-desc">{{ task.desc }}</text>
          </view>
          <text class="task-score">{{ isTaskDone(task.id) ? '已完成' : '+' + task.score }}</text>
        </view>
      </view>
    </view>

    <view class="section">
      <text class="section-title">延伸阅读</text>
      <view v-for="item in reads" :key="item.id" class="card read-item" @click="goDetail(item.id)">
        <text class="read-title">{{ item.title }}</text>
        <text class="read-meta">{{ item.dynasty }} · {{ item.author }}</text>
        <text class="read-desc">{{ item.desc }}</text>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getDailyPoetry, getRecommendedPoetry } from '../../services/poetry'
import { addUserPoints, getUserArrayStorage, getUserStorage, setUserStorage } from '../../utils/user-storage'

const today = ref({})
const reads = ref([])
const doneTaskIds = ref([])

const tasks = ref([
  { id: 'read', icon: '读', title: '朗读 2 遍', desc: '配合语感练习，熟悉停顿和节奏。', score: 10, action: 'detail' },
  { id: 'recite', icon: '背', title: '背诵 1 首', desc: '完成今日推荐篇章，并加入复习清单。', score: 20, action: 'review' },
  { id: 'share', icon: '写', title: '写下感悟', desc: '在互动区发布一句自己的理解。', score: 15, action: 'post' }
])

const season = computed(() => ({
  title: '谷雨读诗',
  desc: '以"雨""花""春"为索引，串联背诵、飞花令和创作三种学习方式，把诗词从记忆变成日常使用。'
}))

const completedCount = computed(() => doneTaskIds.value.length)

const normalizeDaily = (item = {}) => ({
  ...item,
  id: item.id || item.poetryId,
  title: item.title || item.name || '暂无推荐',
  dynasty: item.dynasty || '古代',
  author: item.author || '佚名',
  content: item.content || item.excerpt || '',
  translation: item.translation || item.interpretation || '',
  tags: Array.isArray(item.tags) ? item.tags : [],
  dateText: item.dateText || formatDate(Date.now())
})

const formatDate = (value) => {
  const date = new Date(value)
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const todayKey = () => {
  const date = new Date()
  return `${date.getFullYear()}-${date.getMonth() + 1}-${date.getDate()}`
}

const loadDoneTasks = () => {
  const saved = getUserStorage('dailyPoetryTasks', {}) || {}
  doneTaskIds.value = Array.isArray(saved[todayKey()]) ? saved[todayKey()] : []
}

const saveDoneTasks = () => {
  const saved = getUserStorage('dailyPoetryTasks', {}) || {}
  saved[todayKey()] = doneTaskIds.value
  setUserStorage('dailyPoetryTasks', saved)
}

const loadDaily = async () => {
  try {
    const data = await getDailyPoetry({ loading: false, showError: false })
    if (data) today.value = normalizeDaily(data.poem || data)
  } catch (e) {
    console.error('加载每日推荐失败:', e)
  }
}

const loadReads = async () => {
  reads.value = []
  try {
    const data = await getRecommendedPoetry()
    const list = Array.isArray(data) ? data : data?.list || []
    if (Array.isArray(list) && list.length) {
      reads.value = list.slice(0, 3).map((item, index) => ({
        id: item.id || item.poetryId || index + 1,
        title: item.title || item.name || '推荐诗词',
        dynasty: item.dynasty || '古代',
        author: item.author || '佚名',
        desc: item.description || item.translation || item.content || '推荐延伸阅读。'
      }))
    }
  } catch (e) {
    console.error('加载推荐诗词失败:', e)
  }
}

const isTaskDone = (id) => doneTaskIds.value.includes(id)

const addPointsRecord = (task) => {
  addUserPoints(task.score, { id: `daily-${task.id}-${todayKey()}`, title: `每日诗词：${task.title}`, type: 'earn' })
}

const addTodayToReview = () => {
  const list = getUserArrayStorage('reviewMyPoems')
  if (!list.some(item => item.poemId === today.value.id)) {
    list.unshift({ id: Date.now(), poemId: today.value.id, title: today.value.title, author: today.value.author, dynasty: today.value.dynasty, content: today.value.content, translation: today.value.translation, appreciation: today.value.tags.join('；'), status: 'learning', source: 'daily-poetry', reviewCount: 0, nextReview: null, interval: 0, importedAt: Date.now() })
    setUserStorage('reviewMyPoems', list.slice(0, 80))
  }
  uni.showToast({ title: '已加入复习清单', icon: 'success' })
}

const finishTask = (task) => {
  if (isTaskDone(task.id)) {
    routeTask(task)
    return
  }
  doneTaskIds.value.push(task.id)
  saveDoneTasks()
  addPointsRecord(task)
  if (task.action === 'review') addTodayToReview()
  uni.showToast({ title: `完成任务 +${task.score}`, icon: 'success' })
  routeTask(task)
}

const routeTask = (task) => {
  if (task.action === 'detail') goDetail(today.value.id)
  if (task.action === 'post') uni.navigateTo({ url: '/pages/social/post' })
}

const goDetail = (id) => uni.navigateTo({ url: `/pages/poetry/detail?id=${id}` })

onShow(() => {
  loadDoneTasks()
  loadDaily()
  loadReads()
})
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #f5f0e8; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.card { background: #fff; border-radius: 26rpx; padding: 28rpx; box-shadow: 0 8rpx 24rpx rgba(67,37,13,.08); }
.hero { background: linear-gradient(135deg,#fff8ea,#ffffff); }
.hero-head,.section-head,.task-item,.hero-actions { display: flex; align-items: center; justify-content: space-between; }
.eyebrow,.title,.meta,.content,.section-title,.info-title,.info-text,.task-title,.task-desc,.task-score,.read-title,.read-meta,.read-desc { display: block; }
.eyebrow { font-size: 24rpx; color: #6b5b45; }
.title { margin-top: 12rpx; font-size: 42rpx; font-weight: 900; color: #3d2817; }
.meta { margin-top: 10rpx; color: #7f6a54; font-size: 24rpx; }
.daily-badge { flex-shrink: 0; padding: 10rpx 16rpx; border-radius: 999rpx; background: #efe1c3; color: #8a5b2d; font-size: 22rpx; font-weight: 900; }
.content { margin-top: 28rpx; font-size: 34rpx; line-height: 1.9; color: #4c3524; }
.tag-row { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 24rpx; }
.tag { padding: 8rpx 18rpx; border-radius: 999rpx; background: #efe1c3; color: #6b5b45; font-size: 22rpx; }
.hero-actions { gap: 14rpx; margin-top: 26rpx; }
.hero-actions view { flex: 1; height: 72rpx; border-radius: 22rpx; text-align: center; line-height: 72rpx; font-size: 25rpx; font-weight: 900; }
.hero-actions view:first-child { background: #3f4e5d; color: #fff8e8; }
.hero-actions view:last-child { background: #c84a31; color: #f5ede0; }
.section { margin-top: 28rpx; }
.section-title { margin-bottom: 16rpx; font-size: 30rpx; font-weight: 900; color: #3d2817; }
.section-action { color: #c84a31; font-size: 24rpx; font-weight: 900; }
.info-card { background: #fffaf2; }
.info-title { font-size: 28rpx; font-weight: 900; color: #6b5b45; }
.info-text,.task-desc,.read-desc { margin-top: 12rpx; font-size: 26rpx; line-height: 1.7; color: #6f5a45; }
.task-list,.read-item + .read-item { margin-top: 16rpx; }
.task-item { gap: 20rpx; margin-bottom: 16rpx; }
.task-item.done { background: #e7efe5; }
.task-icon { width: 72rpx; height: 72rpx; border-radius: 20rpx; background: #efe1c3; color: #6b5b45; text-align: center; line-height: 72rpx; font-size: 30rpx; font-weight: 900; }
.task-body { flex: 1; }
.task-title,.read-title { font-size: 28rpx; font-weight: 900; color: #3d2817; }
.task-score { color: #c77b19; font-size: 26rpx; font-weight: 900; }
.read-meta { margin-top: 8rpx; font-size: 24rpx; color: #8e775d; }
</style>
