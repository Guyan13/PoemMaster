<template>
  <scroll-view scroll-y class="page">
    <view class="hero-card">
      <text class="hero-kicker">个人资料库 · 长期复习</text>
      <text class="hero-title">我的收藏</text>
      <text class="hero-desc">按诗词、题目、创作作品、互动内容分类管理，支持搜索、筛选、取消收藏与快捷跳转。</text>
      <view class="hero-grid">
        <view v-for="item in stats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="search-card">
      <input v-model="keyword" placeholder="搜索收藏内容、作者、标签" />
      <text @click="keyword = ''">清空</text>
    </view>

    <view class="tabs">
      <view v-for="item in categories" :key="item.key" :class="{ active: activeCategory === item.key }" @click="activeCategory = item.key">
        {{ item.label }} {{ countByType(item.key) }}
      </view>
    </view>

    <view class="review-card">
      <view>
        <text>复习队列</text>
        <text>{{ reviewQueueText }}</text>
      </view>
      <text @click="startReview">开始复习</text>
    </view>

    <view v-for="item in visibleItems" :key="item.id" class="fav-card">
      <view class="fav-top">
        <view class="fav-icon">{{ item.icon }}</view>
        <view class="fav-body">
          <text class="fav-title">{{ item.title }}</text>
          <text class="fav-meta">{{ item.typeName }} · {{ item.author || '诗达人' }} · 收藏于 {{ item.time }}</text>
          <text class="fav-desc">{{ item.desc }}</text>
        </view>
      </view>
      <view class="tag-row">
        <text v-for="tag in item.tags" :key="tag">{{ tag }}</text>
      </view>
      <view class="ops">
        <text @click="openItem(item)">查看</text>
        <text @click="addToReview(item)">加入复习</text>
        <text @click="changeCategory(item)">调整分类</text>
        <text @click="cancelFavorite(item)">取消收藏</text>
      </view>
    </view>

    <view v-if="visibleItems.length === 0" class="empty-card">
      <text>暂无收藏</text>
      <text>收藏的诗词、题目和作品会沉淀在这里。</text>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getFavorites, removeFavorite } from '../../services/profile'

const keyword = ref('')
const activeCategory = ref('all')
const items = ref([])
const reviewQueue = ref([])

const categories = [
  { key: 'all', label: '全部' },
  { key: 'poetry', label: '诗词' },
  { key: 'question', label: '题目' },
  { key: 'creation', label: '创作作品' },
  { key: 'post', label: '互动内容' }
]

const typeMap = {
  poetry: { name: '诗词', icon: '诗', url: id => `/pages/poetry/detail?id=${id}` },
  question: { name: '题目', icon: '题', url: () => '/pages/home/guess' },
  creation: { name: '创作作品', icon: '作', url: () => '/pages/profile/creation' },
  post: { name: '互动内容', icon: '帖', url: id => `/pages/social/detail?id=${id}` }
}

const visibleItems = computed(() => items.value.filter(item => {
  const matchType = activeCategory.value === 'all' || item.type === activeCategory.value
  const text = `${item.title}${item.author}${item.desc}${item.tags.join('')}`
  const matchKeyword = !keyword.value || text.includes(keyword.value.trim())
  return matchType && matchKeyword
}))

const stats = computed(() => [
  { label: '总收藏', value: items.value.length },
  { label: '诗词', value: countByType('poetry') },
  { label: '作品', value: countByType('creation') },
  { label: '复习队列', value: reviewQueue.value.length }
])
const reviewQueueText = computed(() => reviewQueue.value.length ? `已加入 ${reviewQueue.value.length} 条收藏内容，按加入时间复习。` : '把诗词、题目、作品加入队列后，可集中复习。')

const countByType = (type) => type === 'all' ? items.value.length : items.value.filter(item => item.type === type).length

const normalizeItem = (item) => {
  const type = item.type || item.targetType || 'poetry'
  const meta = typeMap[type] || typeMap.poetry
  return {
    id: item.id,
    targetId: item.targetId,
    type,
    typeName: meta.name,
    icon: item.icon || meta.icon,
    title: item.title || item.targetTitle || '收藏内容',
    author: item.author || '',
    desc: item.desc || item.description || '',
    tags: Array.isArray(item.tags) ? item.tags : [],
    time: formatTime(item.time || item.createdAt)
  }
}

const formatTime = (value) => {
  if (!value) return '刚刚'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const loadFavorites = async () => {
  const localQueue = uni.getStorageSync('favoriteReviewQueue')
  reviewQueue.value = Array.isArray(localQueue) ? localQueue : []
  try {
    const result = await getFavorites(1, 80)
    const list = Array.isArray(result) ? result : result?.list
    items.value = (list || []).map(normalizeItem)
  } catch (e) {
    console.error('加载收藏失败:', e)
    items.value = []
  }
}

const syncLocal = () => {
  uni.setStorageSync('favoriteReviewQueue', reviewQueue.value)
  uni.setStorageSync('favoriteItems', items.value)
}

const openItem = (item) => {
  const url = typeMap[item.type]?.url(item.targetId)
  if (!url) return
  uni.navigateTo({ url })
}

const changeCategory = (item) => {
  const options = categories.slice(1)
  uni.showActionSheet({
    itemList: options.map(cat => cat.label),
    success: (res) => {
      const next = options[res.tapIndex]
      item.type = next.key
      item.typeName = next.label
      item.icon = typeMap[next.key]?.icon || item.icon
      syncLocal()
      uni.showToast({ title: '分类已调整', icon: 'none' })
    }
  })
}

const addToReview = (item) => {
  if (!reviewQueue.value.some(target => target.id === item.id)) {
    reviewQueue.value.unshift({ ...item, addedAt: Date.now() })
    reviewQueue.value = reviewQueue.value.slice(0, 20)
    syncLocal()
  }
  uni.showToast({ title: '已加入复习队列', icon: 'none' })
}

const startReview = () => {
  const first = reviewQueue.value[0] || visibleItems.value[0]
  if (!first) {
    uni.showToast({ title: '暂无可复习内容', icon: 'none' })
    return
  }
  openItem(first)
}

const cancelFavorite = (item) => {
  uni.showModal({
    title: '取消收藏',
    content: `确认取消收藏「${item.title}」？`,
    success: async (res) => {
      if (!res.confirm) return
      const oldItems = items.value.slice()
      items.value = items.value.filter(target => target.id !== item.id)
      try {
        await removeFavorite(item.id)
      } catch (e) {
        items.value = oldItems
        uni.showToast({ title: '取消失败', icon: 'none' })
        return
      }
      reviewQueue.value = reviewQueue.value.filter(target => target.id !== item.id)
      syncLocal()
      uni.showToast({ title: '已取消收藏', icon: 'none' })
    }
  })
}

onShow(loadFavorites)
</script>

<style scoped lang="scss">
.page { min-height: 100vh; background: #f4eadb; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.hero-card,.search-card,.fav-card,.empty-card { background: rgba(255,255,255,.94); border-radius: 32rpx; padding: 28rpx; box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.hero-card { background: linear-gradient(135deg,#8e3f2b,#d69861); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.hero-grid text,.review-card text,.fav-title,.fav-meta,.fav-desc,.empty-card text { display: block; }
.hero-kicker { color: rgba(255,255,255,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 50rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.65; }
.hero-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14rpx; margin-top: 28rpx; }
.hero-grid view { padding: 18rpx 8rpx; border-radius: 22rpx; background: rgba(255,255,255,.16); text-align: center; }
.hero-grid text:first-child { font-size: 31rpx; font-weight: 900; }
.hero-grid text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.72); font-size: 21rpx; }
.search-card { display: flex; align-items: center; gap: 16rpx; margin-top: 22rpx; padding: 18rpx 24rpx; }
.search-card input { flex: 1; height: 58rpx; font-size: 26rpx; }
.search-card text { color: #8e3f2b; font-size: 24rpx; font-weight: 900; }
.tabs { display: flex; gap: 12rpx; overflow-x: auto; margin: 22rpx 0; }
.tabs view { flex-shrink: 0; padding: 14rpx 20rpx; border-radius: 999rpx; background: #fff; color: #7b6a58; font-size: 24rpx; font-weight: 800; }
.tabs .active { background: #8e3f2b; color: #fff8e8; }
.review-card { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; margin-bottom: 18rpx; padding: 24rpx; border-radius: 30rpx; background: rgba(255,255,255,.94); box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.review-card view { flex: 1; min-width: 0; }
.review-card view text:first-child { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.review-card view text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.review-card > text { flex-shrink: 0; padding: 12rpx 18rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 23rpx; font-weight: 900; }
.fav-card { margin-bottom: 18rpx; }
.fav-top { display: flex; gap: 18rpx; }
.fav-icon { flex-shrink: 0; width: 76rpx; height: 76rpx; border-radius: 24rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 76rpx; font-size: 29rpx; font-weight: 900; }
.fav-body { flex: 1; min-width: 0; }
.fav-title { font-size: 30rpx; font-weight: 900; }
.fav-meta,.fav-desc { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.45; }
.tag-row { display: flex; flex-wrap: wrap; gap: 10rpx; margin-top: 18rpx; }
.tag-row text { padding: 8rpx 14rpx; border-radius: 999rpx; background: #f2dfd2; color: #8e3f2b; font-size: 21rpx; font-weight: 900; }
.ops { display: flex; gap: 12rpx; margin-top: 18rpx; }
.ops text { flex: 1; padding: 13rpx 8rpx; border-radius: 999rpx; background: #ede2d4; color: #8e3f2b; text-align: center; font-size: 23rpx; font-weight: 900; }
.empty-card { margin-top: 70rpx; text-align: center; color: #7b6a58; }
.empty-card text:first-child { font-size: 30rpx; font-weight: 900; }
.empty-card text:last-child { margin-top: 8rpx; font-size: 24rpx; }
</style>
