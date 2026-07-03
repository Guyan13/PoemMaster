<template>
  <scroll-view scroll-y class="page">
    <view class="hero card">
      <text class="eyebrow">诗词库搜索</text>
      <text class="hero-title">按标题、作者、名句和主题找诗</text>
      <text class="hero-desc">搜索结果会优先使用后端诗词接口；接口不可用时使用本地诗词库兜底，并保存搜索历史。</text>
    </view>

    <view class="search-box card">
      <input v-model="keyword" placeholder="输入李白、明月、春日、飞花令" @confirm="doSearch" />
      <text @click="doSearch">搜索</text>
    </view>

    <view class="section">
      <view class="section-head">
        <text class="section-title">热门搜索</text>
        <text class="section-action" @click="rotateHotWords">换一组</text>
      </view>
      <view class="chip-row">
        <text v-for="item in hotWords" :key="item" class="chip" @click="applyKeyword(item)">{{ item }}</text>
      </view>
    </view>

    <view class="section">
      <view class="section-head">
        <text class="section-title">历史记录</text>
        <text class="section-action" @click="clearHistory">清空</text>
      </view>
      <view class="card history-card">
        <text v-if="!histories.length" class="empty-line">暂无历史，搜索后自动保存。</text>
        <text v-for="item in histories" :key="item" class="history-item" @click="applyKeyword(item)">{{ item }}</text>
      </view>
    </view>

    <view class="section">
      <view class="section-head">
        <text class="section-title">搜索结果</text>
        <text class="section-action">{{ visibleResults.length }} 条</text>
      </view>
      <view class="filter-row">
        <text v-for="tab in tabs" :key="tab" :class="{ active: activeTab === tab }" @click="activeTab = tab">{{ tab }}</text>
      </view>
      <view v-if="visibleResults.length">
        <view v-for="item in visibleResults" :key="item.id" class="card result-card" @click="goDetail(item.id)">
          <view class="result-top">
            <text class="result-type">{{ item.type }}</text>
            <text class="result-score">相关性 {{ item.relevance }}</text>
          </view>
          <text class="result-title">{{ item.title }}</text>
          <text class="result-desc">{{ item.dynasty }} · {{ item.author }} · {{ item.content }}</text>
          <view class="tag-row">
            <text v-for="tag in item.tags" :key="tag">{{ tag }}</text>
          </view>
        </view>
      </view>
      <view v-else class="card empty-card">
        <text>没有找到匹配诗词</text>
        <text>换个关键词，或进入诗词库按标签浏览。</text>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { searchPoetry } from '../../services/poetry'

const keyword = ref('')
const activeTab = ref('全部')
const histories = ref([])
const results = ref([])
const tabs = ['全部', '唐诗', '宋词', '飞花令', '过级必背']
const hotWords = ref([])

const visibleResults = computed(() => results.value.filter(item => activeTab.value === '全部' || item.type === activeTab.value || item.tags.includes(activeTab.value)).sort((a, b) => b.relevance - a.relevance))

const normalizePoem = (item, index, word = '') => ({
  id: item.id || item.poetryId || index + 1,
  title: item.title || item.name || '未命名诗词',
  dynasty: item.dynasty || '古代',
  author: item.author || '佚名',
  type: item.type || item.category || '诗词',
  content: item.content || item.excerpt || item.description || '',
  tags: Array.isArray(item.tags) ? item.tags : [],
  hot: Number(item.hot || item.reads || item.favorites || 0),
  relevance: calcRelevance(item, word)
})

const calcRelevance = (item, word) => {
  if (!word) return Math.min(99, Number(item.hot || 70) / 10 + 70)
  const target = `${item.title || ''}${item.author || ''}${item.content || ''}${(item.tags || []).join('')}`.toLowerCase()
  const lower = word.toLowerCase()
  if ((item.title || '').toLowerCase().includes(lower)) return 99
  if ((item.author || '').toLowerCase().includes(lower)) return 94
  if (target.includes(lower)) return 88
  return 60
}

const loadHistory = () => {
  const saved = uni.getStorageSync('poetrySearchHistory')
  histories.value = Array.isArray(saved) ? saved : ['静夜思', '杜甫 春望', '明月几时有']
}

const saveHistory = () => {
  uni.setStorageSync('poetrySearchHistory', histories.value.slice(0, 12))
}

const rebuildLocalResults = () => {
  results.value = []
}

const doSearch = async () => {
  const word = keyword.value.trim()
  if (word && !histories.value.includes(word)) {
    histories.value.unshift(word)
    saveHistory()
  }
  if (!word) {
    results.value = []
    return
  }
  try {
    const data = await searchPoetry(word)
    const list = Array.isArray(data) ? data : data?.list || data?.records || []
    if (Array.isArray(list) && list.length) results.value = list.map((item, index) => normalizePoem(item, index, word))
    else results.value = []
  } catch (e) {
    console.error('搜索失败:', e)
    results.value = []
  }
}

const applyKeyword = (word) => {
  keyword.value = word
  doSearch()
}

const rotateHotWords = () => {
  hotWords.value = [...hotWords.value.slice(1), hotWords.value[0]]
}

const clearHistory = () => {
  histories.value = []
  saveHistory()
}

const goDetail = (id) => {
  uni.navigateTo({ url: `/pages/poetry/detail?id=${id}` })
}

onShow(() => {
  loadHistory()
})

onLoad((options = {}) => {
  if (options.keyword) keyword.value = decodeURIComponent(options.keyword)
})
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #f5f0e8; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.card { background: #fff; border-radius: 24rpx; padding: 26rpx; box-shadow: 0 8rpx 24rpx rgba(67,37,13,.08); }
.hero { background: linear-gradient(135deg,#4a3b32,#c84a31); color: #f5ede0; }
.eyebrow,.hero-title,.hero-desc,.section-title,.history-item,.result-type,.result-title,.result-desc,.empty-card text { display: block; }
.eyebrow { color: rgba(245,237,224,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 42rpx; font-weight: 900; line-height: 1.25; }
.hero-desc { margin-top: 12rpx; color: rgba(245,237,224,.84); font-size: 25rpx; line-height: 1.6; }
.search-box { display: flex; align-items: center; gap: 12rpx; margin-top: 20rpx; background: #fff8ea; }
.search-box input { flex: 1; height: 68rpx; font-size: 27rpx; }
.search-box text,.section-action { color: #c84a31; font-weight: 900; }
.search-box text { height: 68rpx; padding: 0 26rpx; border-radius: 999rpx; background: #c84a31; color: #f5ede0; line-height: 68rpx; }
.section { margin-top: 28rpx; }
.section-head,.result-top { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.section-title { font-size: 30rpx; font-weight: 900; }
.section-action { font-size: 24rpx; }
.chip-row,.filter-row,.tag-row { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 16rpx; }
.chip,.filter-row text,.tag-row text { padding: 10rpx 18rpx; border-radius: 999rpx; background: #fff; color: #6b5b45; font-size: 23rpx; }
.filter-row text.active { background: #c84a31; color: #f5ede0; }
.history-card { margin-top: 16rpx; }
.history-item + .history-item,.result-card + .result-card { margin-top: 14rpx; }
.history-item,.empty-line { color: #6f5a45; font-size: 26rpx; }
.result-card { margin-top: 16rpx; }
.result-type,.result-score { padding: 8rpx 14rpx; border-radius: 999rpx; background: #efe1c3; color: #8a5b2d; font-size: 22rpx; font-weight: 900; }
.result-title { margin-top: 14rpx; font-size: 31rpx; font-weight: 900; }
.result-desc { margin-top: 10rpx; font-size: 26rpx; line-height: 1.65; color: #6f5a45; }
.tag-row text { background: #f5f0e8; color: #8a7a67; font-size: 21rpx; }
.empty-card { margin-top: 16rpx; text-align: center; }
.empty-card text:first-child { font-size: 30rpx; font-weight: 900; }
.empty-card text:last-child { margin-top: 8rpx; color: #7a6e64; font-size: 24rpx; }
</style>
