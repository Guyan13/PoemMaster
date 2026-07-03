import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { startExam, submitAnswer, finishExam, getLevelProgress } from '../services/level'

export const useLevelStore = defineStore('level', () => {
  const currentLevel = ref(0)
  const currentExam = ref(null)
  const currentQuestionIndex = ref(0)
  const questions = ref([])
  const answers = ref({})
  const timeSpent = ref(0)
  const isExamMode = ref(false)
  const progress = ref({
    level: 0,
    experience: 0,
    totalQuestions: 0,
    correctQuestions: 0
  })

  const currentQuestion = computed(() => questions.value[currentQuestionIndex.value])
  const progressPercent = computed(() => {
    if (questions.value.length === 0) return 0
    return Math.round((currentQuestionIndex.value / questions.value.length) * 100)
  })

  const startLevelExam = async (level) => {
    currentLevel.value = level
    const result = await startExam(level)
    currentExam.value = result
    questions.value = result.questions
    currentQuestionIndex.value = 0
    answers.value = {}
    timeSpent.value = 0
    isExamMode.value = true
    return result
  }

  const answerQuestion = async (questionId, answer) => {
    answers.value[questionId] = { answer, timeSpent: Date.now() }
    if (currentExam.value) {
      await submitAnswer(currentExam.value.id, questionId, answer)
    }
    return true
  }

  const nextQuestion = () => {
    if (currentQuestionIndex.value < questions.value.length - 1) {
      currentQuestionIndex.value++
      return true
    }
    return false
  }

  const prevQuestion = () => {
    if (currentQuestionIndex.value > 0) {
      currentQuestionIndex.value--
      return true
    }
    return false
  }

  const jumpToQuestion = (index) => {
    if (index >= 0 && index < questions.value.length) {
      currentQuestionIndex.value = index
      return true
    }
    return false
  }

  const finishLevelExam = async () => {
    if (!currentExam.value) return null
    const result = await finishExam(currentExam.value.id)
    isExamMode.value = false
    return result
  }

  const loadProgress = async () => {
    const result = await getLevelProgress()
    progress.value = result
    currentLevel.value = result.level
    return result
  }

  const resetExam = () => {
    currentExam.value = null
    questions.value = []
    currentQuestionIndex.value = 0
    answers.value = {}
    timeSpent.value = 0
    isExamMode.value = false
  }

  return {
    currentLevel,
    currentExam,
    currentQuestionIndex,
    questions,
    answers,
    timeSpent,
    isExamMode,
    progress,
    currentQuestion,
    progressPercent,
    startLevelExam,
    answerQuestion,
    nextQuestion,
    prevQuestion,
    jumpToQuestion,
    finishLevelExam,
    loadProgress,
    resetExam
  }
})