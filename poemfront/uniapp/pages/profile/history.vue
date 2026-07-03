<template>
  <scroll-view scroll-y class="page">
    <view class="hero-card">
      <text class="hero-kicker">成长档案 · 全链路记录</text>
      <text class="hero-title">学习记录</text>
      <text class="hero-desc">同步诗词背诵、飞花令、创作、过级、选拔和地图挑战，沉淀成可复盘的学习轨迹。</text>
      <view class="summary-grid">
        <view v-for="item in stats" :key="item.label" class="summary-item">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="filter-row">
      <view v-for="item in filters" :key="item.id" class="filter-chip" :class="{ active: activeFilter === item.id }" @click="activeFilter = item.id">
        {{ item.name }}
      </view>
    </view>

    <view class="card review-card">
      <view class="section-head">
        <view>
          <text class="section-title">本周复盘</text>
          <text class="section-sub">{{ reviewText }}</text>
        </view>
        <text class="review-pill" @click="goPlan">去计划</text>
      </view>
      <view class="review-actions">
        <view v-for="item in reviewStats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view class="trend-row">
        <view v-for="item in trends" :key="item.label" class="trend-item">
          <view class="trend-bar"><view :style="{ height: `${item.percent}%` }"></view></view>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="card queue-card">
      <view class="section-head">
        <view>
          <text class="section-title">复盘队列</text>
          <text class="section-sub">从学习记录加入需要复盘的题、诗句和作品。</text>
        </view>
        <text class="review-pill" @click="clearReviewQueue">清空</text>
      </view>
      <view v-if="reviewQueue.length" class="queue-list">
        <view v-for="item in reviewQueue" :key="item.id" class="queue-item" @click="practiceAgain(item)">
          <text>{{ item.title }}</text>
          <text>{{ item.moduleName }} · {{ item.reason }}</text>
        </view>
      </view>
      <view v-else class="empty-card compact">暂无复盘项，点开记录后可加入复盘。</view>
    </view>

    <view class="timeline">
      <view v-for="item in visibleRecords" :key="item.id" class="record-card" @click="openRecord(item)">
        <view class="record-icon">{{ item.icon }}</view>
        <view class="record-body">
          <view class="record-head">
            <text class="record-title">{{ item.title }}</text>
            <text class="record-points">{{ item.points > 0 ? '+' : '' }}{{ item.points }}</text>
          </view>
          <text class="record-meta">{{ item.moduleName }} · {{ item.desc }}</text>
          <text class="record-time">{{ item.time }}</text>
        </view>
      </view>
      <view v-if="!visibleRecords.length" class="empty-card">暂无对应记录，先去完成一次训练或挑战。</view>
    </view>

    <view v-if="selectedRecord" class="modal-mask" @click="selectedRecord = null"></view>
    <view v-if="selectedRecord" class="record-drawer">
      <text class="drawer-title">{{ selectedRecord.title }}</text>
      <text class="drawer-sub">{{ selectedRecord.moduleName }} · {{ selectedRecord.time }}</text>
      <view class="drawer-grid">
        <view><text>{{ selectedRecord.score }}</text><text>得分</text></view>
        <view><text>{{ selectedRecord.accuracy }}%</text><text>正确率</text></view>
        <view><text>{{ selectedRecord.duration }}</text><text>用时</text></view>
      </view>
      <text class="drawer-desc">{{ selectedRecord.review }}</text>
      <view class="drawer-actions">
        <view @click="addToReviewQueue(selectedRecord)">加入复盘</view>
        <view @click="practiceAgain(selectedRecord)">再练一次</view>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getCreations, getPlanList, getRecentActivity, getRecords } from '../../services/profile'

const activeFilter = ref('all')
const records = ref([])
const creationCount = ref(0)
const planCount = ref(0)
const selectedRecord = ref(null)
const reviewQueue = ref([])

const filters = [
  { id: 'all', name: '全部' },
  { id: 'recite', name: '背诵' },
  { id: 'game', name: '竞技' },
  { id: 'creation', name: '创作' },
  { id: 'exam', name: '过级' },
  { id: 'map', name: '地图' }
]

const moduleNames = {
  recite: '诗词背诵',
  game: '诗词竞技',
  flower_command: '飞花令',
  creation: '诗词创作',
  exam: '诗词过级',
  level: '诗词过级',
  contest: '选拔赛事',
  map: '诗词地图'
}

const practiceRoutes = {
  recite: '/pages/poetry/daily',
  game: '/pages/home/feihualing',
  flower_command: '/pages/home/feihualing',
  creation: '/pages/home/creation',
  exam: '/pages/level/exam',
  level: '/pages/level/exam',
  contest: '/pages/contest/index',
  map: '/pages/map/index'
}

const trends = computed(() => [
  { label: '背诵', percent: calcTrend('recite') },
  { label: '竞技', percent: calcTrend('game') },
  { label: '创作', percent: calcTrend('creation') },
  { label: '过级', percent: calcTrend('exam') }
])

const visibleRecords = computed(() => {
  if (activeFilter.value === 'all') return records.value
  if (activeFilter.value === 'game') return records.value.filter(item => ['game', 'flower_command'].includes(item.module))
  if (activeFilter.value === 'exam') return records.value.filter(item => ['exam', 'level'].includes(item.module))
  return records.value.filter(item => item.module === activeFilter.value)
})

const stats = computed(() => [
  { label: '学习记录', value: records.value.length },
  { label: '创作', value: creationCount.value },
  { label: '计划', value: planCount.value },
  { label: '累计积分', value: records.value.reduce((sum, item) => sum + Math.max(0, item.points || 0), 0) }
])

const avgScore = computed(() => {
  const scored = records.value.filter(item => item.score)
  return scored.length ? Math.round(scored.reduce((sum, item) => sum + item.score, 0) / scored.length) : 0
})

const reviewStats = computed(() => [
  { label: '平均得分', value: avgScore.value || '--' },
  { label: '复盘队列', value: reviewQueue.value.length },
  { label: '低于80分', value: records.value.filter(item => Number(item.score || 0) < 80).length }
])

const reviewText = computed(() => {
  const top = trends.value.slice().sort((a, b) => b.percent - a.percent)[0]
  return `本周${top?.label || '学习'}投入最高，建议保持节奏，并补齐低频模块。`
})

const calcTrend = (module) => {
  const count = records.value.filter(item => item.module === module || (module === 'game' && item.module === 'flower_command') || (module === 'exam' && item.module === 'level')).length
  return Math.min(100, 20 + count * 24)
}

const normalizeRecord = (item, index) => ({
  id: item.id || `record-${index}`,
  module: item.module || item.sourceType || 'recite',
  moduleName: moduleNames[item.module] || moduleNames[item.sourceType] || '学习记录',
  title: item.title || item.description || '学习记录',
  desc: item.desc || item.description || '已完成一次学习行为',
  icon: item.icon && item.icon.length <= 2 ? item.icon : (moduleNames[item.module] || '学').slice(0, 1),
  points: Number(item.points || item.pointsEarned || item.reward || 0),
  score: Number(item.score || 0),
  accuracy: Number(item.accuracy || item.correctRate || 0),
  duration: item.duration || item.usedTime || '--:--',
  time: formatTime(item.time || item.createdAt),
  review: item.review || '已记录到成长档案，可继续按计划复盘。'
})

const formatTime = (value) => {
  if (!value) return '刚刚'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getMonth() + 1}月${date.getDate()}日 ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const loadData = async () => {
  const localQueue = uni.getStorageSync('historyReviewQueue')
  reviewQueue.value = Array.isArray(localQueue) ? localQueue : []
  try {
    const [recordRes, creationRes, planRes, activityRes] = await Promise.all([
      getRecords(1, 30),
      getCreations(1, 20),
      getPlanList(),
      getRecentActivity()
    ])
    const recordList = Array.isArray(recordRes) ? recordRes : recordRes?.list
    const activityList = Array.isArray(activityRes) ? activityRes : activityRes?.list
    records.value = (recordList?.length ? recordList : activityList?.length ? activityList : []).map(normalizeRecord)
    creationCount.value = Number(creationRes?.total || creationRes?.list?.length || 0)
    const plans = Array.isArray(planRes) ? planRes : planRes?.list
    planCount.value = Array.isArray(plans) ? plans.length : 0
  } catch (e) {
    console.error('加载学习记录失败:', e)
    records.value = []
    creationCount.value = 0
    planCount.value = 0
  }
}

const openRecord = (item) => {
  selectedRecord.value = item
}

const goPlan = () => {
  uni.navigateTo({ url: '/pages/profile/plan' })
}

const syncQueue = () => {
  uni.setStorageSync('historyReviewQueue', reviewQueue.value)
}

const addToReviewQueue = (record) => {
  if (!record) return
  if (!reviewQueue.value.some(item => item.id === record.id)) {
    reviewQueue.value.unshift({ ...record, reason: Number(record.score || 0) < 80 ? '低分专项' : '主动复盘' })
    reviewQueue.value = reviewQueue.value.slice(0, 12)
    syncQueue()
  }
  selectedRecord.value = null
  uni.showToast({ title: '已加入复盘队列', icon: 'none' })
}

const clearReviewQueue = () => {
  if (!reviewQueue.value.length) return
  uni.showModal({
    title: '清空复盘队列',
    content: '确认清空当前复盘队列？',
    success: (res) => {
      if (!res.confirm) return
      reviewQueue.value = []
      syncQueue()
    }
  })
}

const practiceAgain = (record) => {
  const url = practiceRoutes[record?.module] || '/pages/home/index'
  selectedRecord.value = null
  uni.navigateTo({ url })
}

onShow(loadData)
</script>

<style scoped lang="scss">
.page { min-height: 100vh; background: #f4eadb; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.hero-card,.card,.record-card,.empty-card { border-radius: 32rpx; box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.hero-card { padding: 38rpx; background: linear-gradient(135deg,#3f4e5d,#9a6b46); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.summary-item text,.section-title,.section-sub,.review-actions text,.trend-item text,.queue-item text,.record-title,.record-meta,.record-time,.drawer-title,.drawer-sub,.drawer-desc,.drawer-grid text { display: block; }
.hero-kicker { color: rgba(255,255,255,.74); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 50rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.65; }
.summary-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12rpx; margin-top: 28rpx; }
.summary-item { padding: 18rpx 6rpx; border-radius: 22rpx; background: rgba(255,255,255,.15); text-align: center; }
.summary-item text:first-child { font-size: 30rpx; font-weight: 900; }
.summary-item text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.7); font-size: 20rpx; }
.filter-row { display: flex; gap: 12rpx; overflow-x: auto; margin: 22rpx 0; }
.filter-chip { flex-shrink: 0; padding: 14rpx 20rpx; border-radius: 999rpx; background: #fff; color: #7b6a58; font-size: 24rpx; font-weight: 800; }
.filter-chip.active { background: #3f4e5d; color: #fff8e8; }
.card { padding: 28rpx; background: rgba(255,255,255,.93); }
.section-head,.record-card,.record-head { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.section-title { font-size: 31rpx; font-weight: 900; }
.section-sub { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.5; }
.review-pill { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: #e7efe5; color: #5f755f; font-size: 23rpx; font-weight: 900; }
.review-actions { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12rpx; margin-top: 20rpx; }
.review-actions view { padding: 16rpx 8rpx; border-radius: 20rpx; background: #f4eadb; text-align: center; }
.review-actions text:first-child { color: #8e3f2b; font-size: 29rpx; font-weight: 900; }
.review-actions text:last-child { margin-top: 5rpx; color: #7b6a58; font-size: 20rpx; }
.trend-row { display: flex; align-items: flex-end; gap: 18rpx; margin-top: 24rpx; height: 150rpx; }
.trend-item { flex: 1; text-align: center; }
.trend-bar { height: 112rpx; border-radius: 999rpx; background: #ede2d4; display: flex; align-items: flex-end; overflow: hidden; }
.trend-bar view { width: 100%; background: linear-gradient(180deg,#d69861,#8e3f2b); }
.trend-item text { margin-top: 8rpx; color: #7b6a58; font-size: 21rpx; }
.timeline { margin-top: 22rpx; }
.queue-card { margin-top: 22rpx; }
.queue-list { margin-top: 16rpx; }
.queue-item { padding: 16rpx 0; border-bottom: 1rpx solid #eadccd; }
.queue-item text:first-child { color: #3d2817; font-size: 26rpx; font-weight: 900; }
.queue-item text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; }
.record-card { margin-bottom: 18rpx; padding: 24rpx; background: rgba(255,255,255,.94); }
.record-icon { flex-shrink: 0; width: 76rpx; height: 76rpx; border-radius: 24rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 76rpx; font-size: 30rpx; font-weight: 900; }
.record-body { flex: 1; min-width: 0; }
.record-title { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.record-points { color: #8e3f2b; font-size: 26rpx; font-weight: 900; }
.record-meta,.record-time { margin-top: 6rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.empty-card { padding: 30rpx; background: #fff; color: #7b6a58; font-size: 25rpx; text-align: center; }
.empty-card.compact { margin-top: 16rpx; padding: 22rpx; }
.modal-mask { position: fixed; inset: 0; z-index: 80; background: rgba(45,35,25,.28); }
.record-drawer { position: fixed; left: 24rpx; right: 24rpx; bottom: 24rpx; z-index: 90; padding: 30rpx; border-radius: 34rpx; background: #fff8e8; box-shadow: 0 -12rpx 42rpx rgba(44,32,18,.18); }
.drawer-title { color: #3d2817; font-size: 34rpx; font-weight: 900; }
.drawer-sub { margin-top: 8rpx; color: #7b6a58; font-size: 24rpx; }
.drawer-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14rpx; margin-top: 24rpx; }
.drawer-grid view { padding: 20rpx 8rpx; border-radius: 22rpx; background: #f4eadb; text-align: center; }
.drawer-grid text:first-child { color: #8e3f2b; font-size: 30rpx; font-weight: 900; }
.drawer-grid text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.drawer-desc { margin-top: 24rpx; color: #5f5145; font-size: 25rpx; line-height: 1.6; }
.drawer-actions { display: flex; gap: 14rpx; margin-top: 24rpx; }
.drawer-actions view { flex: 1; height: 82rpx; border-radius: 24rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 82rpx; font-size: 28rpx; font-weight: 900; }
.drawer-actions view:first-child { background: #8e3f2b; }
</style>
