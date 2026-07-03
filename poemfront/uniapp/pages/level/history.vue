<template>
  <scroll-view scroll-y class="history-page">
    <view class="summary card">
      <view class="summary-head">
        <view>
          <text class="summary-kicker">过级档案</text>
          <text class="summary-title">考试记录总览</text>
        </view>
        <text class="review-chip">复习队列 {{ reviewQueue.length }}</text>
      </view>
      <view class="summary-grid">
        <view v-for="item in stats" :key="item.label" class="summary-item">
          <text class="summary-value">{{ item.value }}</text>
          <text class="summary-label">{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="card filter-card">
      <view v-for="item in filters" :key="item.id" class="filter-pill" :class="{ active: activeFilter === item.id }" @tap="activeFilter = item.id">
        {{ item.name }}
      </view>
    </view>

    <view v-if="visibleRecords.length === 0" class="card empty-card">
      <text>暂无对应考试记录，完成一次过级考试后会自动生成档案。</text>
    </view>

    <view v-for="record in visibleRecords" :key="record.id" class="card record-card">
      <view class="record-head">
        <view>
          <text class="record-title">{{ record.moduleName }} · 第 {{ record.level }} 级</text>
          <text class="record-date">{{ record.dateText }}</text>
        </view>
        <view class="score-box" :class="{ failed: !record.passed }">
          <text>{{ record.score }}</text>
          <text>{{ record.passed ? '已通过' : '未通过' }}</text>
        </view>
      </view>

      <text class="record-desc">{{ record.desc }}</text>

      <view class="tag-row">
        <text v-for="tag in record.tags" :key="tag" class="tag">{{ tag }}</text>
      </view>

      <view class="record-actions">
        <view class="ghost-btn" @tap="addReview(record)">加入复习</view>
        <view class="ghost-btn" @tap="goExam(record)">再考一次</view>
        <view class="primary-btn" @tap="openResult(record)">查看结果</view>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getUserArrayStorage, getUserStorage, setUserStorage } from '../../utils/user-storage'
import { getExamList } from '../../services/level'

const activeFilter = ref('all')
const records = ref([])
const reviewQueue = ref([])
const loading = ref(true)

const filters = [
  { id: 'all', name: '全部' },
  { id: 'passed', name: '已通过' },
  { id: 'failed', name: '待提升' }
]

const moduleNameMap = {
  poetry: '闲来寻诗韵',
  prose: '漫步拾文趣',
  overseas: '诗词传海外'
}

const visibleRecords = computed(() => {
  if (activeFilter.value === 'passed') return records.value.filter(item => item.passed)
  if (activeFilter.value === 'failed') return records.value.filter(item => !item.passed)
  return records.value
})

const stats = computed(() => {
  const attempts = records.value.length
  const highest = attempts ? Math.max(...records.value.map(item => Number(item.score || 0))) : 0
  const passed = records.value.filter(item => item.passed).length
  const wrongTotal = records.value.reduce((sum, item) => sum + Number(item.wrongCount || 0), 0)
  return [
    { label: '累计考试', value: attempts },
    { label: '最高分', value: highest },
    { label: '通过次数', value: passed },
    { label: '待复盘错题', value: wrongTotal }
  ]
})

const formatDate = (value) => {
  const date = new Date(value || Date.now())
  return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const normalizeRecord = (item, index) => {
  const wrongCount = Array.isArray(item.records) ? item.records.filter(record => !record.correct).length : Number(item.wrongCount || 0)
  const moduleName = item.moduleName || moduleNameMap[item.mode] || '诗词过级'
  return {
    ...item,
    id: item.id || `${item.mode || 'level'}-${item.createdAt || index}`,
    moduleName,
    level: item.level || 1,
    passScore: item.passScore || 80,
    passed: typeof item.passed === 'boolean' ? item.passed : Number(item.score || 0) >= Number(item.passScore || 80),
    wrongCount,
    dateText: item.dateText || formatDate(item.createdAt),
    desc: item.desc || (wrongCount > 0 ? `${moduleName}还有 ${wrongCount} 道错题，建议加入复习清单。` : `${moduleName}表现稳定，可继续挑战下一等级。`),
    tags: item.tags || [Number(item.score || 0) >= Number(item.passScore || 80) ? '已通过' : '未通过', `错题 ${wrongCount}`, `奖励 ${item.reward || 0}`]
  }
}

const loadRecords = async () => {
  loading.value = true
  // 先加载本地缓存快速展示
  const localHistory = getUserArrayStorage('levelExamHistory')
  const localLatest = getUserStorage('levelExamLatest', null)
  const localSource = Array.isArray(localHistory) && localHistory.length ? localHistory : []
  const localList = localLatest ? [localLatest, ...localSource] : localSource
  const seen = new Set()
  records.value = localList.map(normalizeRecord).filter(item => {
    if (seen.has(item.id)) return false
    seen.add(item.id)
    return true
  })
  loading.value = false

  // 异步从后端同步
  try {
    const data = await getExamList({ page: 1, size: 50 })
    const list = Array.isArray(data) ? data : (data?.records || data?.list || [])
    if (list.length) {
      records.value = list.map(normalizeRecord)
      setUserStorage('levelExamHistory', list)
    }
  } catch (e) {}
  reviewQueue.value = getUserArrayStorage('levelReviewQueue')
}

const addReview = (record) => {
  const wrongs = Array.isArray(record.records) ? record.records.filter(item => !item.correct) : []
  const items = wrongs.length ? wrongs.map(item => ({ ...item, mode: record.mode, moduleName: record.moduleName, recordId: record.id })) : [{ id: `${record.id}-summary`, mode: record.mode, moduleName: record.moduleName, question: record.desc, correctAnswer: '复习本级薄弱题型', correct: false }]
  reviewQueue.value = [...items, ...reviewQueue.value].slice(0, 30)
  setUserStorage('levelReviewQueue', reviewQueue.value)
  uni.showToast({ title: '已加入复习清单', icon: 'success' })
}

const goExam = (record) => {
  uni.navigateTo({ url: `/pages/level/exam?mode=${record.mode || 'poetry'}` })
}

const openResult = (record) => {
  setUserStorage('levelExamLatest', record)
  uni.navigateTo({ url: `/pages/level/result?mode=${record.mode || 'poetry'}&score=${record.score}` })
}

onShow(() => {
  loadRecords()
})
</script>

<style lang="scss" scoped>
.history-page { min-height: 100vh; background: #f5f0e8; padding: 24rpx; box-sizing: border-box; color: #4a3b32; }
.card { margin-bottom: 20rpx; padding: 28rpx; border-radius: 30rpx; background: rgba(255,255,255,.94); box-shadow: 0 12rpx 34rpx rgba(74,59,50,.08); }
.summary { background: linear-gradient(135deg,#c84a31,#b8703a); }
.summary-head,.summary-grid,.record-head,.record-actions,.filter-card { display: flex; align-items: center; justify-content: space-between; }
.summary-kicker,.summary-title,.summary-value,.summary-label,.record-title,.record-date,.record-desc,.score-box text,.empty-card text { display: block; }
.summary-kicker { color: rgba(245,237,224,.75); font-size: 24rpx; }
.summary-title { margin-top: 10rpx; color: #f5ede0; font-size: 42rpx; font-weight: 900; }
.review-chip { padding: 12rpx 18rpx; border-radius: 999rpx; background: rgba(255,255,255,.18); color: #f5ede0; font-size: 23rpx; font-weight: 900; }
.summary-grid { gap: 12rpx; margin-top: 26rpx; }
.summary-item { flex: 1; padding: 20rpx 8rpx; border-radius: 22rpx; background: rgba(255,255,255,.18); text-align: center; }
.summary-value { color: #f5ede0; font-size: 34rpx; font-weight: 900; }
.summary-label { margin-top: 6rpx; color: rgba(245,237,224,.75); font-size: 21rpx; }
.filter-card { gap: 12rpx; padding: 16rpx; }
.filter-pill { flex: 1; padding: 16rpx 8rpx; border-radius: 999rpx; background: #ede8e0; color: #7a6e64; text-align: center; font-size: 24rpx; font-weight: 900; }
.filter-pill.active { background: #c84a31; color: #f5ede0; }
.empty-card { text-align: center; }
.empty-card text { color: #7a6e64; font-size: 26rpx; }
.record-head { gap: 20rpx; }
.record-title { color: #4a3b32; font-size: 30rpx; font-weight: 900; }
.record-date { margin-top: 8rpx; color: #7a6e64; font-size: 23rpx; }
.score-box { min-width: 106rpx; padding: 14rpx 10rpx; border-radius: 22rpx; background: #e7efe5; text-align: center; }
.score-box.failed { background: #fee2e2; }
.score-box text:first-child { color: #c84a31; font-size: 36rpx; font-weight: 900; }
.score-box text:last-child { margin-top: 4rpx; color: #7a6e64; font-size: 21rpx; }
.record-desc { margin-top: 18rpx; color: #6f5a45; font-size: 25rpx; line-height: 1.6; }
.tag-row { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 18rpx; }
.tag { padding: 8rpx 16rpx; border-radius: 999rpx; background: #efe1c3; color: #c84a31; font-size: 22rpx; }
.record-actions { gap: 12rpx; margin-top: 22rpx; }
.ghost-btn,.primary-btn { flex: 1; height: 72rpx; border-radius: 22rpx; text-align: center; line-height: 72rpx; font-size: 25rpx; font-weight: 900; }
.ghost-btn { background: #ede8e0; color: #4a3b32; }
.primary-btn { background: #c84a31; color: #f5ede0; }
</style>
