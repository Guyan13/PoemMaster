<template>
  <scroll-view scroll-y class="page profile-page">
    <view class="user-card">
      <view class="avatar-wrap" @click="goEdit">
        <image v-if="avatarImage" class="avatar-image" :src="avatarImage" mode="aspectFill" />
        <text v-else class="avatar-text">{{ avatarText }}</text>
      </view>
      <view class="user-info">
        <text class="nickname">{{ nickname }}</text>
        <view class="badge-row">
          <text class="level-badge">Lv.{{ level }} {{ levelName }}</text>
          <text class="points-badge">{{ points }} 积分</text>
        </view>
      </view>
    </view>

    <view class="overview-panel">
      <view class="overview-head">
        <view>
          <text class="section-kicker">学习总览</text>
          <text class="overview-title">{{ overviewTitle }}</text>
        </view>
        <text class="overview-action" @click="openAction(nextAction)">{{ nextAction.label }}</text>
      </view>
      <view class="overview-grid">
        <view v-for="item in overviewStats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <text class="overview-tip">{{ overviewTip }}</text>
    </view>

    <view class="menu-panel">
      <view class="menu-grid">
        <view v-for="item in primaryMenus" :key="item.name" class="menu-item" @click="openMenu(item)">
          <view class="menu-icon" :class="item.tone"><text>{{ item.icon }}</text></view>
          <text class="menu-name">{{ item.name }}</text>
        </view>
      </view>

      <view class="rank-entry" @click="openMenu(rankMenu)">
        <view class="rank-icon"><text>{{ rankMenu.icon }}</text></view>
        <view class="rank-main">
          <text class="rank-title">{{ rankMenu.name }}</text>
          <text class="rank-desc">查看省市区诗友排名与我的名次</text>
        </view>
        <text class="rank-arrow">进入</text>
      </view>
    </view>

    <view class="bottom-panel">
      <view v-for="item in bottomMenus" :key="item.name" class="bottom-entry" @click="openMenu(item)">
        <view class="bottom-icon" :class="item.tone"><text>{{ item.icon }}</text></view>
        <text>{{ item.name }}</text>
      </view>
    </view>

    <MobileShell :show-float="false" />
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import MobileShell from '../../components/MobileShell.vue'
import { useUserStore } from '../../store/user'
import { getUserArrayStorage, getUserStorage } from '../../utils/user-storage'

const userStore = useUserStore()
const user = computed(() => userStore.userInfo || {})

const rawAvatar = computed(() => user.value.avatarUrl || user.value.avatar || '')
const avatarImage = computed(() => (/^(https?:|data:image|\/|static\/)/.test(rawAvatar.value) ? rawAvatar.value : ''))
const avatarText = computed(() => user.value.avatarText || user.value.emoji || rawAvatar.value || '诗')
const nickname = computed(() => user.value.nickname || '诗词小达人')
const level = computed(() => user.value.level || 1)
const levelName = computed(() => userStore.levelName || '童生')
const localPoints = ref(0)
const overviewStats = ref([])
const overviewTip = ref('今日完成一个小任务，就能把积分、复习和榜单进度串起来。')
const nextAction = ref({ label: '每日诗词', url: '/pages/poetry/daily' })
const points = computed(() => Math.max(Number(user.value.totalPoints || user.value.points || user.value.score || 0), localPoints.value))
const overviewTitle = computed(() => `${nickname.value}，今日还有 ${overviewStats.value[0]?.value || 0} 项可复习`)

const primaryMenus = [
  { name: '主页', icon: '首', tone: 'tone-home', url: '/pages/home/index', tab: true },
  { name: '积分商城', icon: '币', tone: 'tone-score', url: '/pages/profile/score' },
  { name: '创作', icon: '笔', tone: 'tone-creation', url: '/pages/profile/creation' },
  { name: '关注', icon: '友', tone: 'tone-follow', url: '/pages/profile/follow' },
  { name: '收藏', icon: '藏', tone: 'tone-favorite', url: '/pages/profile/favorite' },
  { name: '搜索', icon: '寻', tone: 'tone-search', url: '/pages/profile/search' },
  { name: '学习记录', icon: '录', tone: 'tone-history', url: '/pages/profile/history' },
  { name: '学习计划', icon: '历', tone: 'tone-plan', url: '/pages/profile/plan' }
]

const rankMenu = { name: '区域排行榜', icon: '榜', url: '/pages/profile/rank' }

const bottomMenus = [
  { name: '关于我们', icon: '介', tone: 'tone-about', url: '/pages/profile/about' },
  { name: '设置', icon: '设', tone: 'tone-settings', url: '/pages/profile/settings' }
]

const openMenu = (item) => {
  if (!item?.url) return
  const navigate = item.tab ? uni.switchTab : uni.navigateTo
  navigate({ url: item.url })
}

const openAction = (item) => {
  if (!item?.url) return
  const navigate = item.tab ? uni.switchTab : uni.navigateTo
  navigate({ url: item.url })
}

const goEdit = () => uni.navigateTo({ url: '/pages/profile/edit' })

const getArrayStorage = (key) => {
  return getUserArrayStorage(key)
}

const getCreationWorks = () => {
  const albumWorks = getArrayStorage('myPoemAlbum')
  const legacyWorks = getArrayStorage('profileCreations')
  return [...albumWorks, ...legacyWorks].filter((item, index, list) => list.findIndex(target => target.id === item.id) === index)
}

const loadOverview = () => {
  localPoints.value = Number(getUserStorage('pointsBalance', 0) || 0)
  const reviewCount = getArrayStorage('reviewMyPoems').length + getArrayStorage('levelReviewQueue').length + getArrayStorage('favoriteReviewQueue').length + getArrayStorage('historyReviewQueue').length
  const creationCount = getCreationWorks().length
  const mapOwnedCount = getArrayStorage('mapOwnedCities').length
  const certificateCount = getArrayStorage('levelCertificates').length
  overviewStats.value = [
    { label: '待复习', value: reviewCount },
    { label: '作品', value: creationCount },
    { label: '占城', value: mapOwnedCount },
    { label: '证书', value: certificateCount }
  ]
  if (reviewCount > 0) {
    nextAction.value = { label: '去复习', url: '/pages/level/review?study=1' }
    overviewTip.value = `复习队列已有 ${reviewCount} 项，优先清掉错题和收藏诗词。`
    return
  }
  if (mapOwnedCount === 0) {
    nextAction.value = { label: '去攻城', url: '/pages/map/index', tab: true }
    overviewTip.value = '还没有占领城市，可从诗词地图完成一次城市挑战。'
    return
  }
  nextAction.value = { label: '每日诗词', url: '/pages/poetry/daily' }
  overviewTip.value = `已占领 ${mapOwnedCount} 城，继续用每日诗词稳定积累积分。`
}

onMounted(() => {
  userStore.refreshUserInfo({ loading: false, showError: false })
})

onShow(loadOverview)
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  padding: 28rpx 28rpx 180rpx;
  box-sizing: border-box;
  color: #3f332b;
  background:
    radial-gradient(circle at 18% 6%, rgba(202, 88, 54, 0.18), transparent 34%),
    linear-gradient(180deg, #fff6ea 0%, #f5efe7 48%, #efe6da 100%);
}

.user-card,
.overview-panel,
.menu-panel,
.bottom-panel {
  border: 1rpx solid rgba(94, 66, 45, 0.12);
  border-radius: 34rpx;
  background: rgba(255, 252, 246, 0.92);
  box-shadow: 0 18rpx 40rpx rgba(74, 59, 50, 0.08);
}

.overview-panel {
  margin-top: 24rpx;
  padding: 28rpx;
}

.overview-head {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 18rpx;
}

.section-kicker,
.overview-title,
.overview-tip,
.overview-grid text {
  display: block;
}

.section-kicker {
  color: #9a5b2c;
  font-size: 23rpx;
  font-weight: 900;
}

.overview-title {
  margin-top: 8rpx;
  color: #2f241d;
  font-size: 31rpx;
  font-weight: 900;
}

.overview-action {
  flex-shrink: 0;
  padding: 12rpx 20rpx;
  border-radius: 999rpx;
  color: #fff8ea;
  background: #c84a31;
  font-size: 24rpx;
  font-weight: 900;
}

.overview-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12rpx;
  margin-top: 22rpx;
}

.overview-grid view {
  padding: 18rpx 4rpx;
  border-radius: 22rpx;
  background: #fff8ef;
  text-align: center;
}

.overview-grid text:first-child {
  color: #8a4b23;
  font-size: 31rpx;
  font-weight: 900;
}

.overview-grid text:last-child {
  margin-top: 6rpx;
  color: #7a6e64;
  font-size: 21rpx;
}

.overview-tip {
  margin-top: 18rpx;
  color: #7a6e64;
  font-size: 24rpx;
  line-height: 1.55;
}

.user-card {
  display: flex;
  align-items: center;
  padding: 32rpx;
}

.avatar-wrap {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 128rpx;
  height: 128rpx;
  border-radius: 38rpx;
  overflow: hidden;
  color: #fff7ea;
  background: linear-gradient(135deg, #4a3b32 0%, #9a5b2c 100%);
  box-shadow: inset 0 0 0 4rpx rgba(255, 255, 255, 0.22);
}

.avatar-image {
  width: 100%;
  height: 100%;
}

.avatar-text {
  font-size: 48rpx;
  font-weight: 900;
}

.user-info {
  flex: 1;
  min-width: 0;
  margin-left: 24rpx;
}

.nickname {
  display: block;
  overflow: hidden;
  color: #2f241d;
  font-size: 42rpx;
  font-weight: 900;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.badge-row {
  display: flex;
  flex-wrap: wrap;
  gap: 12rpx;
  margin-top: 18rpx;
}

.level-badge,
.points-badge {
  display: inline-flex;
  align-items: center;
  min-height: 48rpx;
  padding: 0 18rpx;
  border-radius: 999rpx;
  font-size: 24rpx;
  font-weight: 800;
}

.level-badge {
  color: #fff8ea;
  background: linear-gradient(135deg, #c84a31, #8f4d25);
}

.points-badge {
  color: #8a4b23;
  background: #f3e3ca;
}

.menu-panel {
  margin-top: 24rpx;
  padding: 28rpx;
}

.menu-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 18rpx 12rpx;
}

.menu-item {
  display: flex;
  align-items: center;
  flex-direction: column;
  min-height: 144rpx;
  justify-content: center;
  border-radius: 26rpx;
  background: #fff8ef;
}

.menu-icon,
.bottom-icon,
.rank-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-weight: 900;
}

.menu-icon {
  width: 66rpx;
  height: 66rpx;
  border-radius: 22rpx;
  font-size: 30rpx;
}

.menu-name {
  display: block;
  margin-top: 14rpx;
  color: #4a3b32;
  font-size: 24rpx;
  font-weight: 800;
}

.rank-entry {
  display: flex;
  align-items: center;
  margin-top: 24rpx;
  padding: 24rpx;
  border-radius: 28rpx;
  background: linear-gradient(135deg, #4a3b32 0%, #7f4f2a 100%);
}

.rank-icon {
  width: 76rpx;
  height: 76rpx;
  border-radius: 24rpx;
  color: #4a321e;
  background: #f7d887;
  font-size: 32rpx;
}

.rank-main {
  flex: 1;
  min-width: 0;
  margin-left: 20rpx;
}

.rank-title,
.rank-desc {
  display: block;
}

.rank-title {
  color: #fff8ea;
  font-size: 30rpx;
  font-weight: 900;
}

.rank-desc {
  margin-top: 8rpx;
  color: rgba(255, 248, 234, 0.72);
  font-size: 23rpx;
}

.rank-arrow {
  padding: 10rpx 18rpx;
  border-radius: 999rpx;
  color: #4a321e;
  background: #f7d887;
  font-size: 22rpx;
  font-weight: 900;
}

.bottom-panel {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 18rpx;
  margin-top: 24rpx;
  padding: 24rpx;
}

.bottom-entry {
  display: flex;
  align-items: center;
  min-height: 86rpx;
  padding: 0 20rpx;
  border-radius: 24rpx;
  background: #fff8ef;
  color: #4a3b32;
  font-size: 26rpx;
  font-weight: 900;
}

.bottom-icon {
  width: 52rpx;
  height: 52rpx;
  margin-right: 14rpx;
  border-radius: 18rpx;
  font-size: 24rpx;
}

.tone-home { background: linear-gradient(135deg, #9b5b2d, #d88a3d); }
.tone-score { background: linear-gradient(135deg, #c84a31, #ef8d63); }
.tone-creation { background: linear-gradient(135deg, #356c5b, #6faf8f); }
.tone-follow { background: linear-gradient(135deg, #3e5f92, #7fa2d7); }
.tone-favorite { background: linear-gradient(135deg, #ad7b18, #e3b64b); }
.tone-search { background: linear-gradient(135deg, #5b547f, #9389bf); }
.tone-history { background: linear-gradient(135deg, #77513b, #bb8460); }
.tone-plan { background: linear-gradient(135deg, #2f6d81, #6bb0c6); }
.tone-about { background: linear-gradient(135deg, #77634f, #b1997f); }
.tone-settings { background: linear-gradient(135deg, #4b4b4b, #858585); }

@media screen and (max-width: 360px) {
  .menu-grid {
    gap: 14rpx 8rpx;
  }

  .menu-name {
    font-size: 22rpx;
  }
}
</style>
