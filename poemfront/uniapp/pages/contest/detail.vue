<template>
  <view class="detail-page">
    <scroll-view scroll-y class="detail-scroll">
      <view class="hero-card">
        <view class="hero-top">
          <view>
            <text class="hero-kicker">全国诗词大会选拔</text>
            <text class="hero-title">{{ contest.name }}</text>
          </view>
          <text class="status-pill" :class="contest.statusClass">{{ contest.statusText }}</text>
        </view>
        <text class="hero-desc">{{ contest.description }}</text>
        <view class="hero-meta">
          <view v-for="item in heroMeta" :key="item.label" class="meta-item">
            <text>{{ item.value }}</text>
            <text>{{ item.label }}</text>
          </view>
        </view>
      </view>

      <view class="card status-card">
        <view class="card-head">
          <view>
            <text class="card-title">我的报名状态</text>
            <text class="card-desc">状态会读取本地报名记录，接口不可用时可查看本地记录。</text>
          </view>
          <text class="state-chip" :class="isRegistered ? 'ready' : 'pending'">{{ personalState.title }}</text>
        </view>
        <view class="state-grid">
          <view v-for="item in personalState.items" :key="item.label" class="state-item">
            <text>{{ item.value }}</text>
            <text>{{ item.label }}</text>
          </view>
        </view>
      </view>

      <view class="card">
        <view class="card-head compact">
          <text class="card-title">报名进度</text>
          <text class="progress-text">{{ registrationProgress }}%</text>
        </view>
        <view class="progress-bar"><view :style="{ width: registrationProgress + '%' }"></view></view>
        <view class="deadline-row">
          <text>已报名 {{ contest.registeredCount }}/{{ contest.maxCount }}</text>
          <text>截止 {{ contest.deadline }}</text>
        </view>
      </view>

      <view class="card">
        <text class="card-title">赛程阶段</text>
        <view class="stage-list">
          <view v-for="(stage, index) in stages" :key="stage.name" class="stage-item" :class="{ active: stage.active, done: stage.completed }">
            <view class="stage-dot">{{ index + 1 }}</view>
            <view class="stage-body">
              <view class="stage-line-top">
                <text>{{ stage.name }}</text>
                <text>{{ stage.status }}</text>
              </view>
              <text class="stage-time">{{ stage.time }}</text>
              <text class="stage-desc">{{ stage.desc }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="card">
        <text class="card-title">赛前准备</text>
        <view v-for="task in prepTasks" :key="task.id" class="prep-row" @tap="togglePrep(task.id)">
          <text class="prep-check" :class="{ checked: task.done }">{{ task.done ? '✓' : '' }}</text>
          <view>
            <text class="prep-title">{{ task.title }}</text>
            <text class="prep-desc">{{ task.desc }}</text>
          </view>
        </view>
      </view>

      <view class="card">
        <text class="card-title">赛事规则</text>
        <view v-for="(rule, index) in rules" :key="rule" class="rule-row">
          <text>{{ index + 1 }}</text>
          <text>{{ rule }}</text>
        </view>
      </view>

      <view class="card">
        <view class="card-head compact">
          <text class="card-title">榜单预览</text>
          <text class="link-text" @tap="goRanking">查看完整榜单</text>
        </view>
        <view v-if="rankingLoading" class="rank-empty">正在读取后端榜单...</view>
        <view v-else-if="rankingError" class="rank-empty error" @tap="loadRanking()">{{ rankingError }}，点击重试</view>
        <view v-else-if="rankings.length === 0" class="rank-empty">暂无后端榜单数据，报名参赛并完成答题后会生成排名。</view>
        <view v-else>
          <view v-for="player in rankings" :key="player.id" class="rank-row">
            <text class="rank-no">{{ player.rank }}</text>
            <view class="rank-info">
              <text>{{ player.name }}</text>
              <text>{{ player.meta }}</text>
            </view>
            <text class="rank-score">{{ player.score }}</text>
          </view>
        </view>
      </view>

      <view class="card">
        <text class="card-title">往届荣誉</text>
        <view class="winner-grid">
          <view v-for="winner in winners" :key="winner.name + winner.year" class="winner-card">
            <text class="winner-medal">{{ winner.medal }}</text>
            <text class="winner-name">{{ winner.name }}</text>
            <text class="winner-title">{{ winner.title }} · {{ winner.year }}</text>
          </view>
        </view>
      </view>
    </scroll-view>

    <view class="bottom-bar">
      <view class="ghost-btn" @tap="goPractice">赛前练习</view>
      <view class="ghost-btn dark" @tap="goRanking">查看榜单</view>
      <view class="primary-btn" :class="{ disabled: !canSignup && !isRegistered }" @tap="goPrimaryAction">{{ signupBtnText }}</view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { DEFAULT_CONTEST_ID, getContestDetail, getContestRanking } from '../../services/contest'

const contestId = ref(DEFAULT_CONTEST_ID)
const registrationStatus = ref('none')
const signupRecord = ref(null)
const rankingLoading = ref(false)
const rankingError = ref('')

const contest = ref({
  name: '',
  description: '',
  startTime: '',
  endTime: '',
  location: '',
  statusText: '加载中',
  statusClass: 'active',
  registeredCount: 0,
  maxCount: 1,
  deadline: '',
  entryFeePoints: 0,
  isRegistered: false
})

const stages = ref([])
const rules = ref([])
const prepTasks = ref([])
const rankings = ref([])
const winners = ref([])

const heroMeta = computed(() => [
  { label: '赛事周期', value: `${contest.value.startTime} 至 ${contest.value.endTime}` },
  { label: '比赛形式', value: contest.value.location },
  { label: '报名积分', value: contest.value.entryFeePoints }
])

const registrationProgress = computed(() => {
  const max = Number(contest.value.maxCount || 1)
  return Math.min(100, Math.round((Number(contest.value.registeredCount || 0) / max) * 100))
})

const isRegistered = computed(() => contest.value.isRegistered || registrationStatus.value === 'waiting')
const canSignup = computed(() => !isRegistered.value && registrationProgress.value < 100)
const signupBtnText = computed(() => {
  if (isRegistered.value) return '正式海选'
  if (registrationProgress.value >= 100) return '名额已满'
  return '立即报名'
})

const personalState = computed(() => {
  if (isRegistered.value) {
    return {
      title: '待赛中',
      items: [
        { label: '赛区', value: signupRecord.value?.region || '本地赛区' },
        { label: '同步状态', value: signupRecord.value?.syncStatus || '已保存' },
        { label: '下一步', value: '正式海选' }
      ]
    }
  }
  return {
    title: '未报名',
    items: [
      { label: '参赛资格', value: '待核验' },
      { label: '当前入口', value: '报名开放' },
      { label: '建议操作', value: '先练习' }
    ]
  }
})

const normalizeRanking = (list = []) => list.map((item, index) => {
  const usedTime = item.usedTime || formatMs(item.totalTimeMs)
  const correctCount = Number(item.correctCount ?? item.correctAnswers ?? 0)
  const accuracy = Number(item.accuracy ?? item.correctRate ?? 0)
  const meta = item.meta || (item.correctCount !== undefined
    ? `答对${correctCount}题 · 用时 ${usedTime}`
    : `${item.region || '全国'} · 正确率 ${accuracy}% · ${usedTime}`)

  return {
    id: String(item.userId || item.id || `rank-${index}`),
    rank: item.rank || index + 1,
    name: item.name || item.nickname || `参赛者${index + 1}`,
    meta,
    score: Number(item.score ?? item.totalScore ?? 0)
  }
}).sort((a, b) => b.score - a.score).map((item, index) => ({ ...item, rank: index + 1 }))

const formatMs = (value) => {
  if (value === null || value === undefined) return '--:--'
  const totalSeconds = Math.max(0, Math.floor(value / 1000))
  return `${String(Math.floor(totalSeconds / 60)).padStart(2, '0')}:${String(totalSeconds % 60).padStart(2, '0')}`
}

const normalizeDetail = (data = {}) => {
  const source = data.contest || data
  contest.value = {
    ...contest.value,
    name: source.name || contest.value.name,
    description: source.description || source.desc || contest.value.description,
    startTime: source.startTime || source.startDate || contest.value.startTime,
    endTime: source.endTime || source.endDate || contest.value.endTime,
    location: source.location || source.mode || contest.value.location,
    statusText: source.statusText || source.status || contest.value.statusText,
    registeredCount: Number(source.registeredCount ?? source.signupCount ?? contest.value.registeredCount),
    maxCount: Number(source.maxCount ?? source.capacity ?? contest.value.maxCount),
    deadline: source.deadline || source.signupDeadline || contest.value.deadline,
    entryFeePoints: Number(source.entryFeePoints ?? source.fee ?? contest.value.entryFeePoints),
    isRegistered: !!source.isRegistered
  }
  if (Array.isArray(data.stages) && data.stages.length) stages.value = data.stages
  if (Array.isArray(data.rules) && data.rules.length) rules.value = data.rules
  if (Array.isArray(data.rankings) && data.rankings.length) rankings.value = normalizeRanking(data.rankings).slice(0, 4)
  if (Array.isArray(data.winners) && data.winners.length) winners.value = data.winners
}

const loadLocalState = () => {
  const record = uni.getStorageSync('contestSignupRecord')
  signupRecord.value = record || null
  registrationStatus.value = uni.getStorageSync('contestRegistrationStatus') || 'none'
  const savedPrep = uni.getStorageSync('contestPrepChecklist')
  if (Array.isArray(savedPrep) && savedPrep.length) prepTasks.value = savedPrep
  const practiceResult = uni.getStorageSync('contestPracticeResult')
  if (practiceResult) {
    const task = prepTasks.value.find(item => item.id === 'practice')
    if (task) task.done = true
  }
  if (registrationStatus.value === 'waiting') {
    const task = prepTasks.value.find(item => item.id === 'verify')
    if (task) task.done = true
  }
}

const togglePrep = (id) => {
  const task = prepTasks.value.find(item => item.id === id)
  if (!task) return
  task.done = !task.done
  uni.setStorageSync('contestPrepChecklist', prepTasks.value)
}

const markPrepDone = (id) => {
  const task = prepTasks.value.find(item => item.id === id)
  if (!task || task.done) return
  task.done = true
  uni.setStorageSync('contestPrepChecklist', prepTasks.value)
}

const goPractice = () => {
  markPrepDone('practice')
  uni.navigateTo({ url: `/pages/contest/practice?contestId=${contestId.value}` })
}

const goPreliminary = () => {
  uni.navigateTo({ url: `/pages/contest/preliminary?contestId=${contestId.value}` })
}

const goRanking = () => {
  markPrepDone('ranking')
  uni.navigateTo({ url: `/pages/contest/ranking?contestId=${contestId.value}` })
}

const goSignup = () => {
  if (!canSignup.value) return
  uni.navigateTo({ url: `/pages/contest/signup?contestId=${contestId.value}&fee=${contest.value.entryFeePoints}` })
}

const goPrimaryAction = () => {
  if (isRegistered.value) goPreliminary()
  else goSignup()
}

const loadDetail = async () => {
  try {
    const data = await getContestDetail(contestId.value)
    if (data) normalizeDetail(data)
  } catch (e) {
    // 详情失败不阻塞榜单独立加载。
  }
}

const loadRanking = async () => {
  rankingLoading.value = true
  rankingError.value = ''
  try {
    const data = await getContestRanking(contestId.value)
    const list = Array.isArray(data) ? data : data?.rankings
    rankings.value = Array.isArray(list) ? normalizeRanking(list).slice(0, 4) : []
  } catch (e) {
    rankingError.value = '后端榜单暂不可用'
  } finally {
    rankingLoading.value = false
  }
}

onLoad((query = {}) => {
  contestId.value = Number(query.contestId || query.id || DEFAULT_CONTEST_ID)
  uni.setNavigationBarTitle({ title: '赛事详情' })
  loadLocalState()
  loadDetail()
  loadRanking()
})
</script>

<style lang="scss" scoped>
.detail-page { min-height: 100vh; background: #f4eadb; color: #3d2817; }
.detail-scroll { height: 100vh; box-sizing: border-box; padding: 24rpx 24rpx 170rpx; }
.hero-card,.card { border-radius: 32rpx; box-shadow: 0 14rpx 38rpx rgba(91,46,14,.12); }
.hero-card { padding: 36rpx 30rpx; background: linear-gradient(135deg,#8e3f2b,#c56a35); }
.hero-top,.card-head,.hero-meta,.state-grid,.deadline-row,.stage-line-top,.bottom-bar { display: flex; align-items: center; justify-content: space-between; }
.hero-kicker,.hero-title,.hero-desc,.meta-item text,.card-title,.card-desc,.state-item text,.stage-time,.stage-desc,.prep-title,.prep-desc,.rule-row text,.rank-info text,.winner-medal,.winner-name,.winner-title { display: block; }
.hero-kicker { color: rgba(255,255,255,.75); font-size: 24rpx; }
.hero-title { margin-top: 12rpx; color: #fff8e8; font-size: 42rpx; font-weight: 900; line-height: 1.25; }
.hero-desc { margin-top: 18rpx; color: rgba(255,255,255,.88); font-size: 26rpx; line-height: 1.7; }
.status-pill,.state-chip { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; font-size: 23rpx; font-weight: 900; }
.status-pill { margin-left: 20rpx; background: rgba(255,255,255,.18); color: #fff8e8; }
.status-pill.active,.state-chip.ready { background: #e7efe5; color: #5f755f; }
.hero-meta { gap: 12rpx; margin-top: 28rpx; }
.meta-item { flex: 1; min-height: 100rpx; padding: 18rpx 10rpx; border-radius: 24rpx; background: rgba(255,255,255,.16); text-align: center; }
.meta-item text:first-child { color: #fff8e8; font-size: 25rpx; font-weight: 900; line-height: 1.35; }
.meta-item text:last-child { margin-top: 8rpx; color: rgba(255,255,255,.7); font-size: 21rpx; }
.card { margin-top: 22rpx; padding: 28rpx; background: rgba(255,255,255,.92); }
.card-head { gap: 20rpx; }
.card-head.compact { align-items: baseline; }
.card-title { color: #3d2817; font-size: 32rpx; font-weight: 900; }
.card-desc { margin-top: 8rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.55; }
.state-chip.pending { background: #f2dfd2; color: #a24b2d; }
.state-grid { gap: 12rpx; margin-top: 22rpx; }
.state-item { flex: 1; padding: 20rpx 8rpx; border-radius: 22rpx; background: #f6efe4; text-align: center; }
.state-item text:first-child { color: #8e3f2b; font-size: 29rpx; font-weight: 900; }
.state-item text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.progress-text,.link-text { color: #a24b2d; font-size: 24rpx; font-weight: 900; }
.progress-bar { height: 18rpx; margin-top: 22rpx; border-radius: 999rpx; background: #ede2d4; overflow: hidden; }
.progress-bar view { height: 100%; border-radius: inherit; background: linear-gradient(90deg,#8e3f2b,#d69861); }
.deadline-row { margin-top: 14rpx; color: #7b6a58; font-size: 23rpx; }
.stage-list { margin-top: 20rpx; }
.stage-item { display: flex; gap: 18rpx; padding: 20rpx 0; border-top: 1rpx solid #ead7bd; }
.stage-dot { width: 52rpx; height: 52rpx; border-radius: 18rpx; background: #ede2d4; color: #7b6a58; text-align: center; line-height: 52rpx; font-size: 24rpx; font-weight: 900; }
.stage-item.active .stage-dot { background: #8e3f2b; color: #fff8e8; }
.stage-item.done .stage-dot { background: #5f755f; color: #fff8e8; }
.stage-body { flex: 1; }
.stage-line-top text:first-child { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.stage-line-top text:last-child { color: #a24b2d; font-size: 22rpx; font-weight: 900; }
.stage-time { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; }
.stage-desc { margin-top: 6rpx; color: #6f5a45; font-size: 24rpx; line-height: 1.5; }
.prep-row,.rule-row,.rank-row { display: flex; align-items: center; gap: 16rpx; padding: 18rpx 0; border-top: 1rpx solid #ead7bd; }
.prep-row:first-of-type,.rule-row:first-of-type,.rank-row:first-of-type { margin-top: 18rpx; }
.rank-empty { margin-top: 18rpx; padding: 26rpx 20rpx; border-radius: 22rpx; background: #f6efe4; color: #7b6a58; font-size: 24rpx; line-height: 1.55; text-align: center; }
.rank-empty.error { color: #8e3f2b; background: #f2dfd2; font-weight: 900; }
.prep-check { width: 44rpx; height: 44rpx; border-radius: 16rpx; background: #ede2d4; color: #fff8e8; text-align: center; line-height: 44rpx; font-size: 26rpx; font-weight: 900; }
.prep-check.checked { background: #5f755f; }
.prep-title { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.prep-desc { margin-top: 6rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.rule-row text:first-child,.rank-no { width: 48rpx; height: 48rpx; border-radius: 16rpx; background: #f2dfd2; color: #a24b2d; text-align: center; line-height: 48rpx; font-size: 23rpx; font-weight: 900; }
.rule-row text:last-child { flex: 1; color: #6f5a45; font-size: 25rpx; line-height: 1.55; }
.rank-info { flex: 1; }
.rank-info text:first-child { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.rank-info text:last-child { margin-top: 5rpx; color: #7b6a58; font-size: 22rpx; }
.rank-score { color: #8e3f2b; font-size: 29rpx; font-weight: 900; }
.winner-grid { display: grid; grid-template-columns: repeat(2,1fr); gap: 14rpx; margin-top: 20rpx; }
.winner-card { padding: 22rpx 12rpx; border-radius: 24rpx; background: #f6efe4; text-align: center; }
.winner-medal { color: #b0701f; font-size: 30rpx; font-weight: 900; }
.winner-name { margin-top: 8rpx; color: #3d2817; font-size: 27rpx; font-weight: 900; }
.winner-title { margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; }
.bottom-bar { position: fixed; left: 24rpx; right: 24rpx; bottom: 30rpx; z-index: 20; gap: 12rpx; }
.ghost-btn,.primary-btn { flex: 1; height: 88rpx; border-radius: 26rpx; text-align: center; line-height: 88rpx; font-size: 27rpx; font-weight: 900; }
.ghost-btn { background: #fdf6e8; color: #8e3f2b; box-shadow: 0 10rpx 26rpx rgba(91,46,14,.1); }
.ghost-btn.dark { background: #3f4e5d; color: #fff8e8; }
.primary-btn { background: #8e3f2b; color: #fff8e8; box-shadow: 0 12rpx 28rpx rgba(142,63,43,.22); }
.primary-btn.disabled { opacity: .55; }
</style>
