<template>
  <scroll-view scroll-y class="page">
    <view class="head">
      <text>我的帖子</text>
      <text>在互动区发布的内容（感悟分享、诗词小故事、书法插画、朗诵音频），可查看互动数据。</text>
      <view class="head-grid">
        <view v-for="item in postStats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="search-card">
      <input v-model="keyword" placeholder="搜索标题、内容或标签" />
      <text @click="keyword = ''">清空</text>
    </view>

    <view class="tabs">
      <view v-for="t in tabs" :key="t.key" :class="{ active: activeTab === t.key }" @click="activeTab = t.key">{{ t.label }}</view>
    </view>

    <view v-for="item in filteredPosts" :key="item.id" class="post-card">
      <view class="post-head">
        <view class="post-type" :class="item.typeClass">{{ item.typeName }}</view>
        <text class="post-time">{{ item.time }}</text>
      </view>
      <text class="post-title">{{ item.title }}</text>
      <text class="post-content">{{ item.content }}</text>
      <view v-if="item.tags && item.tags.length" class="tag-row">
        <text v-for="tag in item.tags" :key="tag">#{{ tag }}</text>
      </view>
      <view class="post-stats">
        <text>👍 {{ item.likes }}</text>
        <text>💬 {{ item.comments }}</text>
        <text>🔄 {{ item.shares }}</text>
        <text :class="{ passed: item.auditStatus === 'approved', reviewing: item.auditStatus === 'pending', blocked: item.auditStatus === 'blocked' }">{{ item.auditLabel }}</text>
      </view>
      <view v-if="item.auditStatus === 'blocked'" class="audit-tip">未通过原因：{{ item.auditReason || '内容需补充来源或调整表达后重新提交。' }}</view>
      <view v-if="activeTab === 'published'" class="post-actions">
        <text @click="viewPost(item)">查看详情</text>
        <text @click="copyPostLink(item)">复制链接</text>
        <text @click="deletePost(item)">删除</text>
      </view>
      <view v-else-if="activeTab === 'audit'" class="post-actions">
        <text @click="viewPost(item)">预览</text>
        <text v-if="item.auditStatus === 'blocked'" @click="resubmitPost(item)">重新提交</text>
      </view>
    </view>

    <view v-if="loading" class="empty">
      <text>⏳</text>
      <text>加载中...</text>
    </view>
    <view v-else-if="errorMsg" class="empty" @click="loadPosts">
      <text>⚠️</text>
      <text>{{ errorMsg }}</text>
      <text>点击重试</text>
    </view>
    <view v-else-if="!filteredPosts.length" class="empty">
      <text>📭</text>
      <text>暂无帖子</text>
      <text @click="goSocial">去互动区发布</text>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getMyPosts } from '../../services/profile'

const activeTab = ref('published')
const keyword = ref('')
const posts = ref([])
const interactedPosts = ref([])
const loading = ref(true)
const errorMsg = ref('')

const tabs = [
  { key: 'published', label: '已发布' },
  { key: 'audit', label: '审核中' },
  { key: 'interacted', label: '我评论过的' }
]

const formatPost = (apiPost) => ({
  id: apiPost.id || apiPost.postId,
  type: apiPost.type || 'feeling',
  typeName: apiPost.typeName || '帖子',
  typeClass: apiPost.type || 'feeling',
  title: apiPost.title || '',
  content: apiPost.content || '',
  tags: apiPost.tags || [],
  likes: apiPost.likes || apiPost.likeCount || 0,
  comments: apiPost.comments || apiPost.commentCount || 0,
  shares: apiPost.shares || apiPost.shareCount || 0,
  auditStatus: apiPost.auditStatus || apiPost.status || 'approved',
  auditLabel: apiPost.auditStatus === 'pending' ? '审核中' : apiPost.auditStatus === 'blocked' ? '未通过' : '已通过',
  time: apiPost.time || apiPost.createdAt || ''
})

const loadPosts = async () => {
  loading.value = true
  errorMsg.value = ''
  try {
    const data = await getMyPosts(1, 50)
    const list = Array.isArray(data) ? data : (data?.records || data?.list || [])
    posts.value = list.map(formatPost)
  } catch (e) {
    errorMsg.value = '加载失败，下拉重试'
  } finally {
    loading.value = false
  }
}

const filteredPosts = computed(() => {
  const source = activeTab.value === 'published'
    ? posts.value
    : activeTab.value === 'audit'
      ? posts.value.filter(p => p.auditStatus !== 'approved')
      : interactedPosts.value
  const word = keyword.value.trim()
  if (!word) return source
  return source.filter(item => `${item.title}${item.content}${(item.tags || []).join('')}`.includes(word))
})

const postStats = computed(() => [
  { label: '已发布', value: posts.value.filter(item => item.auditStatus === 'approved').length },
  { label: '审核中', value: posts.value.filter(item => item.auditStatus === 'pending').length },
  { label: '总互动', value: posts.value.reduce((sum, item) => sum + item.likes + item.comments + item.shares, 0) },
  { label: '未通过', value: posts.value.filter(item => item.auditStatus === 'blocked').length }
])

const viewPost = (item) => {
  uni.navigateTo({ url: `/pages/social/detail?id=${item.id}` })
}

const copyPostLink = (item) => {
  uni.setClipboardData({ data: `/pages/social/detail?id=${item.id}`, success: () => uni.showToast({ title: '帖子链接已复制', icon: 'none' }) })
}

const goSocial = () => {
  uni.switchTab({ url: '/pages/social/index' })
}

onShow(() => {
  loadPosts()
})
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #F5F0E8; padding: 24rpx; box-sizing: border-box; }

.head, .search-card, .post-card, .empty {
  background: #fff; border: 1rpx solid #E0D8CD; border-radius: 28rpx;
  padding: 26rpx; margin-bottom: 18rpx; box-shadow: 0 10rpx 26rpx rgba(74,59,50,.06);
}

.head text,.head-grid text { display: block; }
.head text:first-child { font-size: 38rpx; font-weight: 900; }
.head text:last-child { margin-top: 8rpx; color: #7A6E64; font-size: 24rpx; line-height: 1.5; }
.head-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12rpx; margin-top: 22rpx; }
.head-grid view { padding: 16rpx 6rpx; border-radius: 20rpx; background: #F5F0E8; text-align: center; }
.head-grid text:first-child { font-size: 29rpx; color: #3d2817; font-weight: 900; }
.head-grid text:last-child { margin-top: 6rpx; color: #7A6E64; font-size: 20rpx; }
.search-card { display: flex; align-items: center; gap: 16rpx; padding: 18rpx 24rpx; }
.search-card input { flex: 1; height: 58rpx; font-size: 26rpx; }
.search-card text { color: #8e3f2b; font-size: 24rpx; font-weight: 900; }

.tabs { display: flex; gap: 12rpx; margin-bottom: 18rpx; }
.tabs view { padding: 14rpx 20rpx; border-radius: 999rpx; background: #fff; color: #7A6E64; font-size: 24rpx; }
.tabs .active { background: #68798A; color: #F5EDE0; }

.post-head { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14rpx; }
.post-type { padding: 6rpx 14rpx; border-radius: 999rpx; font-size: 22rpx; font-weight: 800; }
.post-type.feeling { background: #e8edf1; color: #3f4e5d; }
.post-type.story { background: #EDE8E0; color: #4A3B32; }
.post-type.art { background: #e9edf3; color: #4A3B32; }
.post-type.audio { background: #e7eee5; color: #4A3B32; }
.post-time { color: #A09387; font-size: 22rpx; }

.post-title { display: block; font-size: 31rpx; font-weight: 900; margin-bottom: 10rpx; }
.post-content { display: block; font-size: 26rpx; color: #7A6E64; line-height: 1.6; margin-bottom: 14rpx; overflow: hidden; text-overflow: ellipsis; display: -webkit-box; -webkit-line-clamp: 3; -webkit-box-orient: vertical; }

.tag-row { display: flex; flex-wrap: wrap; gap: 8rpx; margin-bottom: 16rpx; }
.tag-row text { padding: 6rpx 12rpx; border-radius: 999rpx; background: #EDE8E0; color: #7A6E64; font-size: 20rpx; }

.post-stats { display: flex; gap: 24rpx; }
.post-stats text { color: #7A6E64; font-size: 23rpx; }
.post-stats .passed { color: #5f755f; }
.post-stats .reviewing { color: #a8782a; }
.post-stats .blocked { color: #9a5a4f; }
.audit-tip { margin-top: 16rpx; padding: 16rpx; border-radius: 20rpx; background: #f2dfd2; color: #8e3f2b; font-size: 23rpx; line-height: 1.45; }

.post-actions { display: flex; gap: 20rpx; margin-top: 18rpx; padding-top: 18rpx; border-top: 1rpx solid #E0D8CD; }
.post-actions text { color: #68798A; font-size: 24rpx; }

.empty { text-align: center; padding: 60rpx 26rpx; }
.empty text { display: block; }
.empty text:first-child { font-size: 64rpx; margin-bottom: 14rpx; }
.empty text:nth-child(2) { color: #7A6E64; font-size: 28rpx; }
.empty text:last-child { margin-top: 20rpx; height: 72rpx; border-radius: 999rpx; background: #68798A; color: #F5EDE0; line-height: 72rpx; width: 280rpx; margin-left: auto; margin-right: auto; font-size: 26rpx; }
</style>
