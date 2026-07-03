<template>
  <scroll-view scroll-y class="page">
    <view class="hero-card">
      <text class="hero-kicker">创作档案 · AI点评</text>
      <text class="hero-title">我的创作</text>
      <text class="hero-desc">管理草稿、已发布作品和AI点评记录，支持继续编辑、发布、删除与查看互评反馈。</text>
      <view class="hero-grid">
        <view v-for="item in stats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="toolbar">
      <view v-for="item in filters" :key="item.key" :class="{ active: filter === item.key }" @click="filter = item.key">{{ item.label }}</view>
      <view @click="asc = !asc">{{ asc ? '正序' : '倒序' }}</view>
    </view>

    <view class="search-card">
      <input v-model="keyword" placeholder="搜索作品标题、正文或点评" />
      <view @click="keyword = ''">清空</view>
    </view>

    <view class="quality-card">
      <view v-for="item in qualityStats" :key="item.label">
        <text>{{ item.value }}</text>
        <text>{{ item.label }}</text>
      </view>
    </view>

    <view class="create-card">
      <input v-model="draftTitle" placeholder="新作品标题" />
      <view @click="createDraft">创建草稿</view>
    </view>

    <view v-for="item in sortedWorks" :key="item.id" class="work-card">
      <view class="work-head">
        <view>
          <text class="work-title">{{ item.title }}</text>
          <text class="work-meta">{{ item.type }} · {{ item.time }} · {{ statusText(item.status) }}</text>
        </view>
        <view class="score-box"><text>{{ item.aiScore || item.score }}</text><text>AI分</text></view>
      </view>
      <text class="work-content">{{ item.content }}</text>
      <view class="review-card">
        <text>AI点评：{{ item.aiComment || '等待AI点评生成' }}</text>
        <text>互评 {{ item.reviewCount || 0 }} · 点赞 {{ item.likes || 0 }} · 预计奖励 +{{ item.reward || 0 }}</text>
      </view>
      <view class="ops">
        <text @click="edit(item)">编辑</text>
        <text v-if="!item.isPublished" @click="publish(item)">发布</text>
        <text v-else @click="requestReview(item)">互评</text>
        <text @click="copyWork(item)">复制</text>
        <text @click="remove(item)">删除</text>
      </view>
    </view>

    <view v-if="sortedWorks.length === 0" class="empty-card">
      <text>暂无作品</text>
      <text>创建一份草稿，开始你的诗词创作。</text>
    </view>

    <view v-if="editing" class="modal-mask" @click="editing = null"></view>
    <view v-if="editing" class="edit-drawer">
      <text class="drawer-title">编辑作品</text>
      <input v-model="editing.title" class="drawer-input" placeholder="标题" />
      <textarea v-model="editing.content" class="drawer-textarea" placeholder="写下诗词正文"></textarea>
      <view class="drawer-actions">
        <view class="ghost-btn" @click="editing = null">取消</view>
        <view class="primary-btn" @click="saveEdit">保存</view>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { createCreation, deleteCreation, getCreations, updateCreation } from '../../services/profile'
import { publishCreation } from '../../services/game'
import { getUserArrayStorage, setUserStorage } from '../../utils/user-storage'

const filter = ref('all')
const asc = ref(false)
const works = ref([])
const editing = ref(null)
const draftTitle = ref('')
const keyword = ref('')
const CREATION_ALBUM_KEY = 'myPoemAlbum'
const LEGACY_CREATION_KEY = 'profileCreations'

const filters = [
  { key: 'all', label: '全部' },
  { key: 'draft', label: '草稿' },
  { key: 'published', label: '已发布' },
  { key: 'reviewing', label: '互评中' }
]

const stats = computed(() => [
  { label: '作品', value: works.value.length },
  { label: '草稿', value: works.value.filter(item => item.status === 'draft').length },
  { label: '均分', value: averageScore.value },
  { label: '互评', value: works.value.reduce((sum, item) => sum + Number(item.reviewCount || 0), 0) }
])
const averageScore = computed(() => {
  const scored = works.value.filter(item => item.aiScore || item.score)
  if (!scored.length) return 0
  return Math.round(scored.reduce((sum, item) => sum + Number(item.aiScore || item.score || 0), 0) / scored.length)
})
const sortedWorks = computed(() => works.value
  .filter(item => filter.value === 'all' || item.status === filter.value)
  .filter(item => {
    const word = keyword.value.trim()
    if (!word) return true
    return `${item.title}${item.content}${item.aiComment}`.includes(word)
  })
  .slice()
  .sort((a, b) => asc.value ? String(a.time).localeCompare(String(b.time)) : String(b.time).localeCompare(String(a.time))))
const qualityStats = computed(() => [
  { label: '高分作品', value: works.value.filter(item => Number(item.aiScore || item.score || 0) >= 85).length },
  { label: '待打磨', value: works.value.filter(item => Number(item.aiScore || item.score || 0) > 0 && Number(item.aiScore || item.score || 0) < 80).length },
  { label: '预计奖励', value: works.value.reduce((sum, item) => sum + Number(item.reward || 0), 0) }
])

const statusText = (status) => ({ draft: '草稿', published: '已发布', reviewing: '互评中' }[status] || '已保存')

const normalizeStatus = (status = '', isPublished) => {
  if (isPublished === true) return 'published'
  if (status === '草稿' || status === 'draft') return 'draft'
  if (status === '已发' || status === '已发布' || status === 'published') return 'published'
  if (status === '互评' || status === '互评中' || status === 'reviewing') return 'reviewing'
  return isPublished ? 'published' : (status || 'draft')
}

const normalizeWork = (item) => ({
  id: item.id,
  title: item.title || item.theme || '未命名作品',
  type: item.type || item.genre || '原创',
  templateId: item.templateId || '',
  theme: item.theme || '',
  serverId: item.serverId || '',
  isPublished: !!item.isPublished,
  status: normalizeStatus(item.status, item.isPublished),
  time: item.time || formatTime(item.createdAt),
  content: item.content || item.summary || '暂无正文',
  aiScore: Number(item.aiScore || item.score || item.reviewResult?.total || 0),
  score: Number(item.score || item.aiScore || 0),
  aiComment: item.aiComment || item.review || item.reviewResult?.overall || '',
  reviewResult: item.reviewResult || null,
  reviewCount: Number(item.reviewCount || 0),
  likes: Number(item.likes || 0),
  reward: Number(item.reward || 0),
  createdAt: item.createdAt || Date.now(),
  updatedAt: item.updatedAt || item.createdAt || Date.now(),
  publishedAt: item.publishedAt || null
})

const formatTime = (value) => {
  if (!value) return '刚刚'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getMonth() + 1}月${date.getDate()}日`
}

const loadCreations = async () => {
  try {
    const result = await getCreations(1, 80)
    const list = Array.isArray(result) ? result : result?.list
    if (list && list.length) {
      works.value = list.map(normalizeWork)
      syncLocal()
      return
    }
  } catch (e) {
    console.warn('加载创作列表失败，使用本地缓存', e.message || e)
  }
  const albumWorks = getUserArrayStorage(CREATION_ALBUM_KEY)
  const legacyWorks = getUserArrayStorage(LEGACY_CREATION_KEY)
  const merged = [...albumWorks, ...legacyWorks]
    .map(normalizeWork)
    .filter((item, index, list) => list.findIndex(target => target.id === item.id) === index)
  works.value = merged
}

const syncLocal = () => {
  setUserStorage(CREATION_ALBUM_KEY, works.value)
  setUserStorage(LEGACY_CREATION_KEY, works.value)
}

const createDraft = async () => {
  const title = draftTitle.value.trim() || '未命名草稿'
  try {
    const created = await createCreation({ title, theme: '', content: '' })
    works.value.unshift(normalizeWork(created))
  } catch (e) {
    const fallback = normalizeWork({ id: `draft-${Date.now()}`, title, isPublished: false, content: '', time: '刚刚' })
    works.value.unshift(fallback)
  }
  draftTitle.value = ''
  syncLocal()
  uni.showToast({ title: '草稿已创建', icon: 'success' })
}

const edit = (item) => {
  editing.value = { ...item }
}

const saveEdit = async () => {
  if (!editing.value) return
  const { id, title, content, theme } = editing.value
  const index = works.value.findIndex(item => item.id === id)
  if (index >= 0) works.value[index] = normalizeWork(editing.value)
  try { await updateCreation(id, { title, content, theme }) } catch (e) {}
  editing.value = null
  syncLocal()
  uni.showToast({ title: '已保存', icon: 'success' })
}

const publish = async (item) => {
  try {
    await publishCreation(item.id)
    await loadCreations()
    uni.showToast({ title: '已发布', icon: 'success' })
  } catch (e) {
    uni.showToast({ title: '发布失败', icon: 'none' })
  }
}

const requestReview = async (item) => {
  item.status = 'reviewing'
  item.reviewCount += 1
  try { await updateCreation(item.id, item) } catch (e) {}
  syncLocal()
  uni.showToast({ title: '已发起互评', icon: 'success' })
}

const copyWork = (item) => {
  uni.setClipboardData({ data: `${item.title}\n${item.content}`, success: () => uni.showToast({ title: '作品内容已复制', icon: 'none' }) })
}

const remove = (item) => {
  uni.showModal({
    title: '删除作品',
    content: `确认删除「${item.title}」？`,
    success: async (res) => {
      if (!res.confirm) return
      const oldWorks = works.value.slice()
      works.value = works.value.filter(target => target.id !== item.id)
      try { await deleteCreation(item.id) } catch (e) { works.value = oldWorks }
      syncLocal()
      uni.showToast({ title: '已删除', icon: 'none' })
    }
  })
}

onShow(loadCreations)
</script>

<style scoped lang="scss">
.page { min-height: 100vh; background: #f4eadb; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.hero-card,.work-card,.create-card,.search-card,.quality-card,.empty-card { background: rgba(255,255,255,.94); border-radius: 32rpx; padding: 28rpx; box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.hero-card { background: linear-gradient(135deg,#3f4e5d,#8e3f2b); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.hero-grid text,.quality-card text,.work-title,.work-meta,.work-content,.review-card text,.empty-card text,.drawer-title { display: block; }
.hero-kicker { color: rgba(255,255,255,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 50rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.65; }
.hero-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 14rpx; margin-top: 28rpx; }
.hero-grid view { padding: 18rpx 8rpx; border-radius: 22rpx; background: rgba(255,255,255,.16); text-align: center; }
.hero-grid text:first-child { font-size: 31rpx; font-weight: 900; }
.hero-grid text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.72); font-size: 21rpx; }
.toolbar { display: flex; gap: 12rpx; overflow-x: auto; margin: 22rpx 0; }
.toolbar view { flex-shrink: 0; padding: 14rpx 20rpx; border-radius: 999rpx; background: #fff; color: #7b6a58; font-size: 24rpx; font-weight: 800; }
.toolbar .active { background: #8e3f2b; color: #fff8e8; }
.search-card { display: flex; align-items: center; gap: 14rpx; margin-bottom: 18rpx; padding: 18rpx 24rpx; }
.search-card input { flex: 1; height: 64rpx; font-size: 26rpx; }
.search-card view { padding: 12rpx 18rpx; border-radius: 999rpx; background: #ede2d4; color: #8e3f2b; font-size: 23rpx; font-weight: 900; }
.quality-card { display: grid; grid-template-columns: repeat(3, 1fr); gap: 14rpx; margin-bottom: 18rpx; }
.quality-card view { padding: 18rpx 8rpx; border-radius: 22rpx; background: #f4eadb; text-align: center; }
.quality-card text:first-child { color: #8e3f2b; font-size: 30rpx; font-weight: 900; }
.quality-card text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.create-card { display: flex; align-items: center; gap: 14rpx; margin-bottom: 18rpx; padding: 18rpx 24rpx; }
.create-card input { flex: 1; height: 64rpx; font-size: 26rpx; }
.create-card view { padding: 14rpx 20rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 24rpx; font-weight: 900; }
.work-card { margin-bottom: 18rpx; }
.work-head { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.work-title { font-size: 31rpx; font-weight: 900; }
.work-meta { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; }
.score-box { flex-shrink: 0; text-align: center; }
.score-box text:first-child { display: block; color: #8e3f2b; font-size: 36rpx; font-weight: 900; }
.score-box text:last-child { display: block; color: #7b6a58; font-size: 21rpx; }
.work-content { margin-top: 18rpx; padding: 20rpx; border-radius: 22rpx; background: #f4eadb; color: #3f4e5d; font-size: 27rpx; line-height: 1.6; font-weight: 900; }
.review-card { margin-top: 16rpx; padding: 18rpx; border-radius: 22rpx; background: #fff8e8; }
.review-card text { color: #7b6a58; font-size: 23rpx; line-height: 1.5; }
.review-card text:first-child { color: #3d2817; font-weight: 900; }
.review-card text:last-child { margin-top: 8rpx; }
.ops { display: flex; gap: 12rpx; margin-top: 18rpx; }
.ops text { flex: 1; padding: 13rpx 8rpx; border-radius: 999rpx; background: #ede2d4; color: #8e3f2b; text-align: center; font-size: 23rpx; font-weight: 900; }
.empty-card { margin-top: 70rpx; text-align: center; color: #7b6a58; }
.empty-card text:first-child { font-size: 30rpx; font-weight: 900; }
.empty-card text:last-child { margin-top: 8rpx; font-size: 24rpx; }
.modal-mask { position: fixed; inset: 0; z-index: 80; background: rgba(45,35,25,.28); }
.edit-drawer { position: fixed; left: 24rpx; right: 24rpx; bottom: 24rpx; z-index: 90; padding: 30rpx; border-radius: 34rpx; background: #fff8e8; box-shadow: 0 -12rpx 42rpx rgba(44,32,18,.18); }
.drawer-title { font-size: 34rpx; font-weight: 900; }
.drawer-input,.drawer-textarea { width: 100%; box-sizing: border-box; margin-top: 18rpx; padding: 0 22rpx; border-radius: 22rpx; background: #f4eadb; color: #3d2817; font-size: 27rpx; }
.drawer-input { height: 82rpx; }
.drawer-textarea { min-height: 180rpx; padding-top: 20rpx; }
.drawer-actions { display: flex; gap: 16rpx; margin-top: 22rpx; }
.primary-btn,.ghost-btn { flex: 1; height: 82rpx; border-radius: 24rpx; text-align: center; line-height: 82rpx; font-size: 28rpx; font-weight: 900; }
.primary-btn { background: #8e3f2b; color: #fff8e8; }
.ghost-btn { background: #3f4e5d; color: #fff8e8; }
</style>
