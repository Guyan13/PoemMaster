<template>
  <view class="practice-page">
    <scroll-view scroll-y class="practice-scroll">
      <view class="hero card">
        <text class="hero-kicker">海选模拟训练区</text>
        <text class="hero-title">正式赛制预演</text>
        <text class="hero-desc">选择全真或专项训练，直接进入答题闭环，系统按正确率、得分和用时生成赛前能力评估。</text>
      </view>

      <view v-if="mode === 'select'" class="mode-select">
        <view class="card sync-card">
          <view class="card-head">
            <view>
              <text class="card-title">题库同步状态</text>
              <text class="card-desc">V2026.05 · 覆盖多选、填空、诗句判断与飞花令关键字</text>
            </view>
            <text class="sync-pill">已更新</text>
          </view>
          <view class="sync-grid">
            <view v-for="item in syncStats" :key="item.label" class="sync-item">
              <text class="sync-value">{{ item.value }}</text>
              <text class="sync-label">{{ item.label }}</text>
            </view>
          </view>
        </view>

        <view class="card ability-card">
          <view class="card-head">
            <view>
              <text class="card-title">赛前能力画像</text>
              <text class="card-desc">根据最近训练结果生成，帮助判断是否适合进入正式海选。</text>
            </view>
            <text class="sync-pill">{{ readinessText }}</text>
          </view>
          <view class="ability-grid">
            <view v-for="item in abilityMetrics" :key="item.label" class="ability-item">
              <text>{{ item.value }}</text>
              <text>{{ item.label }}</text>
            </view>
          </view>
          <view class="weak-row">
            <text>复盘重点</text>
            <text>{{ weakPoint }}</text>
          </view>
        </view>

        <view class="card history-card">
          <view class="card-head">
            <view>
              <text class="card-title">训练历史</text>
              <text class="card-desc">最近 6 次训练会保存在本地，可作为赛前复盘依据。</text>
            </view>
            <view class="review-btn" @click="openWrongReview">错题复盘</view>
          </view>
          <view v-if="practiceHistory.length === 0" class="empty-history">暂无训练记录，先完成一次全真或专项训练。</view>
          <view v-for="item in practiceHistory" :key="item.createdAt" class="history-row">
            <view>
              <text class="history-title">{{ item.title }}</text>
              <text class="history-desc">{{ item.createdText }} · {{ item.correctCount }}/{{ item.total }} 题 · {{ item.elapsedText }}</text>
            </view>
            <view class="history-score">
              <text>{{ item.score }}</text>
              <text>{{ item.accuracy }}%</text>
            </view>
          </view>
        </view>

        <view v-for="block in blocks" :key="block.id" class="card block-card">
          <view class="block-head">
            <view>
              <text class="block-title">{{ block.title }}</text>
              <text class="block-desc">{{ block.desc }}</text>
            </view>
            <view class="block-time">{{ block.time }}</view>
          </view>
          <view class="type-row">
            <text v-for="type in block.types" :key="type" class="type-chip">{{ type }}</text>
          </view>
          <view class="metric-row">
            <view class="metric"><text>{{ block.questions }}</text><text>题量</text></view>
            <view class="metric"><text>{{ block.difficulty }}</text><text>难度</text></view>
            <view class="metric"><text>{{ block.rankWeight }}</text><text>排名权重</text></view>
          </view>
          <view class="action" @click="startTraining(block)">开始训练</view>
        </view>
      </view>

      <view v-else-if="mode === 'training'" class="training-mode">
        <view class="card progress-card">
          <view>
            <text class="card-title">{{ currentBlock.title }}</text>
            <text class="card-desc">第 {{ currentIndex + 1 }} / {{ questions.length }} 题 · 用时 {{ elapsedText }}</text>
          </view>
          <view class="score-box">
            <text>{{ score }}</text>
            <text>得分</text>
          </view>
        </view>

        <view class="card question-card">
          <view class="question-top">
            <text class="question-type">{{ currentQuestion.typeName }}</text>
            <text class="question-score">{{ currentQuestion.score }}分</text>
          </view>
          <text class="question-content">{{ currentQuestion.content }}</text>

          <view v-if="currentQuestion.options && currentQuestion.options.length" class="option-list">
            <view
              v-for="option in currentQuestion.options"
              :key="option"
              class="option-item"
              :class="{ active: selectedAnswer === option, disabled: hasAnswered }"
              @click="selectOption(option)"
            >
              {{ option }}
            </view>
          </view>

          <view v-else class="fill-box">
            <input v-model="selectedAnswer" :disabled="hasAnswered" class="fill-input" placeholder="请输入答案" />
          </view>

          <view v-if="hasAnswered" class="feedback" :class="feedback.isCorrect ? 'right' : 'wrong'">
            <text class="feedback-title">{{ feedback.isCorrect ? '回答正确' : '回答错误' }}</text>
            <text class="feedback-desc">正确答案：{{ feedback.correctAnswer }}</text>
            <text class="feedback-desc">{{ feedback.explanation }}</text>
          </view>

          <view class="question-actions">
            <view class="ghost-btn" @click="finishTraining">结束训练</view>
            <view v-if="!hasAnswered" class="primary-btn" @click="submitAnswer">提交答案</view>
            <view v-else class="primary-btn" @click="nextQuestion">{{ isLastQuestion ? '查看结果' : '下一题' }}</view>
          </view>
        </view>
      </view>

      <view v-else class="result-mode">
        <view class="card result-card">
          <text class="result-kicker">训练完成</text>
          <text class="result-score">{{ score }}</text>
          <text class="result-desc">答对 {{ correctCount }} / {{ questions.length }} 题 · 用时 {{ elapsedText }} · 正确率 {{ accuracy }}%</text>
          <view class="result-grid">
            <view v-for="item in resultMetrics" :key="item.label" class="result-item">
              <text>{{ item.value }}</text>
              <text>{{ item.label }}</text>
            </view>
          </view>
          <view class="result-review">
            <text>能力建议</text>
            <text>{{ resultAdvice }}</text>
          </view>
          <view class="result-actions">
            <view class="ghost-btn" @click="resetTraining">继续训练</view>
            <view class="ghost-btn" @click="openWrongReview">错题复盘</view>
            <view class="primary-btn" @click="goRanking">查看榜单</view>
          </view>
        </view>
      </view>
    </scroll-view>
  </view>
</template>

<script setup>
import { computed, onUnmounted, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { DEFAULT_CONTEST_ID, getContestQuestions, startPractice, submitPracticeAnswer, finishPractice } from '../../services/contest'

const contestId = ref(DEFAULT_CONTEST_ID)
const mode = ref('select')
const currentBlock = ref(null)
const questions = ref([])
const currentIndex = ref(0)
const selectedAnswer = ref('')
const feedback = ref(null)
const score = ref(0)
const correctCount = ref(0)
const elapsedSeconds = ref(0)
const answerRecords = ref([])
const practiceHistory = ref([])
const wrongQueue = ref([])
let timer = null

const syncStats = [
  { value: '--', label: '同步题量' },
  { value: '4', label: '题型分类' },
  { value: '5', label: '难度标注' }
]

const blocks = [
  { id: 'full', title: '海选全真冲刺', time: '20分钟', desc: '模拟正式海选赛，按正确率和做题时间计算训练排名。', questions: 8, difficulty: '综合', rankWeight: '100%', types: ['多选', '填空', '判断', '真题'] },
  { id: 'fill', title: '填字闯关专项', time: '10分钟', desc: '补全名句、关键字辨析、上下句衔接，强化诗词记忆。', questions: 6, difficulty: '入门-困难', rankWeight: '35%', types: ['名句填空', '字词辨析', '真题复现'] },
  { id: 'guess', title: '看图猜诗专项', time: '12分钟', desc: '通过图像线索判断诗句、标题、作者，训练线索提炼能力。', questions: 6, difficulty: '中等', rankWeight: '30%', types: ['诗人线索', '场景匹配', '错题解析'] },
  { id: 'feihua', title: '飞花令专项', time: '8分钟', desc: '围绕高频关键字限时出句，熟悉线上对战节奏。', questions: 6, difficulty: '进阶', rankWeight: '35%', types: ['关键字', '限时', '速度排名'] }
]

const currentQuestion = computed(() => questions.value[currentIndex.value] || {})
const hasAnswered = computed(() => !!feedback.value)
const isLastQuestion = computed(() => currentIndex.value >= questions.value.length - 1)
const accuracy = computed(() => questions.value.length ? Math.round((correctCount.value / questions.value.length) * 100) : 0)
const elapsedText = computed(() => {
  const minutes = String(Math.floor(elapsedSeconds.value / 60)).padStart(2, '0')
  const seconds = String(elapsedSeconds.value % 60).padStart(2, '0')
  return `${minutes}:${seconds}`
})
const resultMetrics = computed(() => [
  { label: '正确率', value: `${accuracy.value}%` },
  { label: '答对题数', value: correctCount.value },
  { label: '训练用时', value: elapsedText.value },
  { label: '错题数', value: Math.max(0, questions.value.length - correctCount.value) }
])
const abilityMetrics = computed(() => {
  const list = practiceHistory.value
  if (!list.length) {
    return [
      { label: '平均正确率', value: '--' },
      { label: '最佳得分', value: '--' },
      { label: '训练次数', value: '0' }
    ]
  }
  const avgAccuracy = Math.round(list.reduce((sum, item) => sum + Number(item.accuracy || 0), 0) / list.length)
  const bestScore = Math.max(...list.map(item => Number(item.score || 0)))
  return [
    { label: '平均正确率', value: `${avgAccuracy}%` },
    { label: '最佳得分', value: bestScore },
    { label: '训练次数', value: list.length }
  ]
})
const readinessText = computed(() => {
  const avg = Number(String(abilityMetrics.value[0]?.value || '0').replace('%', ''))
  if (!practiceHistory.value.length) return '待训练'
  if (avg >= 90) return '可冲榜'
  if (avg >= 75) return '可待赛'
  return '需复盘'
})
const weakPoint = computed(() => {
  if (!wrongQueue.value.length) return '暂无明显短板，建议完成全真冲刺。'
  const countMap = wrongQueue.value.reduce((map, item) => {
    const key = item.typeName || '综合题'
    map[key] = (map[key] || 0) + 1
    return map
  }, {})
  return Object.entries(countMap).sort((a, b) => b[1] - a[1])[0]?.[0] || '综合题'
})
const resultAdvice = computed(() => {
  if (accuracy.value >= 90) return '正确率已达冲榜线，建议查看榜单确认晋级差距。'
  if (accuracy.value >= 75) return `建议复盘 ${weakPoint.value}，再完成一次全真冲刺。`
  return '当前稳定性不足，优先进入错题复盘并选择专项训练。'
})

const normalizeQuestions = (list = []) => list.map((item, index) => ({
  questionId: item.questionId || item.id || index + 1,
  questionType: item.questionType || item.type || 'choice',
  typeName: item.typeName || getTypeName(item.questionType || item.type),
  content: item.content,
  options: Array.isArray(item.options) ? item.options : [],
  answer: item.answer,
  score: Number(item.score || 10),
  explanation: item.explanation || '已记录到本次训练结果。'
}))

const getTypeName = (type) => {
  if (type === 'fill_blank') return '填空题'
  if (type === 'judge') return '判断题'
  if (type === 'feihua') return '飞花令'
  return '单选题'
}

const startTimer = () => {
  if (timer) clearInterval(timer)
  elapsedSeconds.value = 0
  timer = setInterval(() => {
    elapsedSeconds.value += 1
  }, 1000)
}

const practiceId = ref(null)

const startTraining = async (block) => {
  currentBlock.value = block
  currentIndex.value = 0
  selectedAnswer.value = ''
  feedback.value = null
  score.value = 0
  correctCount.value = 0
  answerRecords.value = []
  practiceId.value = null
  try {
    const started = await startPractice(contestId.value, { block: block.id, mode: 'practice' })
    practiceId.value = started?.practiceId || null
    const list = Array.isArray(started?.questions) ? started.questions : []
    questions.value = normalizeQuestions(list.length ? list : [])
  } catch (e) {
    try {
      const data = await getContestQuestions(contestId.value, { block: block.id, mode: 'practice' })
      const list = Array.isArray(data) ? data : data?.questions
      questions.value = normalizeQuestions(list?.length ? list : [])
    } catch (e2) {
      uni.showToast({ title: '获取题目失败，请重试', icon: 'none' })
      resetTraining()
      return
    }
  }
  mode.value = 'training'
  startTimer()
}

const selectOption = (option) => {
  if (hasAnswered.value) return
  selectedAnswer.value = option
}

const submitAnswer = async () => {
  const answer = selectedAnswer.value.trim()
  if (!answer) {
    uni.showToast({ title: '请先作答', icon: 'none' })
    return
  }
  const question = currentQuestion.value
  const isCorrect = answer === question.answer
  const result = { isCorrect, score: isCorrect ? question.score : 0, correctAnswer: question.answer || '练习题答案', explanation: question.explanation }
  feedback.value = {
    isCorrect: !!result?.isCorrect,
    correctAnswer: result?.correctAnswer || question.answer || '以后端判定为准',
    explanation: result?.explanation || question.explanation || '本题已完成判定。'
  }
  answerRecords.value.push({
    id: `${question.questionId}-${Date.now()}`,
    questionId: question.questionId,
    typeName: question.typeName,
    content: question.content,
    userAnswer: answer,
    correctAnswer: feedback.value.correctAnswer,
    explanation: feedback.value.explanation,
    isCorrect: feedback.value.isCorrect,
    blockTitle: currentBlock.value?.title || '模拟训练',
    createdAt: Date.now()
  })
  if (feedback.value.isCorrect) correctCount.value += 1
  score.value += Number(result?.score || 0)
  // 同步到后端
  if (practiceId.value && question.questionId) {
    try {
      await submitPracticeAnswer(practiceId.value, question.questionId, answer)
    } catch (e) { /* ignore */ }
  }
}

const nextQuestion = async () => {
  if (isLastQuestion.value) {
    await finishTraining()
    return
  }
  currentIndex.value += 1
  selectedAnswer.value = ''
  feedback.value = null
}

const finishTraining = async () => {
  if (timer) clearInterval(timer)
  mode.value = 'result'
  const createdAt = Date.now()
  const wrongRecords = answerRecords.value.filter(item => !item.isCorrect)
  let result = {
    blockId: currentBlock.value?.id,
    title: currentBlock.value?.title || '模拟训练',
    score: score.value,
    correctCount: correctCount.value,
    total: questions.value.length,
    accuracy: accuracy.value,
    elapsedSeconds: elapsedSeconds.value,
    elapsedText: elapsedText.value,
    wrongCount: wrongRecords.length,
    createdAt,
    createdText: formatDate(createdAt)
  }
  // 同步到后端
  if (practiceId.value) {
    try {
      const backendResult = await finishPractice(practiceId.value)
      if (backendResult) {
        result.score = backendResult.score ?? result.score
        result.correctCount = backendResult.correctCount ?? result.correctCount
        result.total = backendResult.totalQuestions ?? result.total
      }
    } catch (e) { /* ignore */ }
  }
  practiceHistory.value = [result, ...practiceHistory.value].slice(0, 6)
  wrongQueue.value = [...wrongRecords, ...wrongQueue.value].slice(0, 20)
  uni.setStorageSync('contestPracticeResult', result)
  uni.setStorageSync('contestPracticeHistory', practiceHistory.value)
  uni.setStorageSync('contestWrongReviewQueue', wrongQueue.value)
}

const resetTraining = () => {
  mode.value = 'select'
  currentBlock.value = null
  questions.value = []
  feedback.value = null
  selectedAnswer.value = ''
}

const goRanking = () => {
  uni.navigateTo({ url: `/pages/contest/ranking?contestId=${contestId.value}` })
}

const openWrongReview = () => {
  if (!wrongQueue.value.length) {
    uni.showToast({ title: '暂无错题，先完成一次训练', icon: 'none' })
    return
  }
  uni.showModal({
    title: '错题复盘',
    content: `已沉淀 ${wrongQueue.value.length} 道错题，重点复盘：${weakPoint.value}`,
    confirmText: '知道了',
    showCancel: false
  })
}

const formatDate = (value) => {
  const date = new Date(value)
  return `${date.getMonth() + 1}/${date.getDate()} ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const loadLocalPractice = () => {
  const history = uni.getStorageSync('contestPracticeHistory')
  const queue = uni.getStorageSync('contestWrongReviewQueue')
  practiceHistory.value = Array.isArray(history) ? history : []
  wrongQueue.value = Array.isArray(queue) ? queue : []
}

onLoad((query = {}) => {
  contestId.value = Number(query.contestId || DEFAULT_CONTEST_ID)
  loadLocalPractice()
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.practice-page { min-height: 100vh; background: #f4eadb; color: #3d2817; }
.practice-scroll { height: 100vh; box-sizing: border-box; padding: 24rpx; }
.card { margin-bottom: 22rpx; padding: 28rpx; border-radius: 32rpx; background: rgba(255,255,255,.92); box-shadow: 0 14rpx 38rpx rgba(67,37,13,.1); }
.hero { background: linear-gradient(135deg,#8e3f2b,#c56a35); }
.hero-kicker,.hero-title,.hero-desc,.card-title,.card-desc,.block-title,.block-desc,.sync-value,.sync-label,.metric text,.question-content,.feedback-title,.feedback-desc,.result-kicker,.result-score,.result-desc,.result-item text { display: block; }
.hero-kicker { color: rgba(255,255,255,.75); font-size: 24rpx; }
.hero-title { margin-top: 12rpx; color: #fff8e8; font-size: 46rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.88); font-size: 26rpx; line-height: 1.7; }
.card-head,.block-head,.sync-grid,.metric-row,.progress-card,.question-top,.question-actions,.result-actions,.result-grid,.ability-grid,.weak-row,.history-row { display: flex; align-items: center; justify-content: space-between; }
.card-title { color: #3d2817; font-size: 32rpx; font-weight: 900; }
.card-desc,.block-desc { margin-top: 8rpx; color: #7b6a58; font-size: 25rpx; line-height: 1.6; }
.sync-pill { padding: 10rpx 18rpx; border-radius: 999rpx; background: #e7efe5; color: #5f755f; font-size: 22rpx; font-weight: 900; }
.sync-grid { gap: 14rpx; margin-top: 22rpx; }
.sync-item { flex: 1; padding: 20rpx 8rpx; border-radius: 22rpx; background: #ede2d4; text-align: center; }
.sync-value { color: #c56a35; font-size: 32rpx; font-weight: 900; }
.sync-label { margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; }
.ability-grid { gap: 14rpx; margin-top: 22rpx; }
.ability-item { flex: 1; padding: 20rpx 8rpx; border-radius: 22rpx; background: #f6efe4; text-align: center; }
.ability-item text:first-child { display: block; color: #8e3f2b; font-size: 31rpx; font-weight: 900; }
.ability-item text:last-child { display: block; margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; }
.weak-row { margin-top: 18rpx; padding: 18rpx 20rpx; border-radius: 22rpx; background: #ede2d4; }
.weak-row text:first-child { color: #6f5a45; font-size: 23rpx; }
.weak-row text:last-child { color: #3d2817; font-size: 25rpx; font-weight: 900; }
.review-btn { flex-shrink: 0; padding: 14rpx 18rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 23rpx; font-weight: 900; }
.empty-history { margin-top: 18rpx; padding: 24rpx; border-radius: 22rpx; background: #f6efe4; color: #7b6a58; font-size: 25rpx; text-align: center; }
.history-row { gap: 16rpx; padding: 18rpx 0; border-top: 1rpx solid #ead7bd; }
.history-row:first-of-type { margin-top: 18rpx; }
.history-title,.history-desc,.history-score text { display: block; }
.history-title { color: #3d2817; font-size: 26rpx; font-weight: 900; }
.history-desc { margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; }
.history-score { min-width: 90rpx; text-align: right; }
.history-score text:first-child { color: #8e3f2b; font-size: 30rpx; font-weight: 900; }
.history-score text:last-child { margin-top: 5rpx; color: #7b6a58; font-size: 21rpx; }
.block-title { color: #3d2817; font-size: 31rpx; font-weight: 900; }
.block-time { flex-shrink: 0; margin-left: 20rpx; padding: 12rpx 18rpx; border-radius: 999rpx; background: #f2dfd2; color: #a24b2d; font-size: 24rpx; font-weight: 900; }
.type-row { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 20rpx; }
.type-chip { padding: 9rpx 16rpx; border-radius: 999rpx; background: #ede2d4; color: #7b6a58; font-size: 22rpx; }
.metric-row { gap: 14rpx; margin-top: 20rpx; }
.metric { flex: 1; padding: 18rpx 8rpx; border-radius: 22rpx; background: #f6efe4; text-align: center; }
.metric text:first-child { color: #8e3f2b; font-size: 28rpx; font-weight: 900; }
.metric text:last-child { margin-top: 6rpx; color: #78716c; font-size: 21rpx; }
.action,.primary-btn,.ghost-btn { height: 82rpx; border-radius: 24rpx; text-align: center; line-height: 82rpx; font-size: 29rpx; font-weight: 900; }
.action,.primary-btn { background: #8e3f2b; color: #fff8e8; }
.action { margin-top: 22rpx; }
.ghost-btn { background: #3f4e5d; color: #fff8e8; }
.score-box { flex-shrink: 0; min-width: 120rpx; text-align: right; }
.score-box text:first-child { display: block; color: #c56a35; font-size: 40rpx; font-weight: 900; }
.score-box text:last-child { display: block; color: #7b6a58; font-size: 22rpx; }
.question-type,.question-score { padding: 9rpx 16rpx; border-radius: 999rpx; background: #f2dfd2; color: #a24b2d; font-size: 22rpx; font-weight: 900; }
.question-content { margin-top: 26rpx; color: #2f241a; font-size: 36rpx; font-weight: 900; line-height: 1.55; }
.option-list { margin-top: 26rpx; }
.option-item { margin-top: 14rpx; padding: 24rpx; border-radius: 24rpx; background: #f6efe4; color: #3d2817; font-size: 28rpx; font-weight: 800; }
.option-item.active { background: #3f4e5d; color: #fff8e8; }
.option-item.disabled { opacity: .78; }
.fill-box { margin-top: 26rpx; }
.fill-input { height: 92rpx; padding: 0 24rpx; border-radius: 24rpx; background: #f6efe4; color: #3d2817; font-size: 28rpx; }
.feedback { margin-top: 24rpx; padding: 22rpx; border-radius: 24rpx; }
.feedback.right { background: #e7efe5; }
.feedback.wrong { background: #f2dfd2; }
.feedback-title { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.feedback-desc { margin-top: 8rpx; color: #6f5a45; font-size: 24rpx; line-height: 1.5; }
.question-actions { gap: 16rpx; margin-top: 26rpx; }
.question-actions .primary-btn,.question-actions .ghost-btn,.result-actions .primary-btn,.result-actions .ghost-btn { flex: 1; }
.result-card { margin-top: 40rpx; text-align: center; }
.result-kicker { color: #8e3f2b; font-size: 26rpx; font-weight: 900; }
.result-score { margin-top: 10rpx; color: #3d2817; font-size: 92rpx; font-weight: 900; }
.result-desc { margin-top: 8rpx; color: #7b6a58; font-size: 26rpx; line-height: 1.6; }
.result-grid { gap: 14rpx; margin-top: 28rpx; }
.result-item { flex: 1; padding: 20rpx 8rpx; border-radius: 22rpx; background: #f6efe4; }
.result-item text:first-child { color: #8e3f2b; font-size: 30rpx; font-weight: 900; }
.result-item text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; }
.result-review { margin-top: 24rpx; padding: 22rpx; border-radius: 24rpx; background: #ede2d4; text-align: left; }
.result-review text:first-child { display: block; color: #3d2817; font-size: 27rpx; font-weight: 900; }
.result-review text:last-child { display: block; margin-top: 8rpx; color: #6f5a45; font-size: 24rpx; line-height: 1.55; }
.result-actions { gap: 16rpx; margin-top: 30rpx; }
</style>
