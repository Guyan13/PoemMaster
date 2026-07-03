<template>
  <scroll-view scroll-y class="preliminary-page">
    <view class="hero-card">
      <text class="hero-kicker">正式海选 · 成绩计入半决名单</text>
      <text class="hero-title">线上正式海选</text>
      <text class="hero-desc">本页提交会写入正式海选成绩，系统按正确率优先、答题用时次之排序，区域前 10% 自动进入半决赛候选与入选名单。</text>
    </view>

    <view v-if="!isRegistered" class="card warning-card">
      <text class="card-title">请先完成报名</text>
      <text class="card-desc">正式海选只对已报名选手开放。报名后会生成待赛状态，再进入正式海选答题。</text>
      <view class="primary-btn" @click="goSignup">去报名参赛</view>
    </view>

    <view v-else-if="!started && !finished" class="card intro-card">
      <view class="card-head">
        <view>
          <text class="card-title">海选规则确认</text>
          <text class="card-desc">答题提交后立即计入正式成绩，不再作为模拟训练记录。</text>
        </view>
        <text class="status-pill">已报名</text>
      </view>
      <view class="rule-grid">
        <view v-for="item in rules" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view class="notice-box">只有正式海选成绩会影响半决赛入选名单；模拟训练结果不会替代正式成绩。</view>
      <view class="primary-btn" :class="{ disabled: loading }" @click="startExam">{{ loading ? '加载题库中...' : '开始正式海选' }}</view>
    </view>

    <view v-else-if="started && currentQuestion" class="card question-card">
      <view class="question-top">
        <view>
          <text class="card-title">第 {{ currentIndex + 1 }} / {{ questions.length }} 题</text>
          <text class="card-desc">正式用时 {{ elapsedText }} · 本题限时 {{ currentQuestion.timeLimitSeconds || 30 }} 秒</text>
        </view>
        <text class="status-pill">{{ currentQuestion.typeName }}</text>
      </view>
      <text class="question-content">{{ currentQuestion.content }}</text>
      <view v-if="currentQuestion.options.length" class="option-list">
        <view
          v-for="option in currentQuestion.options"
          :key="option"
          class="option-item"
          :class="{ active: selectedAnswer === option, disabled: submitting }"
          @click="selectOption(option)"
        >{{ option }}</view>
      </view>
      <view v-else class="fill-box">
        <input v-model="selectedAnswer" :disabled="submitting" class="fill-input" placeholder="请输入正式答案" />
      </view>
      <view class="submit-row">
        <view class="ghost-btn" @click="goRanking">查看榜单</view>
        <view class="primary-btn" :class="{ disabled: submitting }" @click="submitAnswer">{{ submitting ? '提交中...' : isLastQuestion ? '提交并查看结果' : '提交本题' }}</view>
      </view>
    </view>

    <view v-else-if="finished" class="card result-card">
      <text class="result-kicker">正式海选已提交</text>
      <text class="result-status">{{ officialResult?.semifinalStatus || '榜单计算中' }}</text>
      <view class="result-grid">
        <view v-for="item in resultMetrics" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view class="notice-box">{{ resultAdvice }}</view>
      <view class="submit-row">
        <view class="ghost-btn" @click="goRanking">查看完整榜单</view>
        <view class="primary-btn" @click="goPractice">继续赛前练习</view>
      </view>
    </view>

    <view v-if="errorText" class="card error-card" @click="loadQuestions">
      <text>{{ errorText }}</text>
      <text>点击重试</text>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onUnmounted, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { DEFAULT_CONTEST_ID, getContestQuestions, getContestRanking, submitContestAnswer } from '../../services/contest'

const contestId = ref(DEFAULT_CONTEST_ID)
const isRegistered = ref(false)
const loading = ref(false)
const submitting = ref(false)
const started = ref(false)
const finished = ref(false)
const questions = ref([])
const currentIndex = ref(0)
const selectedAnswer = ref('')
const records = ref([])
const officialResult = ref(null)
const errorText = ref('')
const elapsedSeconds = ref(0)
const questionStartedAt = ref(0)
let timer = null

const rules = [
  { value: '正确率优先', label: '排序规则' },
  { value: '用时次之', label: '同正确率' },
  { value: '区域前10%', label: '半决候选' }
]

const currentQuestion = computed(() => questions.value[currentIndex.value])
const isLastQuestion = computed(() => currentIndex.value >= questions.value.length - 1)
const correctCount = computed(() => records.value.filter(item => item.isCorrect).length)
const accuracy = computed(() => records.value.length ? Math.round((correctCount.value / questions.value.length) * 100) : 0)
const elapsedText = computed(() => formatSeconds(elapsedSeconds.value))
const resultMetrics = computed(() => [
  { label: '正确率', value: `${officialResult.value?.accuracy ?? accuracy.value}%` },
  { label: '区域名次', value: officialResult.value?.regionRank ? `${officialResult.value.regionRank}/${officialResult.value.regionSize}` : '--' },
  { label: '入选线', value: officialResult.value?.semifinalCutoffRank ? `前${officialResult.value.semifinalCutoffRank}` : '--' },
  { label: '正式用时', value: elapsedText.value }
])
const resultAdvice = computed(() => {
  if (officialResult.value?.semifinalSelected) return '已自动进入半决赛入选名单，后续可在榜单页查看完整排名与状态。'
  if (officialResult.value?.semifinalCandidate) return '已达到区域前 10% 候选线，等待资格复核完成后确认最终名单。'
  return '本次暂未进入半决候选名单，可继续练习并等待下一场海选机会。'
})

const normalizeQuestions = (list = []) => list.map((item, index) => ({
  questionId: item.questionId || item.id || index + 1,
  questionType: item.questionType || item.type || 'choice',
  typeName: getTypeName(item.questionType || item.type),
  content: item.content,
  options: Array.isArray(item.options) ? item.options : [],
  score: Number(item.score || 10),
  timeLimitSeconds: Number(item.timeLimitSeconds || 30)
}))

const getTypeName = (type) => {
  if (type === 'fill_blank') return '填空题'
  if (type === 'judge') return '判断题'
  return '单选题'
}

const loadQuestions = async () => {
  loading.value = true
  errorText.value = ''
  try {
    const data = await getContestQuestions(contestId.value, { mode: 'preliminary' })
    const list = Array.isArray(data) ? data : data?.questions
    questions.value = normalizeQuestions(list || data || [])
    if (!questions.value.length) errorText.value = '正式海选题库暂不可用'
  } catch (e) {
    errorText.value = '正式海选题库读取失败'
  } finally {
    loading.value = false
  }
}

const startExam = async () => {
  if (loading.value) return
  if (!questions.value.length) await loadQuestions()
  if (!questions.value.length) return
  started.value = true
  finished.value = false
  currentIndex.value = 0
  records.value = []
  selectedAnswer.value = ''
  officialResult.value = null
  elapsedSeconds.value = 0
  startTimer()
  markQuestionStart()
}

const startTimer = () => {
  if (timer) clearInterval(timer)
  timer = setInterval(() => {
    elapsedSeconds.value += 1
  }, 1000)
}

const markQuestionStart = () => {
  questionStartedAt.value = Date.now()
}

const selectOption = (option) => {
  if (submitting.value) return
  selectedAnswer.value = option
}

const submitAnswer = async () => {
  const answer = selectedAnswer.value.trim()
  if (!answer) {
    uni.showToast({ title: '请先作答', icon: 'none' })
    return
  }
  if (submitting.value) return
  submitting.value = true
  const question = currentQuestion.value
  const timeUsedMs = Math.max(1000, Date.now() - questionStartedAt.value)
  try {
    const result = await submitContestAnswer(contestId.value, question.questionId, answer, { timeUsedMs, mode: 'preliminary' })
    records.value.push({ questionId: question.questionId, answer, timeUsedMs, isCorrect: !!result?.isCorrect, score: Number(result?.score || 0) })
    if (isLastQuestion.value) {
      await finishExam()
    } else {
      currentIndex.value += 1
      selectedAnswer.value = ''
      markQuestionStart()
    }
  } catch (e) {
    uni.showToast({ title: '正式答案提交失败', icon: 'none' })
  } finally {
    submitting.value = false
  }
}

const finishExam = async () => {
  if (timer) clearInterval(timer)
  started.value = false
  finished.value = true
  const result = {
    contestId: contestId.value,
    total: questions.value.length,
    correctCount: correctCount.value,
    accuracy: accuracy.value,
    elapsedSeconds: elapsedSeconds.value,
    createdAt: Date.now()
  }
  uni.setStorageSync('contestPreliminaryResult', result)
  try {
    const ranking = await getContestRanking(contestId.value)
    officialResult.value = ranking?.mySemifinal || null
  } catch (e) {
    officialResult.value = null
  }
}

const formatSeconds = (value) => {
  const minutes = String(Math.floor(value / 60)).padStart(2, '0')
  const seconds = String(value % 60).padStart(2, '0')
  return `${minutes}:${seconds}`
}

const goSignup = () => {
  uni.navigateTo({ url: `/pages/contest/signup?contestId=${contestId.value}` })
}

const goPractice = () => {
  uni.navigateTo({ url: `/pages/contest/practice?contestId=${contestId.value}` })
}

const goRanking = () => {
  uni.navigateTo({ url: `/pages/contest/ranking?contestId=${contestId.value}` })
}

onLoad((query = {}) => {
  contestId.value = Number(query.contestId || DEFAULT_CONTEST_ID)
  isRegistered.value = uni.getStorageSync('contestRegistrationStatus') === 'waiting' || !!uni.getStorageSync('contestSignupRecord')
  if (isRegistered.value) loadQuestions()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.preliminary-page { min-height: 100vh; box-sizing: border-box; padding: 28rpx 28rpx 48rpx; background: #efe1cd; color: #382719; }
.hero-card,.card { border-radius: 34rpx; box-shadow: 0 18rpx 48rpx rgba(70, 42, 18, .12); }
.hero-card { position: relative; padding: 42rpx 34rpx; background: linear-gradient(135deg, #314c5a 0%, #8d4b32 58%, #d5a45d 100%); overflow: hidden; }
.hero-card::after { content: ''; position: absolute; right: -90rpx; bottom: -130rpx; width: 350rpx; height: 350rpx; border-radius: 50%; background: rgba(255, 255, 255, .14); }
.hero-kicker,.hero-title,.hero-desc,.card-title,.card-desc,.rule-grid text,.question-content,.result-kicker,.result-status,.result-grid text,.error-card text { display: block; }
.hero-kicker { color: rgba(255, 248, 232, .72); font-size: 24rpx; font-weight: 800; }
.hero-title { position: relative; z-index: 1; margin-top: 12rpx; color: #fff8e8; font-size: 52rpx; font-weight: 900; }
.hero-desc { position: relative; z-index: 1; margin-top: 16rpx; color: rgba(255, 248, 232, .9); font-size: 26rpx; line-height: 1.65; }
.card { margin-top: 24rpx; padding: 30rpx; background: rgba(255, 250, 240, .94); }
.card-head,.question-top,.submit-row { display: flex; align-items: flex-start; justify-content: space-between; gap: 18rpx; }
.card-title { color: #382719; font-size: 33rpx; font-weight: 900; }
.card-desc { margin-top: 8rpx; color: #786755; font-size: 24rpx; line-height: 1.55; }
.status-pill { flex-shrink: 0; padding: 10rpx 16rpx; border-radius: 999rpx; background: #314c5a; color: #fff8e8; font-size: 22rpx; font-weight: 900; }
.rule-grid,.result-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14rpx; margin-top: 26rpx; }
.rule-grid view,.result-grid view { padding: 20rpx 10rpx; border-radius: 22rpx; background: #f0e4d4; text-align: center; }
.rule-grid text:first-child,.result-grid text:first-child { color: #8d4b32; font-size: 28rpx; font-weight: 900; }
.rule-grid text:last-child,.result-grid text:last-child { margin-top: 7rpx; color: #786755; font-size: 21rpx; }
.notice-box { margin-top: 22rpx; padding: 20rpx 22rpx; border-radius: 24rpx; background: #e7efe5; color: #526852; font-size: 24rpx; line-height: 1.55; }
.warning-card .notice-box,.error-card { background: #f2dfd2; color: #9a4328; }
.primary-btn,.ghost-btn { flex: 1; height: 82rpx; margin-top: 26rpx; border-radius: 24rpx; text-align: center; line-height: 82rpx; font-size: 28rpx; font-weight: 900; }
.primary-btn { background: #8d4b32; color: #fff8e8; }
.primary-btn.disabled { opacity: .55; }
.ghost-btn { background: #314c5a; color: #fff8e8; }
.question-content { margin-top: 28rpx; color: #2f241a; font-size: 36rpx; font-weight: 900; line-height: 1.55; }
.option-list { margin-top: 26rpx; }
.option-item { margin-top: 14rpx; padding: 24rpx; border-radius: 24rpx; background: #f3eadf; color: #382719; font-size: 28rpx; font-weight: 800; }
.option-item.active { background: #314c5a; color: #fff8e8; }
.option-item.disabled { opacity: .72; }
.fill-box { margin-top: 26rpx; }
.fill-input { height: 92rpx; padding: 0 24rpx; border-radius: 24rpx; background: #f3eadf; color: #382719; font-size: 28rpx; }
.result-card { text-align: center; }
.result-kicker { color: #8d4b32; font-size: 26rpx; font-weight: 900; }
.result-status { margin-top: 12rpx; color: #314c5a; font-size: 48rpx; font-weight: 900; }
.submit-row .primary-btn,.submit-row .ghost-btn { margin-top: 28rpx; }
.error-card { text-align: center; }
.error-card text:first-child { font-size: 26rpx; font-weight: 900; }
.error-card text:last-child { margin-top: 8rpx; font-size: 22rpx; opacity: .72; }
@media (max-width: 360px) {
  .rule-grid,.result-grid { grid-template-columns: repeat(2, 1fr); }
}
</style>
