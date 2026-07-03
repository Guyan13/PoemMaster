<template>
  <view class="map-shell">
    <view class="hero-card">
      <view class="hero-main">
        <view class="brand-block">
          <text class="eyebrow">搜韵网合作 · 30+城市题库</text>
          <text class="brand-title">诗词地图团战</text>
          <text class="brand-desc">3-5人组队，在30分钟对局内抢占诗词名城；按占领城市数和总难度分排名。</text>
        </view>
        <view class="match-clock">
          <text>{{ activeMatch ? '对局倒计时' : '单局时长' }}</text>
          <text>{{ matchTimeText }}</text>
        </view>
      </view>
      <view class="map-stats" style="margin-top: 0;">
        <view v-for="item in mapStats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view class="top-actions" style="margin-top: 12rpx; margin-bottom: 0;">
        <view @tap.stop="goTeam">组队/邀请</view>
        <view @tap.stop="handleMatchButton">{{ matchButtonText }}</view>
        <view @tap.stop="goRank">团队榜</view>
        <view @tap.stop="goFreeTicket">免票专区</view>
      </view>
    </view>

    <view class="map-card">
      <map
        v-if="nativeMapEnabled"
        id="poetryMap"
        class="amap-view"
        provider="amap"
        :latitude="mapCenter.latitude"
        :longitude="mapCenter.longitude"
        :scale="mapScale"
        :markers="markers"
        :show-location="true"
        @markertap="onMarkerTap"
      ></map>
      <view v-else class="fallback-map">
        <view class="fallback-map-head">
          <view>
            <text>城市棋盘地图</text>
            <text>高德地图 Key 未配置，先用可交互城市分布图承载占城玩法。</text>
          </view>
          <text @click="showMapKeyHelp">配置说明</text>
        </view>
        <view class="fallback-map-board">
          <view class="map-route one"></view>
          <view class="map-route two"></view>
          <view
            v-for="city in fallbackMapCities"
            :key="`fallback-${city.id}`"
            class="fallback-city-dot"
            :class="[{ active: selectedCity?.id === city.id }, getCityStatus(city)]"
            :style="{ left: `${city.x}%`, top: `${city.y}%` }"
            @click="selectCity(city)"
          >
            <text>{{ city.short }}</text>
          </view>
        </view>
        <view class="fallback-map-actions">
          <view @click="showMapKeyHelp">如何配置真实地图</view>
          <view @click="tryNativeMap">已配置Key，尝试显示</view>
        </view>
      </view>
    </view>
    <view class="map-caption">
      <text>先组好队伍并匹配对局，再点击城市发起占领、进攻或防御挑战。</text>
    </view>

    <view v-if="selectedCity" class="focus-card">
      <view class="focus-head">
        <view class="city-token" :class="getCityStatus(selectedCity)">{{ selectedCity.short }}</view>
        <view class="focus-title-wrap">
          <text class="city-title">{{ selectedCity.name }} · {{ selectedCity.landmark }}</text>
          <text class="city-sub">{{ selectedCity.province }} · {{ selectedCity.questionCount }}题 · 难度{{ selectedCity.difficulty }}</text>
        </view>
        <text class="status-badge" :class="getCityStatus(selectedCity)">{{ getCityStatusLabel(selectedCity) }}</text>
      </view>
      <view class="poem-box">
        <text>{{ selectedCity.poem }}</text>
        <text>-- {{ selectedCity.author }}《{{ selectedCity.title }}》</text>
      </view>
      <view class="focus-metrics">
        <view><text>{{ selectedCity.questionCount }}</text><text>题组</text></view>
        <view><text>{{ cityDifficultyScore(selectedCity) }}</text><text>难度分</text></view>
        <view><text>{{ selectedCity.defense }}</text><text>防御</text></view>
      </view>
      <view class="owner-line">
        <text>当前占领团队</text>
        <text>{{ getCityOwnerText(selectedCity) }}</text>
      </view>
      <view class="panel-actions">
        <view class="secondary-btn" @click="goTeam">组队邀请</view>
        <view class="primary-btn" :class="[getCityStatus(selectedCity), { disabled: isCityLockedByOther(selectedCity) || isTeamAnswerSlotFull(selectedCity) }]" @click="handleCityAction(selectedCity)">{{ getChallengeActionText(selectedCity) }}</view>
      </view>
    </view>

    <view class="city-strip card-block">
      <view class="section-head">
        <view>
          <text class="section-title">城市题组</text>
          <text class="section-sub">每城1组诗词题，5-8道，按难度分级。</text>
        </view>
        <text>{{ cities.length }}城</text>
      </view>
      <scroll-view scroll-x class="city-scroll">
        <view
          v-for="city in cities"
          :key="city.id"
          class="city-chip"
          :class="[{ active: selectedCity?.id === city.id }, getCityStatus(city)]"
          @click="selectCity(city)"
        >
          <text class="city-chip-icon">{{ city.short }}</text>
          <view class="city-chip-body">
            <text class="city-chip-name">{{ city.name }}</text>
            <text class="city-chip-state">{{ getCityStatusLabel(city) }}</text>
          </view>
        </view>
      </scroll-view>
    </view>

    <view class="match-card card-block">
      <view class="team-summary">
        <view>
          <text class="team-name">{{ team.name }}</text>
          <text class="team-meta">{{ team.memberCount ?? '-' }}/{{ team.maxMembers ?? '-' }}人 · 占领{{ team.cityCount ?? 0 }}城 · 防御{{ team.defense ?? 0 }}</text>
        </view>
        <view class="team-score"><text>{{ team.totalPoints }}</text><text>团队分</text></view>
      </view>
      <view v-if="activeMatch && roomStatus === 'waiting'" class="match-state">
        <view>
          <text>匹配成功 · 等待准备</text>
          <text>房间 {{ activeMatch.roomId }}</text>
        </view>
        <view v-for="(t, i) in roomTeams" :key="i">
          <text>队伍 {{ i + 1 }}</text>
          <text>{{ t.ready ? '✅已准备' : '⏳未准备' }}</text>
        </view>
        <view class="match-cta" :class="{ ready: roomReady }" @tap.stop="doReadyRoom">
          {{ roomReady ? '已准备 · 等待其他队伍...' : '点击准备' }}
        </view>
      </view>
      <view v-else-if="activeMatch && roomStatus === 'matching'" class="match-state">
        <text>正在匹配对手...</text>
      </view>
      <view v-else-if="activeMatch" class="match-state">
        <view>
          <text>当前对局</text>
          <text>{{ activeMatch.roomId }} · 剩余{{ matchTimeText }}</text>
        </view>
        <view>
          <text>同场队伍</text>
          <text>{{ (activeMatch.matchedTeams || []).join('、') || '暂无' }}</text>
        </view>
        <view>
          <text>我方答题位</text>
          <text>{{ teamActiveCityCount }}/{{ TEAM_ACTIVE_CITY_LIMIT }} 城同时推进</text>
        </view>
      </view>
      <view v-else class="match-guide" @tap.stop="matchBattle">
        <text>还未进入对局</text>
        <text>先匹配 2-3 支队伍，再开始抢占地图城市</text>
      </view>
      <view class="match-cta" :class="{ active: activeMatch }" @tap.stop="handleMatchButton">
        {{ activeMatch ? '城市挑战' : '开始匹配对局' }}
      </view>
      <view v-if="activeMatch" class="quit-match" @tap.stop="quitMatch">退出对局</view>
    </view>

    <view v-if="showCityOverview" class="overview-mask" @click="showCityOverview = false">
      <view class="overview-panel" @click.stop>
        <view class="overview-head">
          <view>
            <text class="overview-title">城市占领总览</text>
            <text class="overview-sub">查看本局每座城市状态，点击城市直接进入答题挑战。</text>
          </view>
          <text class="overview-close" @click="showCityOverview = false">关闭</text>
        </view>
        <view class="overview-stats">
          <view v-for="item in cityOverviewStats" :key="item.label">
            <text>{{ item.value }}</text>
            <text>{{ item.label }}</text>
          </view>
        </view>
        <scroll-view scroll-y class="overview-list">
          <view
            v-for="city in cityOverviewList"
            :key="`overview-${city.id}`"
            class="overview-city"
            :class="getCityStatus(city)"
            @click="startCityFromOverview(city)"
          >
            <view class="overview-city-token">{{ city.short }}</view>
            <view class="overview-city-body">
              <text>{{ city.name }} · {{ city.landmark }}</text>
              <text>{{ getCityOwnerText(city) }}</text>
            </view>
            <view class="overview-action" :class="[getCityStatus(city), { disabled: isCityLockedByOther(city) || isTeamAnswerSlotFull(city) }]">{{ getChallengeActionText(city) }}</view>
          </view>
        </scroll-view>
      </view>
    </view>

    <view v-if="showMatchResultModal" class="result-mask">
      <view class="result-panel">
        <view class="result-head">
          <text class="result-title">对局结算</text>
          <text class="result-sub">{{ activeMatch?.roomId || '地图团战' }} · 占城数第一为胜者</text>
        </view>
        <view class="winner-card" :class="{ mine: isMyTeamWinner }">
          <text>{{ isMyTeamWinner ? '我方胜利' : '本局胜者' }}</text>
          <text>{{ matchWinner?.teamName || '暂无胜者' }}</text>
          <text>占领 {{ matchWinner?.cityCount || 0 }} 城 · 难度分 {{ matchWinner?.difficultyScore || 0 }}</text>
        </view>
        <view class="result-rule">排名按占领城市数优先，城市数相同时比较总难度分。</view>
        <scroll-view scroll-y class="result-rank-list">
          <view v-for="item in matchSettlementRanks" :key="item.teamName" class="result-rank-item" :class="{ mine: item.isMine, winner: item.rank === 1 }">
            <text class="rank-no">{{ item.rank }}</text>
            <view class="rank-main">
              <text>{{ item.teamName }}</text>
              <text>{{ item.cityNames.length ? item.cityNames.join('、') : '本局暂未占城' }}</text>
            </view>
            <view class="rank-score">
              <text>{{ item.cityCount }}城</text>
              <text>{{ item.difficultyScore }}分</text>
            </view>
          </view>
        </scroll-view>
        <view class="result-actions">
          <view class="secondary-btn" @click="goRank">查看团队榜</view>
          <view class="primary-btn" @click="closeMatchResult">知道了</view>
        </view>
      </view>
    </view>

    <MobileShell />
  </view>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import MobileShell from '../../components/MobileShell.vue'
import { createMapRoom, getCityList, getMapRankings, getMyRoom, getMyTeam, readyMapRoom } from '../../services/map'
import { getUserStorage, setUserStorage } from '../../utils/user-storage'

const mapCenter = ref({ latitude: 35.8617, longitude: 104.1954 })
const mapScale = ref(4)
const cities = ref([])
const selectedCity = ref(null)
const activeMatch = ref(null)
const matching = ref(false)
const showCityOverview = ref(false)
const showMatchResultModal = ref(false)
const matchWarningShown = ref(false)
const getNativeMapDefault = () => {
  const stored = uni.getStorageSync('poetryMapNativeEnabled')
  if (stored === true || stored === false) return stored
  const info = uni.getSystemInfoSync()
  return ['app', 'android', 'ios'].includes(info.uniPlatform) || ['android', 'ios'].includes(info.platform)
}
const nativeMapEnabled = ref(getNativeMapDefault())
const MATCH_DURATION_SECONDS = 30 * 60
const MATCH_END_WARNING_SECONDS = 3 * 60
const TEAM_ACTIVE_CITY_LIMIT = 2
const matchRemainingSeconds = ref(MATCH_DURATION_SECONDS)
let matchTimer = null
const roomTeams = ref([])
const roomReady = ref(false)
const roomStatus = ref('')
const team = ref({ id: '', name: '', memberCount: 0, maxMembers: 0, cityCount: 0, targetCities: 0, defense: 0, totalPoints: 0 })
const teamGoals = ref([])
const rankings = ref({ cityHot: [] })
const rules = ref([
  '每个城市对应1组诗词题，题量5-8道，按代表诗词和难度分级。',
  '30分钟对局内，占领城市数量多、总难度分高的团队获胜。',
  '3-5人组队，队内任意成员可答题，同队最多同时推进2座城市。',
  '挑战更高难度诗词可增加防御，攻取对手城市需挑战更高难度题组。',
  '当日团队榜按占领城市数量、总难度等级实时排序。'
])

const fallbackCities = []

const ownedCities = computed(() => cities.value.filter(city => isOwnedByTeam(city)))
const knownOwnedCount = computed(() => ownedCities.value.length)
const cityHotPreview = computed(() => {
  const remoteHot = rankings.value.cityHot || []
  if (remoteHot.length) return remoteHot.slice(0, 3)
  return cities.value.slice(0, 3).map((city, index) => ({
    id: city.id,
    rank: index + 1,
    name: `${city.name} · ${city.landmark}`,
    challengeCount: 900 - index * 120,
    heat: 96 - index * 6
  }))
})
const compactRules = computed(() => [
  { title: '题组', desc: rules.value[0] || '每城1组诗词题，5-8道。' },
  { title: '赛局', desc: rules.value[1] || '30分钟内按占城数和总难度分排名。' },
  { title: '组队', desc: rules.value[2] || '3-5人组队，2-3队同场竞技。' },
  { title: '攻防', desc: rules.value[3] || '高难题组提升防御，攻取对手需更高难度。' }
])
const matchTimeText = computed(() => formatMatchTime(matchRemainingSeconds.value))
const matchButtonText = computed(() => {
  if (matching.value) return '匹配中'
  const currentMatch = activeMatch.value
  if (!currentMatch) return '匹配对局'
  return currentMatch.status === 'ended' ? '重新匹配' : '城市挑战'
})
const mapStats = computed(() => [
  { label: '城市题库', value: `${cities.value.length || 0}+` },
  { label: '对局队伍', value: activeMatch.value ? activeMatch.value.matchedTeams.length : '待匹配' },
  { label: '队伍人数', value: team.value.id ? `${team.value.memberCount ?? '-'}/${team.value.maxMembers ?? '-'}` : '未组队' },
  { label: '我方占城', value: team.value.cityCount ?? knownOwnedCount.value ?? 0 }
])

const teamActiveCityStates = computed(() => {
  const states = activeMatch.value?.cityStates || []
  return states.filter(state => state.lockStatus === 'answering' && state.lockedByTeam === team.value.name)
})
const teamActiveCityCount = computed(() => teamActiveCityStates.value.length)
const markers = computed(() => cities.value.map(city => ({
  id: Number(city.id),
  latitude: Number(city.latitude),
  longitude: Number(city.longitude),
  title: city.name,
  iconPath: '/static/tab/map-active.png',
  width: 28,
  height: 28,
  anchor: { x: 0.5, y: 1 },
  callout: {
    content: `${city.name}\n${city.author}《${city.title}》`,
    color: '#3d2817',
    fontSize: 12,
    borderRadius: 8,
    bgColor: '#fff8e8',
    padding: 8,
    display: selectedCity.value?.id === city.id ? 'ALWAYS' : 'BYCLICK'
  }
})))
const fallbackMapCities = computed(() => {
  const list = cities.value.length ? cities.value : fallbackCities.map(normalizeCity)
  const latitudes = list.map(city => Number(city.latitude)).filter(Number.isFinite)
  const longitudes = list.map(city => Number(city.longitude)).filter(Number.isFinite)
  const minLat = Math.min(...latitudes)
  const maxLat = Math.max(...latitudes)
  const minLng = Math.min(...longitudes)
  const maxLng = Math.max(...longitudes)
  const latRange = Math.max(1, maxLat - minLat)
  const lngRange = Math.max(1, maxLng - minLng)
  return list.map((city) => ({
    ...city,
    x: Math.min(92, Math.max(8, ((Number(city.longitude) - minLng) / lngRange) * 84 + 8)),
    y: Math.min(88, Math.max(10, (1 - (Number(city.latitude) - minLat) / latRange) * 78 + 10))
  }))
})

const normalizeCity = (item, index) => {
  const difficulty = Number(item.difficulty || 3)
  const questionCount = Math.min(8, Math.max(5, Number(item.questionCount || 5)))
  const name = item.name || item.cityName || '诗词城市'
  const short = item.short || item.icon || name.slice(0, 1)
  return {
    id: item.id || index + 1,
    name,
    short,
    province: item.province || item.cityName || '',
    landmark: item.landmark || item.description?.replace(/《.*$/, '') || '诗词地标',
    poem: item.poem || item.description || '城市代表诗词',
    author: item.author || '诗人',
    title: item.title || '代表作',
    latitude: Number(item.latitude || 35.8617),
    longitude: Number(item.longitude || 104.1954),
    difficulty,
    questionCount,
    defense: Number(item.defense || 50),
    occupiedBy: item.occupiedBy || '',
    status: item.status || (item.occupiedBy === team.value.name ? 'owned' : item.occupiedBy ? 'enemy' : 'free'),
    isUnlocked: true,
    distanceText: item.distanceText || '赛局内可挑战',
    pointsReward: Number(item.pointsReward || item.rewardPoints || (50 + difficulty * 10)),
    badge: item.badge || item.badgeName || `${short}城章`,
    heat: Number(item.heat || item.challengeCount || 0)
  }
}

const isOwnedByTeam = (city) => !!city && (city.occupiedBy === team.value.name || city.status === 'owned')

const getMatchCityState = (city) => {
  if (!activeMatch.value || !city) return null
  return (activeMatch.value.cityStates || []).find(item => String(item.cityId) === String(city.id)) || null
}

const isMatchCityOwnedByTeam = (state) => !!state?.ownerTeam && state.ownerTeam === team.value.name

const isCityLockedByOther = (city) => {
  const state = getMatchCityState(city)
  return !!activeMatch.value && state?.lockStatus === 'answering' && state.lockedByTeam !== team.value.name
}

const isCityAnsweringByTeam = (city) => {
  const state = getMatchCityState(city)
  return !!activeMatch.value && state?.lockStatus === 'answering' && state.lockedByTeam === team.value.name
}

const isTeamAnswerSlotFull = (city) => {
  if (!activeMatch.value || isCityAnsweringByTeam(city)) return false
  return teamActiveCityCount.value >= TEAM_ACTIVE_CITY_LIMIT
}

const getCityOwnerText = (city) => {
  const state = getMatchCityState(city)
  if (activeMatch.value) {
    if (state?.lockStatus === 'answering') {
      return state.lockedByTeam === team.value.name ? '我方答题中，可继续参与' : `${state.lockedByTeam || '其他队伍'}答题中，暂不可进入`
    }
    return state?.ownerTeam || '本局未占领'
  }
  return city?.occupiedBy || '未占领，匹配对局后可争夺'
}

const getCityStatus = (city) => {
  if (!city) return 'free'
  const state = getMatchCityState(city)
  if (activeMatch.value) {
    if (state?.lockStatus === 'answering') return 'locked'
    if (isMatchCityOwnedByTeam(state)) return 'owned'
    if (state?.ownerTeam) return 'enemy'
    return 'free'
  }
  if (isOwnedByTeam(city)) return 'owned'
  if (city.occupiedBy) return 'enemy'
  return 'free'
}

const getCityStatusLabel = (city) => ({
  owned: '我方占领',
  enemy: activeMatch.value ? '对手占领' : '对手守城',
  locked: '答题中',
  free: activeMatch.value ? '未占领' : '可争夺'
}[getCityStatus(city)])

const getChallengeActionText = (city) => {
  if (!activeMatch.value) return '先匹配对局'
  const state = getMatchCityState(city)
  if (state?.lockStatus === 'answering') return state.lockedByTeam === team.value.name ? '继续答题' : '答题中'
  if (isTeamAnswerSlotFull(city)) return '答题位已满'
  if (isMatchCityOwnedByTeam(state)) return '加强防御'
  return state?.ownerTeam ? '进攻城市' : '占领城市'
}

const cityOverviewList = computed(() => {
  const order = { locked: 0, owned: 1, enemy: 2, free: 3 }
  return [...cities.value].sort((a, b) => (order[getCityStatus(a)] ?? 9) - (order[getCityStatus(b)] ?? 9))
})

const cityOverviewStats = computed(() => {
  const stats = cities.value.reduce((acc, city) => {
    acc[getCityStatus(city)] = (acc[getCityStatus(city)] || 0) + 1
    return acc
  }, {})
  return [
    { label: '我方占领', value: stats.owned || 0 },
    { label: '对手占领', value: stats.enemy || 0 },
    { label: '未占领', value: stats.free || 0 },
    { label: '答题中', value: stats.locked || 0 }
  ]
})

const matchSettlementRanks = computed(() => buildMatchSettlementRanks())
const matchWinner = computed(() => matchSettlementRanks.value[0]?.cityCount > 0 ? matchSettlementRanks.value[0] : null)
const isMyTeamWinner = computed(() => !!matchWinner.value && matchWinner.value.teamName === team.value.name)

const cityDifficultyScore = (city) => Math.max(1, Number(city?.difficulty || 1)) * Math.max(5, Number(city?.questionCount || 5))

const buildMatchSettlementRanks = () => {
  const currentMatch = activeMatch.value
  if (!currentMatch) return []
  const teams = Array.from(new Set([team.value.name, ...(currentMatch.matchedTeams || [])].filter(Boolean)))
  const cityMap = new Map(cities.value.map(city => [String(city.id), city]))
  const rows = teams.map(teamName => ({
    teamName,
    isMine: teamName === team.value.name,
    cityCount: 0,
    difficultyScore: 0,
    cityNames: []
  }))
  const rowMap = new Map(rows.map(row => [row.teamName, row]))
  ;(currentMatch.cityStates || []).forEach((state) => {
    const ownerTeam = state.ownerTeam
    if (!ownerTeam) return
    if (!rowMap.has(ownerTeam)) {
      const extraRow = { teamName: ownerTeam, isMine: ownerTeam === team.value.name, cityCount: 0, difficultyScore: 0, cityNames: [] }
      rows.push(extraRow)
      rowMap.set(ownerTeam, extraRow)
    }
    const city = cityMap.get(String(state.cityId)) || { name: state.cityName || '诗词城市', difficulty: 1, questionCount: 5 }
    const row = rowMap.get(ownerTeam)
    row.cityCount += 1
    row.difficultyScore += cityDifficultyScore(city)
    row.cityNames.push(city.name)
  })
  return rows
    .sort((a, b) => b.cityCount - a.cityCount || b.difficultyScore - a.difficultyScore || Number(b.isMine) - Number(a.isMine))
    .map((row, index) => ({ ...row, rank: index + 1 }))
}

const updateTeamSettlementSummary = () => {
  const mine = matchSettlementRanks.value.find(item => item.isMine)
  if (!mine) return
  team.value = {
    ...team.value,
    cityCount: mine.cityCount,
    totalPoints: Math.max(Number(team.value.totalPoints || 0), mine.difficultyScore)
  }
}

const formatMatchTime = (seconds = MATCH_DURATION_SECONDS) => {
  const safeSeconds = Math.max(0, Number(seconds || 0))
  const minutes = Math.floor(safeSeconds / 60)
  const rest = safeSeconds % 60
  return `${String(minutes).padStart(2, '0')}:${String(rest).padStart(2, '0')}`
}

const normalizeMatch = (room = {}) => {
  const teams = Array.isArray(room.teams) ? room.teams : []
  const matchedTeams = teams.map((t, i) => t.name || `队伍${i + 1}`)
  return {
    id: room.id || room.matchId || room.roomId || `local-${Date.now()}`,
    roomId: room.roomId || room.matchId || '',
    matchedTeams,
    cityStates: Array.isArray(room.cityStates) ? room.cityStates : [],
    matchDurationMinutes: Number(room.matchDurationMinutes || 30),
    matchDurationSeconds: Number(room.matchDurationSeconds || 30 * 60),
    status: room.status || 'matched',
    startedAt: Number(room.startedAt || Date.now())
  }
}

const saveActiveMatch = () => {
  if (activeMatch.value) setUserStorage('mapActiveMatch', activeMatch.value)
}

const restoreActiveMatch = () => {
  const stored = getUserStorage('mapActiveMatch', null)
  if (!stored?.id && !stored?.roomId) return
  activeMatch.value = normalizeMatch(stored)
  matchWarningShown.value = !!activeMatch.value.warningShown
  if (activeMatch.value.status !== 'ended') {
    startMatchTimer()
  } else {
    matchRemainingSeconds.value = 0
    updateTeamSettlementSummary()
  }
}

const updateMatchCityState = (city, patch = {}) => {
  if (!activeMatch.value || !city) return null
  const cityId = String(city.id)
  const existingStates = Array.isArray(activeMatch.value.cityStates) ? activeMatch.value.cityStates : []
  const hasState = existingStates.some(item => String(item.cityId) === cityId)
  const nextState = {
    cityId: city.id,
    cityName: city.name,
    ownerTeam: '',
    lockStatus: 'free',
    lockedByTeam: '',
    ...(existingStates.find(item => String(item.cityId) === cityId) || {}),
    ...patch
  }
  const nextStates = hasState
    ? existingStates.map(item => String(item.cityId) === cityId ? nextState : item)
    : [...existingStates, nextState]
  activeMatch.value = { ...activeMatch.value, cityStates: nextStates }
  saveActiveMatch()
  return nextState
}

const saveChallengeContext = (city, mode, state) => {
  setUserStorage('mapChallengeCity', {
    city: { ...city },
    mode,
    state,
    team: { id: team.value.id, name: team.value.name },
    match: activeMatch.value,
    createdAt: Date.now()
  })
}

const clearMatchTimer = () => {
  if (matchTimer) {
    clearInterval(matchTimer)
    matchTimer = null
  }
}

const syncMatchRemaining = () => {
  const currentMatch = activeMatch.value
  if (!currentMatch) {
    matchRemainingSeconds.value = MATCH_DURATION_SECONDS
    return
  }
  const duration = Number(currentMatch.matchDurationSeconds || MATCH_DURATION_SECONDS)
  const elapsed = Math.floor((Date.now() - Number(currentMatch.startedAt || Date.now())) / 1000)
  const remaining = Math.max(0, duration - elapsed)
  matchRemainingSeconds.value = remaining
  if (remaining > 0 && remaining <= MATCH_END_WARNING_SECONDS && !matchWarningShown.value && currentMatch.status !== 'ended') {
    showMatchEndWarning(remaining)
  }
  if (remaining <= 0 && currentMatch.status !== 'ended') {
    finishMatchByTimer(currentMatch)
  }
}

const showMatchEndWarning = (remaining) => {
  matchWarningShown.value = true
  activeMatch.value = { ...activeMatch.value, warningShown: true }
  saveActiveMatch()
  uni.showModal({
    title: '对局即将结束',
    content: `距离本局正式结束还剩 ${formatMatchTime(remaining)}。请尽快完成正在推进的城市，结算将按占领城市数排名。`,
    showCancel: false,
    confirmText: '继续抢城'
  })
}

const finishMatchByTimer = (currentMatch = activeMatch.value) => {
  clearMatchTimer()
  activeMatch.value = { ...currentMatch, status: 'ended', endedAt: Date.now(), warningShown: true }
  matchRemainingSeconds.value = 0
  matchWarningShown.value = true
  updateTeamSettlementSummary()
  saveActiveMatch()
  setUserStorage('mapLastSettlement', { match: activeMatch.value, ranks: matchSettlementRanks.value, winner: matchWinner.value, createdAt: Date.now() })
  showCityOverview.value = false
  showMatchResultModal.value = true
}

const closeMatchResult = () => {
  showMatchResultModal.value = false
}

const startMatchTimer = () => {
  clearMatchTimer()
  syncMatchRemaining()
  matchTimer = setInterval(syncMatchRemaining, 1000)
}

const loadMapData = async () => {
  try {
    const data = await getCityList()
    const list = Array.isArray(data) ? data : data?.list
    cities.value = (Array.isArray(list) && list.length ? list : []).map(normalizeCity)
    if (Array.isArray(data?.rules) && data.rules.some(rule => String(rule).includes('3-5') || String(rule).includes('30分钟'))) rules.value = data.rules
  } catch (e) {
    cities.value = []
  }
  selectedCity.value = cities.value[0] || null
  if (selectedCity.value) {
    mapCenter.value = { latitude: selectedCity.value.latitude, longitude: selectedCity.value.longitude }
  }
  try {
    const my = await getMyTeam()
    if (my?.team) team.value = { ...team.value, ...my.team }
    if (Array.isArray(my?.goals)) teamGoals.value = my.goals
  } catch (e) {}
  try {
    const rankData = await getMapRankings()
    if (rankData?.cityHot) rankings.value = { ...rankings.value, ...rankData }
  } catch (e) {}
}

const selectCity = (city) => {
  selectedCity.value = city
  mapCenter.value = { latitude: city.latitude, longitude: city.longitude }
  mapScale.value = 6
}

const onMarkerTap = (event) => {
  const markerId = event.detail?.markerId
  const city = cities.value.find(item => Number(item.id) === Number(markerId))
  if (city) selectCity(city)
}

const showMapKeyHelp = () => {
  uni.showModal({
    title: '配置高德地图Key',
    content: '原生地图需要在 manifest.json 中配置 app-plus.distribute.sdkConfigs.maps.amap.appkey_android/appkey_ios。填入高德 Android/iOS Key 后，请重新运行或打包 App，再点击“已配置Key，尝试显示”。',
    showCancel: false,
    confirmText: '知道了'
  })
}

const tryNativeMap = () => {
  uni.showModal({
    title: '尝试显示真实地图？',
    content: '请确认已经在 manifest.json 填入高德地图 Key 并重新运行 App。未配置时仍会出现 Map key not configured。',
    cancelText: '继续用棋盘',
    confirmText: '尝试显示',
    success: (res) => {
      if (!res.confirm) return
      nativeMapEnabled.value = true
      uni.setStorageSync('poetryMapNativeEnabled', true)
    }
  })
}

const matchBattle = async () => {
  console.log('[MAP] matchBattle clicked')
  if (matching.value) return
  matching.value = true
  uni.showLoading({ title: '匹配中...' })
  try {
    roomReady.value = false
    console.log('[MAP] calling createMapRoom...')
    const room = await createMapRoom({ teamId: team.value.id, matchType: 'random', mode: '1v1' })
    console.log('[MAP] createMapRoom result:', JSON.stringify(room))
    if (room) {
      roomStatus.value = room.status || 'matching'
      syncRoomTeams(room)
      activeMatch.value = normalizeMatch(room)
      saveActiveMatch()
      startRoomPoll()
      console.log('[MAP] polling started, status:', roomStatus.value)
    }
  } catch (e) {
    console.error('[MAP] matchBattle error:', e.message || e)
    // 重试一次
    try {
      const retry = await createMapRoom({ teamId: team.value.id, matchType: 'random', mode: '1v1' })
      if (retry) {
        roomStatus.value = retry.status || 'matching'
        syncRoomTeams(retry)
        activeMatch.value = normalizeMatch(retry)
        saveActiveMatch()
        startRoomPoll()
        console.log('[MAP] retry success, status:', roomStatus.value)
        return
      }
    } catch (e2) {}
    uni.showToast({ title: '匹配失败，请重试', icon: 'none' })
  } finally {
    matching.value = false
    uni.hideLoading()
  }
}

const openCityOverview = () => {
  if (!activeMatch.value) {
    matchBattle()
    return
  }
  if (activeMatch.value.status === 'ended') {
    showMatchResultModal.value = true
    return
  }
  showCityOverview.value = true
}

const handleMatchButton = () => {
  console.log('[MAP] handleMatchButton, activeMatch:', !!activeMatch.value, 'roomStatus:', roomStatus.value)
  const currentMatch = activeMatch.value
  if (currentMatch && currentMatch.status !== 'ended') {
    openCityOverview()
    return
  }
  matchBattle()
}

const startCityFromOverview = (city) => {
  showCityOverview.value = false
  selectCity(city)
  handleCityAction(city)
}

let roomPollTimer = null

const syncRoomTeams = (room) => {
  if (!room) return
  const teams = room.teams || room.players || []
  roomTeams.value = Array.isArray(teams) ? teams : []
  roomStatus.value = room.status || roomStatus.value
}

const doReadyRoom = async () => {
  console.log('[MAP] doReadyRoom clicked, roomReady:', roomReady.value)
  if (roomReady.value) return
  try {
    console.log('[MAP] calling readyMapRoom...')
    const room = await readyMapRoom()
    console.log('[MAP] readyMapRoom result:', JSON.stringify(room))
    roomReady.value = true
    if (room) {
      syncRoomTeams(room)
      if (roomStatus.value === 'playing') {
        activeMatch.value = normalizeMatch({ ...activeMatch.value, ...room })
        saveActiveMatch()
        uni.showToast({ title: '全部就绪，开始选城！', icon: 'none' })
      }
    }
  } catch (e) {
    uni.showToast({ title: '准备失败', icon: 'none' })
  }
}

const startRoomPoll = () => {
  clearInterval(roomPollTimer)
  roomPollTimer = setInterval(async () => {
    try {
      const room = await getMyRoom()
      if (!room) return
      const prevStatus = roomStatus.value
      syncRoomTeams(room)
      if (room.status === 'playing' && prevStatus !== 'playing') {
        activeMatch.value = normalizeMatch({ ...activeMatch.value, ...room })
        saveActiveMatch()
        startMatchTimer()
        uni.showToast({ title: '全员就绪，开始选城！', icon: 'none' })
      }
      // 匹配中→匹配成功检测
      if (room.teams?.length >= 2 && roomStatus.value !== 'waiting' && roomStatus.value !== 'playing') {
        roomStatus.value = 'waiting'
        roomReady.value = false
        activeMatch.value = normalizeMatch({ ...activeMatch.value, ...room, status: 'ready' })
        saveActiveMatch()
      }
    } catch (e) {}
  }, 2000)
}

const showBattleMatched = (room = {}) => {
  showMatchResultModal.value = false
  matchWarningShown.value = false
  activeMatch.value = normalizeMatch(room)
  saveActiveMatch()
  startMatchTimer()
  const teams = activeMatch.value.matchedTeams.join('、')
  uni.showModal({
    title: '匹配成功',
    content: `对局号：${activeMatch.value.roomId}\n同场队伍：${teams}\n赛局：${activeMatch.value.matchDurationMinutes}分钟\n现在可以在地图上选择城市进行占领、进攻或防御。`,
    cancelText: '继续查看',
    confirmText: '开始选城'
  })
}

const handleCityAction = (city = selectedCity.value) => {
  if (!city) return
  if (!activeMatch.value) {
    uni.showModal({
      title: '尚未匹配对局',
      content: '需要先把你的队伍匹配进2-3队同场对局，再开始占领地图城市。',
      cancelText: '稍后',
      confirmText: '匹配对局',
      success: (res) => { if (res.confirm) matchBattle() }
    })
    return
  }
  if (activeMatch.value.status === 'ended') {
    showMatchResultModal.value = true
    return
  }
  if (isCityLockedByOther(city)) {
    const state = getMatchCityState(city)
    uni.showModal({
      title: '城市答题中',
      content: `${city.name} 已由 ${state?.lockedByTeam || '其他队伍'} 进入答题，答题结束前其他队伍不能重复进入。`,
      showCancel: false,
      confirmText: '知道了'
    })
    return
  }
  if (isTeamAnswerSlotFull(city)) {
    uni.showModal({
      title: '答题位已满',
      content: `同一队伍最多同时推进 ${TEAM_ACTIVE_CITY_LIMIT} 座城市。请先完成一个正在答题的城市，再开始新的占领。`,
      showCancel: false,
      confirmText: '知道了'
    })
    return
  }
  goChallenge(city)
}

const goTeam = () => uni.navigateTo({ url: '/pages/map/team' })
const goRank = () => uni.navigateTo({ url: '/pages/map/rank' })
const goFreeTicket = () => uni.navigateTo({ url: '/pages/map/free-ticket' })

const quitMatch = () => {
  uni.showModal({
    title: '退出对局',
    content: '退出后当前对局进度将丢失，确定退出？',
    success: (res) => {
      if (res.confirm) {
        clearInterval(roomPollTimer)
        clearMatchTimer()
        // 调用后端清理
        createMapRoom({ mode: 'quit' }).catch(() => {})
        activeMatch.value = null
        roomStatus.value = ''
        roomTeams.value = []
        roomReady.value = false
        setUserStorage('mapActiveMatch', null)
        uni.showToast({ title: '已退出对局', icon: 'none' })
      }
    }
  })
}
const goChallenge = (city = selectedCity.value) => {
  if (!city) return
  const state = getMatchCityState(city)
  const mode = isMatchCityOwnedByTeam(state) ? 'defense' : state?.ownerTeam ? 'attack' : 'occupy'
  const localChallengeId = state?.challengeId || `local-${activeMatch.value.id}-${city.id}-${Date.now()}`
  const nextState = updateMatchCityState(city, {
    lockStatus: 'answering',
    lockedByTeam: team.value.name,
    challengeId: localChallengeId
  })
  saveChallengeContext(city, mode, nextState)
  const params = [
    city.id ? `cityId=${city.id}` : '',
    activeMatch.value ? `matchId=${encodeURIComponent(activeMatch.value.id)}` : '',
    team.value.id ? `teamId=${encodeURIComponent(team.value.id)}` : '',
    `mode=${mode}`,
    'autoStart=1'
  ].filter(Boolean).join('&')
  uni.navigateTo({ url: `/pages/map/answer${params ? `?${params}` : ''}` })
}

onMounted(loadMapData)
onShow(restoreActiveMatch)
onUnmounted(clearMatchTimer)
</script>

<style lang="scss" scoped>
.map-shell { min-height: 100vh; padding: 12rpx 12rpx 130rpx; box-sizing: border-box; background: linear-gradient(180deg,#e7eadb 0%,#f4eadb 48%,#e7dccb 100%); color: #322719; }
.hero-card,.card-block,.focus-card { border-radius: 24rpx; background: rgba(255,250,238,.96); box-shadow: 0 16rpx 42rpx rgba(63,35,13,.12); }
.hero-card { padding: 18rpx; background: linear-gradient(135deg,#26362d 0%,#536b4f 58%,#d39a62 130%); color: #fff8e8; }
.hero-main,.team-summary,.focus-head,.panel-actions,.section-head,.owner-line { display: flex; align-items: center; justify-content: space-between; gap: 16rpx; }
.brand-block { flex: 1; min-width: 0; }
.eyebrow,.brand-title,.brand-desc,.match-clock text,.map-stats text,.map-caption text,.city-title,.city-sub,.poem-box text,.focus-metrics text,.owner-line text,.team-name,.team-meta,.team-score text,.match-state text,.match-guide text,.score-rule text,.section-title,.section-sub,.city-chip text,.rule-item text,.owned-title,.owned-pill text,.hot-item text { display: block; }
.eyebrow { color: rgba(255,248,232,.78); font-size: 20rpx; font-weight: 900; }
.brand-title { margin-top: 4rpx; font-size: 34rpx; font-weight: 900; letter-spacing: 1rpx; }
.brand-desc { margin-top: 6rpx; color: rgba(255,248,232,.86); font-size: 20rpx; line-height: 1.45; }
.match-clock { flex-shrink: 0; width: 108rpx; padding: 12rpx 6rpx; border-radius: 20rpx; background: rgba(255,248,232,.14); text-align: center; }
.match-clock text:first-child { color: rgba(255,248,232,.72); font-size: 17rpx; }
.match-clock text:last-child { margin-top: 4rpx; color: #fff8e8; font-size: 26rpx; font-weight: 900; }
.map-stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8rpx; margin-top: 12rpx; }
.map-stats view { padding: 8rpx 4rpx; border-radius: 12rpx; background: rgba(255,248,232,.14); text-align: center; }
.map-stats text:first-child { font-size: 24rpx; font-weight: 900; }
.map-stats text:last-child { margin-top: 2rpx; color: rgba(255,248,232,.72); font-size: 16rpx; }
.top-actions { display: grid; grid-template-columns: repeat(4, 1fr); gap: 8rpx; margin-top: 10rpx; }
.top-actions view { height: 48rpx; border-radius: 16rpx; background: rgba(255,248,232,.16); color: #fff8e8; text-align: center; line-height: 48rpx; font-size: 20rpx; font-weight: 900; }
.map-card { height: 280rpx; margin-top: 8rpx; border-radius: 24rpx; overflow: hidden; background: #cdd9c8; box-shadow: 0 14rpx 34rpx rgba(63,35,13,.12); }
.amap-view { width: 100%; height: 100%; }
.fallback-map { position: relative; width: 100%; height: 100%; padding: 16rpx; box-sizing: border-box; background: linear-gradient(135deg,#d9e1cf 0%,#f4eadb 52%,#d6c4a5 100%); }
.fallback-map-head { position: relative; z-index: 3; display: flex; align-items: flex-start; justify-content: space-between; gap: 12rpx; }
.fallback-map-head text { display: block; }
.fallback-map-head view text:first-child { color: #26362d; font-size: 24rpx; font-weight: 900; }
.fallback-map-head view text:last-child { margin-top: 4rpx; color: #6f5a45; font-size: 19rpx; line-height: 1.35; }
.fallback-map-head > text { flex-shrink: 0; padding: 6rpx 12rpx; border-radius: 999rpx; background: rgba(38,54,45,.82); color: #fff8e8; font-size: 19rpx; font-weight: 900; }
.fallback-map-board { position: absolute; left: 16rpx; right: 16rpx; top: 82rpx; bottom: 66rpx; border-radius: 22rpx; background: radial-gradient(circle at 20% 30%,rgba(255,248,232,.72),transparent 28%),radial-gradient(circle at 82% 62%,rgba(79,107,79,.18),transparent 32%),rgba(255,248,232,.38); overflow: hidden; box-shadow: inset 0 0 0 2rpx rgba(63,35,13,.08); }
.map-route { position: absolute; height: 4rpx; border-radius: 999rpx; background: rgba(142,63,43,.16); transform-origin: left center; }
.map-route.one { left: 9%; top: 58%; width: 82%; transform: rotate(-14deg); }
.map-route.two { left: 14%; top: 36%; width: 70%; transform: rotate(18deg); }
.fallback-city-dot { position: absolute; z-index: 2; width: 48rpx; height: 48rpx; margin-left: -24rpx; margin-top: -24rpx; border-radius: 50%; background: #d69b38; color: #fff8e8; display: flex; align-items: center; justify-content: center; box-shadow: 0 8rpx 18rpx rgba(63,35,13,.18); }
.fallback-city-dot text { font-size: 21rpx; font-weight: 900; }
.fallback-city-dot.owned { background: #4f6b4f; }
.fallback-city-dot.enemy { background: #8e3f2b; }
.fallback-city-dot.locked { background: #d69861; animation: mapPulse 1s infinite; }
.fallback-city-dot.active { width: 62rpx; height: 62rpx; margin-left: -31rpx; margin-top: -31rpx; border: 5rpx solid #fff8e8; }
.fallback-map-actions { position: absolute; left: 18rpx; right: 18rpx; bottom: 16rpx; z-index: 3; display: grid; grid-template-columns: 1fr 1fr; gap: 12rpx; }
.fallback-map-actions view { height: 54rpx; border-radius: 999rpx; background: rgba(38,54,45,.84); color: #fff8e8; text-align: center; line-height: 54rpx; font-size: 22rpx; font-weight: 900; }
.fallback-map-actions view:last-child { background: #8e3f2b; }
@keyframes mapPulse { 0% { box-shadow: 0 0 0 0 rgba(214,152,97,.45); } 100% { box-shadow: 0 0 0 18rpx rgba(214,152,97,0); } }
.map-caption { margin-top: 8rpx; padding: 0 6rpx; }
.map-caption text { color: #73624e; font-size: 20rpx; line-height: 1.45; }
.focus-card { margin-top: 10rpx; padding: 18rpx; }
.city-token { flex-shrink: 0; width: 52rpx; height: 52rpx; border-radius: 18rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 52rpx; font-size: 24rpx; font-weight: 900; }
.city-token.owned { background: #4f6b4f; }
.city-token.enemy { background: #8e3f2b; }
.city-token.locked { background: #d69861; }
.focus-title-wrap { flex: 1; min-width: 0; }
.city-title { color: #26362d; font-size: 26rpx; font-weight: 900; }
.city-sub { margin-top: 4rpx; color: #7b6a58; font-size: 20rpx; }
.status-badge { flex-shrink: 0; padding: 6rpx 12rpx; border-radius: 999rpx; background: #efe3d1; color: #7b6a58; font-size: 19rpx; font-weight: 900; }
.status-badge.owned { background: #e7efe5; color: #4f6b4f; }
.status-badge.enemy { background: #f2dfd2; color: #8e3f2b; }
.status-badge.locked { background: #f7e7d2; color: #b8703a; }
.poem-box { margin-top: 10rpx; padding: 12rpx; border-radius: 18rpx; background: #f3eadb; }
.poem-box text:first-child { color: #4f6b4f; font-size: 24rpx; line-height: 1.5; font-weight: 900; }
.poem-box text:last-child { margin-top: 6rpx; color: #8e3f2b; text-align: right; font-size: 20rpx; }
.focus-metrics { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8rpx; margin-top: 10rpx; }
.focus-metrics view { padding: 12rpx 6rpx; border-radius: 16rpx; background: rgba(79,107,79,.08); text-align: center; }
.focus-metrics text:first-child { color: #26362d; font-size: 26rpx; font-weight: 900; }
.focus-metrics text:last-child { margin-top: 2rpx; color: #7b6a58; font-size: 18rpx; }
.owner-line { margin-top: 8rpx; padding: 10rpx 12rpx; border-radius: 16rpx; background: rgba(142,63,43,.08); }
.owner-line text:first-child { color: #7b6a58; font-size: 20rpx; }
.owner-line text:last-child { color: #26362d; text-align: right; font-size: 21rpx; font-weight: 900; }
.panel-actions { margin-top: 10rpx; }
.primary-btn,.secondary-btn { flex: 1; height: 66rpx; border-radius: 20rpx; text-align: center; line-height: 66rpx; font-size: 24rpx; font-weight: 900; }
.primary-btn { background: #8e3f2b; color: #fff8e8; }
.primary-btn.free { background: #d69b38; color: #fff8e8; }
.primary-btn.owned { background: #4f6b4f; color: #fff8e8; }
.primary-btn.enemy { background: #8e3f2b; color: #fff8e8; }
.primary-btn.locked { background: #d69861; color: #fff8e8; }
.primary-btn.disabled { background: #b7aa9b; }
.secondary-btn { background: #3f4e5d; color: #fff8e8; }
.card-block { margin-top: 10rpx; padding: 16rpx; }
.section-head > text { flex-shrink: 0; color: #8e3f2b; font-size: 21rpx; font-weight: 900; }
.section-title { color: #26362d; font-size: 26rpx; font-weight: 900; }
.section-sub { margin-top: 4rpx; color: #7b6a58; font-size: 20rpx; line-height: 1.4; }
.city-scroll,.owned-scroll { margin-top: 10rpx; white-space: nowrap; }
.city-chip { display: inline-flex; align-items: center; gap: 8rpx; margin-right: 8rpx; padding: 10rpx 14rpx; border-radius: 999rpx; background: #fff8e8; color: #6f5a45; box-shadow: 0 8rpx 20rpx rgba(63,35,13,.08); }
.city-chip-icon { width: 36rpx; height: 36rpx; border-radius: 50%; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 36rpx; font-size: 20rpx; font-weight: 900; }
.city-chip-body { min-width: 88rpx; }
.city-chip-name { color: #26362d; font-size: 22rpx; font-weight: 900; }
.city-chip-state { margin-top: 2rpx; color: #8f7b66; font-size: 17rpx; font-weight: 800; }
.city-chip.active { background: #26362d; }
.city-chip.active .city-chip-name { color: #fff8e8; }
.city-chip.active .city-chip-state { color: rgba(255,248,232,.72); }
.city-chip.owned .city-chip-icon { background: #4f6b4f; }
.city-chip.enemy .city-chip-icon { background: #8e3f2b; }
.city-chip.locked .city-chip-icon { background: #d69861; }
.team-name { color: #26362d; font-size: 27rpx; font-weight: 900; }
.team-meta { margin-top: 4rpx; color: #6f5a45; font-size: 20rpx; }
.team-score { flex-shrink: 0; text-align: right; }
.team-score text:first-child { color: #8e3f2b; font-size: 30rpx; font-weight: 900; }
.team-score text:last-child { margin-top: 2rpx; color: #7b6a58; font-size: 18rpx; }
.match-state { display: grid; grid-template-columns: 1fr 1.25fr; gap: 8rpx; margin-top: 10rpx; }
.match-state view,.match-guide { padding: 12rpx; border-radius: 16rpx; background: rgba(142,63,43,.08); }
.match-state text:first-child,.match-guide text:first-child { color: #8e3f2b; font-size: 20rpx; font-weight: 900; }
.match-state text:last-child,.match-guide text:last-child { margin-top: 6rpx; color: #6f5a45; font-size: 19rpx; line-height: 1.45; }
.match-guide { margin-top: 10rpx; }
.match-cta { height: 66rpx; margin-top: 10rpx; border-radius: 20rpx; background: #8e3f2b; color: #fff8e8; text-align: center; line-height: 66rpx; font-size: 24rpx; font-weight: 900; box-shadow: 0 12rpx 24rpx rgba(142,63,43,.18); }
.match-cta.ready { background: #4a8c3f; box-shadow: 0 12rpx 24rpx rgba(74,140,63,.18); }
.match-cta.active { background: #4f6b4f; }
.quit-match { height: 44rpx; margin-top: 8rpx; border-radius: 16rpx; background: rgba(142,63,43,.12); color: #a24b2d; text-align: center; line-height: 44rpx; font-size: 20rpx; }
.score-rule { display: grid; grid-template-columns: 1fr 1fr; gap: 8rpx; margin-top: 10rpx; }
.score-rule view { padding: 12rpx; border-radius: 16rpx; background: rgba(79,107,79,.08); }
.score-rule text:first-child { color: #4f6b4f; font-size: 20rpx; font-weight: 900; }
.score-rule text:last-child { margin-top: 6rpx; color: #6f5a45; font-size: 19rpx; line-height: 1.45; }
.rule-item { display: flex; gap: 12rpx; margin-top: 10rpx; padding: 12rpx; border-radius: 16rpx; background: rgba(255,255,255,.62); }
.rule-item text:first-child { flex-shrink: 0; width: 74rpx; color: #4f6b4f; font-size: 22rpx; font-weight: 900; }
.rule-item text:last-child { flex: 1; color: #6f5a45; font-size: 20rpx; line-height: 1.45; }
.owned-strip { margin-top: 12rpx; }
.owned-title { color: #26362d; font-size: 22rpx; font-weight: 900; }
.owned-pill { display: inline-flex; align-items: center; gap: 8rpx; margin-right: 8rpx; padding: 10rpx 14rpx; border-radius: 999rpx; background: #f4eadb; color: #7b6a58; font-size: 20rpx; }
.owned-pill text:first-child { color: #4f6b4f; font-weight: 900; }
.owned-pill text:last-child { color: #7b6a58; font-size: 18rpx; }
.hot-item { display: flex; align-items: center; gap: 12rpx; margin-top: 10rpx; padding: 12rpx; border-radius: 16rpx; background: rgba(79,107,79,.08); }
.hot-item > text { flex-shrink: 0; width: 38rpx; height: 38rpx; border-radius: 12rpx; background: #4f6b4f; color: #fff8e8; text-align: center; line-height: 38rpx; font-size: 19rpx; font-weight: 900; }
.hot-item view text:first-child { color: #26362d; font-size: 22rpx; font-weight: 900; }
.hot-item view text:last-child { margin-top: 3rpx; color: #7b6a58; font-size: 18rpx; }
.overview-mask { position: fixed; inset: 0; z-index: 120; background: rgba(38,54,45,.48); display: flex; align-items: flex-end; justify-content: center; }
.overview-panel { width: 100%; max-height: 78vh; padding: 28rpx 24rpx 32rpx; border-radius: 34rpx 34rpx 0 0; background: #fff8e8; box-sizing: border-box; box-shadow: 0 -16rpx 42rpx rgba(38,54,45,.18); }
.overview-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 18rpx; }
.overview-title,.overview-sub,.overview-stats text,.overview-city-body text { display: block; }
.overview-title { color: #26362d; font-size: 34rpx; font-weight: 900; }
.overview-sub { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.overview-close { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 23rpx; font-weight: 900; }
.overview-stats { display: grid; grid-template-columns: repeat(4, 1fr); gap: 10rpx; margin-top: 20rpx; }
.overview-stats view { padding: 16rpx 6rpx; border-radius: 20rpx; background: #f4eadb; text-align: center; }
.overview-stats text:first-child { color: #8e3f2b; font-size: 30rpx; font-weight: 900; }
.overview-stats text:last-child { margin-top: 4rpx; color: #7b6a58; font-size: 19rpx; }
.overview-list { max-height: 50vh; margin-top: 18rpx; }
.overview-city { display: flex; align-items: center; gap: 14rpx; margin-bottom: 12rpx; padding: 16rpx; border-radius: 24rpx; background: #f4eadb; }
.overview-city-token { flex-shrink: 0; width: 58rpx; height: 58rpx; border-radius: 20rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 58rpx; font-size: 25rpx; font-weight: 900; }
.overview-city.owned .overview-city-token { background: #4f6b4f; }
.overview-city.enemy .overview-city-token { background: #8e3f2b; }
.overview-city.locked .overview-city-token { background: #d69861; }
.overview-city-body { flex: 1; min-width: 0; }
.overview-city-body text:first-child { color: #26362d; font-size: 25rpx; font-weight: 900; }
.overview-city-body text:last-child { margin-top: 5rpx; color: #7b6a58; font-size: 21rpx; line-height: 1.35; }
.overview-action { flex-shrink: 0; min-width: 112rpx; padding: 10rpx 14rpx; border-radius: 999rpx; background: #8e3f2b; color: #fff8e8; text-align: center; font-size: 22rpx; font-weight: 900; }
.overview-action.free { background: #d69b38; }
.overview-action.owned { background: #4f6b4f; }
.overview-action.enemy { background: #8e3f2b; }
.overview-action.locked { background: #d69861; }
.overview-action.disabled { background: #b7aa9b; }
.result-mask { position: fixed; inset: 0; z-index: 150; display: flex; align-items: center; justify-content: center; padding: 30rpx; background: rgba(38,54,45,.56); box-sizing: border-box; }
.result-panel { width: 100%; max-width: 720rpx; max-height: 84vh; padding: 30rpx; border-radius: 34rpx; background: #fff8e8; box-shadow: 0 24rpx 72rpx rgba(38,54,45,.24); box-sizing: border-box; }
.result-title,.result-sub,.winner-card text,.result-rule,.rank-main text,.rank-score text { display: block; }
.result-head { text-align: center; }
.result-title { color: #26362d; font-size: 40rpx; font-weight: 900; }
.result-sub { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; }
.winner-card { margin-top: 22rpx; padding: 26rpx; border-radius: 28rpx; background: linear-gradient(135deg,#8e3f2b,#d69861); color: #fff8e8; text-align: center; }
.winner-card.mine { background: linear-gradient(135deg,#315137,#6f8f57); }
.winner-card text:first-child { color: rgba(255,248,232,.78); font-size: 24rpx; font-weight: 900; }
.winner-card text:nth-child(2) { margin-top: 8rpx; font-size: 42rpx; font-weight: 900; }
.winner-card text:last-child { margin-top: 8rpx; color: rgba(255,248,232,.86); font-size: 23rpx; }
.result-rule { margin-top: 16rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; text-align: center; }
.result-rank-list { max-height: 42vh; margin-top: 18rpx; overflow-y: auto; }
.result-rank-item { display: flex; align-items: center; gap: 14rpx; margin-bottom: 12rpx; padding: 16rpx; border-radius: 22rpx; background: #f4eadb; }
.result-rank-item.winner { background: #f3e0c2; }
.result-rank-item.mine { box-shadow: inset 0 0 0 3rpx rgba(79,107,79,.32); }
.rank-no { flex-shrink: 0; width: 50rpx; height: 50rpx; border-radius: 18rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 50rpx; font-size: 24rpx; font-weight: 900; }
.result-rank-item.winner .rank-no { background: #8e3f2b; }
.rank-main { flex: 1; min-width: 0; }
.rank-main text:first-child { color: #26362d; font-size: 26rpx; font-weight: 900; }
.rank-main text:last-child { margin-top: 5rpx; color: #7b6a58; font-size: 21rpx; line-height: 1.35; }
.rank-score { flex-shrink: 0; text-align: right; }
.rank-score text:first-child { color: #8e3f2b; font-size: 26rpx; font-weight: 900; }
.rank-score text:last-child { margin-top: 5rpx; color: #7b6a58; font-size: 20rpx; }
.result-actions { display: flex; gap: 14rpx; margin-top: 22rpx; }
@media (min-width: 900px) {
  .map-shell { display: grid; grid-template-columns: 620rpx 1fr; gap: 20rpx; align-items: start; }
  .hero-card,.map-card,.map-caption,.city-strip { grid-column: 1; }
  .focus-card,.match-card,.rules-card,.hot-card { grid-column: 2; }
  .focus-card { margin-top: 0; }
}
</style>
