<template>
  <scroll-view scroll-y class="rank-page">
    <view class="hero-card">
      <text class="hero-kicker">诗词地图榜单</text>
      <text class="hero-title">个人积分排行榜</text>
      <text class="hero-desc">只展示个人在地图攻城、占城、防御和答题中获得的积分排名。</text>
      <view class="hero-stats">
        <view v-for="item in heroStats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="my-rank card">
      <view>
        <text class="my-label">我的个人积分</text>
        <text class="my-name">{{ myRank.name }}</text>
        <text class="my-meta">{{ myRank.meta }}</text>
      </view>
      <view class="my-score"><text>{{ myRank.score }}</text><text>积分</text></view>
    </view>

    <view v-if="localSignals.length" class="local-card card">
      <text class="local-title">本地战绩同步</text>
      <view class="signal-grid">
        <view v-for="item in localSignals" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <text class="local-desc">{{ localInsight }}</text>
    </view>

    <view v-for="item in personalList" :key="item.id || item.name" class="rank-card card">
      <view class="rank-no" :class="getRankClass(item.rank)">{{ item.rank }}</view>
      <view class="rank-body">
        <text class="player-name">{{ item.name }}</text>
        <text class="player-meta">{{ item.meta }}</text>
      </view>
      <view class="rank-score"><text>{{ item.score }}</text><text>{{ item.updatedAt }}</text></view>
    </view>
    <view v-if="!personalList.length" class="empty-card card">
      <text>暂无地图积分榜</text>
      <text>完成后端地图挑战后会生成实时排名。</text>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMapRankings } from '../../services/map'

const rankings = ref([])

const emptyMyRank = () => ({ name: '我', score: 0, meta: '暂无后端地图积分' })
const myRank = ref(emptyMyRank())
const localHistory = ref([])
const localOwned = ref([])

const personalList = computed(() => assignRanks(rankings.value.map(normalizeRankItem)))
const heroStats = computed(() => [
  { label: '上榜人数', value: personalList.value.length },
  { label: '我的积分', value: myRank.value.score },
  { label: '榜首积分', value: personalList.value[0]?.score || 0 }
])
const localSignals = computed(() => localHistory.value.length ? [
  { label: '本地攻城', value: localHistory.value.length },
  { label: '成功占领', value: localOwned.value.length },
  { label: '最高得分', value: Math.max(...localHistory.value.map(item => Number(item.score || 0)), 0) }
] : [])
const localInsight = computed(() => {
  const latest = localHistory.value[0]
  if (!latest) return ''
  return latest.success ? `最近占领 ${latest.cityName}，已同步到个人积分榜。` : `最近挑战 ${latest.cityName} 未占领成功，继续练习可提升个人积分。`
})

const normalizeRankItem = (item) => {
  const score = Number(item.score ?? item.totalPoints ?? item.points ?? 0)
  return {
    ...item,
    id: item.id || item.userId,
    name: item.name || item.nickname || '诗友',
    score,
    updatedAt: item.updatedAt || '实时',
    meta: item.meta || `占领${item.occupiedCount || 0}城 · 总难度${item.difficultyScore || 0} · 徽章${item.badges || 0}枚`
  }
}

const getRankClass = (rank) => rank === 1 ? 'gold' : rank === 2 ? 'silver' : rank === 3 ? 'bronze' : ''

const assignRanks = (list) => [...list]
  .sort((a, b) => Number(b.score || 0) - Number(a.score || 0))
  .map((item, index) => ({ ...item, rank: index + 1 }))

const loadRankings = async () => {
  try {
    const data = await getMapRankings()
    if (Array.isArray(data?.personal) && data.personal.length) {
      rankings.value = data.personal
      myRank.value = data.myRanks?.personal ? normalizeRankItem(data.myRanks.personal) : emptyMyRank()
      return
    }
    const list = Array.isArray(data) ? data : data?.list
    rankings.value = Array.isArray(list) && list.some(item => item.occupiedCount !== undefined || item.badges !== undefined) ? list : []
    myRank.value = emptyMyRank()
  } catch (e) {
    rankings.value = []
    myRank.value = emptyMyRank()
  }
}

onShow(async () => {
  await loadRankings()
})
</script>

<style lang="scss" scoped>
.rank-page { min-height: 100vh; background: #f4eadb; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.hero-card,.card { border-radius: 32rpx; box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.hero-card { padding: 38rpx; background: linear-gradient(135deg,#4f6b4f,#3f4e5d); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.hero-stats text,.my-label,.my-name,.my-meta,.my-score text,.player-name,.player-meta,.rank-score text { display: block; }
.hero-kicker { color: rgba(255,255,255,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 46rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.7; }
.hero-stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14rpx; margin-top: 26rpx; }
.hero-stats view { padding: 18rpx 8rpx; border-radius: 22rpx; background: rgba(255,255,255,.15); text-align: center; }
.hero-stats text:first-child { font-size: 31rpx; font-weight: 900; }
.hero-stats text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.7); font-size: 20rpx; }
.card { background: rgba(255,255,255,.93); padding: 26rpx; margin-bottom: 18rpx; }
.my-rank,.rank-card { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.local-title,.local-desc,.signal-grid text { display: block; }
.local-title { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.signal-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14rpx; margin-top: 18rpx; }
.signal-grid view { padding: 18rpx 8rpx; border-radius: 20rpx; background: #f4eadb; text-align: center; }
.signal-grid text:first-child { color: #8e3f2b; font-size: 31rpx; font-weight: 900; }
.signal-grid text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.local-desc { margin-top: 16rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.55; }
.my-label { color: #7b6a58; font-size: 24rpx; }
.my-name { margin-top: 8rpx; color: #3d2817; font-size: 32rpx; font-weight: 900; }
.my-meta { margin-top: 8rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.45; }
.my-score { flex-shrink: 0; text-align: center; }
.my-score text:first-child { color: #4f6b4f; font-size: 40rpx; font-weight: 900; }
.my-score text:last-child { color: #a09387; font-size: 22rpx; }
.rank-no { flex-shrink: 0; width: 64rpx; height: 64rpx; border-radius: 20rpx; background: #ede2d4; color: #7b6a58; text-align: center; line-height: 64rpx; font-size: 28rpx; font-weight: 900; }
.rank-no.gold { background: #fef3c7; color: #b45309; }
.rank-no.silver { background: #e0d8cd; color: #7b6a58; }
.rank-no.bronze { background: #ffedd5; color: #b8703a; }
.rank-body { flex: 1; min-width: 0; }
.player-name { color: #3d2817; font-size: 29rpx; font-weight: 900; }
.player-meta { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.5; }
.rank-score { flex-shrink: 0; text-align: right; }
.rank-score text:first-child { color: #4f6b4f; font-size: 32rpx; font-weight: 900; }
.rank-score text:last-child { margin-top: 8rpx; color: #a09387; font-size: 21rpx; }
.empty-card { text-align: center; }
.empty-card text:first-child { display: block; color: #3d2817; font-size: 28rpx; font-weight: 900; }
.empty-card text:last-child { display: block; margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; }
</style>
