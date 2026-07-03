<template>
  <scroll-view scroll-y class="ranking-page">
    <view class="hero-board">
      <view class="title-ribbon">
        <text>选拔榜单</text>
      </view>
      <view class="podium">
        <view v-for="item in podiumLayout" :key="item.slot" class="podium-player" :class="item.className">
          <view class="honor-tag" :class="item.color">{{ item.title }}</view>
          <view class="avatar-frame" :class="{ crown: item.rank === 1 }"><text>{{ item.avatar }}</text></view>
          <view class="stage-card">
            <text>{{ item.rank }}</text>
            <text>{{ item.name }}</text>
            <text>{{ item.score }}分</text>
          </view>
        </view>
      </view>
    </view>

    <view class="board">
      <view class="summary-card">
        <text class="summary-title">榜单概览</text>
        <view class="summary-grid">
          <view v-for="item in rankingSummary" :key="item.label" class="summary-item">
            <text>{{ item.value }}</text>
            <text>{{ item.label }}</text>
          </view>
        </view>
      </view>

      <view class="board-tabs">
        <view v-for="item in filters" :key="item.id" :class="{ active: activeFilter === item.id }" @click="activeFilter = item.id">{{ item.name }}</view>
      </view>

      <view class="filter-tip">{{ activeFilterInfo }}</view>

      <view v-if="myRank" class="my-row" :class="{ selected: myRank.semifinalSelected }">
        <view class="rank-num mine">{{ myRank.rank }}</view>
        <view class="mini-avatar">{{ myRank.avatar }}</view>
        <view class="player-info"><text>{{ myRank.name }}</text><text>{{ myRank.meta }}</text></view>
        <view class="stage-num">{{ myRank.usedTime }}</view>
        <view class="score-badge"><text>{{ myRank.score }}</text></view>
      </view>

      <view v-if="rankingLoading" class="rank-empty">正在读取后端榜单...</view>
      <view v-else-if="rankingError" class="rank-empty error" @click="loadRanking()">{{ rankingError }}，点击重试</view>
      <view v-else-if="visibleRanking.length === 0" class="rank-empty">暂无后端榜单数据，报名参赛并完成答题后会生成排名。</view>
      <view v-else>
        <view v-for="item in listWithoutPodium" :key="item.id" class="rank-row" :class="{ selected: item.semifinalSelected }">
          <view class="rank-num">{{ item.rank }}</view>
          <view class="mini-avatar">{{ item.avatar }}</view>
          <view class="player-info"><text>{{ item.name }}</text><text>{{ item.meta }}</text></view>
          <view class="stage-num">{{ item.stage }}</view>
          <view class="score-badge"><text>{{ item.score }}</text></view>
        </view>
      </view>
    </view>

    <view class="promotion-card">
      <view class="promotion-head">
        <view>
          <text class="promotion-title">我的晋级状态</text>
          <text class="promotion-desc">{{ promotionAdvice }}</text>
        </view>
        <text class="promotion-tag">{{ filters.find(item => item.id === activeFilter)?.name }}</text>
      </view>
      <view class="promotion-grid">
        <view v-for="item in promotionStats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view class="promotion-track"><view :style="{ width: `${promotionProgress}%` }"></view></view>
      <view class="promotion-action" @click="goPromotionAction">{{ promotionActionText }}</view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { DEFAULT_CONTEST_ID, getContestRanking } from '../../services/contest'
import { connectWebSocket, subscribeTopic, disconnectWebSocket } from '../../services/websocket'

const contestId = ref(DEFAULT_CONTEST_ID)
const activeFilter = ref('national')
const practiceResult = ref(null)
const rankingLoading = ref(false)
const rankingError = ref('')
let rankRefreshTimer = null
let wsUnsubscribe = null
const filters = [
  { id: 'national', name: '全国榜' },
  { id: 'region', name: '区域榜' },
  { id: 'personal', name: '附近榜' },
  { id: 'time', name: '竞速榜' }
]

const ranking = ref([])

const normalizeRankings = (list = []) => {
  const currentUserId = getCurrentUserId()
  return list.map((item, index) => {
    const userId = item.userId || item.id
    const name = item.name || item.nickname || `参赛者${index + 1}`
    const usedTime = item.usedTime || formatMs(item.totalTimeMs)
    const correctCount = Number(item.correctCount ?? item.correctAnswers ?? 0)
    const accuracy = Number(item.accuracy ?? item.correctRate ?? 0)
    const meta = item.meta || (item.correctCount !== undefined
      ? `答对${correctCount}题 · 用时 ${usedTime}`
      : `${item.region || '全国'} · 正确率 ${accuracy}% · ${usedTime}`)

    return {
      id: String(userId || `rank-${index}`),
      userId,
      rank: item.rank || index + 1,
      avatar: item.avatar || name.slice(0, 1),
      name,
      region: item.region || '全国',
      meta,
      usedTime,
      score: Number(item.score ?? item.totalScore ?? 0),
      correctCount,
      accuracy,
      totalTimeMs: Number(item.totalTimeMs || 0),
      stage: item.semifinalStatus || item.stage || item.status || '参赛成绩',
      regionRank: item.regionRank,
      regionSize: item.regionSize,
      semifinalCutoffRank: item.semifinalCutoffRank,
      semifinalCutoffScore: item.semifinalCutoffScore,
      semifinalCandidate: !!item.semifinalCandidate,
      semifinalSelected: !!item.semifinalSelected,
      semifinalStatus: item.semifinalStatus || '未入选',
      reviewStatus: item.reviewStatus || 'pending',
      isMine: userId !== undefined && String(userId) === currentUserId
    }
  })
}

const getCurrentUserId = () => {
  try {
    const userInfo = uni.getStorageSync('userInfo') || {}
    return String(userInfo.id || userInfo.userId || userInfo.phone || 1)
  } catch (e) {
    return '1'
  }
}

const formatMs = (value) => {
  if (value === null || value === undefined) return '--:--'
  const totalSeconds = Math.max(0, Math.floor(value / 1000))
  return `${String(Math.floor(totalSeconds / 60)).padStart(2, '0')}:${String(totalSeconds % 60).padStart(2, '0')}`
}

const comparePreliminary = (a, b) => {
  if (b.accuracy !== a.accuracy) return b.accuracy - a.accuracy
  if (a.totalTimeMs !== b.totalTimeMs) return a.totalTimeMs - b.totalTimeMs
  return b.score - a.score
}

const rankedList = computed(() => [...ranking.value].sort(comparePreliminary).map((item, index) => ({ ...item, rank: index + 1 })))
const visibleRanking = computed(() => {
  if (activeFilter.value === 'region') return myRank.value ? rankedList.value.filter(item => item.region === myRank.value.region) : rankedList.value
  if (activeFilter.value === 'personal') return rankedList.value.slice(-5)
  if (activeFilter.value === 'time') return [...rankedList.value].sort((a, b) => a.usedTime.localeCompare(b.usedTime)).map((item, index) => ({ ...item, rank: index + 1 }))
  return rankedList.value
})
const podium = computed(() => visibleRanking.value.slice(0, 3))
const podiumLayout = computed(() => {
  const safe = [podium.value[1], podium.value[0], podium.value[2]].map((item, index) => item || { rank: index + 1, avatar: '诗', name: '待上榜', score: 0 })
  return [
    { ...safe[0], slot: 'second', className: 'second', color: 'blue', title: '诗词新锐' },
    { ...safe[1], slot: 'first', className: 'first', color: 'gold', title: '青莲榜首' },
    { ...safe[2], slot: 'third', className: 'third', color: 'purple', title: '飞花王者' }
  ]
})
const listWithoutPodium = computed(() => visibleRanking.value.filter(item => item.rank > 3 && !item.isMine))
const myRank = computed(() => rankedList.value.find(item => item.isMine) || null)
const promotionLine = computed(() => Number(myRank.value?.semifinalCutoffScore || rankedList.value[2]?.score || 0))
const myPromotionGap = computed(() => Math.max(0, promotionLine.value - Number(myRank.value?.score || 0)))
const rankingSummary = computed(() => [
  { label: '当前筛选', value: filters.find(item => item.id === activeFilter.value)?.name || '全国榜' },
  { label: '入选线', value: myRank.value?.semifinalCutoffRank ? `前${myRank.value.semifinalCutoffRank}名` : '--' },
  { label: '上榜人数', value: rankedList.value.length || '--' }
])
const promotionStats = computed(() => [
  { label: '全国名次', value: myRank.value?.rank || '--' },
  { label: '区域名次', value: myRank.value?.regionRank ? `${myRank.value.regionRank}/${myRank.value.regionSize}` : '--' },
  { label: '入选线', value: myRank.value?.semifinalCutoffRank ? `前${myRank.value.semifinalCutoffRank}` : '--' },
  { label: '半决状态', value: myRank.value?.semifinalStatus || '待海选' },
  { label: '当前分数', value: myRank.value?.score || 0 },
  { label: '分数差距', value: myPromotionGap.value }
])
const promotionProgress = computed(() => {
  if (!myRank.value) return 0
  if (myRank.value.semifinalSelected) return 100
  const line = Math.max(1, promotionLine.value)
  return Math.min(100, Math.round((Number(myRank.value.score || 0) / line) * 100))
})
const promotionActionText = computed(() => {
  if (!myRank.value) return '去正式海选'
  return myRank.value.semifinalSelected ? '已入选 · 继续备赛' : myPromotionGap.value <= 0 ? '等待复核' : '去正式海选'
})
const activeFilterInfo = computed(() => ({
  national: '全国榜按正式成绩排序，模拟训练只用于赛前参考。',
  region: '区域榜展示本地及周边赛区选手，适合判断半决赛候选压力。',
  personal: '附近榜优先展示与你排名接近的选手，方便估算追赶目标。',
  time: '竞速榜按用时排序，分数相近时会影响综合排名。'
}[activeFilter.value] || '榜单数据按当前筛选口径展示。'))
const promotionAdvice = computed(() => {
  if (!myRank.value) return '暂未获取到你的排名信息，请先参赛。'
  if (myRank.value.semifinalSelected) return `已进入${myRank.value.region || '本区域'}半决赛入选名单，保持备赛节奏即可。`
  if (myRank.value.semifinalCandidate) return `已达到区域前10%候选线，当前处于资格复核阶段。`
  if (!practiceResult.value) return '暂无训练成绩，先完成一次赛前练习以估算追赶路径。'
  if (myPromotionGap.value <= 0) return '当前已达到预估晋级线，建议保持正确率并优化答题速度。'
  return `距离预估晋级线还差 ${myPromotionGap.value} 分，最近训练正确率 ${practiceResult.value.accuracy || 0}%。`
})

const loadRanking = async (options = {}) => {
  const { silent = false } = options
  if (!silent) rankingLoading.value = true
  rankingError.value = ''
  try {
    const data = await getContestRanking(contestId.value)
    const list = Array.isArray(data) ? data : data?.rankings
    ranking.value = Array.isArray(list) ? normalizeRankings(list) : []
  } catch (e) {
    if (!silent || !ranking.value.length) rankingError.value = '后端榜单暂不可用'
  } finally {
    if (!silent) rankingLoading.value = false
  }
}

const startRankingRefresh = () => {
  connectWebSocket(() => {
    wsUnsubscribe = subscribeTopic(`/topic/contest/${contestId.value}/ranking`, (payload) => {
      const list = Array.isArray(payload) ? payload : payload?.rankings
      if (Array.isArray(list)) {
        ranking.value = normalizeRankings(list)
      }
    })
  }, (err) => {
    console.error('[Ranking] WebSocket error', err)
    rankRefreshTimer = setInterval(() => loadRanking({ silent: true }), 15000)
  })
}

const loadLocalPractice = () => {
  const latest = uni.getStorageSync('contestPracticeResult')
  practiceResult.value = latest || null
}

const goPractice = () => {
  uni.navigateTo({ url: `/pages/contest/practice?contestId=${contestId.value}` })
}

const goPreliminary = () => {
  uni.navigateTo({ url: `/pages/contest/preliminary?contestId=${contestId.value}` })
}

const goPromotionAction = () => {
  if (myRank.value?.semifinalSelected) goPractice()
  else goPreliminary()
}

onLoad((query = {}) => {
  contestId.value = Number(query.contestId || DEFAULT_CONTEST_ID)
  loadLocalPractice()
})

onMounted(async () => {
  await loadRanking()
  loadLocalPractice()
  startRankingRefresh()
})

onUnmounted(() => {
  if (rankRefreshTimer) clearInterval(rankRefreshTimer)
  if (wsUnsubscribe) wsUnsubscribe()
  disconnectWebSocket()
})
</script>

<style lang="scss" scoped>
.ranking-page { min-height: 100vh; background: #ecd0a5; padding-bottom: 34rpx; box-sizing: border-box; color: #3d2817; }
.hero-board { position: relative; padding: 46rpx 24rpx 0; min-height: 520rpx; background: linear-gradient(180deg,#a85a45 0%,#d69861 76%,#ecd0a5 100%); overflow: hidden; }
.hero-board::before { content: ''; position: absolute; left: 70rpx; right: 70rpx; top: 0; height: 520rpx; border-radius: 0 0 46rpx 46rpx; background: rgba(248,234,208,.68); }
.title-ribbon { position: relative; z-index: 2; width: 410rpx; height: 86rpx; margin: 0 auto; border-radius: 22rpx; background: #e4b75e; border: 6rpx solid #8d6330; box-shadow: 0 8rpx 0 #a87335; text-align: center; line-height: 78rpx; }
.title-ribbon text { color: #fff8e8; font-size: 38rpx; font-weight: 900; }
.podium { position: relative; z-index: 3; display: flex; align-items: flex-end; justify-content: space-between; margin-top: 56rpx; }
.podium-player { width: 31%; text-align: center; }
.podium-player.first { transform: translateY(-30rpx); }
.honor-tag { display: inline-block; padding: 8rpx 16rpx; border-radius: 999rpx; color: #fff8e8; font-size: 20rpx; font-weight: 900; border: 3rpx solid rgba(255,255,255,.75); }
.honor-tag.gold { background: #9b6b2a; }
.honor-tag.blue { background: #5f7fa9; }
.honor-tag.purple { background: #9470a9; }
.avatar-frame { width: 122rpx; height: 122rpx; margin: 10rpx auto; border-radius: 28rpx; background: #fdf6e8; border: 7rpx solid #b97938; box-shadow: 0 8rpx 0 rgba(92,58,24,.24); display: flex; align-items: center; justify-content: center; }
.avatar-frame text { font-size: 54rpx; font-weight: 900; color: #8e3f2b; }
.avatar-frame.crown { width: 152rpx; height: 152rpx; border-color: #d39a31; }
.avatar-frame.crown text { font-size: 70rpx; }
.stage-card { min-height: 110rpx; border-radius: 22rpx 22rpx 0 0; padding: 14rpx 8rpx; background: #b65c51; color: #fff8e8; box-shadow: inset 0 6rpx 0 rgba(255,255,255,.22); }
.second .stage-card { background: #5d92bf; }
.third .stage-card { background: #9b7558; }
.stage-card text { display: block; font-weight: 900; }
.stage-card text:first-child { font-size: 34rpx; }
.stage-card text:nth-child(2) { margin-top: 4rpx; font-size: 24rpx; }
.stage-card text:last-child { margin-top: 4rpx; font-size: 21rpx; opacity: .82; }
.summary-card { margin-bottom: 20rpx; padding: 18rpx; border-radius: 26rpx; background: #f7ead7; }
.summary-title { display: block; margin-bottom: 14rpx; color: #7b5230; font-size: 24rpx; font-weight: 900; }
.summary-grid { display: flex; gap: 12rpx; }
.summary-item { flex: 1; padding: 16rpx 8rpx; border-radius: 20rpx; background: rgba(255,248,232,.82); text-align: center; }
.summary-item text { display: block; }
.summary-item text:first-child { color: #8e3f2b; font-size: 28rpx; font-weight: 900; }
.summary-item text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.board { margin: -16rpx 24rpx 0; position: relative; z-index: 4; padding: 22rpx; border-radius: 34rpx; background: #fff8e8; box-shadow: 0 18rpx 46rpx rgba(88,52,18,.16); }
.board-tabs { display: flex; gap: 12rpx; margin-bottom: 18rpx; }
.board-tabs view { flex: 1; padding: 14rpx 6rpx; border-radius: 999rpx; background: #ede2d4; color: #7b6a58; text-align: center; font-size: 23rpx; font-weight: 900; }
.board-tabs view.active { background: #8e3f2b; color: #fff8e8; }
.filter-tip { margin-bottom: 16rpx; padding: 18rpx 20rpx; border-radius: 22rpx; background: #f6efe4; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.rank-empty { margin-top: 14rpx; padding: 28rpx 20rpx; border-radius: 24rpx; background: #f6efe4; color: #7b6a58; font-size: 24rpx; line-height: 1.55; text-align: center; }
.rank-empty.error { color: #8e3f2b; background: #f2dfd2; font-weight: 900; }
.my-row,.rank-row { display: flex; align-items: center; gap: 14rpx; padding: 18rpx 8rpx; border-bottom: 1rpx solid #ead7bd; }
.my-row { margin-bottom: 10rpx; border-radius: 24rpx; background: #f2dfd2; border-bottom: 0; }
.my-row.selected,.rank-row.selected { margin: 10rpx -8rpx; padding-left: 16rpx; padding-right: 16rpx; border-radius: 24rpx; background: #e7efe5; border-bottom: 0; }
.rank-num { width: 52rpx; height: 52rpx; border-radius: 18rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 52rpx; font-size: 24rpx; font-weight: 900; }
.rank-num.mine { background: #8e3f2b; }
.mini-avatar { width: 58rpx; height: 58rpx; border-radius: 20rpx; background: #fdf6e8; color: #8e3f2b; text-align: center; line-height: 58rpx; font-size: 26rpx; font-weight: 900; }
.player-info { flex: 1; min-width: 0; }
.player-info text { display: block; }
.player-info text:first-child { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.player-info text:last-child { margin-top: 5rpx; color: #7b6a58; font-size: 21rpx; }
.stage-num { min-width: 86rpx; color: #7b6a58; font-size: 22rpx; text-align: right; }
.score-badge { min-width: 82rpx; text-align: right; }
.score-badge text { color: #8e3f2b; font-size: 28rpx; font-weight: 900; }
.promotion-card { margin: 22rpx 24rpx 44rpx; position: relative; z-index: 4; padding: 28rpx 24rpx 24rpx; border-radius: 34rpx; background: #fff8e8; box-shadow: 0 18rpx 46rpx rgba(88,52,18,.16); }
.promotion-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 18rpx; }
.promotion-title,.promotion-desc,.promotion-grid text { display: block; }
.promotion-title { color: #3f4e5d; font-size: 32rpx; font-weight: 900; }
.promotion-desc { margin-top: 10rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.5; }
.promotion-tag { flex-shrink: 0; padding: 10rpx 16rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 22rpx; font-weight: 900; }
.promotion-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 12rpx; margin-top: 24rpx; }
.promotion-grid view { padding: 20rpx 8rpx; border-radius: 22rpx; background: #ede2d4; text-align: center; }
.promotion-grid text:first-child { color: #8e3f2b; font-size: 30rpx; font-weight: 900; }
.promotion-grid text:last-child { margin-top: 8rpx; color: #7b6a58; font-size: 21rpx; }
.promotion-track { height: 14rpx; margin-top: 22rpx; border-radius: 999rpx; background: #e2d5c6; overflow: hidden; }
.promotion-track view { height: 100%; border-radius: 999rpx; background: linear-gradient(90deg,#9d3f2b,#e2a25e); }
.promotion-action { margin-top: 20rpx; height: 78rpx; border-radius: 24rpx; background: #9d3f2b; color: #fff8e8; text-align: center; line-height: 78rpx; font-size: 27rpx; font-weight: 900; }
</style>
