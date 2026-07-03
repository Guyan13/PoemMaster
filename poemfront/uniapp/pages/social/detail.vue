<template>
  <view class="detail-page">
    <scroll-view scroll-y class="detail-scroll">
      <view class="author-card">
        <view class="avatar">{{ post.avatar }}</view>
        <view class="author-info">
          <text>{{ post.nickname }}</text>
          <text>{{ post.time }} · {{ post.categoryName }} · {{ post.visibilityText }}</text>
        </view>
        <view class="follow-btn" :class="{ followed: post.followed }" @click="toggleFollow">
          {{ post.followed ? '已关注' : '+ 关注' }}
        </view>
      </view>

      <view class="content-card">
        <view class="audit-row">
          <text :class="post.audit.status">{{ post.audit.label }}</text>
          <text>{{ post.syncStatus || '本地已保存' }}</text>
        </view>
        <text class="title">{{ post.title }}</text>
        <text class="content">{{ post.content }}</text>
        <view class="art-box" :class="post.category"><text>{{ post.icon }}</text><text>{{ post.categoryName }}</text></view>
        <view v-if="post.mediaList && post.mediaList.length" class="media-list">
          <view v-for="item in post.mediaList" :key="item.id || item.name" class="media-item">
            <image v-if="item.preview" class="media-thumb" :src="item.preview" mode="aspectFill" @click="previewMedia(item)" />
            <view v-else class="media-icon" @click="previewMedia(item)">{{ item.icon || '附' }}</view>
            <view class="media-copy" @click="previewMedia(item)">
              <text>{{ item.type }}：{{ item.name }}</text>
              <text class="media-meta">{{ item.desc || '点击预览' }}</text>
            </view>
          </view>
        </view>
        <view class="tag-row"><text v-for="tag in post.tags" :key="tag">#{{ tag }}</text></view>
        <view class="quality-box">
          <text>内容质量 {{ post.qualityScore }}</text>
          <text>互动 {{ post.likes + comments.length }}</text>
          <text>预计奖励 +{{ reward }}积分</text>
        </view>
      </view>

      <view class="action-bar">
        <view class="action-item" :class="{ active: post.liked }" @click="toggleLike">
          <text class="action-icon">{{ post.liked ? '♥' : '♡' }}</text>
          <text>{{ post.likes }}</text>
        </view>
        <view class="action-item" @click="focusComment">
          <text class="action-icon">💬</text>
          <text>{{ comments.length }}</text>
        </view>
        <view class="action-item" @click="sharePostItem">
          <text class="action-icon">↗</text>
          <text>{{ post.shares }}</text>
        </view>
      </view>

      <view class="comment-card">
        <view class="section-head">
          <text class="section-title">诗词解读与点评</text>
          <text class="section-sub">{{ comments.length }} 条</text>
        </view>
        <view v-if="comments.length === 0" class="empty-comment">暂无点评，写下第一条诗词解读。</view>
        <view v-for="item in comments" :key="item.id" class="comment-item">
          <view class="comment-avatar">{{ item.avatar }}</view>
          <view class="comment-body">
            <text class="comment-name">{{ item.nickname }}</text>
            <text class="comment-text">{{ item.content }}</text>
            <view class="comment-foot"><text>{{ item.time }}</text><text @click="likeCommentItem(item)">{{ item.liked ? '已赞' : '赞' }} {{ item.likes }}</text></view>
          </view>
        </view>
      </view>
    </scroll-view>

    <view class="input-bar">
      <input v-model="newComment" :focus="commentFocused" placeholder="评论诗词解读，可@好友" @blur="commentFocused = false" />
      <view @click="submitComment">发送</view>
    </view>
  </view>
</template>

<script setup>
import { computed, onUnmounted, ref } from 'vue'
import { onLoad } from '@dcloudio/uni-app'
import { createComment, getComments, getPostDetail, likeComment as likeCommentApi, likePost as likePostApi, sharePost as sharePostApi } from '../../services/social'
import { recordSocialPreference } from '../../utils/social-preference'

const postId = ref('post-1')
const newComment = ref('')
const commentFocused = ref(false)
const comments = ref([])
let audioPlayer = null
const post = ref({
  id: 'post-1',
  avatar: '',
  nickname: '',
  time: '',
  category: '感悟分享',
  categoryName: '感悟分享',
  visibilityText: '公开',
  icon: '💭',
  title: '',
  content: '',
  tags: [],
  likes: 0,
  shares: 0,
  comments: 0,
  liked: false,
  followed: false,
  qualityScore: 0,
  audit: { status: 'passed', label: '已通过' }
})

const reward = computed(() => Math.min(200, Math.floor(Number(post.value.likes || 0) / 10)))

const normalizeMediaList = (value) => {
  let source = value
  if (!source) return []
  try {
    source = typeof source === 'string' ? JSON.parse(source) : source
  } catch (e) {
    source = String(value).split(',').map(item => item.trim()).filter(Boolean)
  }
  return Array.isArray(source) ? source.map((item, index) => typeof item === 'string' ? { id: `media-${index}`, kind: 'image', type: '图片', icon: '📷', name: `附件${index + 1}`, url: item, preview: item, desc: '点击预览' } : { id: item.id || `media-${index}`, ...item }) : []
}

const normalizePost = (item = {}) => {
  const status = item.audit?.status || item.status || 'passed'
  return {
    ...post.value,
    ...item,
    id: String(item.id || postId.value),
    avatar: item.avatar || (item.nickname || '诗友').slice(0, 1),
    nickname: item.nickname || '诗友',
    time: item.time || formatTime(item.createdAt),
    categoryName: item.categoryName || item.category || '感悟分享',
    visibilityText: item.visibilityText || (item.visibility === 'friends' ? '仅好友' : '公开'),
    tags: Array.isArray(item.tags) ? item.tags : [],
    likes: Number(item.likes ?? item.likeCount ?? 0),
    shares: Number(item.shares ?? item.shareCount ?? 0),
    comments: Number(item.comments ?? item.commentCount ?? 0),
    qualityScore: Number(item.qualityScore || 90),
    mediaList: normalizeMediaList(item.mediaList || item.mediaUrls),
    audit: { status, label: item.audit?.label || (status === 'blocked' ? '待复核' : status === 'pending' ? '审核中' : '已通过') }
  }
}

const playAudio = (item) => {
  if (!item.url) return uni.showToast({ title: '音频地址不可用', icon: 'none' })
  if (!audioPlayer) audioPlayer = uni.createInnerAudioContext()
  audioPlayer.stop()
  audioPlayer.src = item.url
  audioPlayer.play()
  uni.showToast({ title: '开始试听', icon: 'none' })
}

const previewMedia = (item) => {
  if (item.kind === 'audio') {
    playAudio(item)
    return
  }
  if (item.preview || item.url) uni.previewImage({ urls: [item.preview || item.url] })
}

const formatTime = (value) => {
  if (!value) return '刚刚'
  const diff = Date.now() - new Date(value).getTime()
  if (Number.isNaN(diff) || diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时`
  return `${Math.floor(diff / 86400000)}天`
}

const getLocalPosts = () => {
  const saved = uni.getStorageSync('socialLocalPosts')
  return Array.isArray(saved) ? saved : []
}

const saveLocalPost = () => {
  const list = getLocalPosts()
  const current = { ...post.value, local: post.value.local || String(post.value.id).startsWith('local-post-') }
  if (!current.local) return
  uni.setStorageSync('socialLocalPosts', [current, ...list.filter(item => String(item.id) !== String(current.id))].slice(0, 50))
}

const appendNotice = (notice) => {
  const saved = uni.getStorageSync('socialLocalNotices')
  const list = Array.isArray(saved) ? saved : []
  uni.setStorageSync('socialLocalNotices', [{ id: `local-${Date.now()}`, read: false, createdAt: Date.now(), ...notice }, ...list].slice(0, 40))
}

const loadPost = async () => {
  const local = getLocalPosts().find(item => String(item.id) === String(postId.value))
  if (local) post.value = normalizePost(local)
  try {
    const data = await getPostDetail(postId.value)
    if (data) post.value = normalizePost(data.post || data)
  } catch (e) {}
  const followed = uni.getStorageSync('socialFollowedUsers')
  post.value.followed = Array.isArray(followed) && followed.includes(post.value.nickname)
  const liked = uni.getStorageSync('socialLikedPostIds')
  post.value.liked = Array.isArray(liked) && liked.includes(post.value.id) || post.value.liked
  recordSocialPreference('view', { post: post.value })
}

const loadComments = async () => {
  const map = uni.getStorageSync('socialCommentsMap') || {}
  comments.value = Array.isArray(map[postId.value]) ? map[postId.value] : []
  try {
    const data = await getComments(postId.value, 1, 30)
    const list = Array.isArray(data) ? data : data?.list
    if (Array.isArray(list) && list.length) {
      comments.value = list.map(item => ({ id: item.id, avatar: item.avatar || '诗', nickname: item.nickname || '诗友', content: item.content, time: formatTime(item.createdAt), likes: Number(item.likes ?? item.likeCount ?? 0), liked: !!item.liked }))
    }
  } catch (e) {}
}

const saveComments = () => {
  const map = uni.getStorageSync('socialCommentsMap') || {}
  map[postId.value] = comments.value
  uni.setStorageSync('socialCommentsMap', map)
}

const toggleFollow = () => {
  post.value.followed = !post.value.followed
  const saved = uni.getStorageSync('socialFollowedUsers')
  const list = Array.isArray(saved) ? saved : []
  const next = post.value.followed ? Array.from(new Set([post.value.nickname, ...list])) : list.filter(item => item !== post.value.nickname)
  uni.setStorageSync('socialFollowedUsers', next)
  if (post.value.followed) recordSocialPreference('follow', { post: post.value })
  uni.showToast({ title: post.value.followed ? '已关注' : '已取消关注', icon: 'none' })
}

const toggleLike = async () => {
  post.value.liked = !post.value.liked
  post.value.likes += post.value.liked ? 1 : -1
  const saved = uni.getStorageSync('socialLikedPostIds')
  const list = Array.isArray(saved) ? saved : []
  const next = post.value.liked ? Array.from(new Set([post.value.id, ...list])) : list.filter(item => item !== post.value.id)
  uni.setStorageSync('socialLikedPostIds', next)
  if (post.value.liked) recordSocialPreference('like', { post: post.value })
  saveLocalPost()
  try { await likePostApi(postId.value) } catch (e) {}
}

const sharePostItem = async () => {
  post.value.shares += 1
  saveLocalPost()
  recordSocialPreference('share', { post: post.value })
  appendNotice({ type: 'reward', icon: '奖', title: '转发互动已记录', content: `《${post.value.title}》完成一次转发，预计奖励 +${reward.value} 积分。`, reward: reward.value, relatedTitle: post.value.title, targetUrl: `/pages/social/detail?id=${post.value.id}` })
  try { await sharePostApi(postId.value) } catch (e) {}
  uni.showToast({ title: '转发成功', icon: 'none' })
}

const likeCommentItem = async (item) => {
  item.liked = !item.liked
  item.likes += item.liked ? 1 : -1
  saveComments()
  try { await likeCommentApi(item.id) } catch (e) {}
}

const focusComment = () => {
  commentFocused.value = true
}

const submitComment = async () => {
  const content = newComment.value.trim()
  if (!content) return
  const comment = { id: `local-comment-${Date.now()}`, avatar: '我', nickname: '我', content, time: '刚刚', likes: 0, liked: false }
  comments.value.push(comment)
  post.value.comments = comments.value.length
  newComment.value = ''
  saveComments()
  saveLocalPost()
  recordSocialPreference('comment', { post: post.value })
  appendNotice({ type: 'comment', icon: '评', title: '新的点评已发布', content: `你评论了《${post.value.title}》：${content}`, relatedTitle: post.value.title, targetUrl: `/pages/social/detail?id=${post.value.id}` })
  try { await createComment(postId.value, content) } catch (e) {}
  uni.showToast({ title: '评论成功', icon: 'success' })
}

onLoad((query = {}) => {
  postId.value = String(query.id || 'post-1')
  loadPost()
  loadComments()
})

onUnmounted(() => {
  audioPlayer?.destroy?.()
})
</script>

<style lang="scss" scoped>
.detail-page { min-height: 100vh; background: #f5f0e8; color: #4a3b32; }
.detail-scroll { height: 100vh; box-sizing: border-box; padding: 24rpx 24rpx 150rpx; }
.author-card,.content-card,.comment-card,.action-bar { margin-bottom: 18rpx; padding: 26rpx; border-radius: 30rpx; background: rgba(255,255,255,.94); box-shadow: 0 10rpx 26rpx rgba(74,59,50,.06); }
.author-card,.action-bar,.comment-item,.comment-foot,.audit-row,.section-head { display: flex; align-items: center; }
.author-card,.action-bar,.audit-row,.section-head { justify-content: space-between; }
.avatar,.comment-avatar { border-radius: 50%; background: #68798a; color: #f5ede0; text-align: center; font-weight: 900; }
.avatar { width: 82rpx; height: 82rpx; line-height: 82rpx; }
.author-info { flex: 1; margin-left: 16rpx; }
.author-info text,.title,.content,.tag-row text,.quality-box text,.section-title,.section-sub,.comment-name,.comment-text,.media-list text,.audit-row text { display: block; }
.author-info text:first-child { color: #3f4e5d; font-size: 30rpx; font-weight: 900; }
.author-info text:last-child { margin-top: 6rpx; color: #7a6e64; font-size: 23rpx; }
.follow-btn { padding: 12rpx 20rpx; border-radius: 999rpx; background: #3f4e5d; color: #f5ede0; font-size: 24rpx; font-weight: 900; }
.follow-btn.followed { background: #e0d8cd; color: #7a6e64; }
.audit-row { margin-bottom: 18rpx; }
.audit-row text { padding: 8rpx 14rpx; border-radius: 999rpx; background: #ede8e0; color: #7a6e64; font-size: 21rpx; font-weight: 900; }
.audit-row .passed { background: #e7efe5; color: #5f755f; }
.audit-row .blocked { background: #fee2e2; color: #a64b42; }
.title { color: #3f4e5d; font-size: 36rpx; font-weight: 900; }
.content { margin-top: 14rpx; color: #7a6e64; font-size: 28rpx; line-height: 1.75; }
.art-box { height: 260rpx; margin-top: 20rpx; border-radius: 28rpx; background: #68798a; display: flex; flex-direction: column; align-items: center; justify-content: center; }
.art-box text:first-child { font-size: 64rpx; }
.art-box text:last-child { margin-top: 8rpx; color: #f5ede0; font-weight: 900; }
.media-list { margin-top: 18rpx; padding: 18rpx; border-radius: 22rpx; background: #ede8e0; }
.media-list text { color: #7a6e64; font-size: 24rpx; margin-top: 6rpx; }
.media-item { display: flex; align-items: center; gap: 14rpx; margin-top: 12rpx; padding: 12rpx; border-radius: 18rpx; background: #fbf7ef; }
.media-item:first-child { margin-top: 0; }
.media-thumb,.media-icon { flex-shrink: 0; width: 112rpx; height: 92rpx; border-radius: 16rpx; background: #e0d8cd; }
.media-icon { display: flex; align-items: center; justify-content: center; color: #7a6e64; font-size: 38rpx; }
.media-copy { flex: 1; min-width: 0; }
.media-copy text:first-child { color: #4a3b32; font-weight: 900; }
.media-copy .media-meta { color: #a09387; font-size: 22rpx; }
.tag-row { display: flex; flex-wrap: wrap; gap: 10rpx; margin-top: 18rpx; }
.tag-row text { padding: 8rpx 14rpx; border-radius: 999rpx; background: #e8edf1; color: #68798a; font-size: 22rpx; }
.quality-box { display: grid; grid-template-columns: repeat(3,1fr); gap: 12rpx; margin-top: 18rpx; }
.quality-box text { padding: 14rpx 6rpx; border-radius: 18rpx; background: #ede8e0; text-align: center; color: #7a6e64; font-size: 21rpx; }
.action-bar { gap: 18rpx; }
.action-item { flex: 1; height: 72rpx; border-radius: 999rpx; background: #ede8e0; color: #7a6e64; display: flex; align-items: center; justify-content: center; gap: 10rpx; font-size: 28rpx; font-weight: 900; }
.action-item.active { background: #fee2dc; color: #c84a31; }
.action-icon { font-size: 34rpx; line-height: 1; }
.section-title { color: #3f4e5d; font-size: 31rpx; font-weight: 900; }
.section-sub { color: #a09387; font-size: 23rpx; }
.empty-comment { margin-top: 22rpx; padding: 24rpx; border-radius: 22rpx; background: #ede8e0; color: #7a6e64; font-size: 24rpx; text-align: center; }
.comment-item { align-items: flex-start; margin-top: 24rpx; }
.comment-avatar { flex-shrink: 0; width: 58rpx; height: 58rpx; line-height: 58rpx; }
.comment-body { flex: 1; margin-left: 14rpx; }
.comment-name { color: #3f4e5d; font-size: 25rpx; font-weight: 900; }
.comment-text { margin-top: 6rpx; color: #6c6258; font-size: 25rpx; line-height: 1.6; }
.comment-foot { justify-content: space-between; margin-top: 8rpx; color: #a09387; font-size: 22rpx; }
.input-bar { position: fixed; left: 24rpx; right: 24rpx; bottom: 24rpx; display: flex; gap: 12rpx; padding: 14rpx; border-radius: 28rpx; background: rgba(255,255,255,.96); box-shadow: 0 -8rpx 28rpx rgba(74,59,50,.12); }
.input-bar input { flex: 1; height: 76rpx; padding: 0 22rpx; border-radius: 999rpx; background: #ede8e0; font-size: 26rpx; }
.input-bar view { width: 118rpx; height: 76rpx; border-radius: 999rpx; background: #3f4e5d; color: #f5ede0; text-align: center; line-height: 76rpx; font-weight: 900; }
</style>
