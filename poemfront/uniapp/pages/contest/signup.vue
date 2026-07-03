<template>
  <view class="signup-page">
    <view class="hero-card">
      <text class="hero-kicker">选拔报名 · 扣除积分进入待赛</text>
      <text class="hero-title">报名参赛</text>
      <text class="hero-desc">完成实名信息、参赛信息和报名积分确认后，系统会生成待赛状态并开放正式海选与模拟训练。</text>
      <view class="fee-panel">
        <view>
          <text class="fee-label">报名积分</text>
          <text class="fee-value">{{ entryFeePoints }}</text>
        </view>
        <view>
          <text class="fee-label">可用积分</text>
          <text class="fee-value">{{ pointsLoading ? '加载中' : userPoints }}</text>
        </view>
        <view>
          <text class="fee-label">报名后</text>
          <text class="fee-value">{{ pointsLoading ? '加载中' : afterFeePoints }}</text>
        </view>
      </view>
    </view>

    <view class="step-card">
      <view v-for="step in steps" :key="step.id" class="step-item" :class="{ active: step.id === currentStep, done: step.id < currentStep }">
        <text class="step-no">{{ step.id }}</text>
        <text class="step-name">{{ step.name }}</text>
      </view>
    </view>

    <view v-if="isRegistered" class="success-card">
      <view class="success-head">
        <view>
          <text class="success-kicker">报名已完成</text>
          <text class="success-title">当前为待赛状态</text>
        </view>
        <text class="success-pill">{{ syncStatus }}</text>
      </view>
      <view class="success-grid">
        <view v-for="item in successItems" :key="item.label" class="success-item">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view class="verify-mini">
        <view class="verify-mini-row">
          <text class="verify-mini-icon">🛡️</text>
          <view>
            <text>实名核验</text>
            <text>{{ verifyRecord.verifyNo || '核验后生成' }}</text>
          </view>
          <text class="verify-mini-badge" :class="verifyRecord.status">{{ verifyRecord.status === 'success' ? '已通过' : '待核验' }}</text>
        </view>
        <view class="verify-mini-row">
          <text class="verify-mini-icon">📋</text>
          <view>
            <text>报名编号</text>
            <text>{{ signupRecord?.id || signupRecord?.contestId ? `REG-${signupRecord.contestId}-${String(signupRecord.createdAt || '').slice(-6)}` : '生成中' }}</text>
          </view>
          <text class="verify-mini-badge done">已生成</text>
        </view>
      </view>
      <view class="prep-mini">
        <view v-for="item in prepChecklist" :key="item.id" class="prep-mini-row">
          <text :class="{ done: item.done }">{{ item.done ? '✓' : '' }}</text>
          <view>
            <text>{{ item.title }}</text>
            <text>{{ item.desc }}</text>
          </view>
        </view>
      </view>
      <view class="success-actions">
        <view class="ghost-action" @click="goPractice">赛前练习</view>
        <view class="primary-action" @click="goPreliminary">去正式海选</view>
      </view>
    </view>

    <view class="card">
      <view class="card-title">实名信息</view>
      <view class="form-row">
        <text class="label">真实姓名</text>
        <input v-model="form.realName" class="input" placeholder="请输入与证件一致的姓名" />
      </view>
      <view class="form-row">
        <text class="label">身份证号</text>
        <input v-model="form.idCard" class="input" maxlength="18" placeholder="用于第三方实名核验" />
      </view>
      <view class="form-row">
        <text class="label">手机</text>
        <input v-model="form.phone" class="input" type="number" maxlength="11" placeholder="用于接收赛事通知" />
      </view>
      <view class="verify-box" :class="verifyState">
        <view>
          <text class="verify-title">{{ verifyTitle }}</text>
          <text class="verify-desc">{{ verifyDesc }}</text>
        </view>
        <view class="verify-btn" @click="verifyIdentity">{{ verifying ? '核验中' : '开始核验' }}</view>
      </view>
    </view>

    <view class="card">
      <view class="card-title">参赛信息</view>
      <view class="form-row">
        <text class="label">所在赛区</text>
        <input v-model="form.region" class="input" placeholder="例如：河北赛区" />
      </view>
      <view class="form-row">
        <text class="label">学校/单位</text>
        <input v-model="form.organization" class="input" placeholder="用于赛事资格确认" />
      </view>
      <view class="form-row">
        <text class="label">参赛宣言</text>
        <textarea v-model="form.declaration" class="textarea" placeholder="写下你的海选目标"></textarea>
      </view>
    </view>

    <view class="card notice-card">
      <view class="card-title">报名后状态</view>
      <view v-for="item in notices" :key="item" class="notice-item">
        <text class="notice-dot"></text>
        <text class="notice-text">{{ item }}</text>
      </view>
    </view>

    <view class="bottom-bar">
      <button class="submit-btn" :class="{ ready: isRegistered }" :disabled="submitting" @click="handlePrimaryAction">
        {{ submitButtonText }}
      </button>
    </view>
  </view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { DEFAULT_CONTEST_ID, registerContest } from '../../services/contest'
import { identityVerify, getIdentityVerifyStatus } from '../../services/profile'
import { getPointsBalance } from '../../services/points'

const contestId = ref(DEFAULT_CONTEST_ID)
const entryFeePoints = ref(120)
const userPoints = ref(0)
const pointsLoading = ref(true)
const submitting = ref(false)
const verifying = ref(false)
const verifyState = ref('pending')
const currentStep = ref(1)
const registrationStatus = ref('未报名')
const syncStatus = ref('未提交')
const signupRecord = ref(null)
const prepChecklist = ref([])

const form = reactive({
  realName: '',
  idCard: '',
  phone: '',
  region: '',
  organization: '',
  declaration: ''
})

const verifyRecord = reactive({
  provider: 'third_party_identity_provider',
  verifyNo: '',
  status: 'pending',
  verifiedAt: ''
})

const steps = [
  { id: 1, name: '填写实名' },
  { id: 2, name: '身份核验' },
  { id: 3, name: '扣分待赛' }
]

const notices = [
  '报名成功后扣除报名积分，并生成待赛状态',
  '正式海选按正确率和答题速度排名，达标自动进入半决赛候选名单',
  '模拟训练结果会进入赛前能力评估，不直接替代正式成绩'
]

const isRegistered = computed(() => registrationStatus.value === '待赛' || !!signupRecord.value)
const afterFeePoints = computed(() => isRegistered.value ? userPoints.value : Math.max(0, userPoints.value - entryFeePoints.value))
const verifyTitle = computed(() => verifyState.value === 'success' ? '实名认证已通过' : '实名认证待完成')
const verifyDesc = computed(() => verifyState.value === 'success' ? '核验记录已生成，提交后进入待赛状态' : '当前为前端模拟核验，后端可替换为第三方实名接口')
const submitButtonText = computed(() => {
  if (submitting.value) return '提交中...'
  if (isRegistered.value) return '已报名，去正式海选'
  return '确认报名并进入待赛'
})
const successItems = computed(() => [
  { label: '赛区', value: signupRecord.value?.region || form.region || '待确认' },
  { label: '报名时间', value: formatTime(signupRecord.value?.createdAt) },
  { label: '报名积分', value: signupRecord.value?.entryFeePoints || entryFeePoints.value }
])

const validateIdentity = () => {
  if (!form.realName.trim()) return '请输入真实姓名'
  if (!/^\d{17}[\dXx]$/.test(form.idCard)) return '请输入18位身份证号'
  if (!/^1\d{10}$/.test(form.phone)) return '请输入正确手机号'
  return ''
}

const validateForm = () => {
  if (isRegistered.value) return '你已报名，当前为待赛状态'
  const identity = validateIdentity()
  if (identity) return identity
  if (verifyState.value !== 'success') return '请先完成实名认证'
  if (!form.region.trim()) return '请输入所在赛区'
  if (!form.organization.trim()) return '请输入学校或单位'
  if (userPoints.value < entryFeePoints.value) return '报名积分不足'
  return ''
}

const verifyIdentity = async () => {
  const message = validateIdentity()
  if (message) {
    uni.showToast({ title: message, icon: 'none' })
    return
  }
  verifying.value = true
  currentStep.value = 2
  try {
    await identityVerify(form.realName, form.idCard, form.phone)
    verifyState.value = 'success'
    currentStep.value = 3
    verifyRecord.verifyNo = `VR${Date.now()}`
    verifyRecord.status = 'success'
    verifyRecord.verifiedAt = new Date().toLocaleString()
    uni.showToast({ title: '实名核验通过', icon: 'success' })
  } catch (e) {
    uni.showToast({ title: e?.message || '核验失败，请稍后重试', icon: 'none' })
  } finally {
    verifying.value = false
  }
}

const finishSignup = async () => {
  if (isRegistered.value) {
    showRegisteredModal()
    return
  }
  submitting.value = true
  const payload = {
    realName: form.realName,
    idCard: form.idCard,
    phone: form.phone,
    region: form.region,
    organization: form.organization,
    declaration: form.declaration,
    entryFeePoints: entryFeePoints.value,
    verifyRecord: { ...verifyRecord },
    source: 'selection_tab_signup',
    status: 'waiting',
    createdAt: Date.now()
  }
  try {
    await registerContest(contestId.value, payload)
    syncStatus.value = '已同步'
  } catch (e) {
    syncStatus.value = '待同步'
  }
  userPoints.value = Math.max(0, userPoints.value - entryFeePoints.value)
  registrationStatus.value = '待赛'
  const savedRecord = { ...payload, contestId: contestId.value, syncStatus: syncStatus.value }
  signupRecord.value = savedRecord
  uni.setStorageSync('contestSignupRecord', savedRecord)
  uni.setStorageSync('contestRegistrationStatus', 'waiting')
  uni.setStorageSync('contestUserPoints', userPoints.value)
  syncPrepChecklist(['verify'])
  submitting.value = false
  uni.showModal({
    title: '报名成功',
    content: '已进入待赛状态，实名核验已同步到赛前准备清单，可进入正式海选。',
    confirmText: '正式海选',
    cancelText: '留在本页',
    success: (res) => {
      if (res.confirm) goPreliminary()
    }
  })
}

const submitSignup = () => {
  if (isRegistered.value) {
    showRegisteredModal()
    return
  }
  const message = validateForm()
  if (message) {
    uni.showToast({ title: message, icon: 'none' })
    return
  }
  uni.showModal({
    title: '确认报名',
    content: `将扣除 ${entryFeePoints.value} 积分，报名后进入待赛状态。`,
    confirmText: '确认报名',
    success: (res) => {
      if (res.confirm) finishSignup()
    }
  })
}

const handlePrimaryAction = () => {
  if (isRegistered.value) {
    goPreliminary()
    return
  }
  submitSignup()
}

const showRegisteredModal = () => {
  uni.showModal({
    title: '已报名',
    content: '你已完成报名并进入待赛状态，不会重复扣除积分。',
    confirmText: '正式海选',
    cancelText: '查看赛事',
    success: (res) => {
      if (res.confirm) goPreliminary()
      else if (res.cancel) goDetail()
    }
  })
}

const formatTime = (value) => {
  if (!value) return '已保存'
  const date = new Date(value)
  return `${date.getMonth() + 1}/${date.getDate()} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const getDefaultPrepChecklist = () => [
  { id: 'verify', title: '完成实名核验', desc: '已生成报名核验编号，作为参赛资格凭证。', done: false },
  { id: 'practice', title: '完成一次全真训练', desc: '训练结果会进入赛前能力画像。', done: false },
  { id: 'ranking', title: '查看晋级差距', desc: '榜单页会展示与晋级线的分差。', done: false }
]

const syncPrepChecklist = (doneIds = []) => {
  const saved = uni.getStorageSync('contestPrepChecklist')
  const source = Array.isArray(saved) && saved.length ? saved : getDefaultPrepChecklist()
  prepChecklist.value = source.map(item => ({ ...item, done: doneIds.includes(item.id) ? true : item.done }))
  uni.setStorageSync('contestPrepChecklist', prepChecklist.value)
}

const goPractice = () => {
  uni.navigateTo({ url: `/pages/contest/practice?contestId=${contestId.value}` })
}

const goPreliminary = () => {
  uni.navigateTo({ url: `/pages/contest/preliminary?contestId=${contestId.value}` })
}

const goDetail = () => {
  uni.navigateTo({ url: `/pages/contest/detail?contestId=${contestId.value}` })
}

onLoad(async (query = {}) => {
  contestId.value = Number(query.contestId || DEFAULT_CONTEST_ID)
  entryFeePoints.value = Number(query.fee || 120)
  pointsLoading.value = true
  try {
    const balance = await getPointsBalance()
    userPoints.value = Number(balance) || 0
  } catch (e) {
    userPoints.value = Number(uni.getStorageSync('contestUserPoints') || 0)
  } finally {
    pointsLoading.value = false
  }
  const record = uni.getStorageSync('contestSignupRecord')
  syncPrepChecklist([])
  if (record) {
    signupRecord.value = record
    registrationStatus.value = '待赛'
    syncStatus.value = record.syncStatus || '已保存'
    currentStep.value = 3
    verifyState.value = record.verifyRecord?.status === 'success' ? 'success' : verifyState.value
    if (record.verifyRecord) Object.assign(verifyRecord, record.verifyRecord)
    form.realName = record.realName || ''
    form.phone = record.phone || ''
    form.region = record.region || ''
    form.organization = record.organization || ''
    form.declaration = record.declaration || ''
    syncPrepChecklist(['verify'])
  }
  // 查询后端实名认证状态
  try {
    const status = await getIdentityVerifyStatus()
    if (status && status.status === 'success') {
      verifyState.value = 'success'
      verifyRecord.status = 'success'
      verifyRecord.verifyNo = status.id ? `VR${status.id}` : verifyRecord.verifyNo
      verifyRecord.verifiedAt = status.verifiedAt || new Date().toLocaleString()
      form.realName = status.realName || form.realName
      form.phone = status.phone || form.phone
    }
  } catch (e) {
    // 忽略查询失败，保持本地状态
  }
})
</script>

<style lang="scss" scoped>
.signup-page { min-height: 100vh; padding: 24rpx 24rpx 170rpx; background: #f4eadb; box-sizing: border-box; color: #3d2817; }
.hero-card,.card,.step-card { border-radius: 30rpx; box-shadow: 0 14rpx 38rpx rgba(91,46,14,.12); }
.hero-card { padding: 40rpx 32rpx; background: linear-gradient(135deg,#8e3f2b,#c56a35); }
.hero-kicker,.hero-title,.hero-desc,.card-title,.label,.notice-text,.verify-title,.verify-desc,.fee-label,.fee-value,.success-kicker,.success-title,.success-item text,.prep-mini-row view text,.verify-mini-row view text { display: block; }
.hero-kicker { color: rgba(255,255,255,.76); font-size: 24rpx; }
.hero-title { margin-top: 14rpx; color: #fff8e8; font-size: 48rpx; font-weight: 900; }
.hero-desc { margin-top: 16rpx; color: rgba(255,255,255,.9); font-size: 26rpx; line-height: 1.7; }
.fee-panel,.step-card,.verify-box,.notice-item { display: flex; align-items: center; }
.fee-panel { justify-content: space-between; gap: 14rpx; margin-top: 28rpx; }
.fee-panel > view { flex: 1; padding: 20rpx 8rpx; border-radius: 24rpx; background: rgba(255,255,255,.16); text-align: center; }
.fee-label { color: rgba(255,255,255,.7); font-size: 21rpx; }
.fee-value { margin-top: 6rpx; color: #fff8e8; font-size: 34rpx; font-weight: 900; }
.step-card { gap: 12rpx; margin-top: 22rpx; padding: 18rpx; background: rgba(255,255,255,.9); }
.step-item { flex: 1; padding: 18rpx 8rpx; border-radius: 22rpx; background: #ede2d4; text-align: center; }
.step-item.active,.step-item.done { background: #f2dfd2; color: #a24b2d; }
.step-no { display: block; font-size: 28rpx; font-weight: 900; }
.step-name { display: block; margin-top: 6rpx; font-size: 22rpx; }
.success-card { margin-top: 24rpx; padding: 30rpx; border-radius: 30rpx; background: #3f4e5d; box-shadow: 0 14rpx 38rpx rgba(91,46,14,.12); }
.success-head,.success-grid,.prep-mini-row,.success-actions,.verify-mini-row { display: flex; align-items: center; justify-content: space-between; }
.success-kicker { color: rgba(255,248,232,.72); font-size: 23rpx; }
.success-title { margin-top: 8rpx; color: #fff8e8; font-size: 34rpx; font-weight: 900; }
.success-pill { padding: 10rpx 16rpx; border-radius: 999rpx; background: #e7efe5; color: #5f755f; font-size: 22rpx; font-weight: 900; }
.success-grid { gap: 12rpx; margin-top: 22rpx; }
.success-item { flex: 1; padding: 18rpx 8rpx; border-radius: 22rpx; background: rgba(255,255,255,.12); text-align: center; }
.success-item text:first-child { color: #fff8e8; font-size: 26rpx; font-weight: 900; }
.success-item text:last-child { margin-top: 6rpx; color: rgba(255,248,232,.68); font-size: 21rpx; }
.prep-mini { margin-top: 20rpx; }
.prep-mini-row { gap: 14rpx; padding: 16rpx 0; border-top: 1rpx solid rgba(255,255,255,.12); }
.prep-mini-row > text { width: 40rpx; height: 40rpx; border-radius: 14rpx; background: rgba(255,255,255,.16); color: #fff8e8; text-align: center; line-height: 40rpx; font-size: 24rpx; font-weight: 900; }
.prep-mini-row > text.done { background: #6b8f71; }
.prep-mini-row view { flex: 1; }
.prep-mini-row view text:first-child { color: #fff8e8; font-size: 25rpx; font-weight: 900; }
.prep-mini-row view text:last-child { margin-top: 5rpx; color: rgba(255,248,232,.68); font-size: 22rpx; }
.success-actions { gap: 14rpx; margin-top: 20rpx; }
.ghost-action,.primary-action { flex: 1; height: 74rpx; border-radius: 22rpx; text-align: center; line-height: 74rpx; font-size: 25rpx; font-weight: 900; }
.ghost-action { background: rgba(255,255,255,.16); color: #fff8e8; }
.primary-action { background: #fff8e8; color: #3f4e5d; }
.card { margin-top: 24rpx; padding: 28rpx; background: rgba(255,255,255,.92); }
.card-title { margin-bottom: 22rpx; color: #3d2817; font-size: 32rpx; font-weight: 900; }
.form-row { margin-bottom: 22rpx; }
.label { margin-bottom: 12rpx; color: #6f5a45; font-size: 26rpx; }
.input,.textarea { width: 100%; box-sizing: border-box; border-radius: 20rpx; background: #f2dfd2; color: #3d2817; font-size: 28rpx; }
.input { height: 88rpx; padding: 0 24rpx; }
.textarea { min-height: 150rpx; padding: 22rpx 24rpx; }
.verify-box { justify-content: space-between; gap: 20rpx; padding: 22rpx; border-radius: 24rpx; background: #ede2d4; }
.verify-box.success { background: #e7efe5; }
.verify-title { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.verify-desc { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.verify-btn { flex-shrink: 0; padding: 14rpx 18rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 24rpx; font-weight: 900; }
.notice-card { padding-bottom: 18rpx; }
.notice-item { gap: 12rpx; margin-bottom: 16rpx; }
.notice-dot { width: 14rpx; height: 14rpx; border-radius: 50%; background: #c56a35; }
.notice-text { flex: 1; color: #6f5a45; font-size: 25rpx; line-height: 1.55; }
.verify-mini { margin-top: 18rpx; }
.verify-mini-row { gap: 14rpx; padding: 16rpx 0; border-top: 1rpx solid rgba(255,255,255,.12); }
.verify-mini-icon { width: 44rpx; height: 44rpx; border-radius: 14rpx; background: rgba(255,255,255,.16); text-align: center; line-height: 44rpx; font-size: 24rpx; }
.verify-mini-row view { flex: 1; }
.verify-mini-row view text:first-child { color: #fff8e8; font-size: 25rpx; font-weight: 900; }
.verify-mini-row view text:last-child { margin-top: 4rpx; color: rgba(255,248,232,.68); font-size: 21rpx; }
.verify-mini-badge { flex-shrink: 0; padding: 8rpx 14rpx; border-radius: 999rpx; background: rgba(255,255,255,.16); color: rgba(255,248,232,.72); font-size: 20rpx; font-weight: 900; }
.verify-mini-badge.done { background: #6b8f71; color: #fff8e8; }
.bottom-bar { position: fixed; left: 24rpx; right: 24rpx; bottom: 34rpx; z-index: 20; }
.submit-btn { height: 92rpx; border-radius: 28rpx; background: #8e3f2b; color: #fff8e8; font-size: 31rpx; font-weight: 900; line-height: 92rpx; }
.submit-btn.ready { background: #3f4e5d; }
</style>
