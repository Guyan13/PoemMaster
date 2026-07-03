<template>
  <scroll-view scroll-y class="notice-page">
    <view class="summary-card">
      <view>
        <text class="summary-title">互动与审核通知</text>
        <text class="summary-desc">评论、点赞、转发、@好友、推荐入选、审核结果集中查看。</text>
      </view>
      <view class="summary-side">
        <text class="unread-count">{{ unreadCount }}</text>
        <text class="read-all" @click="readAll">全部已读</text>
      </view>
    </view>

    <view class="filter-row">
      <view v-for="tab in tabs" :key="tab.key" class="filter-pill" :class="{ active: activeTab === tab.key }" @click="activeTab = tab.key">
        {{ tab.label }} {{ tabCount(tab.key) }}
      </view>
    </view>

    <view
      v-for="item in filteredNotices"
      :key="item.id"
      class="notice-card"
      :class="{ unread: !item.read }"
      @click="openNotice(item)"
    >
      <view class="notice-icon">{{ item.icon }}</view>
      <view class="notice-body">
        <view class="notice-header">
          <text class="notice-title">{{ item.title }}</text>
          <text class="notice-time">{{ item.time }}</text>
        </view>
        <text class="notice-content">{{ item.content }}</text>
        <view class="notice-actions">
          <text v-if="!item.read" @click.stop="markRead(item)">标为已读</text>
          <text @click.stop="openNotice(item)">查看详情</text>
          <text v-if="item.reward && !item.claimed" @click.stop="claimReward(item)">领取奖励</text>
        </view>
      </view>
    </view>

    <view v-if="filteredNotices.length === 0" class="empty-card">
      <text>暂无通知</text>
      <text>新的互动消息会显示在这里。</text>
    </view>

    <view v-if="detail" class="modal-mask" @click="detail = null"></view>
    <view v-if="detail" class="detail-drawer">
      <text class="detail-title">{{ detail.title }}</text>
      <text class="detail-meta">{{ detail.time }} · {{ typeLabel(detail.type) }}</text>
      <text class="detail-content">{{ detail.content }}</text>
      <view class="detail-grid">
        <view><text>{{ detail.relatedTitle || '无' }}</text><text>关联内容</text></view>
        <view><text>{{ detail.reward || 0 }}</text><text>奖励积分</text></view>
      </view>
      <view class="detail-actions">
        <view class="ghost-btn" @click="detail = null">关闭</view>
        <view class="primary-btn" @click="jumpTarget(detail)">前往查看</view>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { getNotifications, markAllNotificationsRead, markNotificationRead } from '../../services/social'
import { addUserPoints, getUserArrayStorage, setUserStorage } from '../../utils/user-storage'

const activeTab = ref('all')
const detail = ref(null)
const tabs = [
  { key: 'all', label: '全部' },
  { key: 'comment', label: '评论' },
  { key: 'like', label: '点赞' },
  { key: 'mention', label: '@好友' },
  { key: 'audit', label: '审核' },
  { key: 'reward', label: '奖励' }
]

const notices = ref([])

const unreadCount = computed(() => notices.value.filter(item => !item.read).length)
const filteredNotices = computed(() => activeTab.value === 'all' ? notices.value : notices.value.filter(item => item.type === activeTab.value))

const typeLabel = (type) => tabs.find(item => item.key === type)?.label || '通知'
const tabCount = (key) => key === 'all' ? notices.value.length : notices.value.filter(item => item.type === key).length

const normalizeNotice = (item) => {
  const iconMap = { comment: '评', like: '赞', mention: '@', audit: '审', reward: '奖', follow: '关', system: '通' }
  return {
    id: item.id,
    type: item.type || 'system',
    icon: item.icon || iconMap[item.type] || '通',
    title: item.title || (item.type === 'system' ? '系统通知' : '互动通知'),
    content: item.content || '',
    time: formatTime(item.time || item.createdAt),
    createdAt: item.createdAt || Date.now(),
    read: !!(item.read ?? item.isRead),
    targetUrl: item.targetUrl || '',
    relatedTitle: item.relatedTitle || '',
    reward: Number(item.reward || 0),
    claimed: !!item.claimed
  }
}

const mergeNotices = (list = []) => {
  const map = new Map()
  ;[...notices.value, ...list.map(normalizeNotice)].forEach(item => map.set(String(item.id), item))
  notices.value = [...map.values()].sort((a, b) => Number(b.createdAt || 0) - Number(a.createdAt || 0))
}

const saveNotices = () => {
  setUserStorage('socialLocalNotices', notices.value.slice(0, 60))
}

const loadLocalNotices = () => {
  const saved = getUserArrayStorage('socialLocalNotices')
  if (Array.isArray(saved) && saved.length) mergeNotices(saved)
}

const formatTime = (value) => {
  if (!value) return '刚刚'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getMonth() + 1}月${date.getDate()}日 ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const loadNotices = async () => {
  loadLocalNotices()
  try {
    const data = await getNotifications(1, 50)
    const list = Array.isArray(data) ? data : data?.list
    if (Array.isArray(list) && list.length) mergeNotices(list)
  } catch (e) {}
}

const markRead = async (item) => {
  item.read = true
  saveNotices()
  try { await markNotificationRead(item.id) } catch (e) {}
}

const readAll = async () => {
  notices.value.forEach(item => { item.read = true })
  saveNotices()
  try { await markAllNotificationsRead() } catch (e) {}
  uni.showToast({ title: '已全部标为已读', icon: 'none' })
}

const openNotice = async (item) => {
  if (!item.read) await markRead(item)
  detail.value = item
}

const claimReward = (item) => {
  item.claimed = true
  item.read = true
  addUserPoints(Number(item.reward || 0), { id: `social-reward-${item.id}`, title: item.title, type: 'earn' })
  saveNotices()
  uni.showToast({ title: `领取成功 +${item.reward}`, icon: 'success' })
}

const jumpTarget = (item) => {
  detail.value = null
  if (!item.targetUrl) {
    uni.showToast({ title: '暂无关联页面', icon: 'none' })
    return
  }
  uni.navigateTo({ url: item.targetUrl })
}

onMounted(loadNotices)
</script>

<style lang="scss" scoped>
.notice-page { min-height: 100vh; background: #f4eadb; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.summary-card,.notice-card,.empty-card { border-radius: 32rpx; background: rgba(255,255,255,.94); box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.summary-card { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; padding: 30rpx; background: linear-gradient(135deg,#3f4e5d,#68798a); color: #fff8e8; }
.summary-title,.summary-desc,.notice-title,.notice-time,.notice-content,.empty-card text,.detail-title,.detail-meta,.detail-content,.detail-grid text { display: block; }
.summary-title { font-size: 38rpx; font-weight: 900; }
.summary-desc { margin-top: 8rpx; color: rgba(255,255,255,.78); font-size: 25rpx; line-height: 1.5; }
.summary-side { flex-shrink: 0; text-align: center; }
.unread-count { display: block; min-width: 72rpx; height: 72rpx; border-radius: 50%; background: rgba(255,255,255,.18); color: #fff8e8; line-height: 72rpx; font-size: 30rpx; font-weight: 900; }
.read-all { display: block; margin-top: 10rpx; color: rgba(255,255,255,.86); font-size: 21rpx; font-weight: 900; }
.filter-row { display: flex; flex-wrap: wrap; gap: 12rpx; margin: 22rpx 0; }
.filter-pill { padding: 12rpx 18rpx; border-radius: 999rpx; background: #fff; color: #68798a; font-size: 24rpx; font-weight: 800; }
.filter-pill.active { background: #3f4e5d; color: #fff8e8; }
.notice-card { display: flex; gap: 16rpx; padding: 24rpx; margin-bottom: 16rpx; }
.notice-card.unread { border-left: 8rpx solid #9a5a4f; }
.notice-icon { flex-shrink: 0; width: 64rpx; height: 64rpx; border-radius: 22rpx; background: #e8edf1; color: #3f4e5d; text-align: center; line-height: 64rpx; font-size: 28rpx; font-weight: 900; }
.notice-body { flex: 1; min-width: 0; }
.notice-header { display: flex; align-items: center; justify-content: space-between; gap: 14rpx; }
.notice-title { color: #3f4e5d; font-size: 28rpx; font-weight: 900; }
.notice-time { color: #a09387; font-size: 22rpx; }
.notice-content { margin-top: 10rpx; color: #7b6a58; font-size: 25rpx; line-height: 1.6; }
.notice-actions { display: flex; flex-wrap: wrap; gap: 12rpx; margin-top: 14rpx; }
.notice-actions text { padding: 8rpx 14rpx; border-radius: 999rpx; background: #f2dfd2; color: #8e3f2b; font-size: 22rpx; font-weight: 900; }
.empty-card { margin-top: 80rpx; padding: 40rpx; text-align: center; color: #7b6a58; }
.empty-card text:first-child { font-size: 30rpx; font-weight: 900; }
.empty-card text:last-child { margin-top: 8rpx; font-size: 24rpx; }
.modal-mask { position: fixed; inset: 0; z-index: 80; background: rgba(45,35,25,.28); }
.detail-drawer { position: fixed; left: 24rpx; right: 24rpx; bottom: 24rpx; z-index: 90; padding: 30rpx; border-radius: 34rpx; background: #fff8e8; box-shadow: 0 -12rpx 42rpx rgba(44,32,18,.18); }
.detail-title { color: #3d2817; font-size: 34rpx; font-weight: 900; }
.detail-meta { margin-top: 8rpx; color: #7b6a58; font-size: 24rpx; }
.detail-content { margin-top: 20rpx; color: #5f5145; font-size: 26rpx; line-height: 1.6; }
.detail-grid { display: grid; grid-template-columns: repeat(2, 1fr); gap: 14rpx; margin-top: 24rpx; }
.detail-grid view { padding: 18rpx 8rpx; border-radius: 22rpx; background: #f4eadb; text-align: center; }
.detail-grid text:first-child { color: #8e3f2b; font-size: 27rpx; font-weight: 900; }
.detail-grid text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.detail-actions { display: flex; gap: 16rpx; margin-top: 26rpx; }
.primary-btn,.ghost-btn { flex: 1; height: 82rpx; border-radius: 24rpx; text-align: center; line-height: 82rpx; font-size: 28rpx; font-weight: 900; }
.primary-btn { background: #8e3f2b; color: #fff8e8; }
.ghost-btn { background: #3f4e5d; color: #fff8e8; }
</style>
