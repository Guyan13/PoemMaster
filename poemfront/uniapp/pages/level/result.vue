<template>
  <scroll-view scroll-y class="result-page">
    <view class="hero" :class="{ passed: latest.passed }">
      <text class="hero-icon">{{ latest.passed ? '奖' : '练' }}</text>
      <text class="hero-title">{{ latest.passed ? '过级成功' : '继续复习' }}</text>
      <text class="hero-desc">{{ moduleName }} · {{ latest.score }}/100 · 通过线 {{ latest.passScore }}</text>
    </view>

    <view class="stat-grid">
      <view v-for="item in resultStats" :key="item.label" class="stat-card">
        <text>{{ item.value }}</text>
        <text>{{ item.label }}</text>
      </view>
    </view>

    <view class="card reward-card">
      <view class="section-head">
        <text class="section-title">奖励与权益</text>
        <text class="claim-chip" :class="{ claimed: rewardClaimed }">{{ rewardClaimed ? '已领取' : '待领取' }}</text>
      </view>
      <view v-for="item in rewards" :key="item.title" class="reward-row">
        <text>{{ item.icon }}</text>
        <view>
          <text>{{ item.title }}</text>
          <text>{{ item.desc }}</text>
        </view>
      </view>
      <view class="claim-btn" :class="{ disabled: rewardClaimed || !latest.passed }" @tap="claimReward">
        {{ latest.passed ? (rewardClaimed ? '证书与奖励已领取' : '领取证书与奖励') : '通过后解锁证书' }}
      </view>
    </view>

    <view class="card">
      <text class="section-title">题型复盘</text>
      <view v-for="item in breakdown" :key="item.type" class="break-row">
        <view>
          <text>{{ item.type }}</text>
          <text>{{ item.correct }}/{{ item.total }}</text>
        </view>
        <view class="bar"><view :style="{ width: `${item.percent}%` }"></view></view>
      </view>
      <view v-if="breakdown.length === 0" class="empty">暂无题型数据，完成考试后自动生成复盘。</view>
    </view>

    <view class="card">
      <view class="section-head">
        <text class="section-title">错题与易错点</text>
        <text class="claim-chip">{{ wrongRecords.length }} 题</text>
      </view>
      <view v-if="wrongRecords.length === 0" class="empty">本次没有错题，已记录为稳定掌握篇目。</view>
      <view v-for="item in wrongRecords" :key="item.id" class="wrong-item">
        <text class="wrong-title">{{ item.source || moduleName }} · {{ typeName(item.type) }}</text>
        <text class="wrong-question">{{ item.question || item.content }}</text>
        <text class="wrong-answer">你的答案：{{ item.userAnswer || '未作答' }}</text>
        <text class="right-answer">正确答案：{{ item.correctAnswer }}</text>
        <text class="wrong-explain">解析：{{ item.interpretation || item.explanation || '建议回到复习清单重新练习。' }}</text>
      </view>
    </view>

    <view class="card review-card">
      <text class="section-title">下一步建议</text>
      <text class="review-desc">{{ nextAdvice }}</text>
      <view class="review-meta">
        <text>复习队列：{{ reviewQueue.length }}</text>
        <text>历史记录：{{ historyCount }}</text>
      </view>
    </view>

    <view class="actions">
      <view class="ghost-btn" @tap="generateReview">生成复习清单</view>
      <view class="ghost-btn" @tap="goHistory">查看历史</view>
      <view class="primary-btn" @tap="goNext">{{ latest.passed ? '挑战下一关' : '再试一次' }}</view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { addUserPoints, getUserArrayStorage, getUserStorage, setUserStorage } from '../../utils/user-storage'
import { getExamResult } from '../../services/level'

const latest = ref(getUserStorage('levelExamLatest', null) || {})
const rewardClaimed = ref(false)
const reviewQueue = ref([])
const historyCount = ref(0)

const syncResultFromBackend = async () => {
  const examId = latest.value.examId || latest.value.id
  if (!examId) return
  try {
    const data = await getExamResult(examId)
    if (data) {
      latest.value = { ...latest.value, ...data }
      setUserStorage('levelExamLatest', latest.value)
    }
  } catch (e) {}
}

const moduleName = computed(() => ({
  poetry: '闲来寻诗韵（诗词版）',
  prose: '漫步拾文趣（诗文版）',
  overseas: '诗词传海外（留学生版）'
}[latest.value.mode] || '诗词过级'))

const wrongRecords = computed(() => safeRecords.value.filter(item => !item.correct))
const safeRecords = computed(() => Array.isArray(latest.value.records) ? latest.value.records : [])
const accuracy = computed(() => safeRecords.value.length ? Math.round(((safeRecords.value.length - wrongRecords.value.length) / safeRecords.value.length) * 100) : 0)
const resultStats = computed(() => [
  { label: '总分', value: latest.value.score || 0 },
  { label: '正确率', value: `${accuracy.value}%` },
  { label: '错题数', value: wrongRecords.value.length },
  { label: '积分', value: `+${latest.value.reward || 0}` }
])
const rewards = computed(() => [
  { icon: '分', title: '积分奖励', desc: `本次可获得 ${latest.value.reward || 0} 积分，用于商城兑换。` },
  { icon: '证', title: '过级证书', desc: latest.value.passed ? `${moduleName.value}电子证书可保存到本地。` : '达到通过线后解锁电子证书。' },
  { icon: '训', title: '专项训练权限', desc: '根据错题类型解锁对应复习清单和再练入口。' }
])
const breakdown = computed(() => {
  const map = {}
  safeRecords.value.forEach(item => {
    const key = typeName(item.type)
    if (!map[key]) map[key] = { type: key, total: 0, correct: 0 }
    map[key].total += 1
    if (item.correct) map[key].correct += 1
  })
  return Object.values(map).map(item => ({ ...item, percent: Math.round((item.correct / item.total) * 100) }))
})
const nextAdvice = computed(() => {
  if (!latest.value.passed) return `还差 ${Math.max(0, Number(latest.value.passScore || 80) - Number(latest.value.score || 0))} 分通过，建议先生成复习清单再重考。`
  if (wrongRecords.value.length) return `已通过，但仍有 ${wrongRecords.value.length} 道错题，建议复盘后挑战下一关。`
  return '本级掌握稳定，可以直接挑战下一关或查看历史证书。'
})

const typeName = (type) => ({ choice: '选择', fill: '填空', judge: '判断', match: '连线', select12: '12字选填', image: '图片匹配', translation: '中英译文', pinyin: '拼音补全' }[type] || '题目')

const normalizeLatest = () => {
  if (!latest.value || !latest.value.id) return
  latest.value = {
    ...latest.value,
    id: latest.value.id || `${latest.value.mode || 'level'}-${latest.value.createdAt || Date.now()}`,
    createdAt: latest.value.createdAt || Date.now(),
    records: safeRecords.value
  }
}

const persistHistory = () => {
  const list = getUserArrayStorage('levelExamHistory')
  const exists = list.some(item => item.id === latest.value.id)
  const next = exists ? list : [latest.value, ...list].slice(0, 20)
  setUserStorage('levelExamHistory', next)
  historyCount.value = next.length
}

const loadLocalState = () => {
  const rewardsLog = getUserArrayStorage('levelRewardLogs')
  reviewQueue.value = getUserArrayStorage('levelReviewQueue')
  rewardClaimed.value = Array.isArray(rewardsLog) && rewardsLog.some(item => item.id === latest.value.id)
}

const generateReview = () => {
  const items = wrongRecords.value.length ? wrongRecords.value.map(item => ({ ...item, mode: latest.value.mode, moduleName: moduleName.value, resultId: latest.value.id })) : [{ id: `${latest.value.id}-stable`, mode: latest.value.mode, moduleName: moduleName.value, question: '本次无错题，建议复习本级核心篇目。', correctAnswer: '保持复习节奏', correct: false }]
  reviewQueue.value = [...items, ...reviewQueue.value].slice(0, 30)
  setUserStorage('levelReviewQueue', reviewQueue.value)
  uni.showToast({ title: '已生成复习清单', icon: 'success' })
  setTimeout(goReview, 500)
}

const claimReward = () => {
  if (!latest.value.passed || rewardClaimed.value) return
  const logs = getUserArrayStorage('levelRewardLogs')
  const certList = getUserArrayStorage('levelCertificates')
  const reward = Number(latest.value.reward || 0)
  logs.unshift({ id: latest.value.id, mode: latest.value.mode, reward: latest.value.reward || 0, claimedAt: Date.now() })
  certList.unshift({ id: latest.value.id, title: `${moduleName.value}过级证书`, score: latest.value.score, createdAt: Date.now() })
  setUserStorage('levelRewardLogs', logs.slice(0, 30))
  setUserStorage('levelCertificates', certList.slice(0, 20))
  addUserPoints(reward, { id: `level-reward-${latest.value.id}`, title: `${moduleName.value}过级奖励`, type: 'earn' })
  rewardClaimed.value = true
  uni.showToast({ title: '证书与奖励已领取', icon: 'success' })
}

const goReview = () => uni.navigateTo({ url: `/pages/level/review?mode=${latest.value.mode}&study=1` })
const goHistory = () => uni.navigateTo({ url: '/pages/level/history' })
const goNext = () => uni.navigateTo({ url: `/pages/level/exam?mode=${latest.value.mode}` })

onMounted(() => {
  if (!latest.value || (!latest.value.id && !latest.value.score)) {
    latest.value = { score: 0, passed: false, mode: 'poetry', passScore: 80, records: [] }
  }
  normalizeLatest()
  persistHistory()
  loadLocalState()
  syncResultFromBackend()
})
</script>

<style lang="scss" scoped>
.result-page { min-height: 100vh; background: #f5f0e8; padding: 28rpx 28rpx 150rpx; box-sizing: border-box; color: #4a3b32; }
.hero,.card,.stat-card { border-radius: 34rpx; box-shadow: 0 16rpx 42rpx rgba(74,59,50,.06); }
.hero { padding: 44rpx 28rpx; background: #627487; text-align: center; }
.hero.passed { background: #c84a31; }
.hero-icon,.hero-title,.hero-desc,.stat-card text,.section-title,.wrong-title,.wrong-question,.wrong-answer,.right-answer,.wrong-explain,.reward-row text,.review-desc,.review-meta text { display: block; }
.hero-icon { width: 96rpx; height: 96rpx; margin: 0 auto; border-radius: 30rpx; background: rgba(255,255,255,.18); color: #f5ede0; text-align: center; line-height: 96rpx; font-size: 42rpx; font-weight: 900; }
.hero-title { margin-top: 14rpx; color: #f5ede0; font-size: 44rpx; font-weight: 900; }
.hero-desc { margin-top: 10rpx; color: rgba(255,255,255,.82); font-size: 26rpx; }
.stat-grid { display: grid; grid-template-columns: repeat(4,1fr); gap: 12rpx; margin-top: 22rpx; }
.stat-card { padding: 22rpx 6rpx; background: rgba(255,255,255,.94); text-align: center; }
.stat-card text:first-child { color: #c84a31; font-size: 32rpx; font-weight: 900; }
.stat-card text:last-child { margin-top: 6rpx; color: #7a6e64; font-size: 21rpx; }
.card { margin-top: 22rpx; padding: 28rpx; background: rgba(255,255,255,.94); }
.section-head { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.section-title { color: #4a3b32; font-size: 32rpx; font-weight: 900; }
.claim-chip { padding: 9rpx 16rpx; border-radius: 999rpx; background: #ede8e0; color: #7a6e64; font-size: 22rpx; font-weight: 900; }
.claim-chip.claimed { background: #e7efe5; color: #6b8f71; }
.reward-row { display: flex; align-items: flex-start; padding: 18rpx 0; border-top: 2rpx solid #ede8e0; }
.reward-row:first-of-type { margin-top: 16rpx; }
.reward-row>text { width: 58rpx; height: 58rpx; border-radius: 18rpx; background: #efe1c3; color: #c84a31; text-align: center; line-height: 58rpx; font-size: 26rpx; font-weight: 900; }
.reward-row view { flex: 1; }
.reward-row view text:first-child { color: #4a3b32; font-size: 27rpx; font-weight: 900; }
.reward-row view text:last-child { margin-top: 6rpx; color: #7a6e64; font-size: 24rpx; line-height: 1.5; }
.claim-btn { margin-top: 18rpx; height: 78rpx; border-radius: 24rpx; background: #c84a31; color: #f5ede0; text-align: center; line-height: 78rpx; font-size: 27rpx; font-weight: 900; }
.claim-btn.disabled { opacity: .55; }
.break-row { margin-top: 18rpx; }
.break-row view:first-child { display: flex; justify-content: space-between; color: #4a3b32; font-size: 25rpx; }
.bar { height: 14rpx; margin-top: 10rpx; border-radius: 999rpx; background: #e0d8cd; overflow: hidden; }
.bar view { height: 100%; background: #c84a31; }
.empty { margin-top: 18rpx; color: #6b8f71; font-size: 26rpx; }
.wrong-item { padding: 20rpx 0; border-top: 2rpx solid #ede8e0; }
.wrong-title { color: #c84a31; font-size: 27rpx; font-weight: 900; }
.wrong-question,.wrong-answer,.right-answer,.wrong-explain { margin-top: 8rpx; color: #7a6e64; font-size: 24rpx; line-height: 1.55; }
.right-answer { color: #6b8f71; }
.review-desc { margin-top: 14rpx; color: #6f5a45; font-size: 25rpx; line-height: 1.6; }
.review-meta { display: flex; gap: 12rpx; margin-top: 18rpx; }
.review-meta text { flex: 1; padding: 14rpx; border-radius: 18rpx; background: #ede8e0; color: #7a6e64; text-align: center; font-size: 22rpx; }
.actions { position: fixed; left: 28rpx; right: 28rpx; bottom: 30rpx; display: flex; gap: 12rpx; }
.ghost-btn,.primary-btn { flex: 1; height: 82rpx; border-radius: 24rpx; text-align: center; line-height: 82rpx; font-size: 25rpx; font-weight: 900; box-shadow: 0 10rpx 28rpx rgba(74,59,50,.1); }
.ghost-btn { background: #fff; color: #4a3b32; }
.primary-btn { background: #c84a31; color: #f5ede0; }
</style>
