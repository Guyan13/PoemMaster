<template>
  <view class="chat-page">
    <scroll-view 
      scroll-y 
      class="message-container"
      :scroll-top="scrollTop"
      @scrolltolower="loadMore"
    >
      <view class="message-list">
        <view v-for="msg in messages" :key="msg.id" class="message-item" :class="{ mine: msg.isMine }">
          <view class="avatar-wrap">
            <view class="msg-avatar" :style="{ background: msg.isMine ? '#8e3f2b' : '#3f4e5d' }">
              <text>{{ msg.isMine ? myAvatarText : targetAvatar }}</text>
            </view>
          </view>
          <view class="bubble-wrap">
            <view class="bubble" :class="{ mine: msg.isMine }">
              <text>{{ msg.content }}</text>
            </view>
            <text class="msg-time">{{ msg.time }}</text>
          </view>
        </view>
        <view v-if="loading" class="loading-tip">加载中...</view>
      </view>
    </scroll-view>

    <view class="input-bar">
      <input 
        v-model="draft" 
        placeholder="输入消息..." 
        class="message-input"
        :adjust-position="true"
        @confirm="sendMessage"
      />
      <view class="send-btn" :class="{ active: draft.trim() }" @click="sendMessage">
        <text>发送</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import { getMessages, sendMessage as sendMessageApi } from '../../services/message'

const targetUserId = ref('')
const targetUserName = ref('')
const targetAvatar = ref('诗')
const messages = ref([])
const draft = ref('')
const scrollTop = ref(0)
const loading = ref(false)
const page = ref(1)

const myAvatarText = ref('诗')

const formatTime = (value) => {
  if (!value) return '刚刚'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const normalizeMessage = (item) => {
  const fromId = String(item.fromUserId || item.from || item.senderId)
  const myId = String(uni.getStorageSync('userInfo')?.id || 1)
  const isMine = fromId === myId
  
  return {
    id: item.id || `${isMine ? 'me' : 'peer'}-${Date.now()}`,
    content: item.content || item.text || '',
    time: formatTime(item.time || item.createdAt),
    isMine
  }
}

const loadMessages = async (isRefresh = false) => {
  if (loading.value) return
  loading.value = true
  const currentPage = isRefresh ? 1 : page.value
  
  try {
    const result = await getMessages(targetUserId.value, currentPage, 20)
    const list = Array.isArray(result) ? result : result?.list || result?.records || []
    
    if (isRefresh) {
      messages.value = list.map(normalizeMessage)
    } else {
      messages.value = [...messages.value, ...list.map(normalizeMessage)]
    }
    
    if (list.length < 20) {
      loading.value = false
    } else {
      page.value++
      loading.value = false
    }
    
    nextTick(() => {
      scrollTop.value = 99999
    })
  } catch (e) {
    if (currentPage === 1) {
      messages.value = [
        { id: 'hello', content: '你好！一起聊诗词吧~', time: '刚刚', isMine: false }
      ]
    }
    loading.value = false
  }
}

const loadMore = () => {
  loadMessages(false)
}

const sendMessage = async () => {
  const text = draft.value.trim()
  if (!text) return
  
  const message = {
    id: `local-${Date.now()}`,
    content: text,
    time: '刚刚',
    isMine: true
  }
  
  messages.value.push(message)
  draft.value = ''
  
  nextTick(() => {
    scrollTop.value = 99999
  })
  
  try {
    const result = await sendMessageApi(targetUserId.value, text)
    if (result?.id) {
      const index = messages.value.findIndex(m => m.id === message.id)
      if (index !== -1) {
        messages.value[index].id = result.id
      }
    }
  } catch (e) {
    uni.showToast({ title: '发送失败', icon: 'none' })
  }
}

onMounted(() => {
  const pages = getCurrentPages()
  const currentPage = pages[pages.length - 1]
  const options = currentPage.$page?.options || {}
  
  targetUserId.value = options.userId || '2'
  targetUserName.value = decodeURIComponent(options.name || '') || '诗友'
  targetAvatar.value = decodeURIComponent(options.avatar || '') || targetUserName.value.slice(0, 1) || '诗'
  
  const userInfo = uni.getStorageSync('userInfo') || {}
  myAvatarText.value = userInfo.avatarText || userInfo.nickname?.slice(0, 1) || '诗'
  
  uni.setNavigationBarTitle({ title: targetUserName.value })
  
  loadMessages()
})
</script>

<style scoped lang="scss">
.chat-page { display: flex; flex-direction: column; height: 100vh; background: #f4eadb; }

.message-container { flex: 1; padding: 24rpx; overflow-y: auto; }
.message-list { padding-bottom: 120rpx; }
.message-item { display: flex; gap: 16rpx; margin-top: 30rpx; }
.message-item.mine { flex-direction: row-reverse; }
.avatar-wrap { flex-shrink: 0; }
.msg-avatar { 
  width: 88rpx; height: 88rpx; border-radius: 50%; 
  color: #fff; text-align: center; line-height: 88rpx; 
  font-size: 34rpx; font-weight: 900; 
}
.bubble-wrap { max-width: 70%; }
.bubble { 
  padding: 20rpx 28rpx; border-radius: 36rpx; 
  background: #fff; box-shadow: 0 4rpx 16rpx rgba(0,0,0,.08);
}
.bubble.mine { 
  background: #8e3f2b; color: #fff; 
  border-radius: 36rpx 8rpx 36rpx 36rpx;
}
.bubble:not(.mine) { border-radius: 8rpx 36rpx 36rpx 36rpx; }
.bubble text { font-size: 28rpx; line-height: 1.6; }
.msg-time { display: block; margin-top: 10rpx; font-size: 20rpx; color: #999; }
.message-item.mine .msg-time { text-align: right; }

.loading-tip { text-align: center; padding: 20rpx; color: #999; font-size: 22rpx; }

.input-bar { 
  position: fixed; bottom: 0; left: 0; right: 0;
  display: flex; gap: 16rpx; 
  padding: 16rpx 24rpx; padding-bottom: calc(16rpx + env(safe-area-inset-bottom));
  background: #fff; border-top: 1rpx solid #e0d8cd;
}
.message-input { 
  flex: 1; height: 72rpx; 
  background: #f4f0ea; border-radius: 999rpx; 
  padding: 0 28rpx; font-size: 28rpx; 
}
.send-btn { 
  padding: 14rpx 36rpx; border-radius: 999rpx; 
  background: #ccc; color: #fff; font-size: 26rpx; font-weight: 900;
}
.send-btn.active { background: #8e3f2b; }
</style>
