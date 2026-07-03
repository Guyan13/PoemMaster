<template>
  <view class="exam-page">
    <view class="exam-header">
      <view class="back-btn" @click="handleBack">‹</view>
      <view class="header-copy"><text class="exam-title">{{ modeConfig.name }} · L{{ examLevel }}</text><text class="exam-progress">{{ currentIndex + 1 }}/{{ questions.length }} · {{ modeConfig.passScore }}分通过</text></view>
      <view class="timer-pill" :class="{ urgent: examTimeLeft <= 10 }">{{ examTimeText }}</view>
      <view class="score-pill">{{ currentScore }}</view>
    </view>

    <view class="assist-bar">
      <view class="assist-chip" @click="toggleVoice"><text>🎙</text><text>{{ voiceOn ? '朗诵中' : '语音朗诵' }}</text></view>
      <view class="assist-chip" @click="inputMode = 'handwrite'"><text>✍️</text><text>手写输入</text></view>
      <view class="assist-chip" @click="inputMode = 'pinyin'"><text>🔤</text><text>拼音输入</text></view>
      <view v-if="mode === 'overseas'" class="assist-chip" @click="showHelp"><text>🆘</text><text>寻求帮助</text></view>
    </view>

    <view v-if="currentQuestion" class="question-card">
      <view class="question-top"><text class="type-tag">{{ typeName(currentQuestion.type) }}</text><text class="poem-tag">{{ currentQuestion.source }}</text></view>
      <text class="question-text">{{ currentQuestion.question }}</text>

      <view v-if="isChoice || isAppreciation || isFill" class="option-list">
        <view v-for="option in currentQuestion.options" :key="option.id" class="option-item" :class="optionClass(option)" @click="selectOption(option)">
          <text class="option-label">{{ option.id }}</text><text class="option-text">{{ option.text }}</text>
        </view>
      </view>

      <view v-else-if="isMatch" class="match-section">
        <view class="match-cols">
          <view class="match-col">
            <view v-for="(item, i) in matchLeftItems" :key="'l'+i" class="match-item" :class="{ active: matchLeftSelected === i, matched: matchPairs.some(p => p.left === i) }" @click="selectMatchLeft(i)">
              <text>{{ item }}</text>
            </view>
          </view>
          <view class="match-col">
            <view v-for="(item, i) in matchRightItems" :key="'r'+i" class="match-item" :class="{ active: matchRightSelected === i, matched: matchPairs.some(p => p.right === i) }" @click="selectMatchRight(i)">
              <text>{{ item }}</text>
            </view>
          </view>
        </view>
        <view v-if="matchPairs.length" class="match-pairs">
          <text v-for="(pair, i) in matchPairs" :key="i" class="match-pair-chip">{{ matchLeftItems[pair.left] }} → {{ matchRightItems[pair.right] }} ✕</text>
        </view>
        <view class="match-actions">
          <view class="ghost-btn" @click="clearMatchPairs">清空重连</view>
        </view>
      </view>

      <view v-else-if="isRecite || isCreation || isPinyin || isTranslation" class="input-box">
        <view v-if="currentQuestion.options?.length" class="option-hints">
          <text v-for="(opt, i) in currentQuestion.options" :key="i" class="hint-chip">{{ opt.text || opt }}</text>
        </view>
        <input v-model="textAnswer" class="answer-input" :placeholder="inputPlaceholder" />
      </view>

      <view v-else-if="isSelect12" class="select12-box">
        <view class="selected-line"><text v-for="(char, idx) in selectedChars" :key="idx">{{ char }}</text></view>
        <view class="char-grid"><view v-for="char in currentQuestion.chars" :key="char" class="char-cell" :class="{ used: selectedChars.includes(char) }" @click="pickChar(char)">{{ char }}</view></view>
      </view>

      <view v-else class="input-box">
        <input v-model="textAnswer" class="answer-input" placeholder="请输入答案" />
      </view>

      <view v-if="answered" class="feedback-bar" :class="{ correct: lastWasCorrect, wrong: !lastWasCorrect }">
        <text>{{ lastWasCorrect ? '回答正确!' : '回答错误' }}</text>
        <text v-if="!lastWasCorrect" class="correct-answer">正确答案: {{ correctDisplay }}</text>
      </view>

      <view v-if="mode === 'overseas'" class="overseas-help">
        <text>Chinese: {{ currentQuestion.cn || '静夜思' }}</text>
        <text>Pinyin: {{ currentQuestion.pinyin || 'jing ye si' }}</text>
        <text>English: {{ currentQuestion.en || 'Quiet Night Thoughts' }}</text>
        <view class="speed-row"><text>跟读语速</text><slider :value="speechSpeed" min="60" max="120" @change="changeSpeed" /></view>
      </view>
    </view>

    <view class="interpret-card">
      <view class="section-head"><text>解读+背诵同步</text><text @click="showInterpretation">查看</text></view>
      <text>{{ currentQuestion?.interpretation }}</text>
    </view>

    <view class="bottom-bar">
      <view class="ghost-btn" @click="clearAnswer">清空</view>
      <view class="primary-btn" @click="submitAnswer">{{ answered ? (isLast ? '查看结果' : '下一题') : '确认作答' }}</view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onUnload } from '@dcloudio/uni-app'
import { startExam, getExamQuestions, submitAnswer as submitAnswerApi, getExamResult, cancelExam, getLevelProfile } from '../../services/level'
import { setUserStorage } from '../../utils/user-storage'

const mode = ref('poetry')
const textbookId = ref('')
const currentIndex = ref(0)
const selectedOption = ref('')
const textAnswer = ref('')
const selectedChars = ref([])
const matchedAnswer = ref('')
const answered = ref(false)
const correctCount = ref(0)
const voiceOn = ref(false)
const inputMode = ref('keyboard')
const speechSpeed = ref(85)
const records = ref([])
const EXAM_TOTAL_SECONDS = 60
const examTimeLeft = ref(EXAM_TOTAL_SECONDS)
const timeUp = ref(false)
let examTimer = null
let finished = false

const modeMap = {
  poetry: { name: '闲来寻诗韵（诗词版）', passScore: 80, reward: 120, levelType: 'professional' },
  prose: { name: '漫步拾文趣（诗文版）', passScore: 80, reward: 120, levelType: 'professional' },
  overseas: { name: '诗词传海外（留学生版）', passScore: 70, reward: 100, levelType: 'international' }
}

const questions = ref([])
const examId = ref(null)
const examLevel = ref(1)

const getCurrentUserId = () => {
  try {
    const userInfo = uni.getStorageSync('userInfo') || {}
    return userInfo.id || userInfo.userId || 1
  } catch (e) {
    return 1
  }
}

const getRouteQuery = (query = {}) => {
  if (Object.keys(query).length) return query
  const pages = getCurrentPages()
  return pages[pages.length - 1]?.options || {}
}

const syncRouteMode = (query = {}) => {
  const routeQuery = getRouteQuery(query)
  const routeMode = decodeURIComponent(routeQuery.mode || '')
  const routeTextbookId = routeQuery.textbookId
  if (routeMode && modeMap[routeMode]) mode.value = routeMode
  textbookId.value = routeTextbookId ? decodeURIComponent(routeTextbookId) : ''
}

const fetchQuestions = async () => {
  questions.value = []
  uni.showLoading({ title: '随机抽题中', mask: true })
  try {
    let targetLevel = 1
    try {
      const profile = await getLevelProfile({ loading: false, showError: false })
      if (profile) {
        const data = profile?.data || profile
        const currentLevel = Number(data?.currentLevel ?? data?.current_level ?? data?.level ?? 0)
        targetLevel = currentLevel + 1
      }
    } catch (e) {}
    examLevel.value = targetLevel
    const started = await startExam({ level: targetLevel, levelType: modeConfig.value.levelType, moduleId: mode.value, textbookId: textbookId.value, size: 5 })
    const id = started?.examId || started
    if (id) {
      examId.value = id
      const inline = Array.isArray(started?.questions) ? started.questions : []
      const fetched = inline.length ? inline : await getExamQuestions(id)
      const list = Array.isArray(fetched) ? fetched : fetched?.questions
      if (Array.isArray(list) && list.length) questions.value = list.map(normalizeApiQuestion)
    }
    if (!questions.value.length) throw new Error('未抽取到考试题')
    startExamTimer()
  } catch (e) {
    uni.showModal({
      title: '题库加载失败',
      content: e?.message || '未能从古诗库随机抽题，请确认后端题库服务已启动后重试。',
      showCancel: false,
      confirmText: '返回',
      success: () => uni.navigateBack()
    })
  } finally {
    uni.hideLoading()
  }
}

const normalizeApiQuestion = (q = {}) => {
  const type = ({
    fill_blank: 'fill_blank', fill: 'fill',
    choice: 'choice', single_choice: 'choice',
    recite: 'recite', appreciation: 'appreciation', creation: 'creation',
    match: 'match', pinyin: 'pinyin', translation: 'translation'
  }[q.questionType] || q.questionType || 'fill_blank')
  const rawOptions = Array.isArray(q.options) ? q.options : []
  const options = rawOptions.map((option, index) => ({ id: String.fromCharCode(65 + index), text: option }))
  const answerIndex = rawOptions.findIndex(option => String(option) === String(q.answer))
  const optionAnswer = answerIndex >= 0 ? String.fromCharCode(65 + answerIndex) : q.answer
  const isOptionType = ['choice', 'fill_blank', 'appreciation'].includes(type)

  return {
    id: q.id || q.questionId,
    type,
    source: q.category || q.source || '题库随机抽题',
    question: q.content || q.question,
    options,
    extraOptions: q.extraOptions || [],
    left: q.left || [],
    right: q.right || q.extraOptions || [],
    chars: q.chars || [],
    answer: isOptionType ? optionAnswer : q.answer,
    correctAnswerText: q.answer,
    interpretation: q.explanation || q.interpretation || '答题后显示解析',
    cn: q.cn,
    pinyin: q.pinyin,
    en: q.en
  }
}

onLoad((query = {}) => {
  syncRouteMode(query)
  fetchQuestions()
})
const currentQuestion = computed(() => questions.value[currentIndex.value])
const modeConfig = computed(() => modeMap[mode.value])
const qtype = computed(() => currentQuestion.value?.type || currentQuestion.value?.questionType || '')
const isChoice = computed(() => qtype.value === 'choice')
const isFill = computed(() => qtype.value === 'fill' || qtype.value === 'fill_blank')
const isRecite = computed(() => qtype.value === 'recite')
const isAppreciation = computed(() => qtype.value === 'appreciation')
const isCreation = computed(() => qtype.value === 'creation')
const isTranslation = computed(() => qtype.value === 'translation')
const isPinyin = computed(() => qtype.value === 'pinyin')
const isMatch = computed(() => qtype.value === 'match')
const isSelect12 = computed(() => qtype.value === 'select12')
const inputPlaceholder = computed(() => {
  if (isPinyin.value) return '请输入拼音'
  if (isRecite.value) return '请输入诗句'
  if (isCreation.value) return '请输入创作内容'
  if (isMatch.value) return '请输入匹配结果（如：李白=Li Bai, 杜甫=Du Fu）'
  if (isTranslation.value) return '请输入英文翻译'
  return '请输入答案'
})
const isLast = computed(() => currentIndex.value >= questions.value.length - 1)
const matchLeftItems = computed(() => {
  if (!currentQuestion.value) return []
  return (currentQuestion.value.options || []).map(o => o.text || o)
})
const matchRightItems = computed(() => {
  if (!currentQuestion.value) return []
  return (currentQuestion.value.extraOptions || currentQuestion.value.right || [])
    .map(o => o.text || o)
})
const matchLeftSelected = ref(-1)
const matchRightSelected = ref(-1)
const matchPairs = ref([])

const selectMatchLeft = (i) => {
  if (answered.value) return
  if (matchPairs.value.some(p => p.left === i)) return
  matchLeftSelected.value = i
  if (matchRightSelected.value >= 0) {
    matchPairs.value.push({ left: i, right: matchRightSelected.value })
    matchLeftSelected.value = -1
    matchRightSelected.value = -1
  }
}
const selectMatchRight = (i) => {
  if (answered.value) return
  if (matchPairs.value.some(p => p.right === i)) return
  matchRightSelected.value = i
  if (matchLeftSelected.value >= 0) {
    matchPairs.value.push({ left: matchLeftSelected.value, right: i })
    matchLeftSelected.value = -1
    matchRightSelected.value = -1
  }
}
const clearMatchPairs = () => {
  matchPairs.value = []
  matchLeftSelected.value = -1
  matchRightSelected.value = -1
}
const lastWasCorrect = ref(true)
const correctDisplay = computed(() => {
  if (!currentQuestion.value) return ''
  if (isMatch.value) {
    try {
      const obj = JSON.parse(currentQuestion.value.answer)
      return Object.entries(obj).map(([k, v]) => k + ' → ' + v).join(', ')
    } catch (e) { return currentQuestion.value.answer }
  }
  if (isPinyin.value) {
    const raw = currentQuestion.value.correctAnswerText || currentQuestion.value.answer || ''
    try {
      const obj = JSON.parse(raw)
      return Object.entries(obj).map(([k, v]) => `${k}: ${v}`).join(', ')
    } catch (e) {
      return raw.replace(/[{}"]/g, '').replace(/,/g, ', ')
    }
  }
  if (isChoice.value || isAppreciation.value || isFill.value) {
    const opt = currentQuestion.value.options?.find(o => o.id === currentQuestion.value.answer)
    return opt?.text || currentQuestion.value.answer
  }
  return currentQuestion.value.correctAnswerText || currentQuestion.value.answer
})
const currentScore = computed(() => questions.value.length ? Math.round((correctCount.value / questions.value.length) * 100) : 0)
const examTimeText = computed(() => `${String(Math.floor(examTimeLeft.value / 60)).padStart(2, '0')}:${String(examTimeLeft.value % 60).padStart(2, '0')}`)

const clearExamTimer = () => {
  if (examTimer) {
    clearInterval(examTimer)
    examTimer = null
  }
}

const startExamTimer = () => {
  if (examTimer || finished) return
  examTimeLeft.value = EXAM_TOTAL_SECONDS
  timeUp.value = false
  examTimer = setInterval(() => {
    examTimeLeft.value = Math.max(0, examTimeLeft.value - 1)
    if (examTimeLeft.value <= 0) {
      timeUp.value = true
      clearExamTimer()
      uni.showToast({ title: '时间到，已自动交卷', icon: 'none' })
      finishExam(true)
    }
  }, 1000)
}

const typeName = (type) => ({
  choice: '选择', fill_blank: '填空', fill: '填空', recite: '默写', appreciation: '赏析', creation: '创作',
  judge: '判断', match: '连线', select12: '12字选填', image: '图片匹配',
  translation: '中英译文', pinyin: '拼音补全'
}[type] || '题目')
const normalize = (value) => String(value || '').replace(/\s+/g, '').toLowerCase().normalize('NFD').replace(/[\u0300-\u036f]/g, '')
const getUserAnswer = () => {
  if (isChoice.value || isAppreciation.value || isFill.value) return selectedOption.value
  if (isMatch.value) {
    return matchPairs.value.map(p => matchLeftItems.value[p.left] + '=' + matchRightItems.value[p.right]).join(', ')
  }
  if (isSelect12.value) return selectedChars.value.join('')
  return textAnswer.value
}
const currentAnswerText = computed(() => {
  const answer = getUserAnswer()
  if (isChoice.value || isAppreciation.value || isFill.value) {
    return currentQuestion.value.options?.find(item => item.id === answer)?.text || answer
  }
  return answer
})
const isAnswerCorrect = () => {
  const userAns = normalize(getUserAnswer())
  const correctAns = normalize(currentQuestion.value.answer)
  if (isPinyin.value) {
    const correctPinyins = (currentQuestion.value.correctAnswerText || currentQuestion.value.answer || '')
      .replace(/[{}"']/g, '')
      .split(',')
      .map(s => s.split(':')[1]?.trim())
      .filter(Boolean)
      .map(s => normalize(s))
    return correctPinyins.length > 0 && correctPinyins.every(p => userAns.includes(p))
  }
  if (isMatch.value) {
    try {
      const answerObj = JSON.parse(currentQuestion.value.answer)
      const correctPairs = Object.entries(answerObj).map(([k, v]) => normalize(k) + '=' + normalize(v)).sort().join(',')
      const userPairs = matchPairs.value.map(p => normalize(matchLeftItems.value[p.left]) + '=' + normalize(matchRightItems.value[p.right])).sort().join(',')
      return userPairs === correctPairs
    } catch (e) {
      return false
    }
  }
  return userAns === correctAns
}
const optionClass = (option) => ({ selected: selectedOption.value === option.id, right: answered.value && option.id === currentQuestion.value.answer, wrong: answered.value && selectedOption.value === option.id && option.id !== currentQuestion.value.answer })

const selectOption = (option) => { if (!answered.value) selectedOption.value = option.id }
const pickChar = (char) => { if (!answered.value && !selectedChars.value.includes(char)) selectedChars.value.push(char) }
const selectMatch = (right) => { if (!answered.value) matchedAnswer.value = right }
const clearAnswer = () => { selectedOption.value = ''; textAnswer.value = ''; selectedChars.value = []; matchedAnswer.value = ''; clearMatchPairs() }
const toggleVoice = () => { voiceOn.value = !voiceOn.value; uni.showToast({ title: voiceOn.value ? '已开启语音朗诵' : '已关闭语音朗诵', icon: 'none' }) }
const changeSpeed = (event) => { speechSpeed.value = event.detail.value }
const showHelp = () => uni.showModal({ title: '学习提示', content: '先看关键词 moon / hometown，再匹配中文诗句与拼音。', showCancel: false })
const showInterpretation = () => uni.showModal({ title: currentQuestion.value.source, content: currentQuestion.value.interpretation, showCancel: false })
const submitAnswer = async () => {
  if (timeUp.value || finished) return
  if (!currentQuestion.value) return
  if (answered.value) {
    if (isLast.value) return finishExam()
    currentIndex.value += 1; clearAnswer(); answered.value = false; return
  }
  if (!getUserAnswer()) return uni.showToast({ title: '请先作答', icon: 'none' })
  const correct = isAnswerCorrect()
  if (correct) correctCount.value += 1
  lastWasCorrect.value = correct
  records.value.push({ id: currentQuestion.value.id, type: currentQuestion.value.type, source: currentQuestion.value.source, question: currentQuestion.value.question, userAnswer: currentAnswerText.value, correctAnswer: currentQuestion.value.correctAnswerText || currentQuestion.value.answer, correct, interpretation: currentQuestion.value.interpretation })
  answered.value = true
  if (examId.value) {
    try {
      await submitAnswerApi(examId.value, { questionId: currentQuestion.value.id, answer: currentAnswerText.value })
    } catch (e) { /* ignore API error, already scored locally */ }
  }
  uni.showToast({ title: correct ? '回答正确' : `正确答案：${currentQuestion.value.correctAnswerText || currentQuestion.value.answer}`, icon: 'none' })
}
const finishExam = async (timeout = false) => {
  if (finished) return
  finished = true
  clearExamTimer()
  const score = currentScore.value
  const payload = { id: `${mode.value}-${Date.now()}`, mode: mode.value, level: examLevel.value, score, passScore: modeConfig.value.passScore, passed: score >= modeConfig.value.passScore, reward: score >= modeConfig.value.passScore ? modeConfig.value.reward : Math.round(modeConfig.value.reward / 3), records: records.value, timeout, elapsedSeconds: EXAM_TOTAL_SECONDS - examTimeLeft.value, createdAt: Date.now() }
  setUserStorage('levelExamLatest', payload)
  if (examId.value) {
    try { await getExamResult(examId.value, { userId: getCurrentUserId() }) } catch (e) {}
  }
  uni.redirectTo({ url: `/pages/level/result?score=${score}&mode=${mode.value}&level=${examLevel.value}` })
}
const handleBack = () => {
  uni.showModal({
    title: '确认退出',
    content: '退出后本次考试将作废，确定要退出吗？',
    confirmText: '退出考试',
    cancelText: '继续答题',
    success: async (res) => {
      if (res.confirm) {
        if (examId.value) {
          try { await cancelExam(examId.value) } catch (e) {}
        }
        uni.navigateBack()
      }
    }
  })
}

onUnload(() => {
  clearExamTimer()
})
</script>

<style lang="scss" scoped>
.exam-page{min-height:100vh;background: #F5F0E8;padding:28rpx 28rpx 160rpx;box-sizing:border-box}.exam-header,.assist-bar,.question-top,.section-head,.bottom-bar{display:flex;align-items:center}.exam-header,.question-top,.section-head,.bottom-bar{justify-content:space-between}.back-btn{width:72rpx;height:72rpx;border-radius:26rpx;background:#fff;text-align:center;line-height:62rpx;font-size:52rpx;box-shadow:0 10rpx 24rpx rgba(74,59,50,.05)}.header-copy{flex:1;margin-left:18rpx}.exam-title,.exam-progress,.question-text,.type-tag,.poem-tag,.interpret-card text,.overseas-help text{display:block}.exam-title{color:#4A3B32;font-size:34rpx;font-weight:900}.exam-progress{margin-top:6rpx;color:#7A6E64;font-size:24rpx}.score-pill{padding:14rpx 18rpx;border-radius:999rpx;background:#4A3B32;color: #F5EDE0;font-weight:900}.assist-bar{gap:12rpx;overflow-x:auto;margin-top:22rpx}.assist-chip{flex-shrink:0;display:flex;align-items:center;gap:8rpx;padding:14rpx 18rpx;border-radius:999rpx;background:#fff;color: #C84A31;font-size:23rpx;font-weight:800}.question-card,.interpret-card{margin-top:24rpx;padding:28rpx;border-radius:34rpx;background:rgba(255,255,255,.94);box-shadow:0 16rpx 42rpx rgba(74,59,50,.06)}.type-tag,.poem-tag{padding:10rpx 16rpx;border-radius:999rpx;font-size:22rpx;font-weight:900}.type-tag{background:#E9EDF3;color:#B8703A}.poem-tag{background:#E9EDF3;color:#627487}.question-text{margin-top:26rpx;color:#4A3B32;font-size:34rpx;line-height:1.65;font-weight:900}.option-list{margin-top:24rpx}.option-item{display:flex;align-items:center;margin-top:16rpx;padding:22rpx;border-radius:26rpx;background:#EDE8E0;border:3rpx solid transparent}.option-item.selected{border-color:#627487}.option-item.right{background:#E7EFE5;border-color:#6B8F71}.option-item.wrong{background:#fee2e2;border-color:#C84A31}.option-label{width:52rpx;height:52rpx;margin-right:16rpx;border-radius:18rpx;background:#E0D8CD;text-align:center;line-height:52rpx;font-weight:900}.option-text{flex:1;color:#4A3B32;font-size:28rpx;line-height:1.5}.input-box{margin-top:24rpx}.answer-input{height:92rpx;padding:0 24rpx;border-radius:24rpx;background:#EDE8E0;font-size:28rpx}.selected-line{min-height:78rpx;padding:16rpx;border-radius:22rpx;background:#F5F0E8;margin-top:20rpx}.selected-line text{display:inline-block;margin-right:8rpx;color:#92400e;font-size:34rpx;font-weight:900}.char-grid{display:grid;grid-template-columns:repeat(6,1fr);gap:12rpx;margin-top:18rpx}.char-cell{height:68rpx;border-radius:18rpx;background:#E9EDF3;color:#1d4ed8;text-align:center;line-height:68rpx;font-size:30rpx;font-weight:900}.char-cell.used{opacity:.35}.match-box{display:grid;grid-template-columns:repeat(2,1fr);gap:16rpx;margin-top:24rpx}.match-item{padding:18rpx;border-radius:20rpx;background:#EDE8E0;color:#4A3B32;font-size:25rpx;line-height:1.5}.overseas-help{margin-top:22rpx;padding:20rpx;border-radius:24rpx;background:#E9EDF3}.overseas-help text{color:#5F755F;font-size:24rpx;line-height:1.6}.speed-row{display:flex;align-items:center;margin-top:10rpx}.speed-row text{width:130rpx}.speed-row slider{flex:1}.interpret-card text:first-child{color:#4A3B32;font-size:28rpx;font-weight:900}.interpret-card text:last-child{margin-top:12rpx;color:#7A6E64;font-size:25rpx;line-height:1.6}.bottom-bar{position:fixed;left:24rpx;right:24rpx;bottom:30rpx;gap:18rpx}.ghost-btn,.primary-btn{flex:1;height:88rpx;border-radius:999rpx;text-align:center;line-height:88rpx;font-size:30rpx;font-weight:900}.ghost-btn{background:#fff;color:#C84A31}.primary-btn{background: #C84A31;color: #F5EDE0}
.exam-header { gap: 10rpx; }
.header-copy { min-width: 0; }
.timer-pill { flex-shrink: 0; padding: 14rpx 18rpx; border-radius: 999rpx; background: #C84A31; color: #F5EDE0; font-size: 24rpx; font-weight: 900; }
.timer-pill.urgent { background: #b42318; }
.feedback-bar { display: flex; flex-direction: column; gap: 8rpx; margin-top: 20rpx; padding: 20rpx; border-radius: 20rpx; font-size: 26rpx; font-weight: 800; }
.feedback-bar.correct { background: #E7EFE5; color: #6B8F71; }
.feedback-bar.wrong { background: #fee2e2; color: #C84A31; }
.correct-answer { font-size: 24rpx; color: #4A3B32; margin-top: 6rpx; }
.option-hints { display: flex; flex-wrap: wrap; gap: 12rpx; margin-bottom: 16rpx; }
.hint-chip { padding: 10rpx 18rpx; background: #E9EDF3; border-radius: 16rpx; font-size: 24rpx; color: #4A3B32; }
.match-section { margin-top: 24rpx; }
.match-cols { display: flex; gap: 20rpx; }
.match-col { flex: 1; display: flex; flex-direction: column; gap: 12rpx; }
.match-item { padding: 18rpx 16rpx; background: #EDE8E0; border-radius: 18rpx; text-align: center; font-size: 26rpx; font-weight: 800; color: #4A3B32; border: 3rpx solid transparent; }
.match-item.active { border-color: #C84A31; background: #fff; }
.match-item.matched { opacity: 0.4; }
.match-pairs { display: flex; flex-wrap: wrap; gap: 10rpx; margin-top: 16rpx; }
.match-pair-chip { padding: 8rpx 16rpx; background: #E7EFE5; border-radius: 12rpx; font-size: 22rpx; color: #6B8F71; }
.match-actions { margin-top: 12rpx; }
</style>

