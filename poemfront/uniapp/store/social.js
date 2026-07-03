import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { getFeedList, getNotifications, getUnreadCount, markAllNotificationsRead } from '../services/social'

export const useSocialStore = defineStore('social', () => {
  const feedList = ref([])
  const notifications = ref([])
  const unreadCount = ref(0)
  const currentPage = ref(1)
  const isLoading = ref(false)
  const hasMore = ref(true)

  const loadingFeed = computed(() => isLoading.value)

  const loadFeed = async (page = 1, refresh = false) => {
    if (isLoading.value && !refresh) return
    isLoading.value = true
    try {
      const result = await getFeedList(page, 20)
      if (refresh) {
        feedList.value = result.list
        currentPage.value = 1
      } else {
        feedList.value = [...feedList.value, ...result.list]
        currentPage.value = page
      }
      hasMore.value = result.total > feedList.value.length
    } catch (e) {
      console.error('loadFeed error:', e)
    } finally {
      isLoading.value = false
    }
  }

  const refreshFeed = () => {
    return loadFeed(1, true)
  }

  const loadMoreFeed = () => {
    if (!hasMore.value || isLoading.value) return
    return loadFeed(currentPage.value + 1)
  }

  const loadNotifications = async () => {
    const result = await getNotifications(1, 50)
    notifications.value = result.list
  }

  const loadUnreadCount = async () => {
    const result = await getUnreadCount()
    unreadCount.value = result.count
  }

  const markAllRead = async () => {
    await markAllNotificationsRead()
    unreadCount.value = 0
    notifications.value = notifications.value.map(n => ({ ...n, isRead: true }))
  }

  const likePost = (postId) => {
    const post = feedList.value.find(p => p.id === postId)
    if (post) {
      post.isLiked = !post.isLiked
      post.likeCount += post.isLiked ? 1 : -1
    }
  }

  const addPost = (post) => {
    feedList.value.unshift(post)
  }

  return {
    feedList,
    notifications,
    unreadCount,
    currentPage,
    isLoading,
    hasMore,
    loadingFeed,
    loadFeed,
    refreshFeed,
    loadMoreFeed,
    loadNotifications,
    loadUnreadCount,
    markAllRead,
    likePost,
    addPost
  }
})