<template>
  <scroll-view scroll-y class="page">
    <view class="hero-card">
      <text class="hero-kicker">诗友关系 · 私信互动</text>
      <text class="hero-title">关注与粉丝</text>
      <text class="hero-desc">管理我关注的人和关注我的人，支持关注/取关、私信交流和最近会话。</text>
      <view class="hero-grid">
        <view><text>{{ following.length }}</text><text>我关注的</text></view>
        <view><text>{{ followers.length }}</text><text>关注我的</text></view>
        <view><text>{{ mutualCount }}</text><text>互相关注</text></view>
        <view><text>{{ conversations.length }}</text><text>最近会话</text></view>
      </view>
    </view>

    <view class="tabs">
      <view :class="{ active: tab === 'following' }" @click="tab = 'following'">我关注的</view>
      <view :class="{ active: tab === 'followers' }" @click="tab = 'followers'">关注我的</view>
    </view>

    <view class="search-card">
      <input v-model="searchKeyword" placeholder="搜索昵称、等级或简介" />
      <text @click="searchKeyword = ''">清空</text>
    </view>

    <view v-for="user in currentList" :key="user.id" class="user-card">
      <image v-if="user.avatarUrl" :src="user.avatarUrl" class="avatar-image" mode="aspectFill" />
      <view v-else class="avatar">{{ user.avatar }}</view>
      <view class="info">
        <text>{{ user.name }}</text>
        <text>Lv.{{ user.level }} · {{ user.bio }}</text>
        <view class="user-tags">
          <text v-if="isMutual(user)">互相关注</text>
          <text>{{ getUserTone(user) }}</text>
        </view>
      </view>
      <view class="btns">
        <text @click="openChat(user)">私信</text>
        <text v-if="isFollowing(user)" @click="unfollow(user)">取消</text>
        <text v-else @click="follow(user)">关注</text>
      </view>
    </view>

    <view v-if="!currentList.length" class="empty-card">暂无匹配诗友。</view>

    <view class="suggest-card">
      <view class="section-head">
        <view>
          <text class="section-title">推荐诗友</text>
          <text class="section-sub">根据飞花令、创作和过级活跃度推荐。</text>
        </view>
      </view>
      <view v-for="user in visibleSuggestions" :key="user.id" class="suggest-item">
        <image v-if="user.avatarUrl" :src="user.avatarUrl" class="avatar-image small" mode="aspectFill" />
        <view v-else class="avatar small">{{ user.avatar }}</view>
        <view class="info">
          <text>{{ user.name }}</text>
          <text>Lv.{{ user.level }} · {{ user.bio }}</text>
        </view>
        <text @click="follow(user)">关注</text>
      </view>
    </view>

    <view class="conversation-card">
      <view class="section-head">
        <view>
          <text class="section-title">最近私信</text>
          <text class="section-sub">点击会话开始聊天</text>
        </view>
      </view>
      <view v-if="conversations.length" class="conversation-list">
        <view v-for="item in conversations" :key="item.id" class="conversation-item" @click="openChat(item.user)">
          <image v-if="item.user.avatarUrl" :src="item.user.avatarUrl" class="avatar-image small" mode="aspectFill" />
          <view v-else class="avatar small">{{ item.user.avatar }}</view>
          <view class="conv-info">
            <text class="conv-name">{{ item.user.name }}</text>
            <text class="conv-message">{{ item.lastMessage }}</text>
          </view>
          <text class="conv-time">{{ item.time }}</text>
        </view>
      </view>
      <view v-else class="empty-conv">暂无私信会话</view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getConversations } from '../../services/message'
import { followUser, getFollowers, getFollowing, unfollowUser } from '../../services/profile'

const tab = ref('following')
const searchKeyword = ref('')
const following = ref([])
const followers = ref([])
const conversations = ref([])
const suggestedUsers = ref([])

const currentList = computed(() => {
  const list = tab.value === 'following' ? following.value : followers.value
  const word = searchKeyword.value.trim()
  if (!word) return list
  return list.filter(user => `${user.name}${user.level}${user.bio}`.includes(word))
})
const mutualCount = computed(() => followers.value.filter(user => isFollowing(user)).length)
const visibleSuggestions = computed(() => suggestedUsers.value.filter(user => !isFollowing(user)).slice(0, 3))

const normalizeUser = (item, index) => ({
  id: item.id || item.userId || index + 1,
  avatar: item.avatar || item.avatarUrl || (item.nickname || item.name || '诗').slice(0, 1),
  name: item.name || item.nickname || `诗友${index + 1}`,
  level: Number(item.level || 1),
  bio: item.bio || item.title || item.statusText || '诗词爱好者'
})

const normalizeConversation = (item, index) => {
  const peerId = item.peerId || item.targetUserId || item.fromUserId || item.toUserId || index + 2
  return {
    id: item.id || `conv-${peerId}`,
    user: normalizeUser({ id: peerId, nickname: item.nickname || item.peerName || `诗友${peerId}` }, index),
    lastMessage: item.lastMessage || item.content || '暂无消息',
    time: formatTime(item.time || item.createdAt)
  }
}



const formatTime = (value) => {
  if (!value) return '刚刚'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const loadData = async () => {
  const localFollowing = uni.getStorageSync('profileFollowing')
  const localSuggestions = uni.getStorageSync('profileSuggestUsers')
  if (Array.isArray(localFollowing) && localFollowing.length) following.value = localFollowing.map(normalizeUser)
  if (Array.isArray(localSuggestions) && localSuggestions.length) suggestedUsers.value = localSuggestions.map(normalizeUser)
  try {
    const [followingRes, followersRes, convRes] = await Promise.all([
      getFollowing(1, 50),
      getFollowers(1, 50),
      getConversations(1, 20)
    ])
    const followingList = Array.isArray(followingRes) ? followingRes : followingRes?.list
    const followerList = Array.isArray(followersRes) ? followersRes : followersRes?.list
    const convList = Array.isArray(convRes) ? convRes : convRes?.list || convRes
    following.value = (followingList || []).map(normalizeUser)
    followers.value = (followerList || []).map(normalizeUser)
    conversations.value = (Array.isArray(convList) && convList.length ? convList : []).map(normalizeConversation)
  } catch (e) {
    console.error('加载社交数据失败:', e)
    following.value = []
    followers.value = []
    conversations.value = []
  }
}

const isFollowing = (user) => following.value.some(item => Number(item.id) === Number(user.id))
const isMutual = (user) => isFollowing(user) && followers.value.some(item => Number(item.id) === Number(user.id))
const getUserTone = (user) => Number(user.level || 0) >= 7 ? '高阶诗友' : Number(user.level || 0) >= 5 ? '活跃诗友' : '新晋诗友'
const syncLocal = () => {
  uni.setStorageSync('profileFollowing', following.value)
  uni.setStorageSync('profileSuggestUsers', suggestedUsers.value)
}

const follow = async (user) => {
  if (isFollowing(user)) return
  try { await followUser(user.id) } catch (e) {}
  following.value.push(user)
  suggestedUsers.value = suggestedUsers.value.filter(item => Number(item.id) !== Number(user.id))
  syncLocal()
  uni.showToast({ title: `已关注${user.name}`, icon: 'none' })
}

const unfollow = async (user) => {
  try { await unfollowUser(user.id) } catch (e) {}
  following.value = following.value.filter(item => Number(item.id) !== Number(user.id))
  if (!suggestedUsers.value.some(item => Number(item.id) === Number(user.id))) suggestedUsers.value.unshift(user)
  syncLocal()
  uni.showToast({ title: '已取消关注', icon: 'none' })
}

const openChat = (user) => {
  console.log('openChat called with user:', user)
  if (!user || !user.id) {
    uni.showToast({ title: '用户信息错误', icon: 'none' })
    return
  }
  const url = `/pages/message/chat?userId=${user.id}&name=${encodeURIComponent(user.name || '诗友')}&avatar=${encodeURIComponent(user.avatar || user.name?.slice(0, 1) || '诗')}`
  console.log('navigating to:', url)
  uni.navigateTo({
    url,
    success: () => {
      console.log('navigateTo success')
    },
    fail: (err) => {
      console.error('navigateTo failed:', err)
      uni.showToast({ title: '跳转失败', icon: 'none' })
    }
  })
}

onShow(loadData)
</script>

<style scoped lang="scss">
.page { min-height: 100vh; background: #f4eadb; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.hero-card,.search-card,.user-card,.chat-card,.suggest-card,.empty-card { background: rgba(255,255,255,.94); border-radius: 32rpx; padding: 28rpx; box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.hero-card { background: linear-gradient(135deg,#3f4e5d,#68798a); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.hero-grid text,.info text,.user-tags text,.chat-title,.chat-sub,.message-row text,.conversation-item text,.empty-card { display: block; }
.hero-kicker { color: rgba(255,255,255,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 50rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.65; }
.hero-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14rpx; margin-top: 28rpx; }
.hero-grid view { padding: 18rpx 8rpx; border-radius: 22rpx; background: rgba(255,255,255,.16); text-align: center; }
.hero-grid text:first-child { font-size: 31rpx; font-weight: 900; }
.hero-grid text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.72); font-size: 21rpx; }
.tabs { display: flex; gap: 12rpx; margin: 22rpx 0; }
.tabs view { flex: 1; padding: 16rpx; border-radius: 999rpx; background: #fff; text-align: center; color: #7b6a58; font-size: 25rpx; font-weight: 900; }
.tabs .active { background: #3f4e5d; color: #fff8e8; }
.search-card { display: flex; align-items: center; gap: 16rpx; margin-bottom: 18rpx; padding: 18rpx 24rpx; }
.search-card input { flex: 1; height: 58rpx; font-size: 26rpx; }
.search-card text { color: #8e3f2b; font-size: 24rpx; font-weight: 900; }
.user-card { display: flex; align-items: center; gap: 16rpx; margin-bottom: 18rpx; }
.avatar { flex-shrink: 0; width: 78rpx; height: 78rpx; border-radius: 26rpx; background: #8e3f2b; color: #fff8e8; text-align: center; line-height: 78rpx; font-weight: 900; }
.avatar.small { width: 64rpx; height: 64rpx; border-radius: 22rpx; line-height: 64rpx; }
.avatar-image { flex-shrink: 0; width: 78rpx; height: 78rpx; border-radius: 26rpx; }
.avatar-image.small { width: 64rpx; height: 64rpx; border-radius: 22rpx; }
.info { flex: 1; min-width: 0; }
.info text:first-child { font-size: 29rpx; font-weight: 900; }
.info text:last-child { margin-top: 6rpx; color: #8b7b6d; font-size: 23rpx; }
.user-tags { display: flex; gap: 8rpx; flex-wrap: wrap; margin-top: 10rpx; }
.user-tags text { padding: 6rpx 10rpx; border-radius: 999rpx; background: #e7efe5; color: #5f755f; font-size: 19rpx; font-weight: 900; }
.btns text { display: block; margin: 8rpx 0; padding: 8rpx 16rpx; border-radius: 999rpx; background: #ede2d4; color: #8e3f2b; font-size: 22rpx; text-align: center; font-weight: 900; }
.empty-card { margin-bottom: 18rpx; color: #7b6a58; text-align: center; font-size: 25rpx; }
.suggest-card { margin: 22rpx 0; }
.suggest-item { display: flex; align-items: center; gap: 16rpx; padding: 18rpx 0; border-bottom: 1rpx solid #eadccd; }
.suggest-item > text { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 23rpx; font-weight: 900; }
.section-head { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.section-title { font-size: 31rpx; font-weight: 900; }
.section-sub { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; }
.conversation-card { margin-top: 22rpx; }
.conversation-list { margin-top: 18rpx; }
.conversation-item { display: flex; align-items: center; gap: 16rpx; padding: 18rpx 0; border-bottom: 1rpx solid #eadccd; }
.conversation-item:last-child { border-bottom: none; }
.conv-info { flex: 1; min-width: 0; }
.conv-name { display: block; font-size: 27rpx; font-weight: 900; }
.conv-message { display: block; margin-top: 6rpx; color: #8b7b6d; font-size: 23rpx; overflow: hidden; text-overflow: ellipsis; white-space: nowrap; }
.conv-time { flex-shrink: 0; color: #8b7b6d; font-size: 22rpx; }
.empty-conv { padding: 40rpx; text-align: center; color: #8b7b6d; font-size: 24rpx; }
</style>
