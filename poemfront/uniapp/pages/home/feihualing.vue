<template>
  <view class="feihua-page">
    <view v-if="viewState === 'main'" class="main-view">
      <view class="white-card" style="margin-top: 0;">
        <text class="card-title">选择对战关键</text>
        <view class="keyword-grid">
          <view
            v-for="kw in keywords"
            :key="kw"
            class="keyword-pill"
            :class="{ active: selectedKeyword === kw }"
            @click="selectedKeyword = kw"
          >
            {{ kw }}
          </view>
        </view>
        <view class="custom-row">
          <input
            v-model="customKeyword"
            class="custom-input"
            placeholder="自定义关键字..."
            maxlength="1"
          />
          <view class="use-button" @click="setCustomKeyword">使用</view>
        </view>
      </view>

      <view class="white-card">
        <text class="card-title">选择对战模式</text>
        <view class="mode-list">
          <view
            v-for="mode in battleModes"
            :key="mode.id"
            class="mode-item"
            :class="{ active: selectedMode === mode.id }"
            @click="selectedMode = mode.id"
          >
            <view class="mode-icon" :class="mode.className">{{ mode.icon }}</view>
            <view class="mode-copy">
              <text class="mode-name">{{ mode.name }}</text>
              <text class="mode-desc">{{ mode.description }}</text>
            </view>
            <text v-if="selectedMode === mode.id" class="check-mark"></text>
          </view>
        </view>
      </view>

      <view class="start-button" :class="{ disabled: isCooling }" @click="startBattle">
        {{ startButtonText }}
      </view>

      <view class="collection-entry" @click="openCollection">
        <view class="entry-left">
          <text class="entry-icon">📚</text>
          <view>
            <text class="entry-title">佳句</text>
            <text class="entry-desc">分类整理，支持搜索背</text>
          </view>
        </view>
        <text class="entry-link">查看 </text>
      </view>
    </view>

    <view v-else-if="viewState === 'aiSelect'" class="ai-select-view">
      <view class="page-title-wrap">
        <view class="page-title-line">
          <text class="page-title-icon">🤖</text>
          <text class="page-title">AI对战</text>
        </view>
        <text class="page-subtitle">选择AI难度，开始对</text>
      </view>

      <view class="white-card ai-master-card">
        <view class="ai-avatar">🤖</view>
        <text class="ai-name">诗词AI大师</text>
        <text class="ai-desc">精通中华五千年诗词</text>
        <text class="ai-provider" :class="{ fallback: !aiProviderStatus.configured }">{{ aiProviderText }}</text>
      </view>

      <view class="white-card">
        <text class="card-title center">选择挑战难度</text>
        <view class="mode-list">
          <view
            v-for="level in aiLevels"
            :key="level.id"
            class="mode-item ai-level"
            :class="{ active: selectedAiLevel.id === level.id }"
            @click="selectedAiLevel = level"
          >
            <view class="ai-level-icon" :class="level.className">{{ level.icon }}</view>
            <view class="mode-copy">
              <text class="mode-name">{{ level.name }}</text>
              <text class="mode-desc">{{ level.description }}</text>
              <text class="level-hint">{{ level.hint }}</text>
            </view>
            <text v-if="selectedAiLevel.id === level.id" class="ai-check"></text>
          </view>
        </view>
      </view>

      <view class="white-card keyword-display">
        <text class="keyword-label">对战关键</text>
        <text class="keyword-big">「{{ selectedKeyword }}」</text>
      </view>

      <view class="ai-start-button" @click="startAiBattle">开始对</view>
      <view class="back-button" @click="backToMain">返回</view>
    </view>

    <view v-else-if="viewState === 'matching'" class="matching-view">
      <view class="matching-hero">
        <view class="matching-radar">
          <view class="radar-ring one"></view>
          <view class="radar-ring two"></view>
          <view class="radar-core">{{ currentMode.icon }}</view>
        </view>
        <text class="matching-title">{{ matchFound ? '匹配成功' : '正在匹配诗友' }}</text>
        <text class="matching-desc">{{ matchStatusText }}</text>
      </view>

      <view class="match-state-card">
        <view class="match-state-row">
          <text class="state-label">对战模式</text>
          <text class="state-value">{{ currentMode.name }}</text>
        </view>
        <view class="match-state-row">
          <text class="state-label">关键</text>
          <text class="state-value primary">{{ selectedKeyword }}</text>
        </view>
        <view class="match-state-row">
          <text class="state-label">匹配</text>
          <text class="state-value">{{ matchPoolLabel }}</text>
        </view>
        <view class="match-progress-track">
          <view class="match-progress-fill" :style="{ width: matchProgress + '%' }"></view>
        </view>
      </view>

      <view class="white-card">
        <view class="section-title-row">
          <text class="section-title-icon">👥</text>
          <text class="card-title no-margin">已匹配玩家</text>
        </view>
        <view class="matched-list">
          <view v-for="player in matchedPlayers" :key="player.id" class="matched-player">
            <view class="matched-avatar" :class="{ me: player.id === 'me' }">{{ player.avatar }}</view>
            <view class="matched-copy">
              <text class="matched-name">{{ player.nickname }}</text>
              <text class="matched-meta">Lv.{{ player.level }} · {{ player.region }}</text>
            </view>
            <text class="matched-status" :class="player.ready ? 'ready' : ''">{{ player.ready ? '已准备' : '匹配中'}}</text>
          </view>
        </view>
      </view>

      <view class="white-card">
        <view class="section-title-row">
          <text class="section-title-icon">⚙️</text>
          <text class="card-title no-margin">连接状态</text>
        </view>
        <view class="connection-grid">
          <view v-for="item in connectionStats" :key="item.label" class="connection-item">
            <text class="connection-value">{{ item.value }}</text>
            <text class="connection-label">{{ item.label }}</text>
          </view>
        </view>
      </view>

      <view v-if="matchFound" class="ai-start-button" @click="confirmReady">{{ readyButtonText }}</view>
      <view class="back-button" :class="{ danger: matchFound || selfReady }" @click="cancelMatching">
        {{ matchFound || selfReady ? '退出对局' : '取消匹配' }}
      </view>
    </view>

    <view v-else-if="viewState === 'battle'" class="battle-view" :class="battleThemeClass">

      <view class="battle-info-card">
        <view class="battle-info-top">
          <view class="battle-title-wrap">
            <text class="battle-title-icon">{{ currentMode.icon }}</text>
            <text class="battle-title">{{ battleTitle }}</text>
          </view>
          <text class="battle-round">{{ roundLabel }}</text>
        </view>
        <view class="battle-info-bottom">
          <view>
            <text class="small-label">关键词：</text>
            <text class="keyword-strong">{{ selectedKeyword }}</text>
          </view>
          <view v-if="selectedMode === 'battle_royale'">
            <text class="small-label">剩余</text>
            <text class="keyword-strong danger">{{ activePlayers.length }} </text>
          </view>
          <text v-else-if="selectedMode === 'ai_battle'" class="difficulty-badge">{{ selectedAiLevel.name }}</text>
        </view>
        <view v-if="canForfeitBattle" class="forfeit-button" @click="confirmForfeitBattle">退出对局（扣{{ QUIT_PENALTY_POINTS }}积分）</view>
        <view class="timer-inline">
          <text class="timer-label">{{ timerLabel }}</text>
          <text v-if="showCountdown" class="countdown-number bounce">{{ countdown }}</text>
          <text v-else class="countdown-number" :class="{ urgent: timeLeft <= 10 }">{{ timeLeft }}s</text>
        </view>
      </view>

      <view v-if="selectedMode !== 'battle_royale'" class="versus-row">
        <view class="side-player">
          <view class="side-avatar" :class="selectedMode === 'ai_battle' ? 'ai' : 'opponent'">{{ opponentIcon }}</view>
          <text class="side-name">{{ opponentName }}</text>
          <text class="side-level">{{ opponentLevel }}</text>
          <text class="side-score opponent-score">{{ opponentScore }}</text>
        </view>
        <text class="vs-text">VS</text>
        <view class="side-player">
          <view class="side-avatar me">👤</view>
          <text class="side-name">我</text>
          <text class="side-level">挑战者</text>
          <text class="side-score my-score">{{ myScore }}</text>
        </view>
      </view>

      <view v-if="selectedMode === 'ai_battle' && aiThinking" class="thinking-card">
        <text class="thinking-icon">🤖</text>
        <text class="thinking-text">AI大模型正在生成，可能需要 10-30 秒...</text>
      </view>

      <view v-if="selectedMode === 'battle_royale'" class="white-card ranking-card">
        <view class="section-title-row">
          <text class="section-title-icon">🏆</text>
          <text class="card-title no-margin">存活积分排名</text>
        </view>
        <view class="ranking-list">
          <view
            v-for="(player, index) in rankedPlayers"
            :key="player.id"
            class="ranking-item"
            :class="getRankClass(index)"
          >
            <view class="rank-left">
              <text class="rank-index">{{ rankLabel(index) }}</text>
              <view>
                <text class="rank-name">{{ player.nickname }}{{ player.id === 'me' ? '（我' : '' }}</text>
                <text class="rank-score">{{ player.score }} </text>
              </view>
            </view>
            <text class="survive-text">存活</text>
          </view>
        </view>
        <view v-if="eliminatedRankings.length" class="eliminated-board">
          <text class="eliminated-board-title">已淘汰名次</text>
          <view v-for="player in eliminatedRankings" :key="player.id" class="eliminated-row">
            <text class="eliminated-rank">第 {{ player.finalRank }} 名</text>
            <view class="eliminated-copy">
              <text class="eliminated-name">{{ player.nickname }}{{ player.id === 'me' ? '（我' : '' }}</text>
              <text class="eliminated-meta">第 {{ player.eliminatedAtRound }} 轮 · {{ player.eliminatedKeyword }}字 · {{ player.eliminatedScore }}分</text>
            </view>
            <text class="eliminated-lock">已锁定</text>
          </view>
        </view>
      </view>

      <scroll-view scroll-y class="message-card" :scroll-into-view="lastMessageId" scroll-with-animation>
        <view class="section-title-row message-title-row">
          <text class="section-title-icon">💬</text>
          <text class="card-title no-margin">{{ selectedMode === 'battle_royale' ? '对战消息' : '对战记录' }}</text>
        </view>
        <view class="message-list">
          <view
            v-for="(msg, index) in messages"
            :key="index"
            :id="`msg-${index}`"
            class="message-line"
            :class="[msg.type, { duplicate: msg.duplicate }]"
          >
            <text class="message-player">{{ msg.player }}</text>
            <text>{{ msg.content }}</text>
            <text v-if="msg.aiMeta && msg.aiMeta.source === 'ai'" class="ai-source">真AI · {{ msg.aiMeta.model }}</text>
            <text v-else-if="msg.aiMeta" class="ai-source fallback">本地降级 · 未使用大模型</text>
            <text v-if="msg.score" :class="msg.score > 0 ? 'score-plus' : 'score-minus'">
              （{{ msg.score > 0 ? '+' : '' }}{{ msg.score }}）
            </text>
          </view>
        </view>
      </scroll-view>

      <view class="answer-card">
        <view class="answer-row">
          <input
            v-model="inputPoem"
            class="poem-input"
            :placeholder="`输入含「${selectedKeyword}」的诗句...`"
            :disabled="isAnswerLocked"
            @confirm="submitPoem"
          />
          <view class="voice-button" :class="voiceButtonClass" @click="toggleVoiceInput">
            {{ voiceButtonText }}
          </view>
        </view>
        <text class="voice-hint" :class="{ active: isVoiceRecognizing }">{{ voiceHintText }}</text>
        <view class="submit-button" :class="submitButtonClass" @click="submitPoem">提交诗句</view>
      </view>

      <view v-if="showEliminateModal" class="modal-mask">
        <view class="modal-card bounce">
          <text class="modal-icon">💀</text>
          <text class="modal-title red">淘汰</text>
          <text class="modal-desc">{{ eliminatedPlayer }} 本轮积分最低，被淘汰出局，名次锁定为第 {{ eliminatedRank }} 名</text>
        </view>
      </view>

      <view v-if="showResultModal" class="modal-mask">
        <view class="modal-card result">
          <text class="modal-icon">{{ finalWin ? '🎉' : '😢' }}</text>
          <text class="modal-title">{{ resultTitle }}</text>
          <text class="modal-desc">{{ resultDesc }}</text>
          <view v-if="isGameEnd" class="reward-summary">
            <text>本场奖励：{{ rewardPoints }} 积分</text>
            <text v-if="unlockTip">{{ unlockTip }}</text>
          </view>
          <view v-if="isDuelGameEnd" class="duel-result-actions">
            <text class="rematch-status" :class="rematchInviteStatus">{{ rematchStatusText }}</text>
            <view class="modal-action-row">
              <view class="modal-button secondary" @click="continueDuelMatching">继续匹配</view>
              <view class="modal-button" :class="{ disabled: rematchInviteStatus === 'waiting' }" @click="inviteRematch">
                {{ rematchInviteStatus === 'waiting' ? '等待回应' : '邀请再战' }}
              </view>
            </view>
          </view>
          <view v-else-if="!isGameEnd" class="modal-button" @click="nextRound">继续下一</view>
          <view v-else class="modal-button" @click="finishBattle">返回飞花</view>
        </view>
      </view>
    </view>

    <view v-if="showCollection" class="collection-mask">
      <view class="collection-panel">
        <view class="collection-head">
          <text class="collection-title">📚 佳句</text>
          <text class="collection-close" @click="showCollection = false">×</text>
        </view>
        <view class="collection-search">
          <input v-model="collectionKeyword" class="collection-input" placeholder="搜索关键字、诗句、分" />
        </view>
        <view class="category-row">
          <view
            v-for="cat in collectionCategories"
            :key="cat"
            class="category-pill"
            :class="{ active: activeCategory === cat }"
            @click="activeCategory = cat"
          >
            {{ cat }}
          </view>
        </view>
        <scroll-view scroll-y class="collection-list">
          <view v-for="item in filteredCollection" :key="item.id" class="poem-line-card">
            <view class="poem-line-top">
              <text class="poem-sentence">{{ item.sentence }}</text>
              <text v-if="item.errorProne" class="error-tag">易错</text>
            </view>
            <text class="poem-source">{{ item.source }}</text>
            <text class="poem-tip">{{ item.tip }}</text>
            <view class="recite-button" @click="startRecite(item)">开始背</view>
          </view>
        </scroll-view>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { cancelFlowerMatch as cancelFlowerMatchApi, forfeitRoom as forfeitRoomApi, getAiProviderStatus, getFlowerKeyword, getFlowerMatch, getGameResult, getRoomState, readyRoom as readyRoomApi, startAiBattle as startAiBattleApi, startFlowerMatch, submitAiBattlePoem, submitAiBattleTurn, submitFlowerPoem, submitRoomPoem } from '../../services/game'
import { connectWebSocket, subscribeTopic, disconnectWebSocket } from '../../services/websocket'
import { cache } from '../../utils/cache'
import { syncPoints } from '../../services/points'

const viewState = ref('main')
const keywords = ['花', '月', '春', '秋', '风', '雨', '山', '水']
const selectedKeyword = ref('花')
const customKeyword = ref('')
const selectedMode = ref('ai_battle')
const QUIT_PENALTY_POINTS = 20
const ROYALE_ROUND_SECONDS = 30

const matchProgress = ref(0)
const matchElapsed = ref(0)
const matchFound = ref(false)
const requestedKeyword = ref('花')
const matchExpanded = ref(false)
const isMatching = ref(false)
const fallbackKeyword = ref('')
const selfReady = ref(false)
const matchedPlayers = ref([])
const activeMatchId = ref('')
const activeRoomId = ref('')
const roomState = ref(null)
let matchTimer = null
let roomTimer = null
const MATCH_EXPAND_SECONDS = 4

const isCooling = ref(false)
const coolDownTime = ref(0)
let coolDownTimer = null

const battleModes = [
  { id: 'battle_royale', name: '多人实时打擂（大逃杀）', description: '3-10人对战，每轮淘汰积分最低', icon: '👑', className: 'red-orange' },
  { id: 'duel', name: '双人对战', description: '1v1单局定胜负，结束后可再战', icon: '⚔️', className: 'blue-purple' },
  { id: 'ai_battle', name: 'AI对战', description: '与AI诗词达人一较高下', icon: '🤖', className: 'green-teal' }
]

const capacityStats = [
  { label: '在线设备', value: '—' },
  { label: '匹配中', value: '—' },
  { label: '平均耗时', value: '—' }
]

const connectionStats = computed(() => [
  { label: '网关节点', value: '—' },
  { label: '延迟', value: '—' },
  { label: '队列分片', value: '—' }
])



const aiLevels = [
  { id: 'easy', name: '简单', description: '适合新手入门', icon: '🌱', hint: 'AI约12秒后出手，给你充分思考时间', className: 'easy', delay: 12000, bonus: 1 },
  { id: 'normal', name: '普通', description: '需要一定诗词基础', icon: '🌿', hint: 'AI约8秒后出手，节奏接近普通对手', className: 'normal', delay: 8000, bonus: 1.2 },
  { id: 'hard', name: '困难', description: '考验诗词积累', icon: '🔥', hint: 'AI约5秒后出手，必须快速反应', className: 'hard', delay: 5000, bonus: 1.5 },
  { id: 'inferno', name: '炼狱', description: '极限挑战模式', icon: '💀', hint: 'AI约2.5秒后出手，几乎不给犹豫时间', className: 'inferno', delay: 2500, bonus: 2 }
]
const selectedAiLevel = ref(aiLevels[1])

const currentRound = ref(1)
const totalRounds = ref(3)
const timeLeft = ref(60)
const countdown = ref(0)
const showCountdown = ref(false)
const countdownStarted = ref(false)
const inputPoem = ref('')
const isVoiceRecognizing = ref(false)
const messages = ref([])
const usedPoems = ref([])
const roundEnded = ref(false)

const players = ref([])
const myScore = ref(0)
const opponentScore = ref(0)
const myWins = ref(0)
const opponentWins = ref(0)
const myAnswerCount = ref(0)
const opponentAnswerCount = ref(0)
const aiThinking = ref(false)
const aiProviderStatus = ref({ configured: false, source: 'fallback', model: '' })

const showEliminateModal = ref(false)
const eliminatedPlayer = ref('')
const eliminatedRank = ref(0)
const showResultModal = ref(false)
const finalWin = ref(false)
const isGameEnd = ref(false)
const rewardPoints = ref(0)
const unlockTip = ref('')
const rematchInviteStatus = ref('idle')

let countdownTimer = null
let roundTimer = null
let botTimer = null
let rematchTimer = null
let speechRecognition = null
let wsUnsubscribe = null

const showCollection = ref(false)
const collectionKeyword = ref('')
const activeCategory = ref('全部')



const collection = ref([])

const collectionCategories = computed(() => ['全部', ...new Set(collection.value.map(item => item.category))])
const filteredCollection = computed(() => {
  const keyword = collectionKeyword.value.trim()
  return collection.value.filter((item) => {
    const matchCategory = activeCategory.value === '全部' || item.category === activeCategory.value
    const matchKeyword = !keyword || item.category.includes(keyword) || item.sentence.includes(keyword) || item.source.includes(keyword)
    return matchCategory && matchKeyword
  })
})

const currentMode = computed(() => battleModes.find(mode => mode.id === selectedMode.value) || battleModes[0])
const startButtonText = computed(() => isCooling.value ? `冷却中 ${coolDownTime.value}s` : '开始对战')
const duelOpponent = computed(() => matchedPlayers.value.find(player => player.id !== 'me'))
const roundLabel = computed(() => {
  if (selectedMode.value === 'battle_royale') return `第 ${currentRound.value} 轮 · 30秒淘汰1人`
  if (selectedMode.value === 'duel') return '单局定胜负'
  return `第 ${currentRound.value}/${totalRounds.value} 轮`
})
const timerLabel = computed(() => {
  if (showCountdown.value) return '即将开始'
  if (selectedMode.value === 'battle_royale') return '30秒淘汰倒计时'
  return '本轮倒计时'
})
const matchPoolLabel = computed(() => {
  const roomType = selectedMode.value === 'battle_royale' ? '3-10人房' : '双人同段'
  if (matchExpanded.value) return `${requestedKeyword.value}字 → ${selectedKeyword.value}字 · ${roomType}`
  return `${selectedKeyword.value}字 · ${roomType}`
})
const matchStatusText = computed(() => {
  if (matchFound.value) return '房间已创建，等待玩家确认准备'
  if (matchExpanded.value) return `「${requestedKeyword.value}」字暂时人数不足，已自动扩展到「${selectedKeyword.value}」字继续匹配`
  if (matchProgress.value < 35) return '正在进入最近的 WebSocket 网关节点'
  if (matchProgress.value < 75) return '正在按关键词、等级、地区筛选匹配池'
  return '正在锁定房间并同步玩家状态'
})
const readyButtonText = computed(() => selfReady.value ? '已准备，等待开局...' : '确认准备')
const battleTitle = computed(() => {
  if (selectedMode.value === 'battle_royale') return '飞花令 · 大逃杀'
  if (selectedMode.value === 'duel') return '双人对战'
  return `AI对战 · ${selectedAiLevel.value.name}`
})
const battleThemeClass = computed(() => selectedMode.value === 'ai_battle' ? 'ai-theme' : selectedMode.value === 'duel' ? 'duel-theme' : 'royale-theme')
const activePlayers = computed(() => players.value.filter(player => !player.eliminated))
const rankedPlayers = computed(() => [...activePlayers.value].sort((a, b) => b.score - a.score))
const eliminatedRankings = computed(() => players.value
  .filter(player => player.eliminated)
  .sort((a, b) => (a.finalRank || 999) - (b.finalRank || 999)))
const opponentName = computed(() => selectedMode.value === 'ai_battle' ? aiName.value : duelOpponent.value?.nickname || '临风学士')
const opponentIcon = computed(() => selectedMode.value === 'ai_battle' ? '🤖' : duelOpponent.value?.avatar || '⚔️')
const opponentLevel = computed(() => selectedMode.value === 'ai_battle' ? selectedAiLevel.value.name : `Lv.${duelOpponent.value?.level || 5}`)
const aiName = computed(() => ({ easy: '诗童小绿', normal: '诗友小白', hard: '诗狂小红', inferno: '诗魔小紫' }[selectedAiLevel.value.id] || '诗友小白'))
const aiProviderText = computed(() => aiProviderStatus.value.configured ? `已接入大模型 · ${aiProviderStatus.value.model || '云端模型'}` : '未配置大模型 Key · 当前会本地降级')
const isAnswerLocked = computed(() => showCountdown.value || roundEnded.value)
const submitButtonClass = computed(() => [
  selectedMode.value === 'ai_battle' ? 'ai' : ''
].filter(Boolean).join(' '))
const voiceButtonClass = computed(() => [
  selectedMode.value === 'ai_battle' ? 'ai' : '',
  isVoiceRecognizing.value ? 'listening' : '',
  isAnswerLocked.value ? 'disabled' : ''
].filter(Boolean).join(' '))
const voiceButtonText = computed(() => isVoiceRecognizing.value ? '停止听写' : '语音输入')
const voiceHintText = computed(() => isVoiceRecognizing.value ? '正在听写，识别结果会填入输入框，可修改后提交。' : '点击语音输入，说出诗句后再提交。')
const canForfeitBattle = computed(() => {
  return viewState.value === 'battle' && !isGameEnd.value && ['battle_royale', 'duel'].includes(selectedMode.value)
})
const isDuelGameEnd = computed(() => selectedMode.value === 'duel' && isGameEnd.value)
const resultTitle = computed(() => {
  if (isDuelGameEnd.value) return finalWin.value ? '本局胜利' : '本局失败'
  if (!isGameEnd.value) return finalWin.value ? '本轮胜利' : '本轮失败'
  return finalWin.value ? '对战胜利' : '对战失败'
})
const resultDesc = computed(() => {
  if (selectedMode.value === 'battle_royale') return finalWin.value ? `冠军：${winnerName()}` : `冠军：${winnerName()}，继续加油`
  if (selectedMode.value === 'ai_battle') return `60秒得分：${myScore.value} vs ${opponentScore.value}，答句：${myAnswerCount.value} vs ${opponentAnswerCount.value}`
  return `本局得分：${myScore.value} vs ${opponentScore.value}`
})
const rematchStatusText = computed(() => {
  if (rematchInviteStatus.value === 'waiting') return `已邀请 ${opponentName.value} 再战，等待对方回应...`
  if (rematchInviteStatus.value === 'accepted') return `${opponentName.value} 已接受，再开一局`
  if (rematchInviteStatus.value === 'declined') return `${opponentName.value} 未接受再战，正在返回匹配池`
  return '本局已结束：可以继续匹配新对手，或邀请当前对手再战'
})
const lastMessageId = computed(() => messages.value.length ? `msg-${messages.value.length - 1}` : '')

const setCustomKeyword = () => {
  const keyword = customKeyword.value.trim()
  if (!keyword) return
  selectedKeyword.value = keyword[0]
  customKeyword.value = ''
}

const checkCoolDown = () => {
  const coolDownEnd = Number(uni.getStorageSync('feihuaCoolDownEnd') || 0)
  const remaining = Math.max(0, Math.ceil((coolDownEnd - Date.now()) / 1000))
  if (remaining > 0) {
    isCooling.value = true
    coolDownTime.value = remaining
    startCoolDownTimer()
  }
}

const startCoolDownTimer = () => {
  clearInterval(coolDownTimer)
  coolDownTimer = setInterval(() => {
    coolDownTime.value--
    if (coolDownTime.value <= 0) {
      clearInterval(coolDownTimer)
      isCooling.value = false
      uni.removeStorageSync('feihuaCoolDownEnd')
    }
  }, 1000)
}

const normalizeVoicePoem = (value) => String(value || '').replace(/\s+/g, '').trim()

const applyVoiceResult = (value) => {
  const poem = normalizeVoicePoem(value)
  if (poem) inputPoem.value = poem
}

const getH5SpeechRecognition = () => {
  if (typeof window === 'undefined') return null
  return window.SpeechRecognition || window.webkitSpeechRecognition || null
}

const showVoiceUnsupported = () => {
  uni.showToast({ title: '当前运行端暂不支持语音识别，请使用系统语音键盘或文字输入', icon: 'none' })
}

const getVoiceErrorText = (error) => {
  const code = error?.error || error?.message || ''
  if (code === 'not-allowed' || code === 'service-not-allowed') return '请允许麦克风权限后再试'
  if (code === 'no-speech') return '没有听到诗句，请再试一次'
  return '语音识别失败，请改用文字输入'
}

const startH5VoiceInput = () => {
  const SpeechRecognition = getH5SpeechRecognition()
  if (!SpeechRecognition) {
    showVoiceUnsupported()
    return
  }
  if (speechRecognition) {
    try { speechRecognition.abort() } catch (e) { /* ignore stale recognition */ }
  }
  const recognition = new SpeechRecognition()
  speechRecognition = recognition
  recognition.lang = 'zh-CN'
  recognition.continuous = false
  recognition.interimResults = true
  recognition.maxAlternatives = 1
  recognition.onstart = () => {
    isVoiceRecognizing.value = true
  }
  recognition.onresult = (event) => {
    let finalText = ''
    let interimText = ''
    for (let index = event.resultIndex; index < event.results.length; index++) {
      const transcript = event.results[index][0]?.transcript || ''
      if (event.results[index].isFinal) finalText += transcript
      else interimText += transcript
    }
    applyVoiceResult(finalText || interimText)
  }
  recognition.onerror = (event) => {
    if (speechRecognition !== recognition) return
    speechRecognition = null
    isVoiceRecognizing.value = false
    uni.showToast({ title: getVoiceErrorText(event), icon: 'none' })
  }
  recognition.onend = () => {
    if (speechRecognition !== recognition) return
    speechRecognition = null
    isVoiceRecognizing.value = false
  }
  try {
    recognition.start()
    isVoiceRecognizing.value = true
  } catch (e) {
    speechRecognition = null
    isVoiceRecognizing.value = false
    uni.showToast({ title: getVoiceErrorText(e), icon: 'none' })
  }
}

const startAppVoiceInput = () => {
  if (typeof plus === 'undefined' || !plus.speech || !plus.speech.startRecognize) {
    showVoiceUnsupported()
    return
  }
  isVoiceRecognizing.value = true
  try {
    plus.speech.startRecognize({
      engine: 'iFly',
      lang: 'zh-cn',
      punctuation: true,
      userInterface: false
    }, (result) => {
      applyVoiceResult(result)
      isVoiceRecognizing.value = false
    }, (error) => {
      isVoiceRecognizing.value = false
      uni.showToast({ title: getVoiceErrorText(error), icon: 'none' })
    })
  } catch (e) {
    isVoiceRecognizing.value = false
    uni.showToast({ title: getVoiceErrorText(e), icon: 'none' })
  }
}

const startVoiceInput = () => {
  if (isAnswerLocked.value) return
  if (getH5SpeechRecognition()) {
    startH5VoiceInput()
    return
  }
  if (typeof plus !== 'undefined' && plus.speech && plus.speech.startRecognize) {
    startAppVoiceInput()
    return
  }
  showVoiceUnsupported()
}

const stopVoiceInput = () => {
  if (speechRecognition) {
    const recognition = speechRecognition
    speechRecognition = null
    try { recognition.stop() } catch (e) { /* ignore inactive recognition */ }
  }
  if (typeof plus !== 'undefined' && plus.speech && plus.speech.stopRecognize) {
    try { plus.speech.stopRecognize() } catch (e) { /* ignore inactive recognition */ }
  }
  isVoiceRecognizing.value = false
}

const toggleVoiceInput = () => {
  if (isAnswerLocked.value) return
  if (isVoiceRecognizing.value) {
    stopVoiceInput()
    return
  }
  startVoiceInput()
}

const startBattle = () => {
  if (isCooling.value) return
  if (selectedMode.value === 'ai_battle') {
    viewState.value = 'aiSelect'
    return
  }
  startMatching()
}

const startAiBattle = async () => {
  await loadAiProviderStatus()
  aiThinking.value = true
  const payload = { keyword: selectedKeyword.value, difficulty: selectedAiLevel.value.id, nickname: '我' }
  console.log('[AIbattle] starting with:', JSON.stringify(payload))
  try {
    const state = await startAiBattleApi(payload)
    activeRoomId.value = state.battleId || state.roomId || ''
    roomState.value = state
    syncBattleFromRoom(state)
  } catch (e) {
    console.error('[AIbattle] start failed:', e.message || e, JSON.stringify(e))
    uni.showToast({ title: 'AI服务暂不可用，请稍后重试', icon: 'none' })
    activeRoomId.value = ''
    roomState.value = null
  } finally {
    aiThinking.value = false
  }
  initBattle()
  if (activeRoomId.value) {
    messages.value.push({ player: '系统', type: 'system', content: `60秒积分赛开始：AI每约 ${selectedAiLevel.value.delay / 1000} 秒出手一次，时间到后按总分判胜。${aiProviderStatus.value.configured ? '本局使用真实大模型。' : '未配置Key时会本地降级。'}` })
  }
}

const loadAiProviderStatus = async () => {
  try {
    const data = await getAiProviderStatus()
    aiProviderStatus.value = data || aiProviderStatus.value
  } catch (e) {
    aiProviderStatus.value = { configured: false, source: 'fallback', model: '' }
  }
}

const applyMatchState = (state) => {
  if (!state) return
  activeMatchId.value = state.matchId || activeMatchId.value
  activeRoomId.value = state.roomId || activeRoomId.value
  requestedKeyword.value = state.requestedKeyword || requestedKeyword.value
  matchExpanded.value = !!state.expanded
  matchProgress.value = state.progress || 0
  matchElapsed.value = state.elapsedSeconds || 0
  const currentUserId = state.currentUserId
  matchedPlayers.value = Array.isArray(state.players)
    ? state.players.map(player => ({
        ...player,
        id: player.id === currentUserId ? 'me' : player.id
      }))
    : matchedPlayers.value
  matchFound.value = state.status === 'matched'
  // 匹配成功时保存房间状态用于进入对战
  if (state.status === 'matched' && state.roomId) {
    roomState.value = state
  }
}

const syncBattleFromRoom = (state) => {
  if (!state) return
  roomState.value = state
  activeRoomId.value = state.roomId || activeRoomId.value
  // 进入对战后同步房间关键字
  if (state.keyword) selectedKeyword.value = state.keyword
  const currentUserId = state.currentUserId
  const normalizedPlayers = Array.isArray(state.players)
    ? state.players.map(player => ({
        ...player,
        id: player.id === currentUserId ? 'me' : player.id
      }))
    : []
  matchedPlayers.value = normalizedPlayers.map(player => ({
    id: player.id,
    avatar: player.avatar || (player.nickname || '诗').slice(0, 1),
    nickname: player.nickname,
    level: player.level,
    region: player.region,
    ready: !!player.ready
  }))
  if (Array.isArray(state.messages) && state.messages.length) {
    messages.value = state.messages
  }
  if (selectedMode.value === 'battle_royale') {
    players.value = normalizedPlayers.map(player => ({
      id: player.id,
      nickname: player.nickname,
      score: player.score || 0,
      eliminated: !!player.eliminated
    }))
  } else if (selectedMode.value === 'duel' || selectedMode.value === 'ai_battle') {
    const me = normalizedPlayers.find(player => player.id === 'me')
    const opponent = normalizedPlayers.find(player => player.id !== 'me')
    myScore.value = me?.score || 0
    opponentScore.value = opponent?.score || 0
  }
  if (state.phase === 'result' && state.result) {
    isGameEnd.value = true
    finalWin.value = !!state.result.win
    rewardPoints.value = state.result.reward || 0
    rematchInviteStatus.value = 'idle'
    showResultModal.value = true
  }
}

const pollRoomState = async () => {
  if (!activeRoomId.value) return
  const state = await getRoomState(activeRoomId.value).catch(() => null)
  if (state) {
    syncBattleFromRoom(state)
    // 房间阶段变为battle时进入对战
    if (state.phase === 'battle' && viewState.value !== 'battle') {
      clearInterval(roomTimer)
      initBattle()
    }
  }
}

const startRoomPolling = () => {
  clearInterval(roomTimer)
  roomTimer = setInterval(pollRoomState, 1200)
}

const startMatching = async () => {
  if (isMatching.value) return
  isMatching.value = true
  clearMatchTimer()
  resetRematchInvite()
  requestedKeyword.value = selectedKeyword.value
  fallbackKeyword.value = ''
  matchExpanded.value = false
  matchProgress.value = 0
  matchElapsed.value = 0
  matchFound.value = false
  activeRoomId.value = ''
  roomState.value = null
  selfReady.value = false
  matchedPlayers.value = [{ id: 'me', avatar: '我', nickname: '我', level: 5, region: '本地', ready: false }]
  viewState.value = 'matching'

  let apiSuccess = false
  try {
    // 直接uni.request绕过所有中间层，定位根因
    const token = cache.get('token') || ''
    const url = 'http://8.141.96.143/api/v1/poetry-games/flower-command/rooms/match'
    const payload = JSON.stringify({ keyword: selectedKeyword.value, mode: selectedMode.value })
    console.log('[MATCH-DEBUG] POST', url, 'body:', payload, 'token:', token ? 'YES' : 'NO')
    const res = await new Promise((resolve, reject) => {
      uni.request({
        url,
        method: 'POST',
        data: payload,
        header: {
          'Content-Type': 'application/json',
          ...(token ? { Authorization: `Bearer ${token}` } : {})
        },
        timeout: 15000,
        success: (r) => {
          console.log('[MATCH-DEBUG] status:', r.statusCode, 'data:', JSON.stringify(r.data))
          r.statusCode === 200 ? resolve(r.data.data || r.data) : reject(new Error(`HTTP ${r.statusCode}: ${JSON.stringify(r.data)}`))
        },
        fail: (e) => {
          console.error('[MATCH-DEBUG] fail:', JSON.stringify(e))
          reject(new Error(e.errMsg || '网络请求失败'))
        }
      })
    })
    applyMatchState(res)
    apiSuccess = true
    
    let pollErrors = 0
    matchTimer = setInterval(async () => {
      if (!activeMatchId.value) return
      try {
        const token = cache.get('token') || ''
        const pollUrl = `http://8.141.96.143/api/v1/poetry-games/flower-command/rooms/match/${activeMatchId.value}`
        const pollRes = await new Promise((resolve, reject) => {
          uni.request({
            url: pollUrl,
            method: 'GET',
            header: token ? { Authorization: `Bearer ${token}` } : {},
            timeout: 10000,
            success: (r) => r.statusCode === 200 ? resolve(r.data.data || r.data) : reject(new Error(`HTTP ${r.statusCode}`)),
            fail: (e) => reject(new Error(e.errMsg || 'fail'))
          })
        })
        pollErrors = 0
        applyMatchState(pollRes)
        if (pollRes?.status === 'matched') {
          clearMatchTimer()
          // 匹配成功，matchFound已设为true，UI显示"确认准备"按钮
          return
        }
        if (pollRes?.status === 'timeout') {
          clearMatchTimer()
          uni.showToast({ title: '匹配超时，未找到合适的诗友', icon: 'none' })
          backToMain()
          return
        }
    } catch (e) {
      pollErrors++
      console.error('poll error #' + pollErrors + ':', e.message || e)
      if (pollErrors >= 5) {
        clearMatchTimer()
        uni.showToast({ title: '匹配服务不稳定，请稍后重试', icon: 'none' })
        backToMain()
      }
    }
    }, 650)
    return
  } catch (e) {
    console.error('startFlowerMatch failed:', e.message || e)
    clearMatchTimer()
    uni.showToast({ title: '匹配服务暂不可用，请稍后重试', icon: 'none' })
    backToMain()
    return
  }
}

// 本地匹配回退已移除：生产环境必须走后端真实匹配，禁止本地模拟假玩家

const expandKeywordMatch = () => {
  fallbackKeyword.value = pickFallbackKeyword(selectedKeyword.value)
  if (!fallbackKeyword.value || fallbackKeyword.value === selectedKeyword.value) return
  matchExpanded.value = true
  selectedKeyword.value = fallbackKeyword.value
  matchProgress.value = Math.max(matchProgress.value, 72)
}

const pickFallbackKeyword = (current) => {
  const preferred = ['月', '花', '春', '风', '山', '水', '雨', '秋']
  return preferred.find(item => item !== current && keywords.includes(item)) || keywords.find(item => item !== current) || current
}

const cancelMatching = async () => {
  if (matchFound.value || selfReady.value) {
    confirmForfeitBattle()
    return
  }
  if (activeMatchId.value && String(activeMatchId.value).startsWith('match-')) {
    try {
      await cancelFlowerMatchApi(activeMatchId.value)
    } catch (e) {
      console.error('cancelFlowerMatch failed:', e)
    }
  }
  clearMatchTimer()
  backToMain()
}

const confirmReady = async () => {
  if (selfReady.value) return
  selfReady.value = true
  matchedPlayers.value = matchedPlayers.value.map(player => player.id === 'me' ? { ...player, ready: true } : player)
  
  if (activeRoomId.value) {
    try {
      const state = await readyRoomApi(activeRoomId.value)
      if (state) {
        syncBattleFromRoom(state)
        startRoomPolling()
        if (state.phase === 'battle') {
          initBattle()
          return
        }
      }
    } catch (e) {
      console.error('readyRoomApi failed:', e)
      selfReady.value = false
      uni.showToast({ title: '后端房间准备失败，请重新匹配', icon: 'none' })
      return
    }
    return
  }

  selfReady.value = false
  uni.showToast({ title: '未连接到后端房间，请重新匹配', icon: 'none' })
}

const clearMatchTimer = () => {
  if (matchTimer) {
    clearInterval(matchTimer)
    matchTimer = null
  }
}

const initBattle = () => {
  resetBattle()
  if (!activeRoomId.value) {
    uni.showToast({ title: '房间连接异常，请重新匹配', icon: 'none' })
    backToMain()
    return
  }
  viewState.value = 'battle'
  syncBattleFromRoom(roomState.value)
  connectWebSocket(() => {
    if (wsUnsubscribe) wsUnsubscribe()
    wsUnsubscribe = subscribeTopic(`/topic/game/${activeRoomId.value}`, (payload) => {
      if (payload) {
        syncBattleFromRoom(payload)
        // 服务端广播对战开始
        if (payload.phase === 'battle' && !countdownStarted.value && !roundEnded.value) {
          startSyncCountdown(payload)
        }
      }
    })
  }, (err) => {
    console.error('[Feihualing] WebSocket error', err)
    startRoomPolling()
  })
  // 轮询兜底：确保双方分数同步
  startRoomPolling()
  // 先同步房间状态再决定是否开始倒计时
  if (roomState.value?.phase === 'battle') {
    startSyncCountdown(roomState.value)
  }
}

// 基于服务器时间的同步倒计时
const startSyncCountdown = (state) => {
  clearBattleTimers()
  const serverStartedAt = state?.startedAt || state?.createdAt
  const elapsed = serverStartedAt ? Math.max(0, Math.floor((Date.now() - new Date(serverStartedAt).getTime()) / 1000)) : 0
  const totalTime = selectedMode.value === 'battle_royale' ? ROYALE_ROUND_SECONDS : 60
  const remaining = Math.max(0, totalTime - elapsed)
  if (remaining <= 0) {
    handleTimeout()
    return
  }
  showCountdown.value = true
  countdownStarted.value = true
  countdown.value = Math.min(3, remaining)
  roundEnded.value = false
  timeLeft.value = remaining
  messages.value.push({ player: '系统', type: 'system', content: `准备开始！关键词「${selectedKeyword.value}」` })
  countdownTimer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(countdownTimer)
      showCountdown.value = false
      messages.value.push({ player: '系统', type: 'system', content: '开始！' })
      startRoundTimer()
      startAutoTurns()
    }
  }, 1000)
}

const resetBattle = () => {
  clearBattleTimers()
  currentRound.value = 1
  timeLeft.value = selectedMode.value === 'battle_royale' ? ROYALE_ROUND_SECONDS : 60
  inputPoem.value = ''
  messages.value = []
  usedPoems.value = []
  myScore.value = 0
  opponentScore.value = 0
  myWins.value = 0
  opponentWins.value = 0
  myAnswerCount.value = 0
  opponentAnswerCount.value = 0
  players.value = []
  showResultModal.value = false
  showEliminateModal.value = false
  eliminatedRank.value = 0
  isGameEnd.value = false
  finalWin.value = false
  rewardPoints.value = 0
  unlockTip.value = ''
  roundEnded.value = false
  countdownStarted.value = false
  totalRounds.value = selectedMode.value === 'duel' ? 1 : 3
}

const startCountdown = () => {
  clearBattleTimers()
  showCountdown.value = true
  countdown.value = 3
  roundEnded.value = false
  timeLeft.value = selectedMode.value === 'battle_royale' ? ROYALE_ROUND_SECONDS : 60
  messages.value.push({ player: '系统', type: 'system', content: `准备开始！关键词「${selectedKeyword.value}」` })
  countdownTimer = setInterval(() => {
    countdown.value--
    if (countdown.value <= 0) {
      clearInterval(countdownTimer)
      showCountdown.value = false
      messages.value.push({ player: '系统', type: 'system', content: '开始！' })
      startRoundTimer()
      startAutoTurns()
    }
  }, 1000)
}

const startRoundTimer = () => {
  clearInterval(roundTimer)
  roundTimer = setInterval(() => {
    if (timeLeft.value > 1) {
      timeLeft.value--
      return
    }
    timeLeft.value = 0
    handleTimeout()
  }, 1000)
}

const startAutoTurns = () => {
  clearInterval(botTimer)
  clearTimeout(botTimer)
  if (selectedMode.value === 'ai_battle' && activeRoomId.value) {
    botTimer = setInterval(requestAiRaceTurn, selectedAiLevel.value.delay)
  }
  // 非 AI 模式由 WebSocket/后端轮询驱动，不再本地模拟
}

const applyRoomMessages = (room) => {
  if (Array.isArray(room?.messages)) messages.value = room.messages
}

const finishAiTimedBattle = () => {
  clearTimeout(botTimer)
  clearInterval(botTimer)
  botTimer = null
  clearInterval(roundTimer)
  roundEnded.value = true
  const win = myScore.value > opponentScore.value
  finalWin.value = win
  messages.value.push({ player: '系统', type: 'system', content: `时间到，最终积分 ${myScore.value} : ${opponentScore.value}` })
  finishGame(win)
}

const requestAiRaceTurn = async () => {
  if (!activeRoomId.value || selectedMode.value !== 'ai_battle' || roundEnded.value || showCountdown.value || aiThinking.value) return
  aiThinking.value = true
  try {
    const result = await submitAiBattleTurn(activeRoomId.value, currentRound.value)
    if (roundEnded.value) return
    if (result?.room) {
      roomState.value = result.room
      applyRoomMessages(result.room)
    }
    if (result?.aiResult?.isValid) {
      opponentScore.value += result.aiResult.score || 0
      opponentAnswerCount.value++
    }
  } catch (e) {
    if (roundEnded.value) return
    messages.value.push({ player: '系统', type: 'system', content: 'AI服务暂时不可用，请稍后重试' })
  } finally {
    aiThinking.value = false
  }
}

const submitPoem = async () => {
  if (showCountdown.value || roundEnded.value) return
  const poem = inputPoem.value.trim()
  if (!poem) return
  stopVoiceInput()
  inputPoem.value = ''
  if (activeRoomId.value && selectedMode.value === 'ai_battle') {
    try {
      const result = await submitAiBattlePoem(activeRoomId.value, poem)
      if (result?.room) {
        roomState.value = result.room
        applyRoomMessages(result.room)
      }
      if (result?.submitResult) {
        myScore.value += result.submitResult.score || 0
        if (result.submitResult.isValid) {
          usedPoems.value.push(poem)
          myAnswerCount.value++
        }
      }
      return
    } catch (e) {
      console.error('[AIbattle] submit error:', e.message || e, JSON.stringify(e))
      uni.showToast({ title: 'AI对战接口未就绪，请稍后重试', icon: 'none' })
      return
    }
  }
  if (selectedMode.value === 'ai_battle') {
    uni.showToast({ title: 'AI对战房间未连接，无法提交', icon: 'none' })
    return
  }
  if (activeRoomId.value && selectedMode.value !== 'ai_battle') {
    try {
      const prevScore = myScore.value
      const state = await submitRoomPoem(activeRoomId.value, poem)
      syncBattleFromRoom(state)
      const diff = myScore.value - prevScore
      if (diff > 0) {
        usedPoems.value.push(poem)
        messages.value.push({ player: '系统', type: 'system', content: `有效诗句！+${diff}分`, score: diff })
      } else if (diff < 0) {
        messages.value.push({ player: '系统', type: 'system', content: `诗句不含「${selectedKeyword.value}」，${diff}分`, score: diff })
      }
      if (state?.phase === 'result') {
        const result = await getGameResult(activeRoomId.value).catch(() => null)
        if (result) {
          roomState.value = { ...roomState.value, result }
          isGameEnd.value = true
          finalWin.value = !!result.win
          rewardPoints.value = result.reward || 0
          showResultModal.value = true
        }
      }
      return
    } catch (e) {
      uni.showToast({ title: '提交失败，请稍后重试', icon: 'none' })
      return
    }
  }
  uni.showToast({ title: '后端房间未连接，无法按实时对战计分', icon: 'none' })
}





const pickNextRoyaleKeyword = () => {
  const pool = keywords.filter(keyword => keyword !== selectedKeyword.value)
  if (!pool.length) return selectedKeyword.value
  const currentIndex = keywords.indexOf(selectedKeyword.value)
  if (currentIndex >= 0) return keywords[(currentIndex + 1) % keywords.length]
  return pool[0]
}

const resetActiveRoundScores = () => {
  activePlayers.value.forEach((player) => {
    player.score = 0
  })
}

const prepareNextRoyaleRound = () => {
  const oldKeyword = selectedKeyword.value
  selectedKeyword.value = pickNextRoyaleKeyword()
  usedPoems.value = []
  resetActiveRoundScores()
  messages.value.push({ player: '系统', type: 'system', content: `淘汰完成，关键词由「${oldKeyword}」更换为「${selectedKeyword.value}」，剩余选手重新计分。` })
  startCountdown()
}



const handleTimeout = () => {
  if (selectedMode.value === 'ai_battle') {
    finishAiTimedBattle()
    return
  }
  messages.value.push({ player: '系统', type: 'system', content: '本轮时间到，超时未答者扣分' })
  if (selectedMode.value === 'battle_royale') {
    const me = players.value.find(player => player.id === 'me')
    if (me && !me.eliminated) me.score -= 5
    endRoyaleRound()
    return
  }
  if (!usedPoems.value.some(poem => poem.includes(selectedKeyword.value))) myScore.value -= 5
  endDuelLikeRound()
}

const endRoyaleRound = () => {
  clearBattleTimers()
  roundEnded.value = true
  const alive = [...activePlayers.value]
  if (alive.length <= 1) {
    const champion = alive[0]
    if (champion) champion.finalRank = 1
    finishGame(champion?.id === 'me')
    return
  }

  const eliminated = [...alive].sort((a, b) => a.score - b.score || a.nickname.localeCompare(b.nickname))[0]
  // 淘汰最后一名
  if (eliminated.id === 'me') {
    forfeitRoomApi(activeRoomId.value).catch(() => {})
  }
  const fixedRank = alive.length
  eliminated.eliminated = true
  eliminated.finalRank = fixedRank
  eliminated.eliminatedAtRound = currentRound.value
  eliminated.eliminatedKeyword = selectedKeyword.value
  eliminated.eliminatedScore = eliminated.score
  eliminatedPlayer.value = eliminated.nickname
  eliminatedRank.value = fixedRank
  showEliminateModal.value = true
  messages.value.push({ player: '系统', type: 'system', content: `${eliminated.nickname} 被淘汰，名次锁定为第 ${fixedRank} 名` })
  setTimeout(() => {
    showEliminateModal.value = false
    if (activePlayers.value.length <= 1) {
      const champion = activePlayers.value[0]
      if (champion) champion.finalRank = 1
      finishGame(champion?.id === 'me')
      return
    }
    currentRound.value++
    prepareNextRoyaleRound()
  }, 1800)
}

const endDuelLikeRound = () => {
  clearBattleTimers()
  roundEnded.value = true
  const win = myScore.value >= opponentScore.value
  if (win) myWins.value++
  else opponentWins.value++
  finalWin.value = win
  finishGame(win)
}

const nextRound = () => {
  showResultModal.value = false
  currentRound.value++
  myScore.value = 0
  opponentScore.value = 0
  usedPoems.value = []
  messages.value = []
  startCountdown()
}

const clearRematchTimer = () => {
  clearTimeout(rematchTimer)
  rematchTimer = null
}

const resetRematchInvite = () => {
  clearRematchTimer()
  rematchInviteStatus.value = 'idle'
}

const continueDuelMatching = () => {
  resetRematchInvite()
  showResultModal.value = false
  isGameEnd.value = false
  selectedMode.value = 'duel'
  activeRoomId.value = ''
  roomState.value = null
  viewState.value = 'main'
  clearBattleTimers()
}

const inviteRematch = () => {
  // 邀请再战：直接返回匹配池，双方重新匹配
  continueDuelMatching()
  startMatching()
}

const acceptRematch = () => {
  rematchInviteStatus.value = 'accepted'
  uni.showToast({ title: '对方已接受再战', icon: 'none' })
  clearRematchTimer()
  rematchTimer = setTimeout(startDuelRematchBattle, 700)
}

const declineRematch = () => {
  rematchInviteStatus.value = 'declined'
  uni.showToast({ title: '对方未接受，返回匹配', icon: 'none' })
  clearRematchTimer()
  rematchTimer = setTimeout(continueDuelMatching, 900)
}

const startDuelRematchBattle = () => {
  resetRematchInvite()
  showResultModal.value = false
  isGameEnd.value = false
  selectedMode.value = 'duel'
  activeRoomId.value = ''
  roomState.value = null
  matchFound.value = true
  selfReady.value = true
  if (matchedPlayers.value.length < 2) {
    uni.showToast({ title: '对手信息已失效，请重新匹配', icon: 'none' })
    backToMain()
    return
  }
  matchedPlayers.value = matchedPlayers.value.map(player => ({ ...player, ready: true }))
  initBattle()
}

const finishGame = (win) => {
  clearBattleTimers()
  isGameEnd.value = true
  finalWin.value = !!win
  rewardPoints.value = calculateReward(win)
  // 同步积分到后端
  if (rewardPoints.value > 0) {
    syncPoints(rewardPoints.value).catch(() => {})
  }
  unlockTip.value = rewardPoints.value >= 80 ? '已解锁：自定义题库权限体' : ''
  rematchInviteStatus.value = 'idle'
  showResultModal.value = true
  if (win && selectedMode.value !== 'duel') {
    const coolDownEnd = Date.now() + 15 * 1000
    uni.setStorageSync('feihuaCoolDownEnd', coolDownEnd)
  }
}

const calculateReward = (win) => {
  if (!win) return Math.max(5, currentRound.value * 3)
  if (selectedMode.value === 'battle_royale') return activePlayers.value.length === 1 ? 100 : 60
  if (selectedMode.value === 'ai_battle') return Math.round(35 * selectedAiLevel.value.bonus)
  return 45
}

const winnerName = () => {
  if (selectedMode.value === 'battle_royale') return activePlayers.value[0]?.nickname || '未知'
  if (selectedMode.value === 'ai_battle') return finalWin.value ? '' : aiName.value
  return finalWin.value ? '' : opponentName.value
}

const finishBattle = () => {
  backToMain()
  checkCoolDown()
}

const confirmForfeitBattle = () => {
  const modeName = selectedMode.value === 'battle_royale' ? '多人打擂' : '双人对决'
  uni.showModal({
    title: '确认退出对局？',
    content: `当前正在${modeName}，退出将扣除 ${QUIT_PENALTY_POINTS} 积分，并判定本局弃权。`,
    confirmText: '确认退出',
    cancelText: '继续对战',
    success: (res) => {
       if (!res.confirm) return
       clearMatchTimer()
        clearInterval(roomTimer)
        if (activeRoomId.value) {
          forfeitRoomApi(activeRoomId.value).catch(() => null)
        }
        applyForfeitPenalty()
        backToMain()
      uni.showToast({ title: `已退出，扣除${QUIT_PENALTY_POINTS}积分`, icon: 'none' })
    }
  })
}

const applyForfeitPenalty = () => {
  const record = {
    id: Date.now(),
    mode: selectedMode.value,
    keyword: selectedKeyword.value,
    points: QUIT_PENALTY_POINTS,
    reason: '中途退出对局',
    createdAt: Date.now()
  }
  const history = uni.getStorageSync('feihuaForfeitPenalty') || []
  uni.setStorageSync('feihuaForfeitPenalty', [record, ...history].slice(0, 30))
}

const backToMain = () => {
  isMatching.value = false
  clearMatchTimer()
  clearInterval(roomTimer)
  clearBattleTimers()
  resetRematchInvite()
  if (wsUnsubscribe) {
    wsUnsubscribe()
    wsUnsubscribe = null
  }
  disconnectWebSocket()
  viewState.value = 'main'
  activeRoomId.value = ''
  roomState.value = null
  showResultModal.value = false
  showEliminateModal.value = false
}

const clearBattleTimers = () => {
  clearInterval(countdownTimer)
  clearInterval(roundTimer)
  clearInterval(botTimer)
  clearTimeout(botTimer)
  stopVoiceInput()
  countdownTimer = null
  roundTimer = null
  botTimer = null
}

const getRankClass = (index) => {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return ''
}

const rankLabel = (index) => index === 0 ? '🥇' : index === 1 ? '🥈' : index === 2 ? '🥉' : `#${index + 1}`

const openCollection = () => {
  showCollection.value = true
}

const startRecite = (item) => {
  uni.showModal({
    title: '背诵提示',
    content: `${item.sentence}\n\n${item.tip}`,
    showCancel: false
  })
}

onMounted(() => {
  checkCoolDown()
  loadAiProviderStatus()
})

onUnmounted(() => {
  clearMatchTimer()
  clearInterval(roomTimer)
  clearBattleTimers()
  clearRematchTimer()
  clearInterval(coolDownTimer)
  if (wsUnsubscribe) {
    wsUnsubscribe()
    wsUnsubscribe = null
  }
  disconnectWebSocket()
})
</script>

<style lang="scss" scoped>
.feihua-page {
  min-height: 100vh;
  background: #F5F0E8;
  color: #333;
}

.main-view,
.ai-select-view,
.matching-view,
.battle-view {
  min-height: 100vh;
  padding: 20rpx;
  box-sizing: border-box;
}

.matching-view {
  background: #F1E8DA;
}

.battle-view.royale-theme {
  background: #EFE6D6;
}

.battle-view.duel-theme {
  background: #E8EDF1;
}

.battle-view.ai-theme,
.ai-select-view {
  background: #E8EEE3;
}

.page-title-wrap {
  margin-bottom: 20rpx;
  text-align: center;
}

.page-title-line,
.section-title-row,
.mode-item,
.entry-left,
.battle-info-top,
.battle-info-bottom,
.battle-title-wrap,
.versus-row,
.score-card,
.ranking-item,
.rank-left,
.eliminated-row,
.collection-head,
.poem-line-top {
  display: flex;
  align-items: center;
}

.page-title-line {
  justify-content: center;
}

.page-title-icon {
  margin-right: 10rpx;
  font-size: 44rpx;
}

.page-title,
.page-subtitle,
.card-title,
.rule-line,
.mode-name,
.mode-desc,
.entry-title,
.entry-desc,
.battle-title,
.battle-round,
.small-label,
.keyword-strong,
.side-name,
.side-level,
.side-score,
.score-num,
.score-name,
.timer-label,
.countdown-number,
.rank-name,
.rank-score,
.eliminated-board-title,
.eliminated-name,
.eliminated-meta,
.modal-icon,
.modal-title,
.modal-desc,
.collection-title,
.poem-sentence,
.poem-source,
.poem-tip,
.ai-name,
.ai-desc,
.keyword-label,
.keyword-big,
.level-hint {
  display: block;
}

.page-title {
  font-size: 38rpx;
  font-weight: 800;
}

.page-subtitle {
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #7A6E64;
}

.white-card,
.collection-entry,
.message-card,
.answer-card,
.battle-info-card,
.score-card,
.thinking-card {
  margin-bottom: 10rpx;
  padding: 20rpx;
  border-radius: 24rpx;
  background: #fff;
  box-shadow: 0 8rpx 18rpx rgba(0, 0, 0, 0.09);
}

.reward-card {
  margin-bottom: 32rpx;
  padding: 32rpx;
  border-radius: 32rpx;
  background: #FFF4E2;
  border: 2rpx solid #F0D6BD;
  box-shadow: 0 10rpx 24rpx rgba(91, 70, 56, 0.1);
}

.reward-card .card-title {
  color: #5B2D22;
  font-weight: 900;
}

.reward-card .rule-line {
  color: #4F3A2B;
  font-weight: 700;
}

.match-capacity-card {
  margin-bottom: 32rpx;
  padding: 32rpx;
  border-radius: 32rpx;
  background: linear-gradient(135deg, #26362D 0%, #4F6B4F 72%, #8E6A3B 130%);
  box-shadow: 0 12rpx 28rpx rgba(38, 54, 45, 0.2);
}

.capacity-head {
  display: flex;
  align-items: flex-start;
  justify-content: space-between;
  gap: 24rpx;
  margin-bottom: 28rpx;
}

.capacity-title,
.capacity-desc,
.capacity-value,
.capacity-label,
.matching-title,
.matching-desc,
.state-label,
.state-value,
.matched-name,
.matched-meta,
.matched-status,
.connection-value,
.connection-label {
  display: block;
}

.capacity-title {
  font-size: 32rpx;
  font-weight: 800;
  color: #FFF8E8;
}

.capacity-desc {
  margin-top: 8rpx;
  font-size: 24rpx;
  line-height: 1.45;
  color: #F6E8D0;
}

.capacity-badge {
  padding: 8rpx 18rpx;
  border-radius: 999rpx;
  background: #FFF4D6;
  color: #35513B;
  font-size: 22rpx;
  font-weight: 900;
}

.capacity-grid,
.connection-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 16rpx;
}

.capacity-item,
.connection-item {
  padding: 20rpx 10rpx;
  border-radius: 20rpx;
  background: rgba(255, 248, 232, 0.94);
  text-align: center;
}

.capacity-value,
.connection-value {
  font-size: 30rpx;
  font-weight: 800;
  color: #5F755F;
}

.capacity-label,
.connection-label {
  margin-top: 6rpx;
  font-size: 22rpx;
  color: #7A6E64;
}

.card-title {
  margin-bottom: 24rpx;
  font-size: 32rpx;
  font-weight: 700;
}

.card-title.no-margin {
  margin-bottom: 0;
}

.card-title.center {
  text-align: center;
}

.keyword-grid,
.category-row {
  display: flex;
  flex-wrap: wrap;
  gap: 16rpx;
}

.keyword-pill,
.category-pill {
  padding: 16rpx 32rpx;
  border-radius: 999rpx;
  background: #EDE8E0;
  color: #7A6E64;
  font-size: 26rpx;
}

.keyword-pill.active,
.category-pill.active {
  background: #C84A31;
  color: #F5EDE0;
}

.custom-row {
  display: flex;
  margin-top: 24rpx;
}

.custom-input {
  flex: 1;
  height: 80rpx;
  padding: 0 32rpx;
  border-radius: 24rpx;
  background: #EDE8E0;
  font-size: 28rpx;
  box-sizing: border-box;
}

.use-button {
  margin-left: 16rpx;
  padding: 0 32rpx;
  border-radius: 24rpx;
  background: #C84A31;
  color: #F5EDE0;
  line-height: 80rpx;
  font-size: 28rpx;
}

.mode-list,
.rule-list,
.message-list,
.collection-list {
  display: flex;
  flex-direction: column;
  gap: 24rpx;
}

.mode-item {
  padding: 32rpx;
  border: 4rpx solid #E0D8CD;
  border-radius: 24rpx;
}

.mode-item.active {
  border-color: #C84A31;
  background: rgba(139, 69, 19, 0.05);
}

.mode-item.ai-level.active {
  border-color: #6B8F71;
  background: #E7EFE5;
}

.mode-icon,
.ai-level-icon {
  width: 96rpx;
  height: 96rpx;
  margin-right: 32rpx;
  border-radius: 24rpx;
  text-align: center;
  line-height: 96rpx;
  font-size: 44rpx;
}

.red-orange { background: #C84A31; }
.blue-purple { background: #C84A31; }
.green-teal { background: #C84A31; }
.ai-level-icon.easy { background: #E7EFE5; }
.ai-level-icon.normal { background: #ccfbf1; }
.ai-level-icon.hard { background: #ffedd5; }
.ai-level-icon.inferno { background: #fee2e2; }

.mode-copy {
  flex: 1;
}

.mode-name {
  font-size: 30rpx;
  font-weight: 700;
}

.mode-desc,
.level-hint,
.rule-line {
  margin-top: 8rpx;
  font-size: 26rpx;
  line-height: 1.5;
  color: #7A6E64;
}

.level-hint {
  font-size: 22rpx;
  color: #9ca3af;
}

.check-mark,
.ai-check {
  color: #C84A31;
  font-size: 36rpx;
  font-weight: 700;
}

.ai-check {
  color: #6B8F71;
}

.section-title-icon {
  margin-right: 16rpx;
  font-size: 40rpx;
}

.start-button,
.ai-start-button,
.back-button,
.modal-button,
.submit-button,
.recite-button {
  border-radius: 24rpx;
  text-align: center;
  font-weight: 700;
}

.start-button,
.ai-start-button {
  margin-bottom: 32rpx;
  padding: 32rpx 0;
  background: #C84A31;
  color: #F5EDE0;
  font-size: 36rpx;
  box-shadow: 0 8rpx 24rpx rgba(139, 69, 19, 0.24);
}

.start-button.disabled {
  background: #d1d5db;
  color: #7A6E64;
}

.ai-start-button,
.submit-button.ai {
  background: #C84A31;
}

.back-button {
  padding: 28rpx 0;
  background: #EDE8E0;
  color: #7A6E64;
  font-size: 30rpx;
}

.matching-hero {
  margin-bottom: 32rpx;
  padding: 48rpx 32rpx;
  border-radius: 36rpx;
  background: #C84A31;
  color: #F5EDE0;
  text-align: center;
  box-shadow: 0 10rpx 28rpx rgba(37, 99, 235, 0.22);
}

.matching-radar {
  position: relative;
  width: 180rpx;
  height: 180rpx;
  margin: 0 auto 28rpx;
  display: flex;
  align-items: center;
  justify-content: center;
}

.radar-ring {
  position: absolute;
  inset: 0;
  border: 2rpx solid rgba(255, 255, 255, 0.55);
  border-radius: 50%;
  animation: radar 1.8s infinite;
}

.radar-ring.two {
  animation-delay: 0.6s;
}

.radar-core {
  position: relative;
  z-index: 1;
  width: 104rpx;
  height: 104rpx;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.22);
  text-align: center;
  line-height: 104rpx;
  font-size: 48rpx;
}

.matching-title {
  font-size: 42rpx;
  font-weight: 800;
}

.matching-desc {
  margin-top: 12rpx;
  font-size: 26rpx;
  opacity: 0.9;
}

.match-state-card {
  margin-bottom: 32rpx;
  padding: 32rpx;
  border-radius: 32rpx;
  background: #fff;
  box-shadow: 0 8rpx 18rpx rgba(0, 0, 0, 0.09);
}

.match-state-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 24rpx;
  margin-bottom: 18rpx;
}

.state-label {
  font-size: 26rpx;
  color: #7A6E64;
}

.state-value {
  flex: 1;
  text-align: right;
  font-size: 28rpx;
  font-weight: 700;
  color: #5B4638;
}

.state-value.primary {
  color: #C84A31;
  font-size: 34rpx;
}

.match-progress-track {
  height: 18rpx;
  margin-top: 24rpx;
  border-radius: 999rpx;
  background: #E0D8CD;
  overflow: hidden;
}

.match-progress-fill {
  height: 100%;
  border-radius: 999rpx;
  background: #C84A31;
  transition: width 0.3s ease;
}

.matched-list {
  display: flex;
  flex-direction: column;
  gap: 20rpx;
  margin-top: 24rpx;
}

.matched-player {
  display: flex;
  align-items: center;
  gap: 18rpx;
  padding: 20rpx;
  border-radius: 22rpx;
  background: #EDE8E0;
}

.matched-avatar {
  width: 72rpx;
  height: 72rpx;
  border-radius: 50%;
  background: #C84A31;
  color: #F5EDE0;
  text-align: center;
  line-height: 72rpx;
  font-weight: 800;
}

.matched-avatar.me {
  background: #C84A31;
}

.matched-copy {
  flex: 1;
}

.matched-name {
  font-size: 28rpx;
  font-weight: 700;
  color: #5B4638;
}

.matched-meta {
  margin-top: 4rpx;
  font-size: 23rpx;
  color: #7A6E64;
}

.matched-status {
  padding: 8rpx 16rpx;
  border-radius: 999rpx;
  background: #e0f2fe;
  color: #0369a1;
  font-size: 22rpx;
}

.matched-status.ready {
  background: #E7EFE5;
  color: #6B8F71;
}

.collection-entry {
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.entry-icon {
  margin-right: 24rpx;
  font-size: 48rpx;
}

.entry-title {
  font-size: 30rpx;
  font-weight: 700;
}

.entry-desc {
  margin-top: 4rpx;
  font-size: 24rpx;
  color: #7A6E64;
}

.entry-link {
  color: #C84A31;
  font-weight: 700;
}

.ai-master-card,
.keyword-display {
  text-align: center;
}

.ai-avatar {
  width: 120rpx;
  height: 120rpx;
  margin: 0 auto 16rpx;
  border-radius: 50%;
  background: #C84A31;
  text-align: center;
  line-height: 120rpx;
  font-size: 52rpx;
  box-shadow: 0 6rpx 14rpx rgba(20, 184, 166, 0.28);
}

.ai-name {
  font-size: 30rpx;
  font-weight: 700;
}

.ai-desc,
.keyword-label {
  margin-top: 4rpx;
  font-size: 22rpx;
  color: #7A6E64;
}

.ai-provider {
  display: inline-block;
  margin-top: 8rpx;
  padding: 6rpx 14rpx;
  border-radius: 999rpx;
  background: #e7f4ee;
  color: #2f7a4f;
  font-size: 20rpx;
  font-weight: 900;
}

.ai-provider.fallback {
  background: #fff2d8;
  color: #9a5b2c;
}

.keyword-big {
  margin-top: 4rpx;
  font-size: 40rpx;
  font-weight: 800;
  color: #C84A31;
}

.ai-select-view .mode-list { gap: 14rpx; }
.ai-select-view .mode-item { padding: 18rpx; }
.ai-select-view .ai-level-icon {
  width: 72rpx;
  height: 72rpx;
  margin-right: 16rpx;
  line-height: 72rpx;
  font-size: 32rpx;
}
.ai-select-view .mode-name { font-size: 26rpx; }
.ai-select-view .mode-desc { font-size: 22rpx; margin-top: 4rpx; }
.ai-select-view .level-hint { font-size: 20rpx; }
.ai-select-view .ai-check { font-size: 28rpx; }
.ai-select-view .ai-start-button { padding: 20rpx 0; font-size: 30rpx; margin-bottom: 16rpx; }
.ai-select-view .back-button { padding: 18rpx 0; font-size: 26rpx; }

.room-tip {
  margin-bottom: 32rpx;
  padding: 16rpx 32rpx;
  border-radius: 999rpx;
  background: #ffedd5;
  color: #C84A31;
  text-align: center;
  font-size: 26rpx;
  font-weight: 700;
}

.room-tip.blue {
  background: #dbeafe;
  color: #1d4ed8;
}

.battle-info-top,
.battle-info-bottom {
  justify-content: space-between;
}

.battle-info-top {
  margin-bottom: 10rpx;
}

.battle-title-icon {
  margin-right: 10rpx;
  font-size: 32rpx;
}

.battle-title {
  font-size: 28rpx;
  font-weight: 700;
}

.battle-round,
.small-label {
  color: #7A6E64;
  font-size: 22rpx;
}

.keyword-strong {
  display: inline;
  color: #C84A31;
  font-size: 28rpx;
  font-weight: 800;
}

.keyword-strong.danger {
  color: #C84A31;
}

.difficulty-badge {
  padding: 10rpx 24rpx;
  border-radius: 999rpx;
  background: #E7EFE5;
  color: #6B8F71;
}

.forfeit-button {
  margin-top: 8rpx;
  height: 52rpx;
  border-radius: 999rpx;
  background: #fff4e6;
  border: 2rpx solid #d99a5f;
  color: #9a5a2e;
  text-align: center;
  line-height: 52rpx;
  font-size: 22rpx;
  font-weight: 900;
}

.back-button.danger {
  background: #fff4e6;
  border: 2rpx solid #d99a5f;
  color: #9a5a2e;
  font-weight: 900;
}

.versus-row {
  justify-content: space-between;
  margin-bottom: 10rpx;
}

.side-player {
  text-align: center;
}

.side-avatar {
  width: 100rpx;
  height: 100rpx;
  margin: 0 auto 8rpx;
  border-radius: 50%;
  border: 6rpx solid #fff;
  text-align: center;
  line-height: 94rpx;
  font-size: 40rpx;
  box-shadow: 0 6rpx 14rpx rgba(0, 0, 0, 0.14);
}

.side-avatar.me { background: #C84A31; }
.side-avatar.opponent { background: #C84A31; }
.side-avatar.ai { background: #C84A31; }

.side-name {
  font-size: 24rpx;
  font-weight: 700;
}

.side-level {
  margin-top: 2rpx;
  color: #7A6E64;
  font-size: 20rpx;
}

.side-score {
  margin-top: 2rpx;
  font-size: 26rpx;
  font-weight: 800;
}

.my-score { color: #C84A31; }
.opponent-score { color: #627487; }

.vs-text {
  color: #9ca3af;
  font-size: 44rpx;
  font-weight: 800;
}

.score-card {
  justify-content: space-around;
}

.score-cell {
  text-align: center;
}

.score-num {
  font-size: 48rpx;
  font-weight: 800;
}

.score-name {
  color: #7A6E64;
  font-size: 26rpx;
}

.timer-card {
  margin-bottom: 32rpx;
  padding: 48rpx;
  border-radius: 32rpx;
  background: #C84A31;
  color: #F5EDE0;
  text-align: center;
  box-shadow: 0 8rpx 24rpx rgba(249, 115, 22, 0.24);
}

.ai-theme .timer-card {
  background: #C84A31;
}

.duel-theme .timer-card {
  background: #C84A31;
}

.timer-label {
  margin-bottom: 16rpx;
  opacity: 0.9;
}

.countdown-number {
  font-size: 96rpx;
  font-weight: 800;
}

.countdown-number.urgent {
  animation: pulse 0.8s infinite;
}

.timer-inline {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12rpx;
  margin-top: 8rpx;
  padding: 4rpx 0;
}
.timer-inline .countdown-number {
  font-size: 32rpx;
  font-weight: 800;
}
.timer-inline .timer-label {
  margin-bottom: 0;
  font-size: 20rpx;
}

.bounce {
  animation: bounce 0.9s infinite;
}

.thinking-card {
  display: flex;
  align-items: center;
  justify-content: center;
}

.thinking-icon {
  margin-right: 20rpx;
  font-size: 44rpx;
}

.thinking-text {
  color: #7A6E64;
}

.ranking-card {
  padding-bottom: 24rpx;
}

.ranking-list {
  display: flex;
  flex-direction: column;
  gap: 16rpx;
  margin-top: 24rpx;
}

.ranking-item {
  justify-content: space-between;
  padding: 24rpx;
  border-radius: 24rpx;
  background: #EDE8E0;
}

.ranking-item.gold { background: #fefce8; border: 4rpx solid #facc15; }
.ranking-item.silver { background: #EDE8E0; border: 4rpx solid #d1d5db; }
.ranking-item.bronze { background: #EDE8E0; border: 4rpx solid #fdba74; }
.ranking-item.eliminated { opacity: 0.5; text-decoration: line-through; }

.survive-text {
  color: #4D7654;
  font-size: 25rpx;
  font-weight: 900;
}

.rank-index {
  margin-right: 24rpx;
  font-size: 36rpx;
}

.rank-name {
  font-size: 28rpx;
  font-weight: 700;
}

.rank-score {
  font-size: 24rpx;
  color: #7A6E64;
}

.eliminated-text {
  color: #C84A31;
  font-size: 26rpx;
}

.eliminated-board {
  margin-top: 28rpx;
  padding-top: 24rpx;
  border-top: 2rpx dashed #D7C8B8;
}

.eliminated-board-title {
  margin-bottom: 16rpx;
  color: #7A6E64;
  font-size: 25rpx;
  font-weight: 900;
}

.eliminated-row {
  justify-content: space-between;
  gap: 16rpx;
  margin-bottom: 14rpx;
  padding: 20rpx;
  border-radius: 20rpx;
  background: #F7E8E4;
}

.eliminated-rank {
  flex-shrink: 0;
  color: #C84A31;
  font-size: 26rpx;
  font-weight: 900;
}

.eliminated-copy {
  flex: 1;
  min-width: 0;
}

.eliminated-name {
  color: #4A3B32;
  font-size: 26rpx;
  font-weight: 800;
}

.eliminated-meta {
  margin-top: 4rpx;
  color: #8E6A5A;
  font-size: 22rpx;
}

.eliminated-lock {
  flex-shrink: 0;
  color: #9A5A2E;
  font-size: 22rpx;
  font-weight: 800;
}

.message-card {
  height: 200rpx;
  box-sizing: border-box;
}

.message-title-row {
  margin-bottom: 20rpx;
}

.message-line {
  padding: 10rpx;
  border-radius: 16rpx;
  background: rgba(139, 69, 19, 0.08);
  color: #C84A31;
  font-size: 26rpx;
}

.message-line.system {
  background: #EDE8E0;
  color: #7A6E64;
}

.message-line.ai {
  background: #E7EFE5;
  color: #6B8F71;
}

.message-line.duplicate {
  background: #fee2e2;
  color: #C84A31;
}

.message-player {
  font-weight: 700;
}

.ai-source {
  margin-left: 10rpx;
  padding: 4rpx 10rpx;
  border-radius: 999rpx;
  background: rgba(107, 143, 113, 0.16);
  color: #4D7654;
  font-size: 21rpx;
  font-weight: 800;
}

.ai-source.fallback {
  background: #fff2d8;
  color: #9a5b2c;
}

.score-plus { color: #6B8F71; }
.score-minus { color: #C84A31; }

.answer-card {
  margin-bottom: 0;
}

.answer-row {
  display: flex;
  align-items: center;
  gap: 10rpx;
}

.poem-input {
  flex: 1;
  min-width: 0;
  height: 68rpx;
  padding: 0 20rpx;
  border-radius: 20rpx;
  background: #EDE8E0;
  font-size: 28rpx;
  box-sizing: border-box;
}

.voice-button {
  flex-shrink: 0;
  width: 148rpx;
  height: 68rpx;
  border-radius: 20rpx;
  background: #4D7654;
  color: #F5EDE0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24rpx;
  font-weight: 900;
  box-shadow: 0 8rpx 18rpx rgba(77, 118, 84, 0.18);
}

.voice-button.listening {
  background: #C84A31;
  animation: pulse 0.8s infinite;
}

.voice-button.disabled {
  opacity: 0.48;
}

.voice-hint {
  display: block;
  margin-top: 8rpx;
  color: #8E6A5A;
  font-size: 23rpx;
  line-height: 1.4;
}

.voice-hint.active {
  color: #4D7654;
  font-weight: 800;
}

.submit-button {
  margin-top: 10rpx;
  padding: 18rpx 0;
  background: #C84A31;
  color: #F5EDE0;
  font-size: 28rpx;
}

.modal-mask,
.collection-mask {
  position: fixed;
  inset: 0;
  z-index: 100;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
}

.modal-card {
  width: calc(100vw - 64rpx);
  max-width: 640rpx;
  padding: 48rpx;
  border-radius: 32rpx;
  background: #fff;
  text-align: center;
  box-sizing: border-box;
}

.modal-icon {
  margin-bottom: 24rpx;
  font-size: 96rpx;
}

.modal-title {
  margin-bottom: 16rpx;
  font-size: 40rpx;
  font-weight: 800;
  color: #C84A31;
}

.modal-title.red {
  color: #C84A31;
}

.modal-desc {
  margin-bottom: 24rpx;
  color: #7A6E64;
  font-size: 28rpx;
  line-height: 1.5;
}

.reward-summary {
  display: flex;
  flex-direction: column;
  gap: 8rpx;
  margin-bottom: 24rpx;
  color: #6B8F71;
  font-weight: 700;
}

.modal-button {
  padding: 26rpx 0;
  border-radius: 22rpx;
  background: #C84A31;
  color: #F5EDE0;
  font-size: 28rpx;
  font-weight: 900;
}

.modal-button.secondary {
  background: #EDE8E0;
  color: #4A3B32;
}

.modal-button.disabled {
  opacity: 0.58;
}

.duel-result-actions {
  margin-top: 10rpx;
}

.rematch-status {
  display: block;
  margin-bottom: 22rpx;
  color: #7A6E64;
  font-size: 25rpx;
  line-height: 1.45;
}

.rematch-status.waiting {
  color: #9A5A2E;
}

.rematch-status.accepted {
  color: #4D7654;
}

.rematch-status.declined {
  color: #C84A31;
}

.modal-action-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 18rpx;
}

.collection-panel {
  width: calc(100vw - 48rpx);
  height: 84vh;
  padding: 32rpx;
  border-radius: 32rpx;
  background: #fff;
  box-sizing: border-box;
}

.collection-head {
  justify-content: space-between;
  margin-bottom: 24rpx;
}

.collection-title {
  font-size: 36rpx;
  font-weight: 800;
}

.collection-close {
  color: #9ca3af;
  font-size: 56rpx;
  line-height: 1;
}

.collection-search {
  margin-bottom: 24rpx;
}

.collection-input {
  height: 84rpx;
  padding: 0 28rpx;
  border-radius: 24rpx;
  background: #EDE8E0;
  box-sizing: border-box;
}

.category-row {
  margin-bottom: 24rpx;
}

.collection-list {
  height: calc(84vh - 260rpx);
}

.poem-line-card {
  margin-bottom: 24rpx;
  padding: 28rpx;
  border-radius: 24rpx;
  background: #F5F0E8;
}

.poem-line-top {
  justify-content: space-between;
  gap: 16rpx;
}

.poem-sentence {
  flex: 1;
  font-size: 30rpx;
  font-weight: 700;
  color: #333;
  line-height: 1.45;
}

.error-tag {
  padding: 6rpx 16rpx;
  border-radius: 999rpx;
  background: #fee2e2;
  color: #C84A31;
  font-size: 22rpx;
}

.poem-source {
  margin-top: 12rpx;
  color: #C84A31;
  font-size: 24rpx;
}

.poem-tip {
  margin-top: 8rpx;
  color: #7A6E64;
  font-size: 24rpx;
  line-height: 1.5;
}

.recite-button {
  margin-top: 18rpx;
  padding: 18rpx 0;
  background: #C84A31;
  color: #F5EDE0;
}

@keyframes pulse {
  0%, 100% { opacity: 1; transform: scale(1); }
  50% { opacity: 0.72; transform: scale(1.06); }
}

@keyframes bounce {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-16rpx); }
}

@keyframes radar {
  0% { transform: scale(0.55); opacity: 0.9; }
  100% { transform: scale(1.25); opacity: 0; }
}
</style>

