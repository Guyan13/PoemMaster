<template>
  <scroll-view scroll-y class="page" lower-threshold="120" @scrolltolower="loadMore">
    <view class="search-bar" @click="goSearch">
      <text class="search-icon">查</text>
      <text class="search-text">按标题、作者、名句查找诗词</text>
      <text class="search-action">搜索</text>
    </view>

    <view class="filter-row">
      <text v-for="tab in tabs" :key="tab" class="filter-pill" :class="{ active: activeTab === tab }" @click="changeTab(tab)">{{ tab }}</text>
    </view>

    <view class="summary-card">
      <view v-for="item in stats" :key="item.label">
        <text>{{ item.value }}</text>
        <text>{{ item.label }}</text>
      </view>
    </view>

    <view v-for="item in visiblePoems" :key="item.id" class="card poem-card" @click="goDetail(item.id)">
      <view class="card-head">
        <text class="title">{{ item.title }}</text>
        <text class="badge">{{ item.type }}</text>
      </view>
      <text class="meta">{{ item.dynasty }} · {{ item.author }}</text>
      <text class="excerpt">{{ item.content }}</text>
      <view class="tag-row">
        <text v-for="tag in item.tags" :key="tag">{{ tag }}</text>
      </view>
      <view class="footer">
        <text class="stat">阅读 {{ item.reads }}</text>
        <text class="stat">收藏 {{ item.favorites }}</text>
        <text class="collect" :class="{ active: isCollected(item.id) }" @click.stop="toggleCollect(item)">{{ isCollected(item.id) ? '已收藏' : '收藏' }}</text>
      </view>
    </view>

    <view v-if="loading" class="list-state">正在加载诗词...</view>
    <view v-else-if="!visiblePoems.length" class="list-state">暂无匹配诗词，换个分类试试。</view>
    <view v-else class="list-state">已展示 {{ visiblePoems.length }} 首</view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { cancelCollectPoetry, collectPoetry, getPoetryList } from '../../services/poetry'

const tabs = ['全部', '唐诗', '宋词', '飞花令', '过级必背', '山水', '边塞']
const activeTab = ref('全部')
const poems = ref([])
const collectedIds = ref([])
const loading = ref(false)
const page = ref(1)
const hasMore = ref(true)

const visiblePoems = computed(() => poems.value.filter(item => activeTab.value === '全部' || item.type === activeTab.value || item.tags.includes(activeTab.value)))
const stats = computed(() => [
  { label: '诗词总数', value: poems.value.length },
  { label: '当前分类', value: visiblePoems.value.length },
  { label: '已收藏', value: collectedIds.value.length }
])

const normalizePoem = (item, index) => ({
  id: item.id || item.poetryId || index + 1,
  title: item.title || item.name || '未命名诗词',
  dynasty: item.dynasty || '古代',
  author: item.author || '佚名',
  type: item.type || item.category || '诗词',
  content: item.content || item.excerpt || item.description || '',
  reads: item.reads || item.readCount || '0',
  favorites: Number(item.favorites || item.favoriteCount || 0),
  tags: Array.isArray(item.tags) ? item.tags : []
})

const loadCollected = () => {
  const saved = uni.getStorageSync('poetryCollectedIds')
  collectedIds.value = Array.isArray(saved) ? saved : []
}

const saveCollected = () => {
  uni.setStorageSync('poetryCollectedIds', collectedIds.value)
}

const isCollected = (id) => collectedIds.value.includes(id)

const loadPoems = async ({ reset = true } = {}) => {
  if (loading.value || (!reset && !hasMore.value)) return
  loading.value = true
  const targetPage = reset ? 1 : page.value + 1
  try {
    const data = await getPoetryList({ page: targetPage, size: 20, tag: activeTab.value === '全部' ? '' : activeTab.value })
    const list = Array.isArray(data) ? data : data?.list || data?.records || []
    if (Array.isArray(list) && list.length) {
      const normalized = list.map(normalizePoem)
      poems.value = reset ? normalized : [...poems.value, ...normalized]
      page.value = targetPage
      hasMore.value = data?.total ? poems.value.length < data.total : normalized.length >= 20
    } else if (reset) {
      poems.value = []
      hasMore.value = false
    }
  } catch (e) {
    if (reset) poems.value = []
    hasMore.value = false
  } finally {
    loading.value = false
  }
}

const changeTab = (tab) => {
  activeTab.value = tab
  loadPoems({ reset: true })
}

const loadMore = () => loadPoems({ reset: false })

const toggleCollect = async (item) => {
  if (isCollected(item.id)) {
    collectedIds.value = collectedIds.value.filter(id => id !== item.id)
    try { await cancelCollectPoetry(item.id) } catch (e) {}
    uni.showToast({ title: '已取消收藏', icon: 'none' })
  } else {
    collectedIds.value.unshift(item.id)
    const favorites = uni.getStorageSync('favoriteItems')
    const list = Array.isArray(favorites) ? favorites : []
    uni.setStorageSync('favoriteItems', [{ id: `poetry-${item.id}`, targetType: 'poetry', targetId: item.id, targetTitle: item.title, author: item.author, desc: item.content, tags: item.tags, createdAt: new Date().toISOString() }, ...list].slice(0, 80))
    try { await collectPoetry(item.id) } catch (e) {}
    uni.showToast({ title: '已收藏', icon: 'success' })
  }
  saveCollected()
}

const goSearch = () => uni.navigateTo({ url: '/pages/poetry/search' })
const goDetail = (id) => uni.navigateTo({ url: `/pages/poetry/detail?id=${id}` })

onShow(() => {
  loadCollected()
  loadPoems({ reset: true })
})
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #f5f0e8; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.search-bar,.poem-card,.summary-card { background: #fff; border-radius: 24rpx; box-shadow: 0 8rpx 24rpx rgba(67,37,13,.08); }
.search-bar { display: flex; align-items: center; gap: 16rpx; padding: 22rpx; }
.search-icon { width: 56rpx; height: 56rpx; border-radius: 16rpx; background: #efe1c3; color: #6b5b45; text-align: center; line-height: 56rpx; font-size: 24rpx; font-weight: 900; }
.search-text { flex: 1; color: #8a7a67; font-size: 26rpx; }
.search-action { color: #c84a31; font-size: 24rpx; font-weight: 900; }
.filter-row { display: flex; flex-wrap: wrap; gap: 12rpx; margin: 22rpx 0; }
.filter-pill { padding: 10rpx 18rpx; border-radius: 999rpx; background: #fff7ea; color: #6b5b45; font-size: 24rpx; }
.filter-pill.active { background: #c84a31; color: #f5ede0; }
.summary-card { display: flex; gap: 12rpx; margin-bottom: 18rpx; padding: 18rpx; }
.summary-card view { flex: 1; padding: 16rpx 6rpx; border-radius: 20rpx; background: #f5f0e8; text-align: center; }
.summary-card text { display: block; }
.summary-card text:first-child { color: #c84a31; font-size: 30rpx; font-weight: 900; }
.summary-card text:last-child { margin-top: 6rpx; color: #7a6e64; font-size: 21rpx; }
.poem-card { padding: 28rpx; margin-bottom: 18rpx; }
.card-head,.footer { display: flex; justify-content: space-between; align-items: center; gap: 18rpx; }
.title,.meta,.excerpt,.stat { display: block; }
.title { font-size: 32rpx; font-weight: 900; color: #3d2817; }
.badge { flex-shrink: 0; padding: 8rpx 16rpx; border-radius: 999rpx; background: #efe1c3; color: #6b5b45; font-size: 22rpx; }
.meta { margin-top: 12rpx; font-size: 24rpx; color: #8e775d; }
.excerpt { margin-top: 16rpx; font-size: 28rpx; line-height: 1.75; color: #5f4a36; }
.tag-row { display: flex; flex-wrap: wrap; gap: 10rpx; margin-top: 16rpx; }
.tag-row text { padding: 8rpx 12rpx; border-radius: 999rpx; background: #f5f0e8; color: #8a7a67; font-size: 21rpx; }
.footer { margin-top: 20rpx; padding-top: 18rpx; border-top: 1rpx solid #f0e6d5; }
.stat { font-size: 24rpx; color: #8a7a67; }
.collect { padding: 8rpx 16rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 22rpx; font-weight: 900; }
.collect.active { background: #e7efe5; color: #5f755f; }
.list-state { padding: 24rpx; text-align: center; color: #7a6e64; font-size: 24rpx; }
</style>
