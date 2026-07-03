<template>
  <scroll-view scroll-y class="page">
    <view class="hero-card">
      <text class="hero-kicker">个人成长 · 每日执行</text>
      <text class="hero-title">学习计划</text>
      <text class="hero-desc">把背诵、飞花令、创作和过级拆成每日任务，记录执行历史，并把完成进度同步到个人成长档案。</text>
      <view class="hero-grid">
        <view v-for="item in summary" :key="item.label" class="hero-stat">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="card focus-card">
      <view class="section-head">
        <view>
          <text class="section-title">今日重点</text>
          <text class="section-sub">优先完成启用中的计划，连续打卡会提高选拔与过级推荐权重。</text>
        </view>
        <text class="focus-pill">{{ todayDone }}/{{ activePlans.length }}</text>
      </view>
      <view v-if="activePlans.length" class="focus-list">
        <view v-for="plan in activePlans" :key="plan.id" class="focus-item">
          <view>
            <text class="focus-title">{{ plan.title }}</text>
            <text class="focus-meta">{{ plan.target }} · {{ plan.remind }}提醒</text>
          </view>
          <view class="focus-action" @click="completeToday(plan)">{{ plan.todayDone ? '已完成' : '打卡' }}</view>
        </view>
      </view>
      <view v-else class="empty-tip">暂无启用计划，先从模板添加一个学习目标。</view>
    </view>

    <view class="card review-card">
      <view class="section-head">
        <view>
          <text class="section-title">本周执行盘</text>
          <text class="section-sub">根据启用计划、已完成任务和历史打卡生成轻量复盘。</text>
        </view>
        <text class="focus-pill">{{ completionRate }}%</text>
      </view>
      <view class="week-grid">
        <view v-for="day in weekHeat" :key="day.label" :class="{ active: day.active }">
          <text>{{ day.label }}</text>
          <view><view :style="{ height: `${day.percent}%` }"></view></view>
        </view>
      </view>
      <view class="review-list">
        <view v-for="item in reviewCards" :key="item.title" class="review-item">
          <text>{{ item.title }}</text>
          <text>{{ item.desc }}</text>
        </view>
      </view>
    </view>

    <view class="template-row">
      <view v-for="item in templates" :key="item.type" class="template-card" @click="createFromTemplate(item)">
        <text class="template-icon">{{ item.icon }}</text>
        <text class="template-title">{{ item.title }}</text>
        <text class="template-desc">{{ item.desc }}</text>
      </view>
    </view>

    <view v-for="plan in plans" :key="plan.id" class="card plan-card" :class="{ disabled: !plan.enabled }">
      <view class="plan-head">
        <view>
          <text class="plan-title">{{ plan.title }}</text>
          <text class="plan-meta">{{ plan.freq }} · {{ plan.remind }}提醒 · 连续{{ plan.streak || 0 }}天</text>
        </view>
        <switch :checked="plan.enabled" @change="togglePlan(plan, $event.detail.value)" />
      </view>
      <view class="plan-tags">
        <text>{{ getPlanTypeText(plan.type) }}</text>
        <text>{{ getNextTask(plan) }}</text>
      </view>
      <text v-if="plan.latestCheckIn" class="latest-check">自定义打卡：{{ plan.latestCheckIn }}</text>
      <view class="progress-row">
        <text>{{ plan.done }}/{{ plan.total }}</text>
        <text>{{ planProgress(plan) }}%</text>
      </view>
      <view class="bar"><view :style="{ width: `${planProgress(plan)}%` }"></view></view>
      <view class="task-list">
        <view v-for="task in plan.tasks" :key="task.id" class="task-item" :class="{ done: task.done }">
          <text class="task-check">{{ task.done ? '✓' : '' }}</text>
          <text class="task-name">{{ task.name }}</text>
          <text class="task-points">+{{ task.points }}</text>
        </view>
      </view>
      <view class="ops">
        <text @click="completeToday(plan)">今日打卡</text>
        <text @click="openCustomCheckIn(plan)">自定义打卡</text>
        <text @click="reviewPlan(plan)">生成复盘</text>
        <text @click="resetWeek(plan)">重置本周</text>
        <text @click="removePlan(plan)">删除</text>
      </view>
    </view>

    <view class="card history-card">
      <view class="section-head">
        <view>
          <text class="section-title">执行历史</text>
          <text class="section-sub">已压缩为摘要，避免记录逐条占满页面。</text>
        </view>
        <text v-if="histories.length" class="history-link" @click="showHistorySummary">查看最近</text>
      </view>
      <view v-if="histories.length" class="history-summary">
        <view v-for="item in historySummary" :key="item.label" class="history-summary-item">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view v-else class="empty-tip">还没有执行记录。</view>
    </view>

    <view v-if="customCheckVisible" class="modal-mask" @click="closeCustomCheckIn">
      <view class="custom-modal" @click.stop>
        <text class="modal-title">自定义打卡内容</text>
        <text class="modal-desc">记录计划外的学习内容，原有任务仍保留，不会被自动勾选或替换。</text>
        <textarea v-model="customCheckContent" class="custom-input" maxlength="80" placeholder="例如：背诵《静夜思》2遍，并默写前两句"></textarea>
        <view class="modal-actions">
          <text @click="closeCustomCheckIn">取消</text>
          <text @click="submitCustomCheckIn">提交打卡</text>
        </view>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { createPlan, deletePlan, getPlanList, updatePlan } from '../../services/profile'

const plans = ref([])
const histories = ref([])
const customCheckVisible = ref(false)
const customCheckContent = ref('')
const customCheckPlan = ref(null)

const templates = [
  { type: 'recite', icon: '诵', title: '七日背诵', desc: '每天3首名篇', freq: '每天', remind: '21:00', target: '背诵3首', total: 7, tasks: ['背诵一首唐诗', '默写关键句', '完成错句复盘'] },
  { type: 'feihua', icon: '令', title: '飞花令冲刺', desc: '高频字专项', freq: '每周三次', remind: '20:30', target: '完成5轮飞花令', total: 5, tasks: ['练习花字令', '练习月字令', '复盘失败诗句'] },
  { type: 'creation', icon: '作', title: '创作训练', desc: '命题写作复盘', freq: '每周', remind: '19:30', target: '完成2篇创作', total: 4, tasks: ['阅读范作', '提交一篇创作', '完成互评'] }
]

const activePlans = computed(() => plans.value.filter(item => item.enabled))
const todayDone = computed(() => activePlans.value.filter(item => item.todayDone).length)
const totalTasks = computed(() => plans.value.reduce((sum, plan) => sum + (plan.tasks?.length || 0), 0))
const doneTasks = computed(() => plans.value.reduce((sum, plan) => sum + (plan.tasks || []).filter(task => task.done).length, 0))
const completionRate = computed(() => Math.round((doneTasks.value / Math.max(1, totalTasks.value)) * 100))
const nextReminder = computed(() => activePlans.value.slice().sort((a, b) => String(a.remind).localeCompare(String(b.remind)))[0]?.remind || '--')
const weekLabels = ['一', '二', '三', '四', '五', '六', '日']
const weekHeat = computed(() => {
  const today = new Date().getDay() || 7
  return weekLabels.map((label, index) => {
    const drift = (index - 3) * 8
    const percent = Math.max(12, Math.min(100, completionRate.value + drift + (index < histories.value.length ? 10 : 0)))
    return { label, percent, active: index + 1 === today }
  })
})
const reviewCards = computed(() => {
  const unfinished = activePlans.value
    .map(plan => ({ plan, tasks: (plan.tasks || []).filter(task => !task.done) }))
    .filter(item => item.tasks.length)
  return [
    { title: '完成率', desc: `当前任务完成率 ${completionRate.value}%，${completionRate.value >= 80 ? '节奏稳定，可以增加高难度题。' : '建议先补齐未完成任务。'}` },
    { title: '下次提醒', desc: nextReminder.value === '--' ? '暂无启用计划提醒。' : `最近一次提醒在 ${nextReminder.value}，适合安排复盘。` },
    { title: '薄弱项', desc: unfinished[0] ? `${unfinished[0].plan.title} 还有 ${unfinished[0].tasks.length} 项未完成：${unfinished[0].tasks[0].name}` : '所有启用计划任务均已完成。' }
  ]
})
const summary = computed(() => [
  { label: '启用计划', value: activePlans.value.length },
  { label: '任务完成', value: `${doneTasks.value}/${totalTasks.value}` },
  { label: '连续打卡', value: `${Math.max(0, ...plans.value.map(item => item.streak || 0))}天` },
  { label: '完成率', value: `${completionRate.value}%` }
])
const historySummary = computed(() => {
  const totalPoints = histories.value.reduce((sum, item) => sum + Number(item.points || 0), 0)
  const latest = histories.value[0]
  return [
    { label: '记录数', value: histories.value.length },
    { label: '累计积分', value: `+${totalPoints}` },
    { label: '最近一次', value: latest ? latest.time : '--' }
  ]
})

const normalizePlan = (plan) => ({
  id: plan.id || `plan-${Date.now()}`,
  title: plan.title || '学习计划',
  type: plan.type || 'recite',
  freq: plan.freq || '每天',
  remind: plan.remind || '21:00',
  target: plan.target || plan.title || '完成今日任务',
  done: Number(plan.done || 0),
  total: Number(plan.total || 7),
  streak: Number(plan.streak || 0),
  enabled: plan.enabled !== false,
  todayDone: !!plan.todayDone,
  latestCheckIn: plan.latestCheckIn || '',
  tasks: Array.isArray(plan.tasks) && plan.tasks.length ? plan.tasks : [
    { id: 'task-1', name: plan.target || '完成今日学习', points: 10, done: false }
  ]
})

const planProgress = (plan) => Math.min(100, Math.round(((plan.done || 0) / Math.max(1, plan.total || 1)) * 100))
const getPlanTypeText = (type) => ({ recite: '背诵专项', feihua: '飞花令', creation: '创作训练', level: '过级测评' }[type] || '综合训练')
const getNextTask = (plan) => (plan.tasks || []).find(task => !task.done)?.name || '今日任务已清空'

const syncLocal = () => {
  uni.setStorageSync('profilePlans', plans.value)
  uni.setStorageSync('profilePlanHistories', histories.value)
}

const loadPlans = async () => {
  try {
    const result = await getPlanList()
    const list = Array.isArray(result) ? result : result?.list
    plans.value = (list || []).map(normalizePlan)
  } catch (e) {
    console.error('加载计划失败:', e)
    const localPlans = uni.getStorageSync('profilePlans')
    plans.value = Array.isArray(localPlans) && localPlans.length ? localPlans.map(normalizePlan) : []
  }
  const localHistory = uni.getStorageSync('profilePlanHistories')
  histories.value = Array.isArray(localHistory) ? localHistory : []
}

const addHistory = (title, points) => {
  histories.value.unshift({ id: `h-${Date.now()}`, title, time: '刚刚', points })
  histories.value = histories.value.slice(0, 12)
}

const createFromTemplate = async (template) => {
  const plan = normalizePlan({
    id: `plan-${template.type}-${Date.now()}`,
    title: template.title,
    type: template.type,
    freq: template.freq,
    remind: template.remind,
    target: template.target,
    done: 0,
    total: template.total,
    streak: 0,
    enabled: true,
    tasks: template.tasks.map((name, index) => ({ id: `${template.type}-${index}`, name, points: 8 + index * 2, done: false }))
  })
  try {
    const created = await createPlan(plan)
    plans.value.unshift(normalizePlan({ ...plan, id: created?.id || plan.id }))
  } catch (e) {
    plans.value.unshift(plan)
  }
  syncLocal()
  uni.showToast({ title: '计划已添加', icon: 'success' })
}

const togglePlan = async (plan, enabled) => {
  const oldValue = plan.enabled
  plan.enabled = enabled
  try {
    await updatePlan(plan.id, { enabled })
  } catch (e) {
    plan.enabled = oldValue
    uni.showToast({ title: '切换失败', icon: 'none' })
  }
  syncLocal()
}

const applyCheckIn = async (plan, content = '') => {
  if (plan.todayDone) {
    uni.showToast({ title: '今日已打卡', icon: 'none' })
    return false
  }
  const completedTask = (plan.tasks || []).find(task => !task.done)
  if (completedTask) completedTask.done = true
  const checkContent = content.trim()
  plan.todayDone = true
  plan.done = Math.min((plan.done || 0) + 1, plan.total || 7)
  plan.streak = (plan.streak || 0) + 1
  plan.latestCheckIn = checkContent
  addHistory(checkContent ? `${plan.title} · ${checkContent}` : `${plan.title} 今日打卡`, 15)
  try {
    await updatePlan(plan.id, { todayDone: true, done: plan.done, streak: plan.streak, tasks: plan.tasks, latestCheckIn: plan.latestCheckIn })
  } catch (e) {}
  syncLocal()
  uni.showToast({ title: '打卡成功 +15积分', icon: 'success' })
  return true
}

const completeToday = async (plan) => {
  await applyCheckIn(plan)
}

const openCustomCheckIn = (plan) => {
  customCheckPlan.value = plan
  customCheckContent.value = ''
  customCheckVisible.value = true
}

const closeCustomCheckIn = () => {
  customCheckVisible.value = false
  customCheckContent.value = ''
  customCheckPlan.value = null
}

const submitCustomCheckIn = async () => {
  const content = customCheckContent.value.trim()
  if (!content) {
    uni.showToast({ title: '请填写打卡内容', icon: 'none' })
    return
  }
  const plan = customCheckPlan.value
  if (!plan) return
  plan.latestCheckIn = content
  addHistory(`${plan.title} · ${content}`, 8)
  try {
    await updatePlan(plan.id, { latestCheckIn: plan.latestCheckIn })
  } catch (e) {}
  syncLocal()
  closeCustomCheckIn()
  uni.showToast({ title: '自定义打卡已记录', icon: 'success' })
}

const resetWeek = async (plan) => {
  plan.done = 0
  plan.todayDone = false
  plan.latestCheckIn = ''
  plan.tasks = (plan.tasks || []).map(task => ({ ...task, done: false }))
  try {
    await updatePlan(plan.id, { done: 0, todayDone: false, latestCheckIn: '', tasks: plan.tasks })
  } catch (e) {}
  syncLocal()
  uni.showToast({ title: '已重置本周', icon: 'none' })
}

const reviewPlan = (plan) => {
  const undone = (plan.tasks || []).filter(task => !task.done)
  const message = undone.length
    ? `当前进度 ${planProgress(plan)}%，建议先完成「${undone[0].name}」，再做一次错句复盘。`
    : `当前进度 ${planProgress(plan)}%，任务已完成，可以追加一轮高难训练。`
  addHistory(`${plan.title} 生成复盘`, 0)
  syncLocal()
  uni.showModal({ title: '学习复盘', content: message, showCancel: false })
}

const showHistorySummary = () => {
  const lines = histories.value.slice(0, 5).map(item => `${item.time}  ${item.title}  +${item.points}积分`)
  uni.showModal({
    title: '最近执行记录',
    content: lines.join('\n') || '还没有执行记录。',
    showCancel: false
  })
}

const removePlan = (plan) => {
  uni.showModal({
    title: '删除计划',
    content: `确认删除「${plan.title}」？`,
    success: async (res) => {
      if (!res.confirm) return
      const oldPlans = plans.value.slice()
      plans.value = plans.value.filter(item => item.id !== plan.id)
      try {
        await deletePlan(plan.id)
      } catch (e) {
        plans.value = oldPlans
        uni.showToast({ title: '删除失败', icon: 'none' })
      }
      syncLocal()
    }
  })
}

onShow(loadPlans)
</script>

<style scoped lang="scss">
.page { min-height: 100vh; background: #f4eadb; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.hero-card,.card,.template-card { border-radius: 32rpx; box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.hero-card { padding: 38rpx; background: linear-gradient(135deg,#3f4e5d,#6f7f62); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.hero-stat text,.section-title,.section-sub,.focus-title,.focus-meta,.review-item text,.week-grid text,.template-title,.template-desc,.plan-title,.plan-meta,.plan-tags text,.progress-row text,.task-name { display: block; }
.hero-kicker { color: rgba(255,255,255,.74); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 50rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.65; }
.hero-grid,.section-head,.focus-item,.template-row,.plan-head,.progress-row,.task-item,.ops { display: flex; align-items: center; }
.hero-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14rpx; margin-top: 28rpx; }
.hero-stat { flex: 1; padding: 20rpx 10rpx; border-radius: 24rpx; background: rgba(255,255,255,.15); text-align: center; }
.hero-stat text:first-child { font-size: 32rpx; font-weight: 900; }
.hero-stat text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.7); font-size: 21rpx; }
.card { margin-top: 22rpx; padding: 28rpx; background: rgba(255,255,255,.93); }
.section-head,.plan-head,.progress-row { justify-content: space-between; gap: 18rpx; }
.section-title { font-size: 32rpx; font-weight: 900; }
.section-sub { margin-top: 8rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.55; }
.focus-pill { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: #e7efe5; color: #5f755f; font-size: 23rpx; font-weight: 900; }
.focus-list { margin-top: 22rpx; }
.focus-item { justify-content: space-between; gap: 18rpx; padding: 18rpx 0; border-bottom: 1rpx solid #eadccd; }
.focus-title { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.focus-meta { margin-top: 6rpx; color: #7b6a58; font-size: 23rpx; }
.focus-action { flex-shrink: 0; padding: 12rpx 20rpx; border-radius: 999rpx; background: #8e3f2b; color: #fff8e8; font-size: 24rpx; font-weight: 900; }
.week-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 10rpx; margin-top: 22rpx; }
.week-grid > view { padding: 12rpx 6rpx; border-radius: 18rpx; background: #f4eadb; text-align: center; }
.week-grid > view.active { background: #e7efe5; }
.week-grid text { color: #7b6a58; font-size: 20rpx; font-weight: 900; }
.week-grid > view > view { position: relative; height: 74rpx; width: 18rpx; margin: 10rpx auto 0; border-radius: 999rpx; background: #e0d8cd; overflow: hidden; }
.week-grid > view > view > view { position: absolute; left: 0; right: 0; bottom: 0; border-radius: 999rpx; background: linear-gradient(180deg,#d69861,#5f755f); }
.review-list { display: grid; gap: 12rpx; margin-top: 18rpx; }
.review-item { padding: 18rpx; border-radius: 22rpx; background: rgba(95,117,95,.1); }
.review-item text:first-child { color: #3d2817; font-size: 26rpx; font-weight: 900; }
.review-item text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.template-row { gap: 16rpx; margin-top: 22rpx; overflow-x: auto; }
.template-card { flex-shrink: 0; width: 230rpx; padding: 24rpx; background: #fff8e8; }
.template-icon { display: flex; align-items: center; justify-content: center; width: 58rpx; height: 58rpx; border-radius: 20rpx; background: #3f4e5d; color: #fff8e8; font-size: 28rpx; font-weight: 900; }
.template-title { margin-top: 14rpx; color: #3d2817; font-size: 28rpx; font-weight: 900; }
.template-desc { margin-top: 8rpx; color: #7b6a58; font-size: 22rpx; line-height: 1.45; }
.plan-card.disabled { opacity: .62; }
.plan-title { color: #3d2817; font-size: 31rpx; font-weight: 900; }
.plan-meta { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; }
.plan-tags { display: flex; gap: 10rpx; flex-wrap: wrap; margin-top: 18rpx; }
.plan-tags text { padding: 10rpx 14rpx; border-radius: 999rpx; background: #f4eadb; color: #6f5a45; font-size: 22rpx; font-weight: 900; }
.plan-tags text:first-child { background: #e7efe5; color: #5f755f; }
.latest-check { display: block; margin-top: 14rpx; padding: 16rpx 18rpx; border-radius: 20rpx; background: rgba(142,63,43,.08); color: #8e3f2b; font-size: 23rpx; line-height: 1.45; }
.progress-row { margin-top: 22rpx; color: #8e3f2b; font-size: 24rpx; font-weight: 900; }
.bar { height: 16rpx; border-radius: 999rpx; background: #e0d8cd; overflow: hidden; margin-top: 12rpx; }
.bar view { height: 100%; background: linear-gradient(90deg,#8e3f2b,#d69861); }
.task-list { margin-top: 18rpx; }
.task-item { gap: 14rpx; padding: 16rpx 0; border-bottom: 1rpx solid #f0e4d6; }
.task-check { width: 42rpx; height: 42rpx; border-radius: 14rpx; background: #ede2d4; color: #fff8e8; text-align: center; line-height: 42rpx; font-size: 25rpx; font-weight: 900; }
.task-item.done .task-check { background: #5f755f; }
.task-name { flex: 1; color: #3d2817; font-size: 25rpx; }
.task-item.done .task-name { color: #8b7b6d; text-decoration: line-through; }
.task-points { color: #8e3f2b; font-size: 23rpx; font-weight: 900; }
.ops { display: grid; grid-template-columns: repeat(2, 1fr); gap: 14rpx; margin-top: 18rpx; }
.ops text { flex: 1; padding: 14rpx 8rpx; border-radius: 999rpx; background: #f2dfd2; color: #8e3f2b; text-align: center; font-size: 23rpx; font-weight: 900; }
.history-link { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: #f2dfd2; color: #8e3f2b; font-size: 23rpx; font-weight: 900; }
.history-summary { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12rpx; margin-top: 20rpx; }
.history-summary-item { padding: 20rpx 8rpx; border-radius: 22rpx; background: #f4eadb; text-align: center; }
.history-summary-item text:first-child { display: block; color: #8e3f2b; font-size: 28rpx; font-weight: 900; }
.history-summary-item text:last-child { display: block; margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.empty-tip { margin-top: 20rpx; color: #7b6a58; font-size: 25rpx; line-height: 1.5; }
.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; z-index: 20; background: rgba(0,0,0,.42); display: flex; align-items: flex-end; justify-content: center; padding: 24rpx; box-sizing: border-box; }
.custom-modal { width: 100%; padding: 30rpx; border-radius: 32rpx 32rpx 24rpx 24rpx; background: #fff8e8; box-shadow: 0 -12rpx 40rpx rgba(61,40,23,.18); }
.modal-title,.modal-desc { display: block; }
.modal-title { color: #3d2817; font-size: 32rpx; font-weight: 900; }
.modal-desc { margin-top: 10rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.5; }
.custom-input { width: 100%; min-height: 160rpx; margin-top: 20rpx; padding: 20rpx; border-radius: 22rpx; background: #f4eadb; color: #3d2817; font-size: 26rpx; line-height: 1.5; box-sizing: border-box; }
.modal-actions { display: flex; gap: 14rpx; margin-top: 22rpx; }
.modal-actions text { flex: 1; height: 74rpx; border-radius: 999rpx; text-align: center; line-height: 74rpx; font-size: 25rpx; font-weight: 900; }
.modal-actions text:first-child { background: #ede2d4; color: #7b6a58; }
.modal-actions text:last-child { background: #8e3f2b; color: #fff8e8; }
</style>
