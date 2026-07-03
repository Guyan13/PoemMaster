<template>
  <scroll-view scroll-y class="social-page" lower-threshold="120" @scrolltolower="loadMorePosts">
    <view class="hero-card">
      <text class="eyebrow">用户互动专区</text>
      <text class="hero-title">朋友圈大事记</text>
      <text class="hero-desc">每日诗词推荐、分类分享、评论点评、点赞奖励、优质作品推荐与智能内容审核一体化</text>
    </view>

    <view class="daily-card">
      <view class="daily-visual"><text>{{ daily.icon }}</text><text>{{ daily.season }}</text></view>
      <view class="daily-copy">
        <text class="daily-label">每日推荐 · {{ daily.topic }}</text>
        <text class="daily-quote">“{{ daily.quote }}”</text>
        <text class="daily-author">-- {{ daily.author }}《{{ daily.title }}》</text>
        <text class="daily-desc">{{ daily.interpretation }}</text>
      </view>
    </view>

    <view class="action-row">
      <view class="search-box"><text>🔍</text><input v-model="keyword" :adjust-position="true" :cursor-spacing="120" placeholder="搜索诗词、话题、好友" @confirm="recordSearch" @blur="recordSearch" /></view>
      <view class="notice-btn" @click="goNotice">🔔 {{ unreadCount }}</view>
    </view>

    <view class="category-tabs">
      <view v-for="cat in categories" :key="cat.id" class="category-chip" :class="{ active: activeCategory === cat.id }" @click="setActiveCategory(cat)">
        <text>{{ cat.icon }}</text><text>{{ cat.name }}</text>
      </view>
    </view>

    <view class="card smart-card">
      <view class="section-head"><view><text class="section-title">猜你喜欢</text><text class="section-sub">为你挑选诗友正在看的内容</text></view><text class="rank-badge">换一批</text></view>
      <view v-for="item in personalizedPosts" :key="item.id" class="smart-item" @click="goDetail(item)">
        <view class="smart-cover">{{ item.icon }}</view>
        <view class="smart-copy">
          <text class="recommend-title">{{ item.title }}</text>
          <text class="recommend-meta">{{ item.nickname }} · {{ item.categoryName }}</text>
          <view class="smart-tags"><text v-for="tag in item.tags.slice(0, 2)" :key="tag">#{{ tag }}</text></view>
        </view>
        <text class="smart-action">查看</text>
      </view>
    </view>

    <view class="card recommend-card">
      <view class="section-head"><view><text class="section-title">优质作品推荐</text><text class="section-sub">按内容质量、点赞和评论互动量筛选</text></view><text class="rank-badge">Top {{ recommendedPosts.length }}</text></view>
      <view v-for="item in recommendedPosts" :key="item.id" class="recommend-item" @click="goDetail(item)">
        <text class="recommend-title">{{ item.title }}</text>
        <text class="recommend-meta">质量{{ item.qualityScore }} · 互动{{ item.likes + item.comments }} · +{{ calcReward(item.likes) }}积分</text>
      </view>
    </view>

    <view v-if="filteredPosts.length" class="post-list">
      <view v-for="post in filteredPosts" :key="post.id" class="post-card" @click="goDetail(post)">
        <view class="post-head">
          <view class="avatar">{{ post.avatar }}</view>
          <view class="post-user"><text class="user-name">{{ post.nickname }}</text><text class="post-time">{{ post.time }} · {{ post.visibilityText }}</text></view>
          <text class="audit-tag" :class="post.audit.status">{{ post.audit.label }}</text>
        </view>
        <view class="media-preview" :class="post.category"><text>{{ post.icon }}</text><text>{{ post.categoryName }}</text></view>
        <view v-if="post.mediaList && post.mediaList.length" class="attachment-strip">
          <view v-for="item in post.mediaList.slice(0, 3)" :key="item.id || item.name" class="attachment-mini">
            <image v-if="item.preview" :src="item.preview" mode="aspectFill" />
            <text v-else>{{ item.icon || '附' }}</text>
          </view>
          <text v-if="post.mediaList.length > 3" class="attachment-more">+{{ post.mediaList.length - 3 }}</text>
        </view>
        <text class="post-title">{{ post.title }}</text>
        <text class="post-text">{{ post.content }}</text>
        <view class="tag-row"><text v-for="tag in post.tags" :key="tag">#{{ tag }}</text></view>
        <view class="interact-row">
          <view class="interact-btn" :class="{ active: post.liked }" @click.stop="toggleLike(post)">
            <text>{{ post.liked ? '♥' : '♡' }}</text>
            <text>{{ post.likes }}</text>
          </view>
          <view class="interact-btn">
            <text>💬</text>
            <text>{{ post.comments }}</text>
          </view>
          <view class="interact-btn" @click.stop="sharePostItem(post)">
            <text>↗</text>
            <text>{{ post.shares }}</text>
          </view>
          <view class="interact-btn reward">
            <text>🏅</text>
            <text>+{{ calcReward(post.likes) }}</text>
          </view>
        </view>
      </view>
    </view>

    <PageState v-else status="empty" compact title="暂未找到动态" description="换个关键词或分类再试试。" :show-action="false" />
    <view v-if="listLoading" class="list-footer">正在加载更多诗友动态...</view>
    <view v-else-if="listError" class="list-footer error" @click="retryPosts">{{ listError }}，点击重试</view>
    <view v-else-if="!hasMore && posts.length" class="list-footer">已展示全部动态</view>

    <view class="publish-button" @click="goPost">+</view>
    <MobileShell />
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, onUnmounted, ref } from 'vue'
import MobileShell from '../../components/MobileShell.vue'
import PageState from '../../components/PageState.vue'
import { getPostList, likePost, sharePost as shareApi, getUnreadCount } from '../../services/social'
import { safeNavigate } from '../../utils/navigation'
import { getSocialPreference, recordSocialPreference, scoreSocialPost } from '../../utils/social-preference'
import { getUserArrayStorage, getUserStorage, setUserStorage } from '../../utils/user-storage'
import { getDailyPoetry } from '../../services/poetry'

const keyword = ref('')
const activeCategory = ref('all')
const unreadCount = ref(0)
const preferenceProfile = ref(getSocialPreference())
const daily = ref({ icon: '🌱', season: '', topic: '每日推荐', quote: '', author: '', title: '', interpretation: '加载中...' })
const categories = [
  { id: 'all', name: '全部', icon: '✨'}, { id: '感悟分享', name: '感悟分享', icon: '💭' }, { id: '诗词故事', name: '诗词故事', icon: '📖' }, { id: '毛笔插画', name: '毛笔插画', icon: '🎨' }, { id: '朗诵音频', name: '朗诵音频', icon: '🎙'}
]

const posts = ref([])
const pageNo = ref(1)
const pageSize = 20
const hasMore = ref(true)
const listLoading = ref(false)
const listError = ref('')
let refreshTimer = null
const filteredPosts = computed(() => posts.value.filter(item => (activeCategory.value === 'all' || item.category === activeCategory.value) && (!keyword.value || `${item.title}${item.content}${item.tags.join('')}`.includes(keyword.value))))
const recommendedPosts = computed(() => posts.value.filter(item => item.audit.status === 'passed' && item.qualityScore >= 90).sort((a,b)=>(b.qualityScore + b.likes + b.comments) - (a.qualityScore + a.likes + a.comments)))
const personalizedPosts = computed(() => posts.value
  .filter(item => item.audit.status === 'passed')
  .map(item => ({ ...item, personalScore: scoreSocialPost(item, preferenceProfile.value) }))
  .sort((a, b) => b.personalScore - a.personalScore)
  .slice(0, 5))
const calcReward = (likes) => Math.min(200, Math.floor(likes / 10))
const categoryMap = {
  feeling: { category: '感悟分享', categoryName: '感悟分享', icon: '💭' },
  story: { category: '诗词故事', categoryName: '诗词故事', icon: '📖' },
  art: { category: '毛笔插画', categoryName: '毛笔插画', icon: '🎨' },
  audio: { category: '朗诵音频', categoryName: '朗诵音频', icon: '🎙' }
}
const normalizeMediaList = (value) => {
  let source = value
  if (!source) return []
  try {
    source = typeof source === 'string' ? JSON.parse(source) : source
  } catch (e) {
    source = String(value).split(',').map(item => item.trim()).filter(Boolean)
  }
  return Array.isArray(source) ? source.map((item, index) => typeof item === 'string' ? { id: `media-${index}`, kind: 'image', type: '图片', icon: '📷', name: `附件${index + 1}`, url: item, preview: item } : { id: item.id || `media-${index}`, ...item }) : []
}
const normalizePost = (p, i) => {
  const categoryInfo = categoryMap[p.category] || categoryMap[p.postType] || { category: p.category || '感悟分享', categoryName: p.categoryName || p.category || '感悟分享', icon: p.icon || (p.type === 'image' ? '🎨' : p.type === 'audio' ? '🎙' : '💭') }
  const status = p.audit?.status || p.status || 'passed'
  return {
    id: p.id || 'post-' + i,
    category: categoryInfo.category,
    categoryName: categoryInfo.categoryName,
    icon: categoryInfo.icon,
    avatar: p.avatar || (p.nickname || '诗友').slice(0, 1),
    nickname: p.nickname || '诗友',
    time: p.time || formatTime(p.createdAt),
    visibility: p.visibility || 'public',
    visibilityText: p.visibilityText || (p.visibility === 'friends' ? '仅好友' : '公开'),
    title: p.title || '',
    content: p.content || '',
    tags: Array.isArray(p.tags) ? p.tags : [],
    likes: Number(p.likes ?? p.likeCount ?? 0),
    comments: Number(p.comments ?? p.commentCount ?? 0),
    shares: Number(p.shares ?? p.shareCount ?? 0),
    liked: !!p.liked,
    qualityScore: Number(p.qualityScore || 90),
    audit: { status, label: status === 'pending' ? '审核中' : status === 'blocked' ? '待复核' : '已通过' },
    mediaList: normalizeMediaList(p.mediaList || p.mediaUrls),
    createdAt: p.createdAt || Date.now(),
    local: !!p.local
  }
}
const formatTime = (value) => {
  if (!value) return '刚刚'
  const diff = Date.now() - new Date(value).getTime()
  if (Number.isNaN(diff) || diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时`
  return `${Math.floor(diff / 86400000)}天`
}
const mergePosts = (source = []) => {
  const map = new Map()
  ;[...posts.value, ...source].forEach((item, index) => {
    const post = normalizePost(item, index)
    map.set(post.id, post)
  })
  posts.value = [...map.values()].sort((a, b) => Number(b.createdAt || 0) - Number(a.createdAt || 0))
}
const loadLocalPosts = () => {
  const localList = getUserArrayStorage('socialLocalPosts')
  const likedIds = getUserArrayStorage('socialLikedPostIds')
  const likedSet = new Set(Array.isArray(likedIds) ? likedIds : [])
  mergePosts(localList)
  posts.value = posts.value.map(item => ({ ...item, liked: likedSet.has(item.id) || item.liked }))
}
const persistLocalPost = (post) => {
  const list = getUserArrayStorage('socialLocalPosts')
  const index = list.findIndex(item => item.id === post.id)
  if (index >= 0) list.splice(index, 1, post)
  else if (post.local) list.unshift(post)
    setUserStorage('socialLocalPosts', list.slice(0, 50))
}
const saveLikedIds = () => {
  setUserStorage('socialLikedPostIds', posts.value.filter(item => item.liked).map(item => item.id))
}
const appendNotice = (notice) => {
  const saved = uni.getStorageSync('socialLocalNotices')
  const list = Array.isArray(saved) ? saved : []
  uni.setStorageSync('socialLocalNotices', [{ id: `local-${Date.now()}`, read: false, createdAt: Date.now(), ...notice }, ...list].slice(0, 40))
  unreadCount.value = getLocalUnreadCount()
}
const getLocalUnreadCount = () => {
  const saved = uni.getStorageSync('socialLocalNotices')
  const list = Array.isArray(saved) ? saved : []
  return list.filter(item => !item.read).length
}
const refreshPreference = () => {
  preferenceProfile.value = getSocialPreference()
}
const rememberPreference = (action, payload = {}) => {
  preferenceProfile.value = recordSocialPreference(action, payload)
}
const setActiveCategory = (cat) => {
  activeCategory.value = cat.id
  if (cat.id !== 'all') rememberPreference('category', { category: cat.name })
}
const recordSearch = () => {
  const value = keyword.value.trim()
  if (value) rememberPreference('search', { keyword: value })
}
const toggleLike = async (post) => {
  try {
    if (post.liked) { await likePost(post.id); post.likes-- } else { await likePost(post.id); post.likes++ }
    post.liked = !post.liked
  } catch (e) { post.liked = !post.liked; post.likes += post.liked ? 1 : -1 }
  saveLikedIds()
  persistLocalPost(post)
  if (post.liked) rememberPreference('like', { post })
  if (post.liked) appendNotice({ type: 'like', icon: '赞', title: '收到点赞', content: `你点赞了《${post.title}》，互动热度已更新。`, relatedTitle: post.title, targetUrl: `/pages/social/detail?id=${post.id}` })
}
const sharePostItem = async (post) => { try { await shareApi(post.id) } catch (e) {}; post.shares += 1; persistLocalPost(post); rememberPreference('share', { post }); appendNotice({ type: 'reward', icon: '奖', title: '转发互动已记录', content: `《${post.title}》完成一次转发，预计奖励 +${calcReward(post.likes)} 积分。`, reward: calcReward(post.likes), relatedTitle: post.title, targetUrl: `/pages/social/detail?id=${post.id}` }); uni.showToast({ title: '已转发到动态', icon: 'none' }) }
const goDetail = (post) => {
  const item = typeof post === 'object' ? post : posts.value.find(row => row.id === post)
  if (item) rememberPreference('view', { post: item })
  safeNavigate({ url: '/pages/social/detail', query: { id: item?.id || post } })
}
const goPost = () => safeNavigate({ url: '/pages/social/post' })
const goNotice = () => safeNavigate({ url: '/pages/social/notice' })

const fetchPosts = async ({ reset = true, silent = false } = {}) => {
  if (listLoading.value) return
  if (!reset && !hasMore.value) return

  const targetPage = reset ? 1 : pageNo.value + 1
  listLoading.value = true
  if (!silent) listError.value = ''

  try {
    const [postData, count] = await Promise.all([
      getPostList({ page: targetPage, size: pageSize }, { loading: false, showError: false }),
      getUnreadCount({ loading: false, showError: false }).catch(() => 0)
    ])

    const sourceList = Array.isArray(postData) ? postData : postData?.list || []
    const normalized = sourceList.map(normalizePost)
    if (normalized.length) {
      posts.value = reset ? normalized : posts.value.concat(normalized)
    }
    pageNo.value = targetPage
    hasMore.value = postData?.total ? posts.value.length < postData.total : normalized.length >= pageSize
    unreadCount.value = Number(count || 0) + getLocalUnreadCount()
    listError.value = ''
  } catch (e) {
    if (!silent) listError.value = e.message || '动态加载失败，请检查网络后重试'
  } finally {
    listLoading.value = false
  }
}

const loadMorePosts = () => fetchPosts({ reset: false })
const retryPosts = () => fetchPosts({ reset: true })

onMounted(async () => {
  loadLocalPosts()
  refreshPreference()
  unreadCount.value = getLocalUnreadCount()
  try {
    const res = await getDailyPoetry({ loading: false, showError: false })
    if (res) {
      daily.value = { icon: '📜', season: res.author || '', topic: '每日推荐', quote: res.content || '', author: res.author || '', title: res.title || '', interpretation: res.interpretation || '' }
    }
  } catch (e) {}
  await fetchPosts({ reset: true })
  refreshTimer = setInterval(() => fetchPosts({ reset: true, silent: true }), 15000)
})

onUnmounted(() => {
  if (refreshTimer) clearInterval(refreshTimer)
})
</script>

<style lang="scss" scoped>
.social-page{min-height:100vh;background: #F5F0E8;padding:28rpx 28rpx 190rpx;box-sizing:border-box;color:#4A3B32}.hero-card,.daily-card,.card,.post-card{border-radius:36rpx;box-shadow:0 20rpx 52rpx rgba(74,59,50,.06)}.hero-card{padding:38rpx;background: #68798A;color: #F5EDE0}.eyebrow,.hero-desc,.daily-label,.daily-author,.daily-desc,.section-sub,.recommend-meta,.post-time,.post-text{display:block;font-size:24rpx;line-height:1.55}.eyebrow,.hero-desc{color:rgba(255,255,255,.78)}.hero-title,.section-title,.daily-quote,.post-title,.user-name,.recommend-title{display:block;font-weight:900}.hero-title{margin-top:10rpx;color: #F5EDE0;font-size:52rpx}.hero-desc{margin-top:14rpx}.daily-card{display:flex;gap:20rpx;margin-top:24rpx;padding:28rpx;background:rgba(255,255,255,.94)}.daily-visual{width:150rpx;border-radius:28rpx;background: #68798A;display:flex;flex-direction:column;align-items:center;justify-content:center}.daily-visual text:first-child{font-size:54rpx}.daily-visual text:last-child{margin-top:6rpx;color:#5F755F;font-size:24rpx;font-weight:900}.daily-copy{flex:1}.daily-label{color: #68798A;font-weight:800}.daily-quote{margin-top:8rpx;color:#3F4E5D;font-size:32rpx;line-height:1.5}.daily-author,.daily-desc{margin-top:8rpx;color:#7A6E64}.action-row,.section-head,.post-head,.interact-row{display:flex;align-items:center;justify-content:space-between}.action-row{gap:14rpx;margin-top:22rpx}.search-box{flex:1;height:82rpx;padding:0 22rpx;border-radius:999rpx;background:#fff;display:flex;align-items:center;box-shadow:0 12rpx 28rpx rgba(74,59,50,.05)}.search-box input{flex:1;margin-left:10rpx;font-size:26rpx}.notice-btn{height:82rpx;padding:0 22rpx;border-radius:999rpx;background:#3F4E5D;color: #F5EDE0;line-height:82rpx;font-weight:900}.category-tabs{display:flex;gap:12rpx;overflow-x:auto;margin-top:22rpx}.category-chip{flex-shrink:0;display:flex;gap:8rpx;align-items:center;padding:14rpx 18rpx;border-radius:999rpx;background:#fff;color: #68798A;font-size:24rpx;font-weight:800}.category-chip.active{background:#3F4E5D;color: #F5EDE0}.card{margin-top:24rpx;padding:28rpx;background:rgba(255,255,255,.94)}.section-title{color:#3F4E5D;font-size:32rpx}.section-sub{color:#7A6E64}.rank-badge{padding:10rpx 16rpx;border-radius:999rpx;background:#E8EDF1;color: #68798A;font-size:22rpx;font-weight:900}.recommend-item{padding:18rpx 0;border-top:2rpx solid #EDE8E0}.recommend-title{color:#3F4E5D;font-size:27rpx}.recommend-meta{margin-top:6rpx;color:#B8703A}.post-list{margin-top:24rpx}.post-card{margin-bottom:22rpx;padding:28rpx;background:rgba(255,255,255,.95)}.avatar{width:78rpx;height:78rpx;margin-right:16rpx;border-radius:50%;background: #68798A;color: #F5EDE0;text-align:center;line-height:78rpx;font-weight:900}.post-user{flex:1}.user-name{color:#3F4E5D;font-size:29rpx}.post-time{color:#7A6E64}.audit-tag{padding:8rpx 14rpx;border-radius:999rpx;font-size:21rpx;font-weight:900}.audit-tag.passed{background:#E7EFE5;color:#6B8F71}.audit-tag.reviewing{background:#fef3c7;color:#b45309}.media-preview{height:240rpx;margin-top:20rpx;border-radius:28rpx;display:flex;flex-direction:column;align-items:center;justify-content:center;background:#68798A}.media-preview text:first-child{font-size:60rpx}.media-preview text:last-child{margin-top:8rpx;color:#68798A;font-weight:900}.post-title{margin-top:18rpx;color:#3F4E5D;font-size:32rpx}.post-text{margin-top:10rpx;color:#7A6E64}.tag-row{display:flex;flex-wrap:wrap;gap:10rpx;margin-top:16rpx}.tag-row text{padding:8rpx 14rpx;border-radius:999rpx;background:#E8EDF1;color: #68798A;font-size:22rpx}.interact-row{margin-top:18rpx;color:#7A6E64;font-size:24rpx}.publish-button{position:fixed;right:42rpx;bottom:188rpx;z-index:80;width:108rpx;height:108rpx;border-radius:50%;background: #68798A;color: #F5EDE0;text-align:center;line-height:100rpx;font-size:62rpx;box-shadow:0 16rpx 36rpx rgba(131,24,67,.28)}
.list-footer{margin:12rpx 0 4rpx;text-align:center;color:#7A6E64;font-size:24rpx;line-height:64rpx}.list-footer.error{color:#C84A31;font-weight:800}
.attachment-strip{display:flex;align-items:center;gap:10rpx;margin:14rpx 0 4rpx}.attachment-mini{width:112rpx;height:88rpx;border-radius:18rpx;background:#EDE8E0;overflow:hidden;display:flex;align-items:center;justify-content:center;color:#7A6E64;font-size:34rpx;font-weight:900}.attachment-mini image{width:100%;height:100%}.attachment-more{color:#7A6E64;font-size:24rpx;font-weight:900}
.smart-card{background:#fff}.smart-item{display:flex;align-items:center;gap:18rpx;margin-top:14rpx;padding:18rpx;border-radius:24rpx;background:#F8F5EF}.smart-cover{flex-shrink:0;width:96rpx;height:96rpx;border-radius:22rpx;background:linear-gradient(135deg,#E8EDF1,#EDE8E0);display:flex;align-items:center;justify-content:center;font-size:42rpx}.smart-copy{flex:1;min-width:0}.smart-tags{display:flex;gap:8rpx;margin-top:8rpx;overflow:hidden}.smart-tags text{flex-shrink:0;color:#68798A;font-size:22rpx;font-weight:800}.smart-action{flex-shrink:0;padding:10rpx 16rpx;border-radius:999rpx;background:#3F4E5D;color:#F5EDE0;font-size:22rpx;font-weight:900}
.interact-row{gap:12rpx;justify-content:flex-start}.interact-btn{min-width:96rpx;height:58rpx;padding:0 16rpx;border-radius:999rpx;background:#F3EFE8;color:#7A6E64;display:flex;align-items:center;justify-content:center;gap:8rpx;font-size:24rpx;font-weight:900}.interact-btn text:first-child{font-size:30rpx;line-height:1}.interact-btn.active{background:#FEE2DC;color:#C84A31}.interact-btn.reward{margin-left:auto;background:#E8EDF1;color:#68798A}
</style>

