<template>
  <view class="guess-page">
    <view v-if="pageState === 'intro'" class="intro-view">
      <view class="topbar">
        <view class="back-btn" @click="goBack"></view>
        <view class="top-title">
          <text class="eyebrow">看图品一</text>
          <text class="title">看图品诗</text>
        </view>
        <view class="coin-pill">{{ wallet.points }}</view>
      </view>

      <view class="hero-card">
        <text class="hero-icon">🎨🖼️</text>
        <text class="hero-kicker">AI 漫画线索挑战</text>
        <text class="hero-title">从画面里读出诗人，也读出诗句</text>
      </view>

      <view class="mode-card">
        <text class="section-title">🎯 难度选择</text>
        <view class="difficulty-grid">
          <view v-for="item in difficulties" :key="item.id" class="difficulty-card" :class="{ active: selectedDifficulty.id === item.id }" @click="selectedDifficulty = item">
            <text class="difficulty-icon">{{ item.icon }}</text>
            <text class="difficulty-name">{{ item.name }}</text>
            <text class="difficulty-reward">+{{ item.reward }}分</text>
          </view>
        </view>
        <text class="section-title">🎨 图片风格</text>
        <view class="style-switch">
          <view v-for="style in imageStyles" :key="style.id" class="style-chip" :class="{ active: selectedStyle === style.id }" @click="selectedStyle = style.id">
            <text class="style-emoji">{{ style.icon }}</text>
            <text>{{ style.name }}</text>
          </view>
        </view>
      </view>

      <view class="intro-actions">
        <view class="ghost-btn" @click="pageState = 'wrongbook'">📝 错题</view>
        <view class="primary-btn" @click="startGame">🚀 开始挑战</view>
      </view>
    </view>

    <view v-else-if="pageState === 'playing'" class="play-view">
      <view class="battle-header">
        <view class="back-btn light" @click="confirmExit"></view>
        <view class="round-copy">
          <text class="round-name">第 {{ currentIndex + 1 }}/{{ roundQuestions.length }} 题</text>
          <text class="round-sub">答对 {{ passRequirement }} 题过关 · 当前 {{ correctCount }}</text>
        </view>
        <view class="timer" :class="{ danger: timeLeft <= 10 }">
          <text>{{ timeLeft }}</text>
          <text>s</text>
        </view>
      </view>

      <view class="progress-panel">
        <view class="progress-track">
          <view class="progress-fill" :style="{ width: `${progressPercent}%` }"></view>
        </view>
        <view class="quick-stats">
          <text>得分 {{ score }}</text>
          <text>{{ selectedDifficulty.name }}</text>
          <text>{{ activeImages.length }}图线</text>
        </view>
      </view>

      <view class="question-card">
        <view class="question-meta">
          <view>
            <text class="question-label">{{ activeQuestion?.theme }}</text>
            <text class="question-title">从画面判断诗句、标题与作者</text>
          </view>
          <text class="target-chip">{{ activeQuestion?.answer.dynasty }}</text>
        </view>

        <swiper class="image-swiper" :indicator-dots="true" indicator-color="rgba(255,255,255,.55)" indicator-active-color="#ffffff">
          <swiper-item v-for="image in activeImages" :key="image.id">
            <view class="scene-card" @click="openImageClue(image)">
              <image class="real-scene-image" :src="image.imageUrl" mode="aspectFill" />
              <text class="ai-image-badge">{{ imageBadgeText(image) }}</text>
              <view class="scene-content">
                <text class="scene-icon">{{ image.icon }}</text>
                <text class="scene-title">{{ image.title }}</text>
                <text class="scene-subtitle">{{ image.subtitle }}</text>
              </view>
              <view class="scene-tags">
                <text v-for="tag in image.tags" :key="tag">{{ tag }}</text>
              </view>
            </view>
          </swiper-item>
        </swiper>

        <view class="clue-strip">
          <view class="clue-pill" @click="useHint('scene')">
            <text>一级提示</text>
            <text>{{ hintUsed.scene ? '已查' : '场景诗句' }}</text>
          </view>
          <view class="clue-pill author" @click="useHint('poet')">
            <text>二级提示</text>
            <text>{{ hintUsed.poet ? '已查' : '诗人信息' }}</text>
          </view>
        </view>

        <view v-if="visibleHints.length" class="hint-panel">
          <view v-for="item in visibleHints" :key="item.type" class="hint-line">
            <text class="hint-type">{{ item.label }}</text>
            <text class="hint-text">{{ item.text }}</text>
          </view>
        </view>
      </view>

      <view class="answer-card">
        <view class="answer-head">
          <text class="section-title">选择答案</text>
          <text class="answer-note">提示不扣分，鼓励观察线索</text>
        </view>
        <view class="option-list">
          <view
            v-for="option in activeQuestion?.options"
            :key="option.id"
            class="option-card"
            :class="getOptionClass(option)"
            @click="selectOption(option)"
          >
            <view class="option-main">
              <text class="option-title">{{ option.title }}</text>
              <text class="option-line">{{ option.line }}</text>
            </view>
            <view class="option-author">{{ option.author }}</view>
          </view>
        </view>
      </view>

      <view v-if="answered" class="explain-card">
        <view class="explain-head">
          <text class="explain-icon">{{ lastAnswerCorrect ? '' : '!' }}</text>
          <view>
            <text class="explain-title">{{ lastAnswerCorrect ? '判断正确' : '本题解析' }}</text>
            <text class="explain-sub">{{ activeQuestion?.answer.author }}《{{ activeQuestion?.answer.title }}》</text>
          </view>
        </view>
        <view class="poem-box">
          <text>{{ activeQuestion?.answer.fullText }}</text>
        </view>
        <view class="analysis-grid">
          <view class="analysis-item">
            <text>译文</text>
            <text>{{ activeQuestion?.translation }}</text>
          </view>
          <view class="analysis-item">
            <text>线索解读</text>
            <text>{{ activeQuestion?.clueReading }}</text>
          </view>
        </view>
        <view class="next-btn" @click="nextQuestion">{{ isLastQuestion ? '查看本轮结果' : '下一题'}}</view>
      </view>

      <view v-if="imageClueVisible" class="clue-mask" @click="imageClueVisible = false">
        <view class="image-clue-card" @click.stop>
          <text class="image-clue-title">图片线索</text>
          <text class="image-clue-text">{{ imageClueText }}</text>
          <view class="image-clue-btn" @click="imageClueVisible = false">知道了</view>
        </view>
      </view>
    </view>

    <view v-else-if="pageState === 'result'" class="result-view">
      <view class="result-hero" :class="{ passed: passed }">
        <text class="result-icon">{{ passed ? '🏆' : '📘' }}</text>
        <text class="result-title">{{ passed ? '本轮过关' : '继续练习' }}</text>
        <text class="result-desc">答对 {{ correctCount }}/{{ roundQuestions.length }} 题，{{ passed ? '可进入下一轮挑' : '答对 3 题即可过'}}</text>
      </view>

      <view class="reward-panel">
        <view class="reward-item">
          <text>{{ score }}</text>
          <text>本轮得分</text>
        </view>
        <view class="reward-item">
          <text>+{{ rewardPoints }}</text>
          <text>获得积分</text>
        </view>
        <view class="reward-item">
          <text>{{ accuracy }}%</text>
          <text>正确率</text>
        </view>
      </view>

      <view class="market-card">
        <view class="section-head compact">
          <view>
            <text class="section-title">积分奖励与权益</text>
            <text class="section-sub">积分可兑换商城产品，并解锁更多训练能力</text>
          </view>
        </view>
        <view class="benefit-list">
          <view v-for="benefit in benefits" :key="benefit.title" class="benefit-item">
            <text class="benefit-icon">{{ benefit.icon }}</text>
            <view>
              <text class="benefit-title">{{ benefit.title }}</text>
              <text class="benefit-desc">{{ benefit.desc }}</text>
            </view>
          </view>
        </view>
      </view>

      <view class="review-card">
        <view class="section-head compact">
          <view>
            <text class="section-title">答题复盘</text>
            <text class="section-sub">错题已自动加入本地错题本，后续可同步到后端</text>
          </view>
        </view>
        <view class="review-list">
          <view v-for="item in answerRecords" :key="item.questionId" class="review-item" :class="{ wrong: !item.correct }">
            <view class="review-status">{{ item.correct ? '' : ''}}</view>
            <view class="review-copy">
              <text class="review-title">{{ item.answer.title }} · {{ item.answer.author }}</text>
              <text class="review-sub">你的答案：{{ item.userAnswer || '未作答'}}</text>
            </view>
            <view class="review-link" @click="openReview(item)">解析</view>
          </view>
        </view>
      </view>

      <view class="result-actions">
        <view class="ghost-btn" @click="pageState = 'wrongbook'">查看错题</view>
        <view class="primary-btn" @click="startGame">再来一轮</view>
      </view>
    </view>

    <view v-else class="wrongbook-view">
      <view class="topbar">
        <view class="back-btn" @click="pageState = answerRecords.length ? 'result' : 'intro'"></view>
        <view class="top-title">
          <text class="eyebrow">错题解析</text>
          <text class="title">线索复盘</text>
        </view>
        <view class="coin-pill">{{ wrongBook.length }}</view>
      </view>

      <view v-if="wrongBook.length === 0" class="empty-card">
        <text class="empty-icon">🌟</text>
        <text class="empty-title">暂无错题</text>
        <text class="empty-desc">完成挑战后，答错或超时题目会自动记录到这里</text>
      </view>

      <view v-else class="wrong-list">
        <view v-for="item in wrongBook" :key="item.id" class="wrong-card">
          <view class="wrong-scenes">
            <view v-for="image in item.images.slice(0, 3)" :key="image.id" class="mini-scene" :style="{ background: image.bg }">
              <text>{{ image.icon }}</text>
            </view>
          </view>
          <view class="wrong-copy">
            <text class="wrong-title">{{ item.answer.title }} · {{ item.answer.author }}</text>
            <text class="wrong-poem">{{ item.answer.fullText }}</text>
            <text class="wrong-line">译文：{{ item.translation }}</text>
            <text class="wrong-line">线索：{{ item.clueReading }}</text>
          </view>
        </view>
      </view>

      <view class="intro-actions single">
        <view class="primary-btn" @click="startGame">开始新挑战</view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { generateGuessImages, getGuessQuestions } from '../../services/game'
import { getPointsBalance } from '../../services/points'

const ROUND_SIZE = 5
const QUESTION_SECONDS = 60
const PASS_COUNT = 3

const inferSceneArt = (title, subtitle, tags = []) => {
  const text = `${title}${subtitle}${tags.join('')}`
  if (/月|夜|故乡|霜/.test(text)) return 'night'
  if (/春|鸟|花|风雨|小院/.test(text)) return 'spring'
  if (/楼|黄河|登高|远望|群山/.test(text)) return 'tower'
  if (/山寺|桃花|香山|芳菲/.test(text)) return 'temple'
  if (/西湖|湖|雨|水光|山色|泛舟/.test(text)) return 'lake'
  if (/送别|孤帆|扬州|长江|黄鹤/.test(text)) return 'farewell'
  return 'poet'
}

const createScene = (id, title, subtitle, icon, bg, tags, clue) => ({
  id,
  title,
  subtitle,
  icon,
  bg,
  tags,
  clue,
  art: inferSceneArt(title, subtitle, tags),
  imageUrl: ''
})

const questionBank = ref([])
const questionLoading = ref(false)

const loadQuestionBank = async () => {
  if (questionBank.value.length > 0) return
  questionLoading.value = true
  try {
    const data = await getGuessQuestions()
    const list = Array.isArray(data) ? data : (data?.list || data?.questions || [])
    questionBank.value = list.map((item, index) => {
      const title = item.title || '未知'
      const author = item.author || '佚名'
      const content = item.content || item.fullText || ''
      const lines = content.split(/[。，,\.]/).filter(Boolean)
      return {
        id: String(item.questionId || `api-${index}`),
        theme: item.theme || title,
        difficulty: item.difficulty || 'normal',
        aiPrompt: `${author}《${title}》`,
        images: [
          createScene(`${item.questionId}-a`, title, content.slice(0, 20), '🖼️', '#C84A31', ['诗词', title], `诗题《${title}》`),
          createScene(`${item.questionId}-b`, author, lines[0] || content, '📜', '#C84A31', ['作者', author], `作者${author}`)
        ],
        hints: {
          scene: item.hint || `画面线索指向《${title}》`,
          poet: `作者是${author}`
        },
        answer: {
          title,
          author,
          dynasty: item.dynasty || '',
          line: lines[0] || content.slice(0, 30),
          fullText: content
        },
        translation: item.translation || '',
        clueReading: `关键词指向《${title}》，作者${author}`,
        options: (item.options || [title]).map((opt, oi) => ({
          id: String.fromCharCode(97 + oi),
          title: opt,
          author: opt === title ? author : '',
          line: ''
        }))
      }
    })
  } catch (e) {
    console.error('[guess] loadQuestionBank failed:', e)
  } finally {
    questionLoading.value = false
  }
}

const difficulties = [
  { id: 'easy', name: '启蒙', icon: '🌱', reward: 80, multiplier: 1, desc: '适合基础诗句记忆，线索直观'},
  { id: 'normal', name: '进阶', icon: '🔥', reward: 140, multiplier: 1.4, desc: '考察标题、作者与场景理解' },
  { id: 'hard', name: '高手', icon: '🏆', reward: 220, multiplier: 2, desc: '诗人线索与诗句画面混合判断'}
]

const imageStyles = [
  { id: 'cartoon', name: '卡通', icon: '🎭' },
  { id: 'classic', name: '古风', icon: '🏮' },
  { id: 'ink', name: '水墨', icon: '🖌️' },
  { id: 'storyboard', name: '分镜', icon: '🎬' }
]

const previewTiles = [
  { id: 'poet', icon: '📜', label: '诗人特征', className: 'amber' },
  { id: 'scene', icon: '🌙', label: '诗句场景', className: 'blue' },
  { id: 'clue', icon: '🔍', label: '线索提炼', className: 'green' },
  { id: 'reward', icon: '🏅', label: '积分奖励', className: 'rose' }
]

const rules = [
  '每轮 5 道题，每题对应 2-4 幅图片',
  '题目图片准备完成后开始 60 秒倒计时，答对 3 题及以上过关',
  '图片包含诗人相关线索和诗歌核心场景两类信息',
  '可查看两级提示：一级提示场景对应诗句，二级提示诗人关键信息，不影响得分',
  '错题自动记录，并展示诗词原文、译文与线索解读。'
]

const benefits = [
  { icon: '🛒', title: '商城兑换', desc: '积分可兑换文创、课程、训练卡等产品'},
  { icon: '🔓', title: '技能解锁', desc: '解锁自定义题库、图片风格、难度包'},
  { icon: '🎟', title: '决赛直通', desc: '区域排名前 10% 可入选诗词大会决赛名单'}
]

const pageState = ref('intro')
const selectedDifficulty = ref(difficulties[1])
const selectedStyle = ref('classic')
const wallet = ref({ points: 0, regionRankPercent: 0 })
const roundQuestions = ref([])
const currentIndex = ref(0)
const timeLeft = ref(QUESTION_SECONDS)
const score = ref(0)
const correctCount = ref(0)
const answerRecords = ref([])
const answered = ref(false)
const selectedOptionId = ref('')
const lastAnswerCorrect = ref(false)
const hintUsed = ref({ scene: false, poet: false })
const visibleHints = ref([])
const imageClueVisible = ref(false)
const imageClueText = ref('')
const isGeneratingImages = ref(false)
const wrongBook = ref(uni.getStorageSync('guessPoemWrongBook') || [])
let timer = null

const activeQuestion = computed(() => roundQuestions.value[currentIndex.value])
const activeImages = computed(() => activeQuestion.value?.images?.filter(image => image.imageUrl) || [])
const passRequirement = computed(() => PASS_COUNT)
const progressPercent = computed(() => Math.round(((currentIndex.value + 1) / ROUND_SIZE) * 100))
const isLastQuestion = computed(() => currentIndex.value >= roundQuestions.value.length - 1)
const passed = computed(() => correctCount.value >= PASS_COUNT)
const accuracy = computed(() => Math.round((correctCount.value / ROUND_SIZE) * 100))
const rewardPoints = computed(() => passed.value ? selectedDifficulty.value.reward + correctCount.value * 12 : correctCount.value * 18)
const regionProgress = computed(() => Math.min(100, Math.max(8, 100 - wallet.value.regionRankPercent * 4)))

const cloneQuestion = (question) => ({
  ...question,
  images: question.images.map(image => ({ ...image, provider: 'pending', providerLabel: '图片线索' })),
  answer: { ...question.answer },
  hints: { ...question.hints },
  options: question.options.map(option => ({ ...option }))
})

const imageBadgeText = (image) => image.providerLabel || '图片线索'

const startTimer = () => {
  clearTimer()
  timeLeft.value = QUESTION_SECONDS
  timer = setInterval(() => {
    if (timeLeft.value <= 1) {
      timeLeft.value = 0
      submitAnswer(null)
      return
    }
    timeLeft.value -= 1
  }, 1000)
}

const clearTimer = () => {
  if (timer) {
    clearInterval(timer)
    timer = null
  }
}

const startGame = async () => {
  await loadQuestionBank()
  if (!questionBank.value.length) {
    uni.showToast({ title: '题库加载失败，请稍后重试', icon: 'none', duration: 2600 })
    return
  }
  const preferred = questionBank.value.filter(item => item.difficulty === selectedDifficulty.value.id)
  const fallback = questionBank.value.filter(item => item.difficulty !== selectedDifficulty.value.id)
  roundQuestions.value = [...preferred, ...fallback].slice(0, ROUND_SIZE).map(cloneQuestion)
  currentIndex.value = 0
  score.value = 0
  correctCount.value = 0
  answerRecords.value = []
  resetQuestionState()
  uni.showLoading({ title: '准备题目中', mask: true })
  const generated = await prepareQuestionImages(0)
  uni.hideLoading()
  if (!generated) {
    uni.showToast({ title: '题目图片准备失败，请稍后重试', icon: 'none', duration: 2600 })
    return
  }
  pageState.value = 'playing'
  startTimer()
}

const buildImagePayload = (question) => ({
  questionId: parseInt(question.id, 10) || null,
  title: question.answer.title,
  author: question.answer.author,
  dynasty: question.answer.dynasty,
  fullText: question.answer.fullText,
  prompt: question.aiPrompt,
  style: selectedStyle.value,
  scenes: question.images.map(image => ({
    id: image.id,
    title: image.title,
    subtitle: image.subtitle,
    tags: image.tags,
    clue: image.clue,
    art: image.art
  }))
})

const applyGeneratedImages = (questionId, images = [], meta = {}) => {
  const providerLabel = '图片线索'
  roundQuestions.value = roundQuestions.value.map(question => {
    if (question.id !== questionId) return question
    const preparedImages = question.images.map(image => {
      const generated = images.find(item => item.id === image.id)
      if (!generated?.imageUrl) return null
      return { ...image, imageUrl: generated.imageUrl, provider: meta.source || 'server', providerLabel }
    }).filter(Boolean)
    return {
      ...question,
      images: preparedImages
    }
  })
}

const prepareQuestionImages = async (index) => {
  const question = roundQuestions.value[index]
  if (!question || isGeneratingImages.value) return false
  if (question.images.some(image => image.imageUrl)) return true

  isGeneratingImages.value = true
  try {
    console.log('[guess] generating images for question:', question.id)
    const payload = buildImagePayload(question)
    console.log('[guess] payload scenes:', JSON.stringify(payload.scenes.length))
    const data = await generateGuessImages(payload)
    console.log('[guess] response data keys:', Object.keys(data || {}).join(','))
    const images = Array.isArray(data?.images) ? data.images : []
    const generatedCount = images.filter(item => item.imageUrl).length
    console.log('[guess] images count:', images.length, 'with url:', generatedCount, 'meta.source:', data?.meta?.source)
    if (!generatedCount || data?.meta?.source !== 'ai') throw new Error('题目图片准备失败')
    applyGeneratedImages(question.id, images, data?.meta || {})
    return true
  } catch (e) {
    console.error('[guess] prepareQuestionImages error:', e.message || e)
    return false
  } finally {
    isGeneratingImages.value = false
  }
}

const resetQuestionState = () => {
  answered.value = false
  selectedOptionId.value = ''
  lastAnswerCorrect.value = false
  hintUsed.value = { scene: false, poet: false }
  visibleHints.value = []
  imageClueVisible.value = false
  imageClueText.value = ''
}

const useHint = (type) => {
  if (!activeQuestion.value || hintUsed.value[type]) return
  hintUsed.value = { ...hintUsed.value, [type]: true }
  const label = type === 'scene' ? '一级提示' : '二级提示'
  visibleHints.value.push({ type, label, text: activeQuestion.value.hints[type] })
}

const openImageClue = (image) => {
  imageClueText.value = image.clue
  imageClueVisible.value = true
}

const selectOption = (option) => {
  if (answered.value) return
  submitAnswer(option)
}

const submitAnswer = (option) => {
  if (answered.value || !activeQuestion.value) return
  clearTimer()
  answered.value = true
  selectedOptionId.value = option?.id || ''

  const answer = activeQuestion.value.answer
  const isCorrect = Boolean(option && option.title === answer.title && option.author === answer.author)
  lastAnswerCorrect.value = isCorrect

  if (isCorrect) {
    const timeBonus = timeLeft.value * selectedDifficulty.value.multiplier
    const earned = Math.round(100 * selectedDifficulty.value.multiplier + timeBonus)
    score.value += earned
    correctCount.value += 1
  }

  const record = {
    questionId: activeQuestion.value.id,
    correct: isCorrect,
    userAnswer: option ? `${option.title} · ${option.author}` : '超时未作答',
    answer,
    images: activeQuestion.value.images,
    translation: activeQuestion.value.translation,
    clueReading: activeQuestion.value.clueReading,
    usedHints: { ...hintUsed.value },
    style: selectedStyle.value,
    difficulty: selectedDifficulty.value.id,
    answeredAt: Date.now()
  }
  answerRecords.value.push(record)

  if (!isCorrect) {
    saveWrongQuestion(activeQuestion.value)
  }
}

const saveWrongQuestion = (question) => {
  const next = [question, ...wrongBook.value.filter(item => item.id !== question.id)].slice(0, 30)
  wrongBook.value = next
  uni.setStorageSync('guessPoemWrongBook', next)
}

const getOptionClass = (option) => {
  if (!answered.value) return selectedOptionId.value === option.id ? 'selected' : ''
  const isRight = option.title === activeQuestion.value.answer.title && option.author === activeQuestion.value.answer.author
  if (isRight) return 'right'
  if (selectedOptionId.value === option.id) return 'wrong'
  return 'muted'
}

const nextQuestion = async () => {
  if (isLastQuestion.value) {
    finishRound()
    return
  }
  const nextIndex = currentIndex.value + 1
  uni.showLoading({ title: '准备下一题', mask: true })
  const generated = await prepareQuestionImages(nextIndex)
  uni.hideLoading()
  if (!generated) {
    uni.showToast({ title: '题目图片准备失败，请稍后重试', icon: 'none', duration: 2600 })
    return
  }
  currentIndex.value = nextIndex
  resetQuestionState()
  startTimer()
}

const finishRound = () => {
  clearTimer()
  wallet.value.points += rewardPoints.value
  const payload = {
    roundId: `local-${Date.now()}`,
    difficulty: selectedDifficulty.value.id,
    imageStyle: selectedStyle.value,
    score: score.value,
    rewardPoints: rewardPoints.value,
    correctCount: correctCount.value,
    passed: passed.value,
    records: answerRecords.value,
    createdAt: Date.now()
  }
  const history = uni.getStorageSync('guessPoemHistory') || []
  uni.setStorageSync('guessPoemHistory', [payload, ...history].slice(0, 20))
  pageState.value = 'result'
}

const openReview = (item) => {
  uni.showModal({
    title: `${item.answer.title} · ${item.answer.author}`,
    content: `${item.answer.fullText}\n\n译文。{item.translation}\n\n线索。{item.clueReading}`,
    showCancel: false,
    confirmText: '知道'})
}

const confirmExit = () => {
  uni.showModal({
    title: '退出本轮？',
    content: '当前答题进度不会计入成绩',
    confirmText: '退',
    cancelText: '继续答题',
    success: (res) => {
      if (res.confirm) {
        clearTimer()
        pageState.value = 'intro'
      }
    }
  })
}

const goBack = () => {
  clearTimer()
  uni.navigateBack({ fail: () => uni.reLaunch({ url: '/pages/home/index' }) })
}

onUnmounted(() => {
  clearTimer()
})

const loadWallet = async () => {
  try {
    const balance = await getPointsBalance()
    wallet.value.points = Number(balance) || 0
  } catch (e) {}
}

onMounted(() => {
  loadWallet()
})
</script>

<style lang="scss" scoped>
.guess-page {
  min-height: 100vh;
  background: #F5F0E8;
  color: #4A3B32;
  box-sizing: border-box;
}

.intro-view,
.play-view,
.result-view,
.wrongbook-view {
  min-height: 100vh;
  padding: 28rpx 28rpx 44rpx;
  box-sizing: border-box;
}

.topbar,
.battle-header,
.section-head,
.difficulty-top,
.question-meta,
.answer-head,
.explain-head,
.intro-actions,
.result-actions,
.quick-stats,
.review-item,
.benefit-item {
  display: flex;
  align-items: center;
}

.topbar,
.battle-header,
.section-head,
.intro-actions,
.result-actions {
  justify-content: space-between;
}

.back-btn {
  width: 72rpx;
  height: 72rpx;
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.82);
  color: #5B4638;
  font-size: 52rpx;
  line-height: 62rpx;
  text-align: center;
  box-shadow: 0 12rpx 30rpx rgba(15, 23, 42, 0.1);
}

.back-btn.light {
  background: rgba(255, 255, 255, 0.2);
  color: #F5EDE0;
}

.top-title {
  flex: 1;
  margin-left: 22rpx;
}

.eyebrow,
.section-sub,
.hero-kicker,
.hero-desc,
.difficulty-desc,
.rule-text,
.unlock-desc,
.round-sub,
.answer-note,
.explain-sub,
.result-desc,
.benefit-desc,
.review-sub,
.wrong-line,
.empty-desc {
  display: block;
  color: #7A6E64;
  font-size: 24rpx;
  line-height: 1.55;
}

.title,
.hero-title,
.section-title,
.difficulty-name,
.unlock-title,
.question-title,
.option-title,
.explain-title,
.result-title,
.benefit-title,
.review-title,
.wrong-title,
.empty-title {
  display: block;
  color: #5B4638;
  font-weight: 800;
  line-height: 1.35;
}

.title {
  font-size: 42rpx;
}

.coin-pill,
.section-badge,
.target-chip {
  border-radius: 999rpx;
  background: #EDE8E0;
  color: #C84A31;
  font-size: 24rpx;
  font-weight: 700;
  padding: 12rpx 20rpx;
  box-shadow: inset 0 0 0 2rpx rgba(251, 146, 60, 0.16);
}

.hero-card,
.mode-card,
.ai-card,
.rules-card,
.unlock-card,
.question-card,
.answer-card,
.explain-card,
.market-card,
.review-card,
.empty-card,
.wrong-card,
.progress-panel {
  position: relative;
  margin-top: 28rpx;
  border-radius: 36rpx;
  background: rgba(255, 255, 255, 0.86);
  box-shadow: 0 20rpx 52rpx rgba(15, 23, 42, 0.1);
  overflow: hidden;
}

.hero-card {
  padding: 38rpx;
  background: #C84A31;
  border-left: 12rpx solid #D9B26F;
}

.hero-glow {
  position: absolute;
  right: -80rpx;
  top: -80rpx;
  width: 260rpx;
  height: 260rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.18);
}

.hero-copy {
  position: relative;
  z-index: 1;
}

.hero-kicker,
.hero-title,
.hero-desc {
  color: #F5EDE0;
}

.hero-kicker {
  opacity: 0.78;
}

.hero-title {
  margin-top: 12rpx;
  font-size: 48rpx;
  letter-spacing: 1rpx;
}

.hero-desc {
  margin-top: 16rpx;
  opacity: 0.86;
}

.hero-board {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
  margin-top: 34rpx;
}

.preview-tile {
  min-height: 140rpx;
  padding: 22rpx;
  border-radius: 28rpx;
  background: rgba(255, 255, 255, 0.16);
  border: 2rpx solid rgba(255, 255, 255, 0.2);
  box-sizing: border-box;
}

.preview-icon,
.preview-label {
  display: block;
  color: #F5EDE0;
}

.preview-icon {
  font-size: 46rpx;
}

.preview-label {
  margin-top: 12rpx;
  font-size: 24rpx;
  font-weight: 700;
}

.mode-card,
.ai-card,
.rules-card,
.market-card,
.review-card {
  padding: 28rpx;
}

.section-title {
  font-size: 32rpx;
}

.section-head.compact {
  align-items: flex-start;
}

.difficulty-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  margin-top: 24rpx;
}

.difficulty-card {
  min-height: 210rpx;
  padding: 20rpx;
  border-radius: 28rpx;
  background: #EDE8E0;
  border: 2rpx solid transparent;
  box-sizing: border-box;
}

.difficulty-card.active {
  background: #EDE8E0;
  border-color: #A09387;
  box-shadow: 0 12rpx 28rpx rgba(6, 182, 212, 0.16);
}

.difficulty-top {
  justify-content: space-between;
}

.difficulty-icon {
  font-size: 42rpx;
}

.difficulty-reward {
  color: #B8703A;
  font-size: 22rpx;
  font-weight: 800;
}

.difficulty-name {
  margin-top: 18rpx;
  font-size: 28rpx;
}

.difficulty-desc {
  margin-top: 8rpx;
  font-size: 22rpx;
}

.style-switch {
  display: flex;
  gap: 14rpx;
  flex-wrap: wrap;
  margin-top: 22rpx;
}

.style-chip {
  padding: 14rpx 22rpx;
  border-radius: 999rpx;
  background: #EDE8E0;
  color: #7A6E64;
  font-size: 24rpx;
  font-weight: 700;
}

.style-chip.active {
  background: #5B4638;
  color: #F5EDE0;
}

.rule-list {
  margin-top: 18rpx;
}

.rule-item {
  display: flex;
  align-items: flex-start;
  margin-top: 14rpx;
}

.rule-dot {
  flex-shrink: 0;
  width: 12rpx;
  height: 12rpx;
  margin: 14rpx 14rpx 0 0;
  border-radius: 50%;
  background: #14b8a6;
}

.unlock-card {
  display: flex;
  align-items: center;
  gap: 24rpx;
  padding: 28rpx;
  background: #FFF7EA;
  border: 2rpx solid #E7C6A1;
  box-shadow: 0 12rpx 28rpx rgba(91, 70, 56, 0.1);
}

.unlock-left {
  flex: 1;
}

.unlock-title {
  display: block;
  color: #3F2D22;
  font-size: 30rpx;
  font-weight: 900;
}

.unlock-desc {
  display: block;
  margin-top: 12rpx;
  color: #6F5140;
  font-size: 25rpx;
  line-height: 1.55;
  font-weight: 700;
}

.rank-track,
.progress-track {
  height: 16rpx;
  margin-top: 20rpx;
  border-radius: 999rpx;
  background: #E8D3BC;
  overflow: hidden;
}

.rank-fill,
.progress-fill {
  height: 100%;
  border-radius: inherit;
  background: #C84A31;
}

.unlock-card .rank-fill {
  background: linear-gradient(90deg, #D97706 0%, #C84A31 100%);
}

.unlock-score {
  width: 140rpx;
  text-align: right;
}

.unlock-score text:first-child {
  display: block;
  color: #C84A31;
  font-size: 42rpx;
  font-weight: 900;
}

.unlock-score text:last-child {
  color: #5B4638;
  font-size: 22rpx;
  font-weight: 800;
}

.intro-actions,
.result-actions {
  gap: 20rpx;
  margin-top: 28rpx;
}

.intro-actions.single {
  justify-content: center;
}

.ghost-btn,
.primary-btn,
.next-btn,
.image-clue-btn {
  height: 92rpx;
  border-radius: 30rpx;
  text-align: center;
  line-height: 92rpx;
  font-size: 30rpx;
  font-weight: 800;
}

.ghost-btn {
  flex: 1;
  background: rgba(255, 255, 255, 0.9);
  color: #5B4638;
  box-shadow: 0 12rpx 28rpx rgba(15, 23, 42, 0.08);
}

.primary-btn,
.next-btn,
.image-clue-btn {
  flex: 1;
  background: #C84A31;
  color: #F5EDE0;
  box-shadow: 0 16rpx 36rpx rgba(14, 165, 233, 0.26);
}

.battle-header {
  padding: 22rpx;
  border-radius: 34rpx;
  background: #C84A31;
  color: #F5EDE0;
}

.round-copy {
  flex: 1;
  margin-left: 18rpx;
}

.round-name {
  display: block;
  font-size: 32rpx;
  font-weight: 900;
}

.round-sub {
  color: rgba(255, 255, 255, 0.75);
}

.timer {
  width: 104rpx;
  height: 104rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.15);
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.timer text:first-child {
  font-size: 38rpx;
  font-weight: 900;
  line-height: 1;
}

.timer text:last-child {
  font-size: 20rpx;
  opacity: 0.72;
}

.timer.danger {
  background: #C84A31;
}

.progress-panel {
  padding: 24rpx;
}

.quick-stats {
  justify-content: space-between;
  margin-top: 16rpx;
  color: #7A6E64;
  font-size: 24rpx;
}

.question-card,
.answer-card,
.explain-card {
  padding: 26rpx;
}

.question-meta {
  justify-content: space-between;
  margin-bottom: 22rpx;
}

.question-label {
  display: block;
  color: #627487;
  font-size: 24rpx;
  font-weight: 800;
}

.question-title {
  font-size: 30rpx;
}

.image-swiper {
  height: 430rpx;
  border-radius: 32rpx;
  overflow: hidden;
}

.scene-card {
  position: relative;
  height: 430rpx;
  border-radius: 32rpx;
  overflow: hidden;
  background: linear-gradient(135deg, #2B2A26, #4B4338);
}

.real-scene-image {
  position: absolute;
  z-index: 1;
  inset: 0;
  width: 100%;
  height: 100%;
}

.real-scene-image ~ .scene-content,
.real-scene-image ~ .scene-tags {
  text-shadow: 0 4rpx 18rpx rgba(15, 23, 42, 0.42);
}

.ai-image-badge {
  position: absolute;
  z-index: 3;
  right: 24rpx;
  top: 24rpx;
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  background: rgba(35, 28, 24, .48);
  color: #fff8ea;
  font-size: 21rpx;
  font-weight: 900;
}

.scene-content {
  position: absolute;
  z-index: 3;
  left: 40rpx;
  right: 40rpx;
  top: 52rpx;
}

.scene-icon {
  display: block;
  font-size: 96rpx;
}

.scene-title {
  display: block;
  margin-top: 18rpx;
  color: #F5EDE0;
  font-size: 44rpx;
  font-weight: 900;
}

.scene-subtitle {
  display: block;
  margin-top: 10rpx;
  color: rgba(255, 255, 255, 0.86);
  font-size: 26rpx;
}

.scene-tags {
  position: absolute;
  z-index: 3;
  left: 34rpx;
  right: 34rpx;
  bottom: 34rpx;
  display: flex;
  gap: 12rpx;
  flex-wrap: wrap;
}

.scene-tags text {
  padding: 10rpx 18rpx;
  border-radius: 999rpx;
  background: rgba(255, 255, 255, 0.22);
  color: #F5EDE0;
  font-size: 22rpx;
}

.clue-strip {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16rpx;
  margin-top: 20rpx;
}

.clue-pill {
  padding: 20rpx;
  border-radius: 26rpx;
  background: #EDE8E0;
}

.clue-pill.author {
  background: #EDE8E0;
}

.clue-pill text:first-child,
.clue-pill text:last-child {
  display: block;
}

.clue-pill text:first-child {
  color: #5F755F;
  font-size: 24rpx;
  font-weight: 900;
}

.clue-pill text:last-child {
  margin-top: 8rpx;
  color: #7A6E64;
  font-size: 22rpx;
}

.hint-panel {
  margin-top: 18rpx;
  padding: 20rpx;
  border-radius: 26rpx;
  background: #EDE8E0;
}

.hint-line + .hint-line {
  margin-top: 14rpx;
}

.hint-type {
  display: block;
  color: #627487;
  font-size: 22rpx;
  font-weight: 900;
}

.hint-text {
  display: block;
  margin-top: 6rpx;
  color: #5B4638;
  font-size: 25rpx;
  line-height: 1.55;
}

.answer-head {
  justify-content: space-between;
  margin-bottom: 18rpx;
}

.option-card {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 22rpx;
  border-radius: 28rpx;
  background: #EDE8E0;
  border: 3rpx solid transparent;
  margin-top: 16rpx;
}

.option-card.selected {
  border-color: #627487;
}

.option-card.right {
  background: #E7EFE5;
  border-color: #6B8F71;
}

.option-card.wrong {
  background: #fee2e2;
  border-color: #C84A31;
}

.option-card.muted {
  opacity: 0.55;
}

.option-main {
  flex: 1;
  min-width: 0;
}

.option-title {
  font-size: 30rpx;
}

.option-line {
  display: block;
  margin-top: 8rpx;
  color: #7A6E64;
  font-size: 24rpx;
  line-height: 1.45;
}

.option-author {
  margin-left: 18rpx;
  color: #5B4638;
  font-size: 24rpx;
  font-weight: 800;
}

.explain-head {
  align-items: flex-start;
}

.explain-icon {
  width: 64rpx;
  height: 64rpx;
  margin-right: 18rpx;
  border-radius: 50%;
  background: #5B4638;
  color: #F5EDE0;
  text-align: center;
  line-height: 64rpx;
  font-size: 34rpx;
  font-weight: 900;
}

.poem-box {
  margin-top: 20rpx;
  padding: 24rpx;
  border-radius: 26rpx;
  background: #C84A31;
  color: #C84A31;
  font-size: 30rpx;
  line-height: 1.8;
  font-weight: 700;
}

.analysis-grid {
  margin-top: 18rpx;
}

.analysis-item {
  padding: 18rpx 0;
  border-top: 2rpx solid #EDE8E0;
}

.analysis-item text:first-child {
  display: block;
  color: #627487;
  font-size: 24rpx;
  font-weight: 900;
}

.analysis-item text:last-child {
  display: block;
  margin-top: 8rpx;
  color: #7A6E64;
  font-size: 25rpx;
  line-height: 1.6;
}

.next-btn {
  margin-top: 20rpx;
}

.clue-mask {
  position: fixed;
  inset: 0;
  z-index: 50;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 40rpx;
  background: rgba(15, 23, 42, 0.45);
  box-sizing: border-box;
}

.image-clue-card {
  width: 100%;
  padding: 34rpx;
  border-radius: 36rpx;
  background: #fff;
  box-shadow: 0 28rpx 80rpx rgba(15, 23, 42, 0.22);
}

.image-clue-title {
  display: block;
  color: #5B4638;
  font-size: 34rpx;
  font-weight: 900;
}

.image-clue-text {
  display: block;
  margin-top: 18rpx;
  color: #7A6E64;
  font-size: 28rpx;
  line-height: 1.65;
}

.image-clue-btn {
  margin-top: 28rpx;
}

.result-hero {
  padding: 46rpx 30rpx;
  border-radius: 40rpx;
  background: #C84A31;
  text-align: center;
  box-shadow: 0 22rpx 54rpx rgba(15, 23, 42, 0.16);
}

.result-hero.passed {
  background: #C84A31;
}

.result-icon {
  display: block;
  font-size: 84rpx;
}

.result-title,
.result-desc {
  color: #F5EDE0;
}

.result-title {
  margin-top: 16rpx;
  font-size: 46rpx;
}

.result-desc {
  margin-top: 10rpx;
  opacity: 0.82;
}

.reward-panel {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
  margin-top: 24rpx;
}

.reward-item {
  padding: 26rpx 12rpx;
  border-radius: 30rpx;
  background: rgba(255, 255, 255, 0.9);
  text-align: center;
  box-shadow: 0 14rpx 34rpx rgba(15, 23, 42, 0.08);
}

.reward-item text:first-child {
  display: block;
  color: #5B4638;
  font-size: 38rpx;
  font-weight: 900;
}

.reward-item text:last-child {
  display: block;
  margin-top: 8rpx;
  color: #7A6E64;
  font-size: 22rpx;
}

.benefit-item {
  align-items: flex-start;
  padding: 20rpx 0;
  border-top: 2rpx solid #EDE8E0;
}

.benefit-icon {
  width: 66rpx;
  height: 66rpx;
  margin-right: 18rpx;
  border-radius: 22rpx;
  background: #ffedd5;
  text-align: center;
  line-height: 66rpx;
  font-size: 34rpx;
}

.benefit-title {
  font-size: 28rpx;
}

.review-list {
  margin-top: 16rpx;
}

.review-item {
  padding: 18rpx 0;
  border-top: 2rpx solid #EDE8E0;
}

.review-status {
  width: 54rpx;
  height: 54rpx;
  margin-right: 16rpx;
  border-radius: 50%;
  background: #E7EFE5;
  color: #6B8F71;
  line-height: 54rpx;
  text-align: center;
  font-weight: 900;
}

.review-item.wrong .review-status {
  background: #fee2e2;
  color: #C84A31;
}

.review-copy {
  flex: 1;
}

.review-link {
  color: #627487;
  font-size: 24rpx;
  font-weight: 800;
}

.empty-card {
  padding: 70rpx 34rpx;
  text-align: center;
}

.empty-icon {
  display: block;
  font-size: 90rpx;
}

.empty-title {
  margin-top: 18rpx;
  font-size: 36rpx;
}

.empty-desc {
  margin-top: 10rpx;
}

.wrong-list {
  margin-top: 26rpx;
}

.wrong-card {
  padding: 24rpx;
}

.wrong-card + .wrong-card {
  margin-top: 20rpx;
}

.wrong-scenes {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 12rpx;
}

.mini-scene {
  height: 120rpx;
  border-radius: 24rpx;
  text-align: center;
  line-height: 120rpx;
}

.mini-scene text {
  font-size: 48rpx;
}

.wrong-copy {
  margin-top: 18rpx;
}

.wrong-title {
  font-size: 30rpx;
}

.wrong-poem {
  display: block;
  margin-top: 12rpx;
  color: #C84A31;
  font-size: 28rpx;
  line-height: 1.65;
  font-weight: 800;
}

.wrong-line {
  margin-top: 10rpx;
}

@media screen and (min-width: 768px) {
  .guess-page {
    display: flex;
    justify-content: center;
  }

  .intro-view,
  .play-view,
  .result-view,
  .wrongbook-view {
    width: 750rpx;
  }
}
</style>

