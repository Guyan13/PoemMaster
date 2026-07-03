<template>
  <view class="contest-shell">
    <scroll-view scroll-y class="contest-page">
      <view class="hero-card">
        <view class="hero-copy">
          <text class="eyebrow">诗达人选拔 · 对标线下赛制</text>
          <text class="hero-title">诗词大会线上选拔</text>
          <text class="hero-desc">从海选答题、半决赛飞花令到总决赛创作抢答，报名、训练、排名和晋级状态在这里完成。</text>
        </view>
        <view class="hero-stats">
          <view v-for="item in heroStats" :key="item.label" class="hero-stat">
            <text class="stat-value">{{ item.value }}</text>
            <text class="stat-label">{{ item.label }}</text>
          </view>
        </view>
      </view>

      <view class="stage-tabs">
        <view
          v-for="stage in stageTabs"
          :key="stage.id"
          class="stage-tab"
          :class="{ active: activeStage === stage.id }"
          @click="activeStage = stage.id"
        >
          <text class="stage-tab-name">{{ stage.name }}</text>
          <text class="stage-tab-tag">{{ stage.tag }}</text>
        </view>
      </view>

      <view class="card stage-card">
        <view class="section-head">
          <view>
            <text class="section-title">{{ activeStageInfo.name }}赛制说明</text>
            <text class="section-sub">{{ activeStageInfo.period }} · {{ activeStageInfo.desc }}</text>
          </view>
          <text class="stage-pill">{{ activeStageInfo.status }}</text>
        </view>
        <view class="format-grid">
          <view v-for="item in activeStageInfo.format" :key="item.title" class="format-item">
            <text class="format-title">{{ item.title }}</text>
            <text class="format-desc">{{ item.desc }}</text>
          </view>
        </view>
        <view class="rule-box">
          <text class="rule-label">晋级规则</text>
          <text class="rule-text">{{ activeStageInfo.rankRule }}</text>
        </view>
      </view>

      <FoldSection id="status" title="我的参赛状态" icon="📋" summary="报名、积分与排名">
      <view class="status-grid">
          <view v-for="item in statusCards" :key="item.label" class="status-item">
            <text class="status-value">{{ item.value }}</text>
            <text class="status-label">{{ item.label }}</text>
          </view>
        </view>
      </FoldSection>

      <FoldSection id="ranking" title="排名榜单" icon="🏆" summary="按正确率与速度展示">
      <view class="my-rank-card">
          <view>
            <text class="my-rank-title">我的排名</text>
            <text class="my-rank-meta">{{ myRank.meta }}</text>
          </view>
          <view class="my-rank-score">
            <text>{{ myRank.rank }}</text>
            <text>{{ myRank.score }}分</text>
          </view>
        </view>
        <view v-if="rankingLoading" class="rank-empty">正在读取后端榜单...</view>
        <view v-else-if="rankingError" class="rank-empty error" @click="loadRanking()">{{ rankingError }}，点击重试</view>
        <view v-else-if="visibleRankings.length === 0" class="rank-empty">暂无后端榜单数据，报名参赛并完成答题后会生成排名。</view>
        <view v-else class="rank-list">
          <view v-for="item in visibleRankings" :key="item.id" class="rank-item" :class="{ mine: item.isMine, selected: item.semifinalSelected }">
            <text class="rank-no">{{ item.rank }}</text>
            <view class="rank-body">
              <text class="rank-name">{{ item.name }}</text>
              <text class="rank-meta">{{ item.meta }}</text>
            </view>
            <view class="rank-score">
              <text>{{ item.score }}</text>
              <text>{{ item.stage }}</text>
            </view>
          </view>
        </view>
      </FoldSection>

      <FoldSection id="gateway" title="快捷操作" icon="🚪" summary="报名、训练、榜单">
      <view class="gateway-grid">
          <view v-for="item in gateways" :key="item.title" class="gateway-item" @click="item.action">
            <text class="gateway-title">{{ item.title }}</text>
            <text class="gateway-desc">{{ item.desc }}</text>
          </view>
        </view>
      </FoldSection>

      <view class="top-more" @click="drawerOpen = true">···</view>
      <SideDrawer :visible="drawerOpen" @close="drawerOpen = false">
        <view class="drawer-menu">
          <view class="drawer-item" @click="goRanking(); drawerOpen = false"><text>🏆</text><text>全部榜单</text></view>
          <view class="drawer-item" @click="goPractice(); drawerOpen = false"><text>📝</text><text>模拟训练</text></view>
        </view>
      </SideDrawer>
    </scroll-view>

    <MobileShell />
  </view>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import MobileShell from '../../components/MobileShell.vue'
import FoldSection from '../../components/FoldSection.vue'
import SideDrawer from '../../components/SideDrawer.vue'
import { DEFAULT_CONTEST_ID, getContestList, getContestRanking } from '../../services/contest'

const CONTEST_ID = DEFAULT_CONTEST_ID
const entryFeePoints = 120

const activeStage = ref('audition')
const userPoints = ref(1680)
const registrationState = ref('未报名')
const contestId = ref(CONTEST_ID)
const rankingLoading = ref(false)
const rankingError = ref('')
const drawerOpen = ref(false)
let rankTimer = null

const heroStats = ref([
  { value: '--', label: '全国报名' },
  { value: '--', label: '今日训练' },
  { value: '--', label: '半决席位' }
])

const stageTabs = ref([
  {
    id: 'audition',
    name: '海选赛',
    tag: '报名中',
    status: '进行中',
    period: '5月18日 - 6月20日',
    desc: '在线答题，限时多选和填空混合出题。',
    rankRule: '按正确率优先、答题用时次之排序，区域前10%进入半决赛候选名单。',
    format: [
      { title: '限时答题', desc: '20分钟完成多选、填空和诗句判断。' },
      { title: '速度加权', desc: '同分时用时更短者排名更高。' },
      { title: '训练计入评估', desc: '模拟训练生成赛前能力画像。' }
    ]
  },
  {
    id: 'semifinal',
    name: '半决赛',
    tag: '待开启',
    status: '候选名单生成中',
    period: '6月25日 - 7月05日',
    desc: '两两匹配飞花令对抗，胜者晋级下一轮。',
    rankRule: '海选晋级者按地区和积分分组，飞花令胜场、总分和连胜数共同决定晋级。',
    format: [
      { title: '两两匹配', desc: '系统按段位和地区自动匹配对手。' },
      { title: '飞花令对抗', desc: '限时围绕关键字持续出句并累计得分。' },
      { title: '胜者晋级', desc: '胜者进入下一轮，败者进入复活候补池。' }
    ]
  },
  {
    id: 'final',
    name: '总决赛',
    tag: '筹备中',
    status: '赛制预告',
    period: '7月20日 - 7月30日',
    desc: '诗词创作和现场抢答综合评分。',
    rankRule: '创作分、抢答分、评委分和人气分加权，决出冠亚季军。',
    format: [
      { title: '诗词创作', desc: '围绕命题完成格律或自由诗词作品。' },
      { title: '现场抢答', desc: '线上抢答题考验诗词储备和反应速度。' },
      { title: '综合评分', desc: '系统评分和运营评审共同确认结果。' }
    ]
  }
])

const rankings = ref([])

const activeStageInfo = computed(() => stageTabs.value.find(item => item.id === activeStage.value) || stageTabs.value[0])
const isSigned = computed(() => registrationState.value !== '未报名')
const signupButtonText = computed(() => isSigned.value ? '已报名 · 待赛' : '报名参赛')
const myRank = computed(() => rankings.value.find(item => item.isMine) || {
  id: 'me', rank: '--', name: '我', meta: '暂无后端排名', score: 0, stage: '未上榜', semifinalStatus: '待海选'
})
const mySemifinalStatus = computed(() => myRank.value.semifinalStatus || '待海选')

const visibleRankings = computed(() => {
  const list = rankings.value
    .filter(item => !item.stageId || item.stageId === activeStage.value)
    .sort(comparePreliminary)
    .map((item, index) => ({ ...item, rank: index + 1 }))
  return list.slice(0, 6)
})

const comparePreliminary = (a, b) => {
  if (b.accuracy !== a.accuracy) return b.accuracy - a.accuracy
  if (a.totalTimeMs !== b.totalTimeMs) return a.totalTimeMs - b.totalTimeMs
  return b.score - a.score
}

const statusCards = computed(() => [
  { label: '报名状态', value: registrationState.value },
  { label: '可用积分', value: userPoints.value },
  { label: '我的排名', value: myRank.value.rank },
  { label: '半决状态', value: mySemifinalStatus.value }
])

const gateways = computed(() => [
  { title: '报名参赛', desc: isSigned.value ? '已进入待赛，可继续训练' : `扣除 ${entryFeePoints} 积分进入待赛`, action: goSignup },
  { title: '正式海选', desc: '提交正式成绩，达标自动入选', action: goPreliminary },
  { title: '模拟训练', desc: '海选全真和专项训练', action: goPractice },
  { title: '榜单详情', desc: '查看全国、区域和竞速榜', action: goRanking }
])

const normalizeRankings = (list = []) => {
  const currentUserId = getCurrentUserId()
  return list.map((item, index) => {
    const userId = item.userId || item.id
    const usedTime = item.usedTime || formatMs(item.totalTimeMs)
    const correctCount = Number(item.correctCount ?? item.correctAnswers ?? 0)
    const accuracy = Number(item.accuracy ?? item.correctRate ?? 0)
    const meta = item.meta || (item.correctCount !== undefined
      ? `答对${correctCount}题 · 用时 ${usedTime}${item.regionRank ? ` · 区域${item.regionRank}/${item.regionSize}` : ''}`
      : `${item.region || '全国'} · 正确率 ${accuracy}% · ${usedTime}`)

    return {
      id: String(userId || `rank-${index}`),
      userId,
      rank: item.rank || index + 1,
      name: item.name || item.nickname || `参赛者${index + 1}`,
      meta,
      score: Number(item.score ?? item.totalScore ?? 0),
      accuracy,
      totalTimeMs: Number(item.totalTimeMs || 0),
      stage: item.semifinalStatus || item.stage || item.status || '参赛成绩',
      stageId: item.stageId,
      region: item.region || '全国',
      regionRank: item.regionRank,
      regionSize: item.regionSize,
      semifinalCutoffRank: item.semifinalCutoffRank,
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
  const minutes = String(Math.floor(totalSeconds / 60)).padStart(2, '0')
  const seconds = String(totalSeconds % 60).padStart(2, '0')
  return `${minutes}:${seconds}`
}

const syncLocalSignup = () => {
  const points = Number(uni.getStorageSync('contestUserPoints'))
  if (points) userPoints.value = points
  const status = uni.getStorageSync('contestRegistrationStatus')
  const record = uni.getStorageSync('contestSignupRecord')
  if (status === 'waiting' || record) registrationState.value = '待赛'
  const latestPractice = uni.getStorageSync('contestPracticeResult')
  if (latestPractice && !status) registrationState.value = '模拟训练'
}

const syncRegistrationFromBackend = async () => {
  try {
    const data = await getContestList()
    const list = Array.isArray(data) ? data : (data?.list || data?.contests || [])
    const active = list.find(c => c.isRegistered)
    if (active) {
      registrationState.value = '待赛'
      uni.setStorageSync('contestRegistrationStatus', 'waiting')
    }
  } catch (e) {}
}

const loadOverview = async () => {
  try {
    const data = await getContestList()
    if (Array.isArray(data)) {
      if (data[0]?.id) contestId.value = data[0].id
      return
    }
    if (data?.contest?.id) contestId.value = data.contest.id
    if (data?.heroStats) {
      heroStats.value = [
        { value: String(data.heroStats.totalRegistered), label: '全国报名' },
        { value: String(data.heroStats.todayTrained), label: '今日训练' },
        { value: String(data.heroStats.semifinalSlots), label: '半决席位' }
      ]
    }
    if (Array.isArray(data?.stages)) stageTabs.value = data.stages
    if (Array.isArray(data?.rankings)) rankings.value = normalizeRankings(data.rankings)
  } catch (e) {
    // 首页基础信息失败时不阻塞后续榜单请求。
  }
}

const loadRanking = async (options = {}) => {
  const { silent = false } = options
  if (!silent) rankingLoading.value = true
  rankingError.value = ''
  try {
    const data = await getContestRanking(contestId.value)
    const list = Array.isArray(data) ? data : data?.rankings
    rankings.value = Array.isArray(list) ? normalizeRankings(list) : []
  } catch (e) {
    if (!silent || !rankings.value.length) rankingError.value = '后端榜单暂不可用'
  } finally {
    if (!silent) rankingLoading.value = false
  }
}

const startRankingRefresh = () => {
  rankTimer = setInterval(() => loadRanking({ silent: true }), 15000)
}

const goSignup = () => {
  uni.navigateTo({ url: `/pages/contest/signup?contestId=${contestId.value}&fee=${entryFeePoints}` })
}

const goPractice = () => {
  uni.navigateTo({ url: `/pages/contest/practice?contestId=${contestId.value}` })
}

const goPreliminary = () => {
  uni.navigateTo({ url: `/pages/contest/preliminary?contestId=${contestId.value}` })
}

const goRanking = () => {
  uni.navigateTo({ url: `/pages/contest/ranking?contestId=${contestId.value}` })
}

onMounted(async () => {
  syncLocalSignup()
  await loadOverview()
  await loadRanking()
  await syncRegistrationFromBackend()
  syncLocalSignup()
  startRankingRefresh()
})

onUnmounted(() => {
  if (rankTimer) clearInterval(rankTimer)
})
</script>

<style lang="scss" scoped>
.contest-shell { min-height: 100vh; background: #f4eadb; color: #3d2817; }
.contest-page { height: 100vh; box-sizing: border-box; padding: 28rpx 28rpx 128rpx; }
.hero-card,.card,.stage-tab { box-shadow: 0 18rpx 48rpx rgba(63, 35, 13, 0.11); }
.hero-card { position: relative; padding: 40rpx 34rpx; border-radius: 38rpx; background: linear-gradient(135deg, #8e3f2b 0%, #c56a35 56%, #e0ad6c 100%); overflow: hidden; }
.hero-card::after { content: ''; position: absolute; right: -80rpx; bottom: -120rpx; width: 330rpx; height: 330rpx; border-radius: 50%; background: rgba(255,255,255,.16); }
.hero-copy { position: relative; z-index: 1; padding-right: 120rpx; }
.eyebrow,.hero-title,.hero-desc,.stat-value,.stat-label,.stage-tab-name,.stage-tab-tag,.section-title,.section-sub,.format-title,.format-desc,.rule-label,.rule-text,.status-value,.status-label,.my-rank-title,.my-rank-meta,.rank-name,.rank-meta,.rank-score text,.gateway-title,.gateway-desc { display: block; }
.eyebrow { color: rgba(255,255,255,.78); font-size: 24rpx; }
.hero-title { margin-top: 12rpx; color: #fff8e8; font-size: 54rpx; font-weight: 900; line-height: 1.15; }
.hero-desc { margin-top: 18rpx; color: rgba(255,255,255,.9); font-size: 26rpx; line-height: 1.65; }
.hero-stats,.stage-tabs,.section-head,.format-grid,.status-grid,.rank-item,.my-rank-card,.gateway-grid { display: flex; align-items: center; }
.hero-stats { position: relative; z-index: 1; gap: 14rpx; margin-top: 34rpx; }
.hero-stat { flex: 1; padding: 22rpx 10rpx; border-radius: 26rpx; background: rgba(255,255,255,.16); text-align: center; }
.stat-value { color: #fff8e8; font-size: 32rpx; font-weight: 900; }
.stat-label { margin-top: 6rpx; color: rgba(255,255,255,.72); font-size: 21rpx; }
.stage-tabs { gap: 14rpx; margin-top: 24rpx; }
.stage-tab { flex: 1; padding: 20rpx 10rpx; border-radius: 28rpx; background: rgba(255,255,255,.86); text-align: center; }
.stage-tab.active { background: #3f4e5d; color: #fff8e8; transform: translateY(-4rpx); }
.stage-tab-name { font-size: 28rpx; font-weight: 900; }
.stage-tab-tag { margin-top: 6rpx; color: #8b6d53; font-size: 21rpx; }
.stage-tab.active .stage-tab-tag { color: rgba(255,255,255,.72); }
.card { margin-top: 24rpx; padding: 30rpx; border-radius: 34rpx; background: rgba(255,255,255,.9); }
.section-head { justify-content: space-between; gap: 18rpx; }
.section-title { color: #3d2817; font-size: 34rpx; font-weight: 900; }
.section-sub { margin-top: 8rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.55; }
.stage-pill,.status-pill,.rank-link { flex-shrink: 0; padding: 10rpx 16rpx; border-radius: 999rpx; background: #f2dfd2; color: #a24b2d; font-size: 22rpx; font-weight: 900; }
.format-grid { align-items: stretch; gap: 14rpx; margin-top: 24rpx; }
.format-item { flex: 1; padding: 22rpx 16rpx; border-radius: 24rpx; background: #f6efe4; }
.format-title { color: #3f4e5d; font-size: 26rpx; font-weight: 900; }
.format-desc { margin-top: 8rpx; color: #7b6a58; font-size: 22rpx; line-height: 1.45; }
.rule-box { margin-top: 20rpx; padding: 22rpx; border-radius: 24rpx; background: #3f4e5d; }
.rule-label { color: rgba(255,255,255,.68); font-size: 22rpx; }
.rule-text { margin-top: 8rpx; color: #fff8e8; font-size: 26rpx; line-height: 1.55; }
.status-grid { gap: 14rpx; margin-top: 24rpx; }
.status-item { flex: 1; padding: 20rpx 8rpx; border-radius: 22rpx; background: #ede2d4; text-align: center; }
.status-value { color: #8e3f2b; font-size: 28rpx; font-weight: 900; }
.status-label { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.my-rank-card { justify-content: space-between; margin-top: 24rpx; padding: 24rpx; border-radius: 26rpx; background: #fff8e8; border: 2rpx solid #ecd6b8; }
.my-rank-title { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.my-rank-meta { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; }
.my-rank-score { text-align: right; }
.my-rank-score text:first-child { display: block; color: #c56a35; font-size: 40rpx; font-weight: 900; }
.my-rank-score text:last-child { display: block; margin-top: 4rpx; color: #7b6a58; font-size: 22rpx; }
.rank-empty { margin-top: 18rpx; padding: 28rpx 22rpx; border-radius: 24rpx; background: #f6efe4; color: #7b6a58; font-size: 24rpx; line-height: 1.55; text-align: center; }
.rank-empty.error { color: #a24b2d; background: #f2dfd2; font-weight: 800; }
.rank-list { margin-top: 18rpx; }
.rank-item { justify-content: space-between; gap: 16rpx; padding: 18rpx 0; border-bottom: 1rpx solid #eadccd; }
.rank-item.mine { margin: 10rpx -12rpx 0; padding: 18rpx 12rpx; border-radius: 22rpx; background: #f2dfd2; border-bottom: 0; }
.rank-item.selected { margin: 10rpx -12rpx 0; padding: 18rpx 12rpx; border-radius: 22rpx; background: #e7efe5; border-bottom: 0; }
.rank-no { width: 54rpx; height: 54rpx; border-radius: 18rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 54rpx; font-size: 24rpx; font-weight: 900; }
.rank-body { flex: 1; min-width: 0; }
.rank-name { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.rank-meta { margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; }
.rank-score { min-width: 104rpx; text-align: right; }
.rank-score text:first-child { color: #8e3f2b; font-size: 28rpx; font-weight: 900; }
.rank-score text:last-child { margin-top: 4rpx; color: #7b6a58; font-size: 20rpx; }
.gateway-grid { flex-wrap: wrap; gap: 16rpx; margin-top: 24rpx; }
.gateway-item { width: calc(50% - 8rpx); box-sizing: border-box; padding: 24rpx; border-radius: 26rpx; background: #f6efe4; }
.gateway-title { color: #3f4e5d; font-size: 28rpx; font-weight: 900; }
.gateway-desc { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
@media (min-width: 900px) {
  .contest-page { padding-left: 72rpx; padding-right: 72rpx; }
}
.contest-page { position: relative; }
.top-more { position: absolute; top: 16rpx; right: 28rpx; width: 64rpx; height: 64rpx; border-radius: 20rpx; background: rgba(255,255,255,0.2); text-align: center; line-height: 56rpx; font-size: 34rpx; color: #fff8e8; font-weight: 900; z-index: 10; }
.drawer-menu { display: flex; flex-direction: column; gap: 16rpx; }
.drawer-item { display: flex; align-items: center; gap: 20rpx; padding: 24rpx; border-radius: 20rpx; background: #fff; }
.drawer-item text:last-child { font-size: 28rpx; font-weight: 800; color: #4A3B32; }
</style>
