<template>
  <view class="detail-page">
    <scroll-view scroll-y class="page">
      <view class="hero card">
        <view class="hero-head">
          <view>
            <text class="title">{{ poem.title }}</text>
            <text class="meta">{{ poem.dynasty }} · {{ poem.author }}</text>
          </view>
          <text class="level-badge">{{ poem.levelTag }}</text>
        </view>
        <text class="content">{{ poem.content }}</text>
        <view class="action-grid">
          <view v-for="item in actionStats" :key="item.label">
            <text>{{ item.value }}</text>
            <text>{{ item.label }}</text>
          </view>
        </view>
      </view>

      <view class="card">
        <text class="section-title">诗意解读</text>
        <text class="paragraph">{{ poem.translation }}</text>
      </view>

      <view class="card">
        <text class="section-title">学习提示</text>
        <view v-for="tip in poem.tips" :key="tip" class="tip-row">
          <text class="dot"></text>
          <text class="tip-text">{{ tip }}</text>
        </view>
      </view>

      <view class="card">
        <text class="section-title">适用场景</text>
        <view class="tag-row">
          <text v-for="tag in poem.tags" :key="tag" class="tag">{{ tag }}</text>
        </view>
      </view>

      <view class="card review-card">
        <text class="section-title">学习闭环</text>
        <view v-for="item in studyActions" :key="item.title" class="study-row" @click="item.action">
          <text>{{ item.icon }}</text>
          <view>
            <text>{{ item.title }}</text>
            <text>{{ item.desc }}</text>
          </view>
        </view>
      </view>
    </scroll-view>

    <view class="bottom-bar">
      <view class="ghost-btn" :class="{ active: liked }" @click="toggleLike">{{ liked ? '已点赞' : '点赞' }}</view>
      <view class="ghost-btn" :class="{ active: collected }" @click="toggleCollect">{{ collected ? '已收藏' : '收藏' }}</view>
      <view class="primary-btn" @click="addToReview">加入复习</view>
    </view>
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { cancelCollectPoetry, collectPoetry, getPoetryDetail, likePoetry, unlikePoetry } from '../../services/poetry'
import { getUserArrayStorage, setUserStorage } from '../../utils/user-storage'

const poemId = ref(101)
const liked = ref(false)
const collected = ref(false)
const poem = ref({})

const actionStats = computed(() => [
  { label: '阅读', value: poem.value.reads || 0 },
  { label: '收藏', value: poem.value.favorites || 0 },
  { label: '标签', value: poem.value.tags?.length || 0 }
])

const studyActions = computed(() => [
  { icon: '背', title: '加入每日复习', desc: '生成背诵卡片，按遗忘曲线复习。', action: addToReview },
  { icon: '搜', title: '搜索同主题诗词', desc: `继续查找“${poem.value.tags?.[0] || poem.value.author}”相关内容。`, action: goSearch },
  { icon: '写', title: '发布学习感悟', desc: '把这首诗的理解分享到互动社区。', action: goPost }
])

const normalizePoem = (item = {}) => ({
  id: item.id || item.poetryId || poemId.value,
  title: item.title || item.name || '未命名诗词',
  dynasty: item.dynasty || '古代',
  author: item.author || '佚名',
  content: item.content || item.excerpt || '',
  translation: item.translation || item.interpretation || '暂无详细解读，建议先朗读原文并记录自己的理解。',
  tips: Array.isArray(item.tips) ? item.tips : ['先熟读原文，再提取意象', '将名句加入飞花令素材库', '完成一次默写检验掌握程度'],
  tags: Array.isArray(item.tags) ? item.tags : [],
  reads: item.reads || item.readCount || 0,
  favorites: Number(item.favorites || item.favoriteCount || 0),
  levelTag: item.levelTag || item.type || item.category || '诗词'
})

const loadLocalState = () => {
  const likedIds = uni.getStorageSync('poetryLikedIds')
  const collectedIds = uni.getStorageSync('poetryCollectedIds')
  liked.value = Array.isArray(likedIds) && likedIds.includes(poemId.value)
  collected.value = Array.isArray(collectedIds) && collectedIds.includes(poemId.value)
}

const saveIdState = (key, enabled) => {
  const saved = uni.getStorageSync(key)
  const list = Array.isArray(saved) ? saved : []
  const next = enabled ? Array.from(new Set([poemId.value, ...list])) : list.filter(id => id !== poemId.value)
  uni.setStorageSync(key, next)
}

const loadPoem = async () => {
  poem.value = normalizePoem({})
  try {
    const data = await getPoetryDetail(poemId.value)
    if (data) poem.value = normalizePoem(data.poem || data)
  } catch (e) {}
}

const toggleLike = async () => {
  liked.value = !liked.value
  saveIdState('poetryLikedIds', liked.value)
  try { liked.value ? await likePoetry(poemId.value) : await unlikePoetry(poemId.value) } catch (e) {}
  uni.showToast({ title: liked.value ? '已点赞' : '已取消点赞', icon: 'none' })
}

const toggleCollect = async () => {
  collected.value = !collected.value
  saveIdState('poetryCollectedIds', collected.value)
  if (collected.value) {
    const favorites = uni.getStorageSync('favoriteItems')
    const list = Array.isArray(favorites) ? favorites : []
    uni.setStorageSync('favoriteItems', [{ id: `poetry-${poemId.value}`, targetType: 'poetry', targetId: poemId.value, targetTitle: poem.value.title, author: poem.value.author, desc: poem.value.content, tags: poem.value.tags, createdAt: new Date().toISOString() }, ...list].slice(0, 80))
    try { await collectPoetry(poemId.value) } catch (e) {}
  } else {
    try { await cancelCollectPoetry(poemId.value) } catch (e) {}
  }
  uni.showToast({ title: collected.value ? '已收藏' : '已取消收藏', icon: 'none' })
}

const addToReview = () => {
  const list = getUserArrayStorage('reviewMyPoems')
  const exists = list.some(item => item.poemId === poemId.value)
  if (!exists) {
    list.unshift({ id: Date.now(), poemId: poemId.value, title: poem.value.title, author: poem.value.author, dynasty: poem.value.dynasty, content: poem.value.content, translation: poem.value.translation, appreciation: poem.value.tips.join('；'), status: 'learning', source: 'poetry-detail', reviewCount: 0, nextReview: null, interval: 0, importedAt: Date.now() })
    setUserStorage('reviewMyPoems', list.slice(0, 80))
  }
  uni.showToast({ title: exists ? '已在复习清单' : '已加入复习', icon: 'success' })
}

const goSearch = () => uni.navigateTo({ url: `/pages/poetry/search?keyword=${encodeURIComponent(poem.value.tags?.[0] || poem.value.author)}` })
const goPost = () => uni.navigateTo({ url: '/pages/social/post' })

onLoad((options = {}) => {
  poemId.value = Number(options.id || 101)
  loadLocalState()
  loadPoem()
})
</script>

<style lang="scss" scoped>
.detail-page { min-height: 100vh; background: #f5f0e8; }
.page { height: 100vh; box-sizing: border-box; padding: 24rpx 24rpx 150rpx; color: #3d2817; }
.card { background: #fff; border-radius: 26rpx; padding: 28rpx; box-shadow: 0 8rpx 24rpx rgba(67,37,13,.08); margin-bottom: 20rpx; }
.hero { background: linear-gradient(135deg,#fff8ea,#ffffff); }
.hero-head,.action-grid,.study-row,.bottom-bar { display: flex; align-items: center; justify-content: space-between; }
.title,.meta,.content,.section-title,.paragraph,.tip-text,.action-grid text,.study-row view text { display: block; }
.title { font-size: 42rpx; font-weight: 900; color: #3d2817; }
.meta { margin-top: 12rpx; font-size: 24rpx; color: #8e775d; }
.level-badge { flex-shrink: 0; padding: 10rpx 16rpx; border-radius: 999rpx; background: #efe1c3; color: #8a5b2d; font-size: 22rpx; font-weight: 900; }
.content { margin-top: 28rpx; font-size: 34rpx; line-height: 1.9; color: #4c3524; }
.action-grid { gap: 12rpx; margin-top: 26rpx; }
.action-grid view { flex: 1; padding: 18rpx 8rpx; border-radius: 20rpx; background: #f5f0e8; text-align: center; }
.action-grid text:first-child { color: #c84a31; font-size: 30rpx; font-weight: 900; }
.action-grid text:last-child { margin-top: 6rpx; color: #7a6e64; font-size: 21rpx; }
.section-title { font-size: 30rpx; font-weight: 900; color: #3d2817; }
.paragraph { margin-top: 16rpx; font-size: 27rpx; line-height: 1.8; color: #6b5641; }
.tip-row { display: flex; align-items: flex-start; gap: 14rpx; margin-top: 16rpx; }
.dot { width: 12rpx; height: 12rpx; margin-top: 12rpx; border-radius: 50%; background: #6b5b45; }
.tip-text { flex: 1; font-size: 26rpx; line-height: 1.7; color: #6b5641; }
.tag-row { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 16rpx; }
.tag { padding: 10rpx 18rpx; border-radius: 999rpx; background: #efe1c3; color: #6b5b45; font-size: 24rpx; }
.study-row { gap: 16rpx; padding: 18rpx 0; border-top: 1rpx solid #f0e6d5; }
.study-row:first-of-type { margin-top: 16rpx; }
.study-row > text { width: 54rpx; height: 54rpx; border-radius: 18rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 54rpx; font-size: 24rpx; font-weight: 900; }
.study-row view { flex: 1; }
.study-row view text:first-child { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.study-row view text:last-child { margin-top: 6rpx; color: #7a6e64; font-size: 23rpx; line-height: 1.45; }
.bottom-bar { position: fixed; left: 24rpx; right: 24rpx; bottom: 26rpx; gap: 12rpx; padding: 14rpx; border-radius: 30rpx; background: rgba(255,255,255,.96); box-shadow: 0 -8rpx 24rpx rgba(67,37,13,.12); }
.ghost-btn,.primary-btn { flex: 1; height: 78rpx; border-radius: 24rpx; text-align: center; line-height: 78rpx; font-size: 26rpx; font-weight: 900; }
.ghost-btn { background: #ede8e0; color: #4a3b32; }
.ghost-btn.active { background: #e7efe5; color: #5f755f; }
.primary-btn { background: #c84a31; color: #f5ede0; }
</style>
