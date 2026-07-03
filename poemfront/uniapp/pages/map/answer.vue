<template>
  <view class="answer-page">
    <view class="header-card">
      <view class="back-btn" @click="goBack">‹</view>
      <view>
        <text class="header-title">{{ actionModeText }}答题</text>
        <text class="header-sub">{{ currentCity.name }} · {{ getDifficultyText(currentCity.difficulty) }}</text>
      </view>
    </view>

    <view class="status-bar">
      <view><text>{{ formatTime(remainingTime) }}</text><text>剩余时间</text></view>
      <view><text>{{ currentIndex + 1 }}/{{ questions.length }}</text><text>答题进度</text></view>
      <view><text>{{ currentScore }}</text><text>当前得分</text></view>
    </view>

    <view class="team-strip">
      <view class="team-avatars">
        <view v-for="member in teamMembers" :key="member.id" class="team-avatar" :class="member.status">{{ member.name }}</view>
      </view>
      <text>{{ teamName }} 正在{{ actionModeText }}</text>
    </view>

    <view class="question-card">
      <view class="q-header">
        <text class="q-num">第 {{ currentIndex + 1 }} 题</text>
        <text class="q-badge">{{ getDifficultyText(currentQuestion.difficulty) }}</text>
      </view>
      <text class="q-text">{{ currentQuestion.question }}</text>
      <view class="options-wrap">
        <view
          v-for="(option, index) in currentQuestion.options"
          :key="option"
          class="opt-item"
          :class="getOptionClass(index)"
          @click="selectOption(index)"
        >
          <text class="opt-marker">{{ optionLabels[index] }}</text>
          <text class="opt-text">{{ option }}</text>
        </view>
      </view>
      <view v-if="showResult" class="explain-box">
        <text>{{ answerResult.isCorrect ? '回答正确' : '回答错误' }}</text>
        <text>{{ answerResult.explanation }}</text>
      </view>
    </view>

    <view class="action-row">
      <view v-if="!showResult" class="btn-ghost" @click="skipQuestion">跳过</view>
      <view v-if="!showResult" class="btn-primary" :class="{ disabled: selectedOption === null }" @click="confirmAnswer">确认作答</view>
      <view v-else class="btn-primary" @click="nextQuestion">{{ isLastQuestion ? '完成挑战' : '下一题' }}</view>
    </view>

    <view v-if="showResultModal" class="modal-overlay" @click="closeResult"></view>
    <view v-if="showResultModal" class="modal-card">
      <text class="modal-title">{{ challengeSuccess ? '挑战成功' : '惜败' }}</text>
      <text class="modal-city">{{ currentCity.name }}</text>
      <view class="modal-stats">
        <view><text>{{ accuracy }}%</text><text>正确率</text></view>
        <view><text>{{ usedTimeText }}</text><text>用时</text></view>
        <view><text>{{ currentScore }}</text><text>得分</text></view>
      </view>
      <text class="modal-desc">{{ challengeSuccess ? `你的团队成功占领了${currentCity.name}` : '再接再厉，提升正确率后再来挑战。' }}</text>
      <view class="modal-actions">
        <view class="btn-ghost" @click="returnToMap">返回地图</view>
        <view v-if="!challengeSuccess" class="btn-primary" @click="retryChallenge">再次挑战</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { finishChallenge as finishChallengeApi, startCityChallenge, submitChallengeAnswer } from '../../services/map'
import { addUserPoints, getUserArrayStorage, getUserStorage, setUserStorage } from '../../utils/user-storage'

const currentIndex = ref(0)
const selectedOption = ref(null)
const showResult = ref(false)
const currentScore = ref(0)
const remainingTime = ref(600)
const usedTime = ref(0)
const challengeId = ref('')
const answerResult = ref({ isCorrect: false, correctIndex: -1, explanation: '' })
const matchId = ref('')
const teamId = ref('')
const actionMode = ref('occupy')
const remoteChallengeStarted = ref(false)
const challengeContext = ref(null)
const matchSnapshot = ref(null)
const showResultModal = ref(false)
const challengeSuccess = ref(false)
const currentCity = ref({ name: '', difficulty: 0, id: '' })
const questions = ref([])
const answered = ref([])
let timer = null

const optionLabels = ['A', 'B', 'C', 'D']
const teamName = ref('')
const teamMembers = ref([])

const currentQuestion = computed(() => questions.value[currentIndex.value] || {})
const isLastQuestion = computed(() => currentIndex.value >= questions.value.length - 1)
const correctCount = computed(() => answered.value.filter(item => item.isCorrect).length)
const accuracy = computed(() => questions.value.length ? Math.round((correctCount.value / questions.value.length) * 100) : 0)
const usedTimeText = computed(() => formatTime(usedTime.value))
const actionModeText = computed(() => ({ occupy: '占领', attack: '攻城', defense: '防御' }[actionMode.value] || '占领'))

const normalizeCity = (item = {}) => ({
  id: item.id || item.cityCode || '',
  name: item.name || item.cityName || '诗词城市',
  poem: item.poem || item.description || '城市代表诗词',
  landmark: item.landmark || '',
  difficulty: Number(item.difficulty || 3),
  questionCount: Number(item.questionCount || 5),
  occupiedBy: item.occupiedBy || '',
  cityCode: item.cityCode,
  pointsReward: Number(item.pointsReward || item.rewardPoints || 40)
})

const normalizeQuestion = (item, index) => ({
  id: item.id || item.questionId || `q-${index}`,
  question: item.question || item.content,
  options: item.options || [],
  answer: Number(item.answer ?? item.correctIndex ?? -1),
  difficulty: Number(item.difficulty || 1),
  explanation: item.explanation || '本题已完成判定。'
})

const loadChallengeContext = () => {
  const context = getUserStorage('mapChallengeCity', null)
  challengeContext.value = context || null
  matchSnapshot.value = context?.match || getUserStorage('mapActiveMatch', null)
  if (context?.team?.name) teamName.value = context.team.name
}

const getMatchCityState = (city) => {
  const states = matchSnapshot.value?.cityStates || []
  return states.find(item => String(item.cityId) === String(city?.id)) || null
}

const applyMatchStateToCity = (city) => {
  const state = getMatchCityState(city)
  if (!state) return city
  return { ...city, occupiedBy: state.ownerTeam || '', ownerTeam: state.ownerTeam || '', lockStatus: state.lockStatus || 'free', lockedByTeam: state.lockedByTeam || '' }
}

const getDifficultyText = (level) => ({ 1: '入门', 2: '简单', 3: '中等', 4: '困难', 5: '大师' }[level] || '未知')

const formatTime = (seconds) => {
  const minutes = Math.floor(seconds / 60)
  const rest = seconds % 60
  return `${String(minutes).padStart(2, '0')}:${String(rest).padStart(2, '0')}`
}

const startTimer = () => {
  if (timer) clearInterval(timer)
  timer = setInterval(() => {
    remainingTime.value -= 1
    usedTime.value += 1
    if (remainingTime.value <= 0) finishChallenge()
  }, 1000)
}

const enterAnswerView = (city) => {
  remoteChallengeStarted.value = false
  currentCity.value = applyMatchStateToCity(normalizeCity(city))
  challengeId.value = challengeContext.value?.state?.challengeId || `local-${Date.now()}`
  questions.value = []
  answered.value = []
  showResultModal.value = false
  currentIndex.value = 0
  selectedOption.value = null
  showResult.value = false
  currentScore.value = 0
  remainingTime.value = 600
  usedTime.value = 0
  startTimer()
}

const shouldBlockChallengeStart = (error) => {
  const message = String(error?.message || '')
  return message.includes('答题') || message.includes('重复进入') || message.includes('暂不可进入') || message.includes('锁定')
}

const loadRemoteChallenge = async () => {
  if (remoteChallengeStarted.value) return
  remoteChallengeStarted.value = true
  try {
    const data = await startCityChallenge(currentCity.value.id || currentCity.value.cityCode, { matchId: matchId.value, teamId: teamId.value, mode: actionMode.value })
    challengeId.value = data?.challengeId || challengeId.value
    if (data?.city) currentCity.value = applyMatchStateToCity(normalizeCity(data.city))
    const list = Array.isArray(data?.questions) ? data.questions : []
    if (list.length) questions.value = list.map(normalizeQuestion)
  } catch (e) {
    if (matchId.value && shouldBlockChallengeStart(e)) {
      if (timer) clearInterval(timer)
      remoteChallengeStarted.value = false
      uni.showModal({
        title: '城市暂不可进入',
        content: e?.message || '该城市已有队伍正在答题，答题结束前不能重复进入。',
        showCancel: false,
        confirmText: '返回地图',
        success: () => uni.navigateBack()
      })
    }
  }
}

const getOptionClass = (index) => ({
  selected: selectedOption.value === index,
  correct: showResult.value && index === answerResult.value.correctIndex,
  wrong: showResult.value && selectedOption.value === index && !answerResult.value.isCorrect
})

const selectOption = (index) => {
  if (showResult.value) return
  selectedOption.value = index
}

const confirmAnswer = async () => {
  if (selectedOption.value === null) return
  const question = currentQuestion.value
  const fallbackCorrect = selectedOption.value === question.answer
  let result = { isCorrect: fallbackCorrect, score: fallbackCorrect ? 20 + Math.max(0, 5 - question.difficulty) : 0, correctIndex: question.answer, explanation: question.explanation }
  try {
    const remote = await submitChallengeAnswer(challengeId.value, { questionId: question.id, answer: selectedOption.value })
    result = { ...result, ...remote }
  } catch (e) {}
  answerResult.value = {
    isCorrect: !!result.isCorrect,
    score: Number(result.score || 0),
    correctIndex: Number(result.correctIndex ?? result.answer ?? question.answer),
    explanation: result.explanation || question.explanation
  }
  currentScore.value += answerResult.value.score
  answered.value.push({ questionId: question.id, answer: selectedOption.value, isCorrect: answerResult.value.isCorrect })
  showResult.value = true
}

const skipQuestion = () => {
  answered.value.push({ questionId: currentQuestion.value.id, answer: null, isCorrect: false })
  nextQuestion()
}

const nextQuestion = () => {
  if (isLastQuestion.value) {
    finishChallenge()
    return
  }
  currentIndex.value += 1
  selectedOption.value = null
  showResult.value = false
  answerResult.value = { isCorrect: false, correctIndex: -1, explanation: '' }
}

const syncStoredMatchCityState = (success, remoteState = null) => {
  if (!matchId.value || !currentCity.value?.id) return
  const storedMatch = matchSnapshot.value || getUserStorage('mapActiveMatch', null)
  if (!storedMatch) return
  const cityId = String(currentCity.value.id)
  const states = Array.isArray(storedMatch.cityStates) ? storedMatch.cityStates : []
  const existing = states.find(item => String(item.cityId) === cityId) || {}
  const nextState = { cityId: currentCity.value.id, cityName: currentCity.value.name, ownerTeam: success ? teamName.value : (existing.ownerTeam || ''), lockStatus: 'free', lockedByTeam: '', ...remoteState }
  const hasState = states.some(item => String(item.cityId) === cityId)
  const nextStates = hasState ? states.map(item => String(item.cityId) === cityId ? { ...item, ...nextState } : item) : [...states, nextState]
  const nextMatch = { ...storedMatch, cityStates: nextStates }
  matchSnapshot.value = nextMatch
  setUserStorage('mapActiveMatch', nextMatch)
  setUserStorage('mapChallengeCity', { ...(challengeContext.value || {}), city: { ...currentCity.value, occupiedBy: nextState.ownerTeam, ownerTeam: nextState.ownerTeam, lockStatus: 'free', lockedByTeam: '' }, state: nextState, match: nextMatch, updatedAt: Date.now() })
}

const saveChallengeRecord = (success) => {
  const cityId = currentCity.value.id || currentCity.value.cityCode || currentCity.value.name
  const record = { id: `map-${Date.now()}`, cityId, cityName: currentCity.value.name || '诗词城市', score: currentScore.value, accuracy: accuracy.value, usedTime: usedTime.value, success: !!success, teamName: teamName.value, createdAt: Date.now() }
  const history = getUserArrayStorage('mapChallengeHistory')
  setUserStorage('mapChallengeHistory', [record, ...history].slice(0, 50))
  setUserStorage('mapRecentResult', record)
  if (!success) return
  const owned = getUserArrayStorage('mapOwnedCities')
  const alreadyOwned = owned.some(item => String(item.cityId || item.id) === String(cityId))
  const nextOwned = alreadyOwned ? owned : [{ ...record, landmark: currentCity.value.landmark || '', poem: currentCity.value.poem || '' }, ...owned]
  setUserStorage('mapOwnedCities', nextOwned.slice(0, 80))
  if (alreadyOwned) return
  const reward = Math.max(20, Number(currentCity.value.pointsReward || 40) + Math.round(currentScore.value / 10))
  addUserPoints(reward, { id: `map-city-${cityId}`, title: `地图占城：${record.cityName}`, type: 'earn' })
}

const finishChallenge = async () => {
  if (timer) clearInterval(timer)
  let success = accuracy.value >= 60
  let remoteState = null
  try {
    const data = await finishChallengeApi(challengeId.value, { score: currentScore.value, accuracy: accuracy.value, usedTime: usedTime.value, matchId: matchId.value, teamId: teamId.value, mode: actionMode.value })
    success = data?.success ?? success
    remoteState = data?.cityState || null
  } catch (e) {}
  challengeSuccess.value = !!success
  syncStoredMatchCityState(challengeSuccess.value, remoteState)
  saveChallengeRecord(challengeSuccess.value)
  showResultModal.value = true
}

const closeResult = () => {
  showResultModal.value = false
}

const returnToMap = () => {
  showResultModal.value = false
  uni.navigateBack()
}

const retryChallenge = () => {
  closeResult()
  enterAnswerView(currentCity.value)
  loadRemoteChallenge()
}

const goBack = () => {
  uni.showModal({
    title: '退出答题',
    content: '当前答题进度不会计入占城结果，确认退出？',
    success: async (res) => {
      if (!res.confirm) return
      if (timer) clearInterval(timer)
      try {
        if (challengeId.value) await finishChallengeApi(challengeId.value, { score: currentScore.value, accuracy: 0, usedTime: usedTime.value, matchId: matchId.value, teamId: teamId.value, mode: actionMode.value, abandoned: true })
      } catch (e) {}
      syncStoredMatchCityState(false)
      uni.navigateBack()
    }
  })
}

onLoad((query = {}) => {
  loadChallengeContext()
  matchId.value = query.matchId || ''
  teamId.value = query.teamId || challengeContext.value?.team?.id || ''
  actionMode.value = query.mode || challengeContext.value?.mode || 'occupy'
  const city = challengeContext.value?.city || { id: query.cityId, name: '诗词城市', difficulty: 3 }
  enterAnswerView(city)
})

onMounted(loadRemoteChallenge)
onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.answer-page { min-height: 100vh; padding: 24rpx; background: linear-gradient(180deg,#eef1e9 0%,#e5e8dd 100%); box-sizing: border-box; color: #283127; }
.header-card,.status-bar,.team-strip,.question-card,.modal-card { border-radius: 32rpx; box-shadow: 0 14rpx 34rpx rgba(38,54,45,.1); }
.header-card { display: flex; align-items: center; gap: 18rpx; padding: 28rpx; background: linear-gradient(135deg,#26362d,#4f6b4f); color: #fff8e8; }
.back-btn { width: 68rpx; height: 68rpx; border-radius: 22rpx; background: rgba(255,255,255,.16); text-align: center; line-height: 62rpx; font-size: 50rpx; font-weight: 900; }
.header-title,.header-sub,.status-bar text,.team-strip text,.q-text,.modal-title,.modal-city,.modal-desc,.modal-stats text,.explain-box text { display: block; }
.header-title { font-size: 40rpx; font-weight: 900; }
.header-sub { margin-top: 6rpx; color: rgba(255,255,255,.76); font-size: 24rpx; }
.status-bar { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12rpx; margin-top: 22rpx; padding: 22rpx; background: rgba(255,255,255,.92); }
.status-bar view { text-align: center; }
.status-bar text:first-child { color: #26362d; font-size: 32rpx; font-weight: 900; }
.status-bar text:last-child { margin-top: 6rpx; color: #667261; font-size: 21rpx; }
.team-strip { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; margin-top: 18rpx; padding: 20rpx; background: rgba(255,255,255,.94); }
.team-avatars { display: flex; gap: 8rpx; }
.team-avatar { width: 48rpx; height: 48rpx; border-radius: 50%; background: #e7efe5; color: #4f6b4f; text-align: center; line-height: 48rpx; font-size: 20rpx; font-weight: 900; }
.team-avatar.answering { background: #f2dfd2; color: #8e3f2b; }
.team-strip text { flex: 1; color: #283127; font-size: 25rpx; font-weight: 900; }
.question-card { margin-top: 22rpx; padding: 30rpx; background: rgba(255,255,255,.96); border: 1rpx solid rgba(38,54,45,.08); }
.q-header,.action-row,.modal-actions { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.q-num,.q-badge { padding: 10rpx 16rpx; border-radius: 999rpx; background: #e7efe5; color: #3d5d3d; font-size: 23rpx; font-weight: 900; }
.q-text { margin-top: 28rpx; color: #20291f; font-size: 36rpx; line-height: 1.6; font-weight: 900; }
.options-wrap { margin-top: 26rpx; }
.opt-item { display: flex; align-items: center; gap: 16rpx; margin-top: 14rpx; padding: 22rpx; border-radius: 24rpx; background: #f7f8f4; border: 2rpx solid #dfe5d9; }
.opt-item.selected { background: #e4ece2; border-color: #4f6b4f; }
.opt-item.correct { background: #e1f0dc; border-color: #4f7a4e; }
.opt-item.wrong { background: #f4e1dc; border-color: #a45b4b; }
.opt-marker { flex-shrink: 0; width: 46rpx; height: 46rpx; border-radius: 16rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 46rpx; font-size: 22rpx; font-weight: 900; }
.opt-text { color: #243024; font-size: 28rpx; line-height: 1.45; font-weight: 900; }
.explain-box { margin-top: 22rpx; padding: 20rpx; border-radius: 22rpx; background: #f4f7ef; border: 1rpx solid #dfe5d9; }
.explain-box text:first-child { color: #8e3f2b; font-size: 27rpx; font-weight: 900; }
.explain-box text:last-child { margin-top: 8rpx; color: #596554; font-size: 23rpx; line-height: 1.45; }
.action-row { margin-top: 24rpx; }
.btn-primary,.btn-ghost { flex: 1; height: 84rpx; border-radius: 26rpx; text-align: center; line-height: 84rpx; font-size: 28rpx; font-weight: 900; }
.btn-primary { background: #8e3f2b; color: #fff8e8; }
.btn-primary.disabled { opacity: .45; }
.btn-ghost { background: #3f4e5d; color: #fff8e8; }
.modal-overlay { position: fixed; inset: 0; z-index: 80; background: rgba(45,35,25,.32); }
.modal-card { position: fixed; left: 32rpx; right: 32rpx; top: 20vh; z-index: 90; padding: 34rpx; background: #fff8e8; text-align: center; }
.modal-title { color: #8e3f2b; font-size: 42rpx; font-weight: 900; }
.modal-city { margin-top: 8rpx; color: #3d2817; font-size: 30rpx; font-weight: 900; }
.modal-stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14rpx; margin-top: 26rpx; }
.modal-stats view { padding: 20rpx 8rpx; border-radius: 22rpx; background: #f4eadb; }
.modal-stats text:first-child { color: #8e3f2b; font-size: 30rpx; font-weight: 900; }
.modal-stats text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.modal-desc { margin-top: 24rpx; color: #5f5145; font-size: 25rpx; line-height: 1.6; }
.modal-actions { margin-top: 28rpx; }
</style>
