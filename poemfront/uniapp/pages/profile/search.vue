<template>
  <scroll-view scroll-y class="search-page">
    <view class="hero-card">
      <text class="hero-kicker">全站检索</text>
      <text class="hero-title">把诗词、用户、作品和互动内容一起找出来</text>
      <text class="hero-desc">优先搜索本地已沉淀的收藏、创作、社区动态、过级记录；接口可用时会合并后端搜索结果。</text>
    </view>

    <view class="search-card">
      <input v-model="keyword" placeholder="输入标题、作者、诗句、用户或标签" @confirm="doSearch" />
      <text @click="doSearch">搜索</text>
    </view>

    <view class="quick-card" v-if="!keyword.trim()">
      <view class="card-head">
        <text class="card-title">输入联想</text>
        <text class="card-action" @click="refreshSuggestions">换一组</text>
      </view>
      <view class="chip-row">
        <text v-for="item in suggestions" :key="item" @click="applyKeyword(item)">{{ item }}</text>
      </view>
    </view>

    <view class="filter-card">
      <view v-for="item in typeTabs" :key="item.id" class="filter-pill" :class="{ active: activeType === item.id }" @click="activeType = item.id">
        {{ item.name }} {{ typeCount(item.id) }}
      </view>
    </view>

    <view class="sort-card">
      <view v-for="item in sorts" :key="item" :class="{ active: sort === item }" @click="sort = item">{{ item }}</view>
    </view>

    <view class="history-card">
      <view class="card-head">
        <text class="card-title">历史搜索</text>
        <text class="card-action" @click="clearHistory">清空</text>
      </view>
      <view v-if="history.length" class="chip-row">
        <text v-for="item in history" :key="item" @click="applyKeyword(item)">{{ item }}</text>
      </view>
      <text v-else class="empty-line">暂无历史，搜索后会自动保存。</text>
    </view>

    <view class="summary-card">
      <view v-for="item in summary" :key="item.label">
        <text>{{ item.value }}</text>
        <text>{{ item.label }}</text>
      </view>
    </view>

    <view v-if="visibleResults.length" class="result-list">
      <view v-for="item in visibleResults" :key="item.id" class="result-card" @click="openResult(item)">
        <view class="result-top">
          <text class="type-badge">{{ item.type }}</text>
          <text class="result-score">相关性 {{ item.relevance }}</text>
        </view>
        <text class="result-title">{{ item.title }}</text>
        <text class="result-desc">{{ item.desc }}</text>
        <view class="result-meta">
          <text>热度 {{ item.hot }}</text>
          <text>{{ item.timeText }}</text>
          <text v-if="item.source">{{ item.source }}</text>
        </view>
      </view>
    </view>

    <view v-else class="empty-card">
      <text>没有找到匹配结果</text>
      <text>换个关键词，或先发布/收藏更多内容。</text>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { searchAll } from '../../services/search'
import { getUserArrayStorage, setUserStorage } from '../../utils/user-storage'

const keyword = ref('')
const sort = ref('相关性')
const activeType = ref('all')
const history = ref([])
const results = ref([])
const remoteLoading = ref(false)

const sorts = ['相关性', '按时间', '按热度']
const typeTabs = [
  { id: 'all', name: '全部' },
  { id: '诗词', name: '诗词' },
  { id: '用户', name: '用户' },
  { id: '互动内容', name: '互动' },
  { id: '创作作品', name: '创作' },
  { id: '学习记录', name: '学习' }
]
const suggestions = ref([])

const summary = computed(() => [
  { label: '结果数', value: visibleResults.value.length },
  { label: '本地源', value: localSourceCount.value },
  { label: '历史词', value: history.value.length }
])

const localSourceCount = computed(() => results.value.filter(item => item.local).length)
const visibleResults = computed(() => {
  const word = keyword.value.trim()
  const list = results.value.filter(item => {
    const typeMatched = activeType.value === 'all' || item.type === activeType.value
    const wordMatched = !word || `${item.title}${item.desc}${item.type}${item.source || ''}`.toLowerCase().includes(word.toLowerCase())
    return typeMatched && wordMatched
  })
  return [...list].sort((a, b) => {
    if (sort.value === '按热度') return b.hot - a.hot
    if (sort.value === '按时间') return b.time - a.time
    return b.relevance - a.relevance
  })
})

const typeCount = (type) => type === 'all' ? results.value.length : results.value.filter(item => item.type === type).length

const formatTime = (value) => {
  if (!value) return '刚刚'
  const diff = Date.now() - new Date(value).getTime()
  if (Number.isNaN(diff) || diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  return `${Math.floor(diff / 86400000)}天前`
}

const relevanceOf = (item, word) => {
  if (!word) return item.relevance || 70
  const target = `${item.title}${item.desc}${item.source || ''}`.toLowerCase()
  const lower = word.toLowerCase()
  if (item.title.toLowerCase().includes(lower)) return 98
  if (target.includes(lower)) return 88
  return item.relevance || 60
}

const baseResults = () => []

const getArrayStorage = (key) => {
  return getUserArrayStorage(key)
}

const getCreationWorks = () => {
  const albumWorks = getArrayStorage('myPoemAlbum')
  const legacyWorks = getArrayStorage('profileCreations')
  return [...albumWorks, ...legacyWorks].filter((item, index, list) => list.findIndex(target => target.id === item.id) === index)
}

const buildLocalResults = () => {
  const socialPosts = getArrayStorage('socialLocalPosts').map(item => ({
    id: `post-${item.id}`,
    title: item.title || '社区动态',
    type: '互动内容',
    desc: item.content || '暂无正文',
    source: item.categoryName || item.category || '互动社区',
    hot: Number(item.likes || 0) + Number(item.comments || 0) + Number(item.shares || 0),
    time: Number(item.createdAt || Date.now()),
    target: `/pages/social/detail?id=${item.id}`,
    local: true
  }))
  const profilePosts = getArrayStorage('profilePosts').map(item => ({
    id: `my-post-${item.id}`,
    title: item.title || '我的帖子',
    type: '互动内容',
    desc: item.content || item.desc || '暂无正文',
    source: '我的帖子',
    hot: Number(item.likes || 0) + Number(item.comments || 0),
    time: Number(item.createdAt || Date.now()),
    target: `/pages/social/detail?id=${item.id}`,
    local: true
  }))
  const creations = getCreationWorks().map(item => ({
    id: `creation-${item.id}`,
    title: item.title || '我的创作',
    type: '创作作品',
    desc: item.content || item.summary || '暂无正文',
    source: item.type || '创作',
    hot: Number(item.likes || item.score || 0),
    time: Number(item.createdAt || Date.now()),
    target: '/pages/profile/creation',
    local: true
  }))
  const favorites = getArrayStorage('favoriteItems').map(item => ({
    id: `fav-${item.id}`,
    title: item.targetTitle || item.title || '收藏内容',
    type: item.targetType === 'post' ? '互动内容' : '诗词',
    desc: item.desc || item.author || '收藏夹内容',
    source: '收藏夹',
    hot: 420,
    time: new Date(item.createdAt || Date.now()).getTime(),
    target: '/pages/profile/favorite',
    local: true
  }))
  const levelHistory = getArrayStorage('levelExamHistory').map(item => ({
    id: `level-${item.id || item.createdAt}`,
    title: `${item.moduleName || '诗词过级'} ${item.score || 0}分`,
    type: '学习记录',
    desc: item.passed ? '已通过，可查看证书与复盘。' : '未通过，建议进入复习清单。',
    source: '过级记录',
    hot: Number(item.score || 0),
    time: Number(item.createdAt || Date.now()),
    target: '/pages/level/history',
    local: true
  }))
  return [...socialPosts, ...profilePosts, ...creations, ...favorites, ...levelHistory]
}

const normalizeRemote = (item, index) => ({
  id: `remote-${item.id || index}`,
  title: item.title || item.name || item.keyword || '搜索结果',
  type: item.typeName || item.type || '互动内容',
  desc: item.desc || item.content || item.summary || '',
  source: item.source || '后端搜索',
  hot: Number(item.hot || item.likes || item.score || 0),
  time: new Date(item.createdAt || Date.now()).getTime(),
  target: item.targetUrl || '',
  local: false
})

const rebuildResults = (remote = []) => {
  const word = keyword.value.trim()
  const merged = [...baseResults(), ...buildLocalResults(), ...remote]
  const map = new Map()
  merged.forEach((item) => {
    const normalized = { ...item, relevance: relevanceOf(item, word), timeText: formatTime(item.time) }
    map.set(normalized.id, normalized)
  })
  results.value = [...map.values()]
}

const loadHistory = () => {
  const saved = getUserArrayStorage('profileSearchHistory')
  history.value = Array.isArray(saved) ? saved : ['苏轼', '春晓']
}

const saveHistory = () => {
  setUserStorage('profileSearchHistory', history.value.slice(0, 12))
}

const applyKeyword = (value) => {
  keyword.value = value
  doSearch()
}

const refreshSuggestions = () => {
  const shifted = [...suggestions.value.slice(1), suggestions.value[0]]
  suggestions.value = shifted.length ? shifted : seedSuggestions.slice(0, 6)
}

const clearHistory = () => {
  history.value = []
  saveHistory()
}

const doSearch = async () => {
  const word = keyword.value.trim()
  if (word && !history.value.includes(word)) {
    history.value.unshift(word)
    saveHistory()
  }
  rebuildResults()
  if (!word) return
  remoteLoading.value = true
  try {
    const data = await searchAll(word, { type: activeType.value === 'all' ? 'all' : activeType.value, page: 1, size: 20 })
    const list = Array.isArray(data) ? data : data?.list || data?.results || []
    if (Array.isArray(list) && list.length) rebuildResults(list.map(normalizeRemote))
  } catch (e) {
    rebuildResults()
  } finally {
    remoteLoading.value = false
  }
}

const openResult = (item) => {
  if (!item.target) {
    uni.showToast({ title: '暂无详情入口', icon: 'none' })
    return
  }
  uni.navigateTo({ url: item.target })
}

onShow(() => {
  loadHistory()
  rebuildResults()
})
</script>

<style scoped lang="scss">
.search-page { min-height: 100vh; background: #f5f0e8; padding: 24rpx; box-sizing: border-box; color: #4a3b32; }
.hero-card,.search-card,.quick-card,.history-card,.result-card,.empty-card,.filter-card,.sort-card,.summary-card { margin-bottom: 18rpx; padding: 26rpx; border-radius: 28rpx; background: rgba(255,255,255,.94); border: 1rpx solid #e0d8cd; box-shadow: 0 10rpx 26rpx rgba(74,59,50,.06); }
.hero-card { background: linear-gradient(135deg,#4a3b32,#c84a31); color: #f5ede0; }
.hero-kicker,.hero-title,.hero-desc,.card-title,.empty-line,.result-title,.result-desc,.result-meta text,.summary-card text,.empty-card text { display: block; }
.hero-kicker { color: rgba(245,237,224,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 42rpx; font-weight: 900; line-height: 1.25; }
.hero-desc { margin-top: 12rpx; color: rgba(245,237,224,.84); font-size: 25rpx; line-height: 1.6; }
.search-card { display: flex; gap: 12rpx; padding: 18rpx 22rpx; }
.search-card input { flex: 1; height: 68rpx; font-size: 27rpx; }
.search-card text { height: 68rpx; line-height: 68rpx; padding: 0 26rpx; border-radius: 999rpx; background: #c84a31; color: #f5ede0; font-weight: 900; }
.card-head,.result-top,.result-meta,.summary-card { display: flex; align-items: center; justify-content: space-between; }
.card-title { font-size: 29rpx; font-weight: 900; }
.card-action { color: #c84a31; font-size: 24rpx; font-weight: 900; }
.chip-row { display: flex; flex-wrap: wrap; gap: 10rpx; margin-top: 16rpx; }
.chip-row text,.filter-pill,.sort-card view { padding: 12rpx 18rpx; border-radius: 999rpx; background: #ede8e0; color: #7a6e64; font-size: 23rpx; font-weight: 800; }
.filter-card,.sort-card { display: flex; flex-wrap: wrap; gap: 12rpx; padding: 18rpx; }
.filter-pill.active,.sort-card view.active { background: #c84a31; color: #f5ede0; }
.empty-line { margin-top: 14rpx; color: #7a6e64; font-size: 24rpx; }
.summary-card { gap: 12rpx; }
.summary-card view { flex: 1; padding: 16rpx 8rpx; border-radius: 20rpx; background: #ede8e0; text-align: center; }
.summary-card text:first-child { color: #c84a31; font-size: 30rpx; font-weight: 900; }
.summary-card text:last-child { margin-top: 6rpx; color: #7a6e64; font-size: 21rpx; }
.result-card { padding: 24rpx; }
.type-badge,.result-score { padding: 8rpx 14rpx; border-radius: 999rpx; background: #e8edf1; color: #68798a; font-size: 21rpx; font-weight: 900; }
.result-title { margin-top: 16rpx; color: #3f4e5d; font-size: 31rpx; font-weight: 900; }
.result-desc { margin-top: 8rpx; color: #6f6258; font-size: 25rpx; line-height: 1.55; }
.result-meta { justify-content: flex-start; gap: 10rpx; margin-top: 16rpx; }
.result-meta text { padding: 8rpx 12rpx; border-radius: 999rpx; background: #f5f0e8; color: #8a7a67; font-size: 21rpx; }
.empty-card { text-align: center; padding: 46rpx 24rpx; }
.empty-card text:first-child { color: #3f4e5d; font-size: 31rpx; font-weight: 900; }
.empty-card text:last-child { margin-top: 8rpx; color: #7a6e64; font-size: 24rpx; }
</style>
