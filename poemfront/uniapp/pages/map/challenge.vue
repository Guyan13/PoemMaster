<template>
  <view class="challenge-page">
    <view class="header-card">
      <view class="back-btn" @click="goBack">‹</view>
      <view>
        <text class="header-title">{{ pageTitle }}</text>
        <text class="header-sub">{{ isInChallenge ? `${currentCity.name} · ${getDifficultyText(currentCity.difficulty)}` : '5-8题攻防闯关 · 占领诗词名城' }}</text>
      </view>
    </view>

    <view v-if="isInChallenge" class="battle-view">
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
    </view>

    <scroll-view v-else scroll-y class="city-section">
      <view class="filter-row">
        <view v-for="filter in difficultyFilters" :key="filter.value" class="filter-chip" :class="{ active: activeDifficulty === filter.value }" @click="activeDifficulty = filter.value">
          {{ filter.label }}
        </view>
      </view>

      <view v-for="city in filteredCities" :key="city.id" class="city-card" @click="startChallenge(city)">
        <view class="city-left">
          <view class="city-icon">{{ city.icon }}</view>
          <view class="city-body">
            <text class="city-name">{{ city.name }}</text>
            <text class="city-verse">{{ city.poem }}</text>
            <text class="city-owner">{{ getCityOwnerText(city) }}</text>
          </view>
        </view>
        <view class="city-right">
          <text>{{ city.questionCount }}题</text>
          <view :class="getCityActionType(city)">{{ getCityActionText(city) }}</view>
        </view>
      </view>
    </scroll-view>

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
import { finishChallenge as finishChallengeApi, getCityList, getMyTeam, startCityChallenge, submitChallengeAnswer } from '../../services/map'
import { addUserPoints, getUserArrayStorage, getUserStorage, setUserStorage } from '../../utils/user-storage'

const isInChallenge = ref(false)
const showResultModal = ref(false)
const challengeSuccess = ref(false)
const currentIndex = ref(0)
const selectedOption = ref(null)
const showResult = ref(false)
const currentScore = ref(0)
const remainingTime = ref(600)
const activeDifficulty = ref('all')
const usedTime = ref(0)
const challengeId = ref('')
const answerResult = ref({ isCorrect: false, correctIndex: -1, explanation: '' })
const initialCityId = ref('')
const matchId = ref('')
const teamId = ref('')
const actionMode = ref('occupy')
const autoStart = ref(false)
const remoteChallengeStarted = ref(false)
const challengeContext = ref(null)
const matchSnapshot = ref(null)
let timer = null

const syncTeamFromBackend = async () => {
  try {
    const my = await getMyTeam()
    if (my?.team) {
      setUserStorage('mapTeamSnapshot', {
        name: my.team.name || teamName.value,
        cityCount: my.team.cityCount || 0,
        defense: my.team.defense || 0,
        totalPoints: my.team.totalPoints || 0,
        updatedAt: Date.now()
      })
    }
  } catch (e) {}
}

onMounted(async () => {
  await loadCities()
  syncTeamFromBackend()
  if (autoStart.value && isInChallenge.value) {
    await loadRemoteChallenge(currentCity.value)
    return
  }
  if (initialCityId.value && autoStart.value && !isInChallenge.value) {
    const contextCity = challengeContext.value?.city && String(challengeContext.value.city.id) === String(initialCityId.value)
      ? challengeContext.value.city
      : null
    const city = contextCity || cities.value.find(item => String(item.id) === String(initialCityId.value))
    if (city) startChallenge(normalizeCity(city, 0))
  }
})
onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style lang="scss" scoped>
.challenge-page { min-height: 100vh; padding: 24rpx; background: #f4eadb; box-sizing: border-box; color: #3d2817; }
.header-card,.status-bar,.team-strip,.question-card,.city-card,.modal-card { border-radius: 32rpx; box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.header-card { display: flex; align-items: center; gap: 18rpx; padding: 28rpx; background: linear-gradient(135deg,#3f4e5d,#8e3f2b); color: #fff8e8; }
.back-btn { width: 68rpx; height: 68rpx; border-radius: 22rpx; background: rgba(255,255,255,.16); text-align: center; line-height: 62rpx; font-size: 50rpx; font-weight: 900; }
.header-title,.header-sub,.status-bar text,.team-strip text,.q-text,.city-name,.city-verse,.city-owner,.city-right text,.modal-title,.modal-city,.modal-desc,.modal-stats text,.explain-box text { display: block; }
.header-title { font-size: 40rpx; font-weight: 900; }
.header-sub { margin-top: 6rpx; color: rgba(255,255,255,.76); font-size: 24rpx; }
.status-bar { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12rpx; margin-top: 22rpx; padding: 22rpx; background: #fff8e8; }
.status-bar view { text-align: center; }
.status-bar text:first-child { color: #8e3f2b; font-size: 32rpx; font-weight: 900; }
.status-bar text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.team-strip { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; margin-top: 18rpx; padding: 20rpx; background: #fff; }
.team-avatars { display: flex; gap: 8rpx; }
.team-avatar { width: 48rpx; height: 48rpx; border-radius: 50%; background: #e7efe5; color: #4f6b4f; text-align: center; line-height: 48rpx; font-size: 20rpx; font-weight: 900; }
.team-avatar.answering { background: #f2dfd2; color: #8e3f2b; }
.team-strip text { flex: 1; color: #3d2817; font-size: 25rpx; font-weight: 900; }
.question-card { margin-top: 22rpx; padding: 30rpx; background: rgba(255,255,255,.94); }
.q-header,.action-row,.city-card,.city-left,.city-right,.modal-actions { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.q-num,.q-badge { padding: 10rpx 16rpx; border-radius: 999rpx; background: #f2dfd2; color: #8e3f2b; font-size: 23rpx; font-weight: 900; }
.q-text { margin-top: 28rpx; color: #2f241a; font-size: 36rpx; line-height: 1.55; font-weight: 900; }
.options-wrap { margin-top: 26rpx; }
.opt-item { display: flex; align-items: center; gap: 16rpx; margin-top: 14rpx; padding: 22rpx; border-radius: 24rpx; background: #f4eadb; }
.opt-item.selected { background: #dfe8e1; }
.opt-item.correct { background: #dcefd8; }
.opt-item.wrong { background: #f2dfd2; }
.opt-marker { flex-shrink: 0; width: 46rpx; height: 46rpx; border-radius: 16rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 46rpx; font-size: 22rpx; font-weight: 900; }
.opt-text { color: #3d2817; font-size: 27rpx; font-weight: 800; }
.explain-box { margin-top: 22rpx; padding: 20rpx; border-radius: 22rpx; background: #fff8e8; }
.explain-box text:first-child { color: #8e3f2b; font-size: 27rpx; font-weight: 900; }
.explain-box text:last-child { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.action-row { margin-top: 24rpx; }
.btn-primary,.btn-ghost { flex: 1; height: 84rpx; border-radius: 26rpx; text-align: center; line-height: 84rpx; font-size: 28rpx; font-weight: 900; }
.btn-primary { background: #8e3f2b; color: #fff8e8; }
.btn-primary.disabled { opacity: .45; }
.btn-ghost { background: #3f4e5d; color: #fff8e8; }
.city-section { height: calc(100vh - 150rpx); margin-top: 22rpx; }
.filter-row { display: flex; gap: 12rpx; overflow-x: auto; margin-bottom: 18rpx; }
.filter-chip { flex-shrink: 0; padding: 14rpx 20rpx; border-radius: 999rpx; background: #fff; color: #7b6a58; font-size: 24rpx; font-weight: 800; }
.filter-chip.active { background: #3f4e5d; color: #fff8e8; }
.city-card { margin-bottom: 18rpx; padding: 24rpx; background: rgba(255,255,255,.94); }
.city-left { flex: 1; justify-content: flex-start; min-width: 0; }
.city-icon { flex-shrink: 0; width: 78rpx; height: 78rpx; border-radius: 24rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 78rpx; font-size: 28rpx; font-weight: 900; }
.city-body { flex: 1; min-width: 0; }
.city-name { font-size: 31rpx; font-weight: 900; }
.city-verse,.city-owner { margin-top: 7rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.4; }
.city-right { flex-direction: column; align-items: flex-end; }
.city-right text { color: #8e3f2b; font-size: 24rpx; font-weight: 900; }
.city-right view { padding: 10rpx 18rpx; border-radius: 999rpx; background: #4f6b4f; color: #fff8e8; font-size: 23rpx; font-weight: 900; }
.city-right view.occupy { background: #d69b38; }
.city-right view.attack { background: #8e3f2b; }
.city-right view.defense { background: #4f6b4f; }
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
