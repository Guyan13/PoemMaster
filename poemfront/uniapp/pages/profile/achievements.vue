<template>
  <scroll-view scroll-y class="page">
    <view class="hero card">
      <text class="hero-kicker">荣誉体系 · 五条成长线</text>
      <text class="hero-title">成就徽章</text>
      <text class="hero-desc">按背诵、过级、飞花令、创作与赛事记录成长，解锁徽章后可领取积分或权益奖励。</text>
      <view class="hero-grid">
        <view v-for="item in heroStats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="category-row">
      <view v-for="item in categories" :key="item.id" class="category-chip" :class="{ active: activeCategory === item.id }" @click="activeCategory = item.id">
        {{ item.name }}
      </view>
    </view>

    <view class="status-row">
      <view v-for="item in statusFilters" :key="item.id" :class="{ active: activeStatus === item.id }" @click="activeStatus = item.id">
        {{ item.name }} {{ statusCount(item.id) }}
      </view>
    </view>

    <view class="card progress-card">
      <view class="section-head">
        <view>
          <text class="section-title">成长线进度</text>
          <text class="section-sub">按当前分类统计徽章解锁率与可领取奖励。</text>
        </view>
        <text class="next-action" @click="activeStatus = 'claimable'">领奖</text>
      </view>
      <view class="line-list">
        <view v-for="line in categoryProgress" :key="line.id" class="line-item">
          <view class="line-top"><text>{{ line.name }}</text><text>{{ line.unlocked }}/{{ line.total }}</text></view>
          <view class="progress-track"><view :style="{ width: `${line.percent}%` }"></view></view>
        </view>
      </view>
    </view>

    <view class="badge-grid">
      <view v-for="badge in visibleBadges" :key="badge.id" class="card badge-item" :class="{ locked: !badge.unlocked }">
        <view class="badge-top">
          <text class="badge-icon">{{ badge.icon }}</text>
          <text class="badge-status">{{ badge.unlocked ? '已解锁' : `${badge.progress}%` }}</text>
        </view>
        <text class="badge-name">{{ badge.name }}</text>
        <text class="badge-desc">{{ badge.desc }}</text>
        <view class="progress-track"><view :style="{ width: `${badge.progress}%` }"></view></view>
        <view class="badge-footer">
          <text>{{ badge.reward }}积分</text>
          <view :class="{ disabled: !badge.unlocked || badge.claimed }" @click="claim(badge)">{{ badge.claimed ? '已领取' : '领取' }}</view>
        </view>
      </view>
    </view>

    <view class="card next-card">
      <view class="section-head">
        <view>
          <text class="section-title">下一枚最接近</text>
          <text class="section-sub">{{ nextBadge.name }} · 还差 {{ nextBadge.need }} 进度点即可解锁。</text>
        </view>
        <text class="next-action" @click="goTarget(nextBadge)">去完成</text>
      </view>
    </view>

    <view class="card reward-card">
      <view class="section-head">
        <view>
          <text class="section-title">奖励记录</text>
          <text class="section-sub">最近领取的成就积分会同步到积分体系。</text>
        </view>
      </view>
      <view v-if="rewardLogs.length" class="reward-list">
        <view v-for="item in rewardLogs" :key="item.id" class="reward-item">
          <text>{{ item.name }}</text>
          <text>+{{ item.reward }}积分 · {{ item.time }}</text>
        </view>
      </view>
      <view v-else class="empty-tip">暂无领取记录，先解锁并领取一枚徽章。</view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { claimAchievement, getAchievements } from '../../services/profile'

const activeCategory = ref('all')
const activeStatus = ref('all')
const badges = ref([])
const rewardLogs = ref([])

const categories = [
  { id: 'all', name: '全部' },
  { id: 'recite', name: '背诵' },
  { id: 'game', name: '竞技' },
  { id: 'level', name: '过级' },
  { id: 'creation', name: '创作' },
  { id: 'contest', name: '赛事' }
]

const statusFilters = [
  { id: 'all', name: '全部' },
  { id: 'claimable', name: '可领取' },
  { id: 'unlocked', name: '已解锁' },
  { id: 'locked', name: '未解锁' }
]

const categoryBadges = computed(() => activeCategory.value === 'all' ? badges.value : badges.value.filter(item => item.category === activeCategory.value))
const visibleBadges = computed(() => categoryBadges.value.filter(item => {
  if (activeStatus.value === 'claimable') return item.unlocked && !item.claimed
  if (activeStatus.value === 'unlocked') return item.unlocked
  if (activeStatus.value === 'locked') return !item.unlocked
  return true
}))
const unlockedCount = computed(() => badges.value.filter(item => item.unlocked).length)
const claimedReward = computed(() => badges.value.filter(item => item.claimed).reduce((sum, item) => sum + Number(item.reward || 0), 0))
const categoryProgress = computed(() => categories.slice(1).map(item => {
  const list = badges.value.filter(badge => badge.category === item.id)
  const unlocked = list.filter(badge => badge.unlocked).length
  return { ...item, total: list.length, unlocked, percent: Math.round((unlocked / Math.max(1, list.length)) * 100) }
}))
const heroStats = computed(() => [
  { label: '已解锁', value: `${unlockedCount.value}/${badges.value.length || 0}` },
  { label: '可领取', value: badges.value.filter(item => item.unlocked && !item.claimed).length },
  { label: '已领奖励', value: claimedReward.value }
])
const nextBadge = computed(() => {
  const target = badges.value.filter(item => !item.unlocked).sort((a, b) => b.progress - a.progress)[0]
  return target ? { ...target, need: Math.max(0, 100 - target.progress) } : { name: '全部已解锁', need: 0, target: '/pages/profile/history' }
})

const statusCount = (status) => {
  if (status === 'claimable') return categoryBadges.value.filter(item => item.unlocked && !item.claimed).length
  if (status === 'unlocked') return categoryBadges.value.filter(item => item.unlocked).length
  if (status === 'locked') return categoryBadges.value.filter(item => !item.unlocked).length
  return categoryBadges.value.length
}

const syncLocal = () => {
  uni.setStorageSync('achievementBadges', badges.value)
  uni.setStorageSync('achievementRewardLogs', rewardLogs.value)
}

const normalizeBadge = (item, index) => ({
  id: item.id || `badge-${index}`,
  category: item.category || 'recite',
  icon: item.icon || (item.name || '徽').slice(0, 1),
  name: item.name,
  desc: item.description || item.desc || '',
  unlocked: !!item.unlocked,
  progress: Math.min(100, Number(item.progress ?? (item.unlocked ? 100 : 0))),
  reward: Number(item.reward || 30),
  claimed: !!item.claimed,
  target: item.target || '/pages/profile/history'
})

const loadBadges = async () => {
  const localLogs = uni.getStorageSync('achievementRewardLogs')
  rewardLogs.value = Array.isArray(localLogs) ? localLogs : []
  try {
    const data = await getAchievements()
    const list = Array.isArray(data) ? data : data?.list
    badges.value = (list || []).map(normalizeBadge)
  } catch (e) {
    console.error('加载成就失败:', e)
    const localBadges = uni.getStorageSync('achievementBadges')
    badges.value = Array.isArray(localBadges) && localBadges.length ? localBadges.map(normalizeBadge) : []
  }
}

const claim = async (badge) => {
  if (!badge.unlocked || badge.claimed) return
  try {
    await claimAchievement(badge.id)
  } catch (e) {}
  badge.claimed = true
  rewardLogs.value.unshift({ id: `reward-${Date.now()}`, name: badge.name, reward: badge.reward, time: '刚刚' })
  rewardLogs.value = rewardLogs.value.slice(0, 8)
  syncLocal()
  uni.showToast({ title: `领取成功 +${badge.reward}`, icon: 'success' })
}

const goTarget = (badge) => {
  if (!badge?.target) return
  uni.navigateTo({ url: badge.target })
}

onMounted(loadBadges)
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #f4eadb; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.card { background: rgba(255,255,255,.94); border-radius: 32rpx; padding: 28rpx; box-shadow: 0 14rpx 38rpx rgba(67,37,13,.09); }
.hero { background: linear-gradient(135deg,#8e3f2b,#d69861); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.hero-grid text,.badge-name,.badge-desc,.badge-footer text,.section-title,.section-sub,.line-top text,.reward-item text,.empty-tip { display: block; }
.hero-kicker { color: rgba(255,255,255,.74); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 50rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.65; }
.hero-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14rpx; margin-top: 28rpx; }
.hero-grid view { padding: 20rpx 8rpx; border-radius: 22rpx; background: rgba(255,255,255,.16); text-align: center; }
.hero-grid text:first-child { font-size: 32rpx; font-weight: 900; }
.hero-grid text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.72); font-size: 21rpx; }
.category-row { display: flex; gap: 12rpx; overflow-x: auto; margin: 22rpx 0; }
.category-chip { flex-shrink: 0; padding: 14rpx 20rpx; border-radius: 999rpx; background: #fff; color: #7b6a58; font-size: 24rpx; font-weight: 800; }
.category-chip.active { background: #8e3f2b; color: #fff8e8; }
.status-row { display: flex; gap: 12rpx; overflow-x: auto; margin-bottom: 22rpx; }
.status-row view { flex-shrink: 0; padding: 13rpx 20rpx; border-radius: 999rpx; background: #fff; color: #7b6a58; font-size: 23rpx; font-weight: 900; }
.status-row view.active { background: #3f4e5d; color: #fff8e8; }
.progress-card { margin-bottom: 22rpx; }
.line-list { margin-top: 20rpx; }
.line-item { margin-top: 16rpx; }
.line-top { display: flex; align-items: center; justify-content: space-between; gap: 16rpx; }
.line-top text:first-child { color: #3d2817; font-size: 24rpx; font-weight: 900; }
.line-top text:last-child { color: #8e3f2b; font-size: 23rpx; font-weight: 900; }
.badge-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 18rpx; }
.badge-item.locked { opacity: .68; }
.badge-top,.badge-footer,.section-head { display: flex; align-items: center; justify-content: space-between; gap: 14rpx; }
.badge-icon { width: 82rpx; height: 82rpx; border-radius: 26rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 82rpx; font-size: 34rpx; font-weight: 900; }
.badge-status { padding: 8rpx 12rpx; border-radius: 999rpx; background: #f2dfd2; color: #8e3f2b; font-size: 20rpx; font-weight: 900; }
.badge-name { margin-top: 18rpx; font-size: 29rpx; font-weight: 900; color: #3d2817; }
.badge-desc { margin-top: 10rpx; min-height: 72rpx; font-size: 23rpx; line-height: 1.55; color: #7b6a58; }
.progress-track { height: 14rpx; margin-top: 18rpx; border-radius: 999rpx; background: #ede2d4; overflow: hidden; }
.progress-track view { height: 100%; background: linear-gradient(90deg,#8e3f2b,#d69861); }
.badge-footer { margin-top: 18rpx; }
.badge-footer text { color: #8e3f2b; font-size: 24rpx; font-weight: 900; }
.badge-footer view { padding: 10rpx 18rpx; border-radius: 999rpx; background: #8e3f2b; color: #fff8e8; font-size: 22rpx; font-weight: 900; }
.badge-footer view.disabled { background: #d8cbbd; color: #7b6a58; }
.next-card { margin-top: 22rpx; }
.reward-card { margin-top: 22rpx; }
.reward-list { margin-top: 14rpx; }
.reward-item { display: flex; align-items: center; justify-content: space-between; gap: 16rpx; padding: 16rpx 0; border-bottom: 1rpx solid #eadccd; }
.reward-item text:first-child { color: #3d2817; font-size: 25rpx; font-weight: 900; }
.reward-item text:last-child { color: #8e3f2b; text-align: right; font-size: 22rpx; font-weight: 900; }
.empty-tip { margin-top: 18rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.5; }
.section-title { font-size: 31rpx; font-weight: 900; }
.section-sub { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.5; }
.next-action { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 23rpx; font-weight: 900; }
</style>
