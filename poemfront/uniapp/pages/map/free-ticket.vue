<template>
  <view class="ticket-shell">
    <view class="page">
      <view class="scenic-map card">
        <view class="section-head">
          <view>
            <text class="section-title">名胜免票专区</text>
            <text class="section-sub">{{ passedCount }}/{{ spots.length }} 已通关 · 点击景点进入挑战</text>
          </view>
        </view>
        <view class="real-map-frame" v-show="!activeSpot">
          <map
            id="freeTicketMap"
            class="real-scenic-map"
            style="width: 100%; height: 360rpx;"
            provider="amap"
            :latitude="scenicMapCenter.latitude"
            :longitude="scenicMapCenter.longitude"
            :scale="7"
            :markers="scenicMarkers"
            @markertap="onScenicMarkerTap"
          ></map>
        </view>
        <view class="scenic-strip">
          <view v-for="spot in spots" :key="`strip-${spot.id}`" :class="spot.status" @click="openDetail(spot)">
            <text>{{ spot.name }}</text>
            <text>{{ getStatusText(spot.status) }}</text>
          </view>
        </view>
      </view>
    </view>

    <view v-if="activeSpot" class="drawer-mask" @click="closeDrawer"></view>
    <view v-if="activeSpot" class="task-drawer">
      <view class="drawer-head">
        <view>
          <text class="drawer-title">{{ activeSpot.name }}免票任务</text>
          <text class="drawer-sub">完成填空与背诵核验后生成当天有效凭证。</text>
        </view>
        <text class="drawer-close" @click="closeDrawer">关闭</text>
      </view>

      <view class="drawer-progress">
        <view>
          <text>{{ drawerDone }}/{{ activeTasks.length }}</text>
          <text>任务完成</text>
        </view>
        <view>
          <text>{{ activeSpot.progress }}%</text>
          <text>通关进度</text>
        </view>
        <view>
          <text>{{ activeSpot.verifyWindow || '09:00-17:00' }}</text>
          <text>核验时段</text>
        </view>
      </view>

      <view v-if="voucher" class="voucher-card">
        <text class="voucher-kicker">免票核验凭证</text>
        <text class="voucher-code">{{ voucher.code }}</text>
        <text class="voucher-desc">{{ activeSpot.name }} · {{ voucher.validUntil }} 前有效 · 请在售票处免票专区出示。</text>
        <view class="copy-voucher" @click="copyVoucher">复制凭证号</view>
      </view>

      <view v-for="task in activeTasks" :key="task.id" class="drawer-task" :class="{ done: task.done }">
        <view>
          <text class="drawer-task-title">{{ task.title }}</text>
          <text class="drawer-task-desc">{{ task.prompt }}</text>
        </view>
        <text class="drawer-task-status">{{ task.done ? '已完成' : `${task.points}分` }}</text>
      </view>

      <view v-if="currentTask" class="answer-box">
        <text class="answer-label">当前题目</text>
        <text class="answer-question">{{ currentTask.prompt }}</text>
        <input v-if="currentTask.type !== 'checkin'" v-model="answer" class="answer-input" placeholder="请输入诗句或填空答案" />
        <view class="answer-action" @click="submitTask">{{ currentTask.type === 'checkin' ? '完成景区打卡' : '提交答案' }}</view>
      </view>

      <view v-else-if="!voucher" class="answer-action" @click="claimVoucher">生成免票凭证</view>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { claimFreeTicket, getFreeTicketDetail, getFreeTickets, submitFreeTicketTask } from '../../services/map'

const legends = [
  { label: '已通关可核验', className: 'passed-dot' },
  { label: '挑战进行中', className: 'doing-dot' },
  { label: '可开始打卡', className: 'ready-dot' },
  { label: '暂未开放', className: 'locked-dot' }
]

const statusFilters = [
  { label: '全部', value: 'all' },
  { label: '可核验', value: 'passed' },
  { label: '进行中', value: 'doing' },
  { label: '可打卡', value: 'ready' },
  { label: '未开放', value: 'locked' }
]

const verifySteps = [
  '到达合作景区售票处免票专区',
  '出示免票凭证号与本人学习账号',
  '现场抽背代表诗词指定段落',
  '核验通过后登记入园'
]

const fallbackSpots = []

const spots = ref([])
const activeSpot = ref(null)
const activeTasks = ref([])
const voucher = ref(null)
const answer = ref('')
const statusFilter = ref('all')
const voucherStore = ref({})
const scenicMarkerIcon = '/static/tab/map-active.png'
const hasCoordinate = (spot) => Number.isFinite(Number(spot?.latitude)) && Number.isFinite(Number(spot?.longitude))

const currentTask = computed(() => activeTasks.value.find(task => !task.done))
const drawerDone = computed(() => activeTasks.value.filter(task => task.done).length)
const filteredSpots = computed(() => statusFilter.value === 'all' ? spots.value : spots.value.filter(spot => spot.status === statusFilter.value))
const passedCount = computed(() => spots.value.filter(spot => spot.status === 'passed').length)
const ticketSummary = computed(() => [
  { label: '合作景区', value: spots.value.length },
  { label: '可核验', value: passedCount.value },
  { label: '进行中', value: spots.value.filter(spot => spot.status === 'doing').length },
  { label: '已生成凭证', value: Object.keys(voucherStore.value).length }
])

const scenicMapCenter = computed(() => {
  if (hasCoordinate(activeSpot.value)) {
    return { latitude: Number(activeSpot.value.latitude), longitude: Number(activeSpot.value.longitude) }
  }
  return { latitude: 38.55, longitude: 116.6 }
})
const scenicIncludePoints = computed(() => spots.value
  .filter(hasCoordinate)
  .map(spot => ({ latitude: Number(spot.latitude), longitude: Number(spot.longitude) })))
const scenicMarkers = computed(() => spots.value
  .filter(hasCoordinate)
  .map((spot, index) => ({
    id: index + 1,
    spotId: spot.id,
    latitude: Number(spot.latitude),
    longitude: Number(spot.longitude),
    title: spot.name,
    iconPath: scenicMarkerIcon,
    width: 30,
    height: 30,
    anchor: { x: 0.5, y: 1 },
    callout: {
      content: `${spot.name}\n${getStatusText(spot.status)} · ${spot.poem}`,
      color: '#3d2817',
      fontSize: 12,
      borderRadius: 8,
      bgColor: '#fff8e8',
      padding: 8,
      display: activeSpot.value?.id === spot.id ? 'ALWAYS' : 'BYCLICK'
    }
  })))

const getStatusText = (status) => ({ passed: '已通关', doing: '进行中', ready: '可打卡', locked: '未开放' }[status] || '可打卡')

const fallbackTasks = (spot) => [
  { id: `${spot.id}-fill-1`, type: 'fill', title: '代表诗句填空', prompt: spot.blank, answers: [spot.answer || spot.name.replace('山', '')], points: 20, done: spot.progress >= 34 },
  { id: `${spot.id}-recite-1`, type: 'recite', title: '现场背诵核验', prompt: `背诵${spot.author}《${spot.poem}》指定段落`, answers: [spot.author, spot.poem], points: 40, done: spot.progress >= 67 },
  { id: `${spot.id}-checkin`, type: 'checkin', title: '名胜现场打卡', prompt: `到${spot.ticketOffice || spot.name}完成免票专区打卡`, answers: ['打卡'], points: 20, done: spot.progress >= 100 }
]

const normalizeSpot = (item) => {
  const tasks = Array.isArray(item.tasks) ? item.tasks : []
  const doneTasks = tasks.filter(task => task.done).length
  const progress = Number(item.progress || (tasks.length ? Math.round((doneTasks / tasks.length) * 100) : 0))
  return {
    ...item,
    id: item.id || item.spotId,
    name: item.name || item.short || '景区',
    city: item.city || '河北',
    partner: item.partner || '合作景区',
    source: item.source || '搜韵网',
    ticketOffice: item.ticketOffice || `${item.name || '景区'}售票处免票专区`,
    directRule: item.directRule || '能现场背诵代表诗词并通过随机填空，可在免票专区核验免票。',
    status: item.status || (progress >= 100 ? 'passed' : progress > 0 ? 'doing' : 'ready'),
    short: item.short || (item.name || '景').slice(0, 1),
    poem: item.poem || '景区代表诗词',
    author: item.author || '佚名',
    blank: item.blank || item.description || '完成代表诗词背诵填空',
    questions: Number(item.questions || item.taskCount || 5),
    reciteLines: Number(item.reciteLines || 8),
    progress,
    ticketRule: item.ticketRule || '完成全部任务并通过现场核验',
    verifyWindow: item.verifyWindow || '09:00-17:00',
    latitude: Number(item.latitude || 38.55),
    longitude: Number(item.longitude || 116.6),
    mapX: Number(item.mapX || 50),
    mapY: Number(item.mapY || 50),
    taskTotal: Math.max(2, Number(item.taskTotal || tasks.length || 2)),
    doneTasks,
    tasks: tasks.map(task => ({ ...task, answers: task.answers || (task.answer ? [task.answer] : []) }))
  }
}

const updateSpotProgress = () => {
  if (!activeSpot.value) return
  const done = activeTasks.value.filter(task => task.done).length
  const progress = Math.round((done / Math.max(1, activeTasks.value.length)) * 100)
  activeSpot.value.progress = progress
  activeSpot.value.status = activeSpot.value.progress >= 100 ? 'passed' : activeSpot.value.progress > 0 ? 'doing' : 'ready'
  activeSpot.value.doneTasks = done
  activeSpot.value.taskTotal = activeTasks.value.length
  spots.value = spots.value.map(item => item.id === activeSpot.value.id ? { ...item, ...activeSpot.value } : item)
  uni.setStorageSync('freeTicketSpots', spots.value)
}

const onScenicMarkerTap = (event) => {
  const markerId = event?.detail?.markerId || event?.markerId
  const marker = scenicMarkers.value.find(item => item.id === Number(markerId))
  const spot = spots.value.find(item => item.id === marker?.spotId)
  if (spot) openDetail(spot)
}

const openDetail = async (spot) => {
  activeSpot.value = { ...spot }
  voucher.value = null
  answer.value = ''
  if (spot.status === 'locked') {
    activeTasks.value = []
    return
  }
  try {
    const detail = await getFreeTicketDetail(spot.id)
    const normalized = normalizeSpot({ ...spot, ...detail })
    activeSpot.value = normalized
    activeTasks.value = (normalized.tasks?.length ? normalized.tasks : fallbackTasks(normalized)).map(task => ({ ...task }))
    voucher.value = detail?.voucher || voucherStore.value[spot.id] || null
  } catch (e) {
    activeTasks.value = fallbackTasks(spot).map(task => ({ ...task }))
    voucher.value = voucherStore.value[spot.id] || null
  }
}

const closeDrawer = () => {
  activeSpot.value = null
  activeTasks.value = []
  voucher.value = null
  answer.value = ''
}

const startSpot = async (spot) => {
  if (spot.status === 'locked') {
    uni.showToast({ title: '该景区暂未开放', icon: 'none' })
    return
  }
  await openDetail(spot)
  if (spot.progress >= 100) claimVoucher()
}

const normalizeAnswer = (value = '') => String(value).replace(/[\s，。；;、,.!！?？“”"']/g, '').toLowerCase()

const submitTask = async () => {
  const task = currentTask.value
  if (!task) return
  if (task.type === 'checkin') {
    task.done = true
    updateSpotProgress()
    uni.showToast({ title: '打卡完成', icon: 'success' })
    return
  }
  if (!answer.value.trim()) {
    uni.showToast({ title: '请输入答案', icon: 'none' })
    return
  }
  let isCorrect = false
  try {
    const result = await submitFreeTicketTask(activeSpot.value.id, { taskId: task.id, answer: answer.value })
    isCorrect = !!result?.isCorrect
  } catch (e) {
    const normalized = normalizeAnswer(answer.value)
    const candidates = Array.isArray(task.answers) && task.answers.length ? task.answers : [task.answer]
    isCorrect = candidates.some(item => normalized.includes(normalizeAnswer(item)) || normalizeAnswer(item).includes(normalized))
  }
  if (!isCorrect) {
    uni.showToast({ title: '答案未通过，请再试一次', icon: 'none' })
    return
  }
  task.done = true
  answer.value = ''
  updateSpotProgress()
  uni.showToast({ title: '任务完成', icon: 'success' })
}

const claimVoucher = async () => {
  if (!activeSpot.value) return
  if (activeSpot.value.status === 'locked' || !activeTasks.value.length) {
    uni.showToast({ title: '该景区暂未开放免票', icon: 'none' })
    return
  }
  if (currentTask.value) {
    uni.showToast({ title: '请先完成全部任务', icon: 'none' })
    return
  }
  try {
    const result = await claimFreeTicket(activeSpot.value.id)
    voucher.value = result?.voucher || result || createLocalVoucher(activeSpot.value)
  } catch (e) {
    voucher.value = createLocalVoucher(activeSpot.value)
  }
  voucherStore.value = { ...voucherStore.value, [activeSpot.value.id]: voucher.value }
  uni.setStorageSync('freeTicketVouchers', voucherStore.value)
  activeSpot.value.progress = 100
  activeSpot.value.status = 'passed'
  updateSpotProgress()
}

const copyVoucher = () => {
  if (!voucher.value?.code) return
  uni.setClipboardData({ data: voucher.value.code, success: () => uni.showToast({ title: '凭证号已复制', icon: 'none' }) })
}

const createLocalVoucher = (spot) => ({
  code: `FREE-${spot.id}-${Date.now().toString().slice(-6)}`,
  validUntil: '今日 23:59'
})

onMounted(async () => {
  const localVouchers = uni.getStorageSync('freeTicketVouchers')
  voucherStore.value = localVouchers && typeof localVouchers === 'object' ? localVouchers : {}
  try {
    const data = await getFreeTickets()
    const list = Array.isArray(data) ? data : data?.list
    if (Array.isArray(list) && list.length) spots.value = list.map(normalizeSpot)
  } catch (e) {
    const localSpots = uni.getStorageSync('freeTicketSpots')
    if (Array.isArray(localSpots) && localSpots.length) spots.value = localSpots.map(normalizeSpot)
  }
})
</script>

<style lang="scss" scoped>
.ticket-shell { min-height: 100vh; background: #f4eadb; color: #3d2817; }
.page { min-height: 100vh; padding: 24rpx 24rpx 120rpx; box-sizing: border-box; }
.card { background: rgba(255,255,255,.93); border-radius: 30rpx; padding: 28rpx; box-shadow: 0 12rpx 32rpx rgba(74,59,50,.08); margin-bottom: 20rpx; }
.hero { background: linear-gradient(135deg,#4f6b4f,#9a7b45); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.support-row text,.hero-grid text,.section-title,.section-sub,.spot-name,.spot-location,.spot-status,.poem-box text,.task-grid text,.ticket-rule,.drawer-title,.drawer-sub,.drawer-progress text,.drawer-task-title,.drawer-task-desc,.answer-label,.answer-question,.voucher-kicker,.voucher-code,.voucher-desc,.flow-title,.flow-step text,.eligibility-card text { display: block; }
.hero-kicker { color: rgba(255,255,255,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 48rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.88); font-size: 26rpx; line-height: 1.7; }
.support-row { display: grid; gap: 8rpx; margin-top: 20rpx; }
.support-row text { color: rgba(255,255,255,.78); font-size: 23rpx; }
.hero-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12rpx; margin-top: 24rpx; }
.hero-grid view { padding: 16rpx 6rpx; border-radius: 20rpx; background: rgba(255,255,255,.15); text-align: center; }
.hero-grid text:first-child { font-size: 30rpx; font-weight: 900; }
.hero-grid text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.72); font-size: 20rpx; }
.legend { display: grid; grid-template-columns: repeat(2, 1fr); gap: 14rpx; }
.legend-item { display: flex; align-items: center; color: #7b6a58; font-size: 24rpx; }
.legend-item text:first-child { width: 22rpx; height: 22rpx; margin-right: 10rpx; border-radius: 50%; }
.passed-dot { background: #5f755f; }
.doing-dot { background: #b45309; }
.ready-dot { background: #627487; }
.locked-dot { background: #7b6a58; }
.section-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 18rpx; }
.section-title { color: #3d2817; font-size: 31rpx; font-weight: 900; }
.section-sub { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.5; }
.section-head > text { flex-shrink: 0; padding: 10rpx 16rpx; border-radius: 999rpx; background: #e7efe5; color: #4f6b4f; font-size: 22rpx; font-weight: 900; }
.real-map-frame { position: relative; z-index: 1; width: 100%; height: 360rpx; margin-top: 24rpx; border-radius: 32rpx; overflow: hidden; background: #e8e4dc; }
.real-scenic-map { display: block; width: 100%; height: 100%; }
.map-covered-tip { height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; background: linear-gradient(145deg,#dce8d6,#f5e7cf); text-align: center; }
.map-covered-tip text:first-child { color: #3d2817; font-size: 30rpx; font-weight: 900; }
.map-covered-tip text:last-child { margin-top: 10rpx; color: #7b6a58; font-size: 23rpx; }
.scenic-strip { display: flex; gap: 12rpx; margin-top: 18rpx; overflow-x: auto; }
.scenic-strip view { flex-shrink: 0; min-width: 156rpx; padding: 16rpx 18rpx; border-radius: 22rpx; color: #fff8e8; }
.scenic-strip view.passed { background: #5f755f; }
.scenic-strip view.doing { background: #b45309; }
.scenic-strip view.ready { background: #627487; }
.scenic-strip view.locked { background: #7b6a58; opacity: .72; }
.scenic-strip text:first-child { display: block; font-size: 25rpx; font-weight: 900; }
.scenic-strip text:last-child { display: block; margin-top: 6rpx; font-size: 20rpx; opacity: .78; }
.filter-row { display: flex; gap: 12rpx; margin: 20rpx 0; overflow-x: auto; }
.filter-row view { flex-shrink: 0; padding: 14rpx 22rpx; border-radius: 999rpx; background: #fff; color: #7b6a58; font-size: 24rpx; font-weight: 900; }
.filter-row view.active { background: #4f6b4f; color: #fff8e8; }
.spot-card.passed { background: #e7efe5; }
.spot-card.doing { background: #fff7d8; }
.spot-card.ready { background: #eef5fb; }
.spot-head,.action-row,.drawer-head,.drawer-task { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.spot-name { color: #3d2817; font-size: 34rpx; font-weight: 900; }
.spot-location { margin-top: 8rpx; color: #7b6a58; font-size: 24rpx; }
.spot-status { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: rgba(255,255,255,.72); font-size: 23rpx; font-weight: 900; }
.poem-box { margin-top: 20rpx; padding: 24rpx; border-radius: 24rpx; background: rgba(255,255,255,.62); }
.poem-box text:first-child { color: #4f6b4f; font-size: 29rpx; line-height: 1.7; font-weight: 900; }
.poem-box text:last-child { margin-top: 8rpx; color: #8e3f2b; text-align: right; font-size: 23rpx; }
.task-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14rpx; margin-top: 18rpx; }
.task-grid view { padding: 18rpx 8rpx; border-radius: 22rpx; background: rgba(255,255,255,.72); text-align: center; }
.task-grid text:first-child { color: #3d2817; font-size: 30rpx; font-weight: 900; }
.task-grid text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.progress-track { height: 14rpx; border-radius: 999rpx; background: rgba(255,255,255,.72); overflow: hidden; margin-top: 18rpx; }
.progress-fill { height: 100%; background: #4f6b4f; }
.ticket-rule { margin-top: 18rpx; color: #6f5a45; font-size: 24rpx; line-height: 1.55; }
.ticket-rule.direct { margin-top: 10rpx; color: #4f6b4f; font-weight: 900; }
.action-row { margin-top: 20rpx; }
.action,.secondary-action { flex: 1; height: 78rpx; border-radius: 24rpx; text-align: center; line-height: 78rpx; font-size: 27rpx; font-weight: 900; }
.action { background: #4f6b4f; color: #fff8e8; }
.secondary-action { background: rgba(255,255,255,.72); color: #4f6b4f; }
.drawer-mask { position: fixed; inset: 0; z-index: 80; background: rgba(45,35,25,.28); }
.task-drawer { position: fixed; left: 24rpx; right: 24rpx; bottom: 24rpx; z-index: 90; max-height: 78vh; padding: 28rpx; border-radius: 34rpx; background: #fff8e8; box-shadow: 0 -12rpx 42rpx rgba(44,32,18,.18); overflow: auto; }
.drawer-title { color: #3d2817; font-size: 32rpx; font-weight: 900; }
.drawer-sub { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.drawer-close { flex-shrink: 0; padding: 10rpx 16rpx; border-radius: 999rpx; background: #ede2d4; color: #4f6b4f; font-size: 23rpx; font-weight: 900; }
.drawer-progress { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12rpx; margin-top: 20rpx; }
.drawer-progress view { padding: 16rpx 8rpx; border-radius: 20rpx; background: #f4eadb; text-align: center; }
.drawer-progress text:first-child { color: #4f6b4f; font-size: 27rpx; font-weight: 900; }
.drawer-progress text:last-child { margin-top: 5rpx; color: #7b6a58; font-size: 20rpx; }
.voucher-card { margin-top: 22rpx; padding: 24rpx; border-radius: 26rpx; background: #4f6b4f; color: #fff8e8; }
.voucher-kicker { color: rgba(255,255,255,.72); font-size: 22rpx; }
.voucher-code { margin-top: 8rpx; font-size: 42rpx; font-weight: 900; letter-spacing: 2rpx; }
.voucher-desc { margin-top: 8rpx; color: rgba(255,255,255,.82); font-size: 23rpx; line-height: 1.45; }
.copy-voucher { margin-top: 18rpx; height: 70rpx; border-radius: 22rpx; background: rgba(255,255,255,.18); text-align: center; line-height: 70rpx; font-size: 25rpx; font-weight: 900; }
.eligibility-card { margin-top: 20rpx; padding: 20rpx; border-radius: 24rpx; background: #eef5fb; }
.eligibility-card text:first-child { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.eligibility-card text:nth-child(2) { margin-top: 8rpx; color: #4f6b4f; font-size: 24rpx; line-height: 1.55; font-weight: 900; }
.eligibility-card text:last-child { margin-top: 8rpx; color: #7b6a58; font-size: 22rpx; line-height: 1.4; }
.verify-flow { margin-top: 20rpx; padding: 20rpx; border-radius: 24rpx; background: #f4eadb; }
.flow-title { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.flow-step { display: flex; align-items: center; gap: 14rpx; margin-top: 14rpx; }
.flow-step text:first-child { flex-shrink: 0; width: 42rpx; height: 42rpx; border-radius: 14rpx; background: #4f6b4f; color: #fff8e8; text-align: center; line-height: 42rpx; font-size: 21rpx; font-weight: 900; }
.flow-step text:last-child { color: #6f5a45; font-size: 23rpx; line-height: 1.4; }
.drawer-task { margin-top: 18rpx; padding: 18rpx; border-radius: 22rpx; background: #f4eadb; }
.drawer-task.done { background: #e7efe5; }
.drawer-task-title { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.drawer-task-desc { margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; line-height: 1.45; }
.drawer-task-status { flex-shrink: 0; color: #4f6b4f; font-size: 23rpx; font-weight: 900; }
.answer-box { margin-top: 22rpx; padding: 22rpx; border-radius: 24rpx; background: #f4eadb; }
.answer-label { color: #4f6b4f; font-size: 23rpx; font-weight: 900; }
.answer-question { margin-top: 8rpx; color: #3d2817; font-size: 27rpx; line-height: 1.5; font-weight: 900; }
.answer-input { height: 82rpx; margin-top: 16rpx; padding: 0 22rpx; border-radius: 22rpx; background: #fff; color: #3d2817; font-size: 27rpx; }
.answer-action { margin-top: 18rpx; height: 82rpx; border-radius: 24rpx; background: #4f6b4f; color: #fff8e8; text-align: center; line-height: 82rpx; font-size: 28rpx; font-weight: 900; }
</style>
