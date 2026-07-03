<template>
  <scroll-view scroll-y class="page">
    <view class="head">
      <text>每日学古诗</text>
      <text>导入题库古诗，卡片翻转背诵，遗忘曲线提醒复习。</text>
    </view>

    <view class="summary">
      <view v-for="s in stats" :key="s.label" @click="activeFilter = s.key">
        <text :style="{ color: s.color }">{{ s.value }}</text>
        <text>{{ s.label }}</text>
      </view>
    </view>

    <view v-if="!reviewing" class="study-guide-card">
      <text class="study-guide-title">古诗学习模式</text>
      <text class="study-guide-desc">先按卡片背诗，再决定“不熟 / 模糊 / 掌握”。系统会根据你的选择安排下次复习。</text>
      <view class="study-guide-actions">
        <text @click="startReview">开始今日学习</text>
      </view>
    </view>

    <view v-if="!reviewing" class="wrong-review-card">
      <view class="wrong-head">
        <view>
          <text class="wrong-card-title">过级错题复盘</text>
          <text class="wrong-card-desc">结果页和考试记录生成的错题会沉淀在这里，标记掌握后自动移出队列。</text>
        </view>
        <text class="wrong-count">{{ reviewQueue.length }}题</text>
      </view>
      <view v-if="reviewQueue.length === 0" class="wrong-empty">暂无过级错题，完成考试后可从结果页生成复习清单。</view>
      <view v-if="reviewQueue.length" class="wrong-bulk" @click="startWrongReview">开始逐题复盘</view>
    </view>

    <!-- 导入诗词 -->
    <view class="import-bar" v-if="!reviewing">
      <text @click="openImport">导入古诗集</text>
      <text @click="startReview">复习已学过的古诗（{{ dueList.length }}首）</text>
    </view>

    <!-- 背诵卡片 -->
    <view v-if="reviewing && currentCard" class="card-area">
      <view class="progress-track">
        <view class="progress-fill" :style="{ width: reviewProgress + '%' }"></view>
        <text>{{ reviewIndex + 1 }} / {{ reviewCards.length }}</text>
      </view>

      <view class="flip-card" :class="{ flipped: cardFlipped }" @click="cardFlipped = !cardFlipped">
        <view class="card-front">
          <text class="card-dynasty">{{ currentCard.dynasty }}</text>
          <text class="card-title">{{ currentCard.title }}</text>
          <text class="card-author">—— {{ currentCard.author }}</text>
          <text class="card-hint">点击翻转查看完整内容</text>
        </view>
        <view class="card-back">
          <text class="card-full-title">{{ currentCard.title }} · {{ currentCard.author }}</text>
          <text class="card-content">{{ currentCard.content }}</text>
          <text v-if="currentCard.translation" class="card-translation">译文：{{ currentCard.translation }}</text>
          <text v-if="currentCard.appreciation" class="card-appreciation">赏析：{{ currentCard.appreciation }}</text>
        </view>
      </view>

      <view v-if="cardFlipped" class="card-actions">
        <view class="action-btn forgot" @click="markCard('forgot')">
          <text>😐</text>
          <text>不熟</text>
          <text>本轮后再练</text>
        </view>
        <view class="action-btn vague" @click="markCard('vague')">
          <text>🤔</text>
          <text>模糊</text>
          <text>稍后再巩固</text>
        </view>
        <view class="action-btn known" @click="markCard('known')">
          <text>😊</text>
          <text>掌握</text>
          <text>7天后复习</text>
        </view>
      </view>

      <text v-else class="flip-hint">翻转卡片后再做选择</text>
    </view>

    <!-- 复习完成 -->
    <view v-if="reviewing && !currentCard" class="done-area">
      <text class="done-icon">🎉</text>
      <text class="done-title">今日学习完成！</text>
      <text class="done-desc">本次学习 {{ reviewHistory.length }} 首，其中掌握 {{ masteredCount }} 首，待巩固 {{ weakReviewCards.length }} 首</text>
      <text v-if="weakReviewCards.length" class="retry-btn" @click="restartWeakReview">继续学习薄弱诗词</text>
      <text class="back-btn" @click="reviewing = false">返回列表</text>
    </view>

    <!-- 非复习状态 — 教材列表 -->
    <view v-if="!reviewing">
      <view class="tabs">
        <view v-for="t in tabs" :key="t.key" :class="{ active: activeFilter === t.key }" @click="activeFilter = t.key">{{ t.label }}</view>
      </view>

      <view v-for="item in filteredPoems" :key="item.id" class="poem-row" @click="openPoemDetail(item)">
        <view>
          <text>{{ item.title }}</text>
          <text>{{ item.author }} · {{ item.dynasty }} · {{ poemStatusLabel(item) }}</text>
        </view>
        <text class="remove-btn" v-if="item.source === 'imported'" @click.stop="removePoem(item)">移除</text>
      </view>
    </view>

    <!-- 导入弹窗 -->
    <view v-if="showImport" class="modal-mask" @click="showImport = false">
      <view class="modal-card" @click.stop>
        <text class="modal-title">导入古诗集</text>
        <view class="modal-search">
          <input v-model="searchKeyword" placeholder="搜索诗集、年级或主题" @confirm="searchCollections" />
          <text @click="searchCollections">搜索</text>
        </view>
        <scroll-view scroll-y class="modal-list">
          <view v-for="collection in searchResults" :key="collection.id" class="search-item collection-item" @click="importCollection(collection)">
            <view>
              <text>{{ collection.name }}</text>
              <text>{{ collection.grade }} · {{ collection.theme }} · {{ collection.poems.length }}首</text>
              <text class="collection-preview">{{ collection.poems.map(poem => poem.title).join('、') }}</text>
            </view>
            <text v-if="!isCollectionImported(collection)" class="import-tag">导入诗集</text>
            <text v-else class="imported-tag">已导入</text>
          </view>
        </scroll-view>
      </view>
    </view>

    <view v-if="detailPoem" class="modal-mask" @click="detailPoem = null">
      <view class="poem-detail-card" @click.stop>
        <view class="detail-head">
          <view>
            <text class="detail-title">{{ detailPoem.title }} · {{ detailPoem.author }}</text>
            <text class="detail-dynasty">{{ detailPoem.dynasty }}</text>
          </view>
          <text class="detail-status">{{ poemStatusLabel(detailPoem) }}</text>
        </view>
        <scroll-view scroll-y class="poem-detail-body">
          <text class="detail-content">{{ detailPoem.content }}</text>
          <text v-if="detailPoem.translation" class="detail-section">译文：{{ detailPoem.translation }}</text>
          <text v-if="detailPoem.appreciation" class="detail-section muted">赏析：{{ detailPoem.appreciation }}</text>
        </scroll-view>
        <text class="detail-hint">点击空白处返回</text>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onLoad, onShow } from '@dcloudio/uni-app'
import { getUserArrayStorage, setUserStorage } from '../../utils/user-storage'

const showImport = ref(false)
const searchKeyword = ref('')
const reviewing = ref(false)
const cardFlipped = ref(false)
const reviewIndex = ref(0)
const reviewHistory = ref([])
const activeFilter = ref('all')
const reviewQueue = ref([])
const fromStudyEntry = ref(false)
const reviewCards = ref([])
const detailPoem = ref(null)

const tabs = [
  { key: 'all', label: '全部' },
  { key: 'due', label: '待复习' },
  { key: 'wrong', label: '过级错题' },
  { key: 'mastered', label: '已掌握' },
  { key: 'learning', label: '学习中' }
]

const stats = computed(() => [
  { key: 'due', value: dueList.value.length, label: '待学习', color: '#e87a5b' },
  { key: 'all', value: myPoems.value.length, label: '总背诵', color: '#C84A31' },
  { key: 'mastered', value: myPoems.value.filter(p => p.status === 'mastered').length, label: '已掌握', color: '#5f755f' },
  { key: 'wrong', value: reviewQueue.value.length, label: '过级错题', color: '#627487' }
])

// 本地教材（从古诗集批量导入 + 手动添加）
const myPoems = ref(loadMyPoems())

// 搜索池（从后端加载）
const poemBank = ref([])
const poemCollections = ref([])

const searchResults = ref([])
const importedIds = computed(() => myPoems.value.map(p => p.poemId))

const dueList = computed(() => {
  const now = Date.now()
  return myPoems.value.filter(p => {
    if (p.status === 'mastered') return false
    if (p.sameDayReview) return true
    return !p.nextReview || p.nextReview <= now
  }).sort((a, b) => Number(Boolean(b.sameDayReview)) - Number(Boolean(a.sameDayReview)) || (a.nextReview || 0) - (b.nextReview || 0))
})

const filteredPoems = computed(() => {
  if (activeFilter.value === 'due') return dueList.value
  if (activeFilter.value === 'wrong') return []
  if (activeFilter.value === 'mastered') return myPoems.value.filter(p => p.status === 'mastered')
  if (activeFilter.value === 'learning') return myPoems.value.filter(p => p.status === 'learning')
  return myPoems.value
})

const currentCard = computed(() => reviewCards.value[reviewIndex.value] || null)
const masteredCount = computed(() => reviewHistory.value.filter(r => r.result === 'known').length)
const latestReviewResult = computed(() => {
  const resultMap = new Map()
  reviewHistory.value.forEach(record => resultMap.set(record.id, record.result))
  return resultMap
})
const weakReviewCards = computed(() => reviewCards.value.filter(card => ['forgot', 'vague'].includes(latestReviewResult.value.get(card.id))))
const reviewProgress = computed(() => {
  if (!reviewCards.value.length) return 0
  return Math.min(((reviewIndex.value + 1) / reviewCards.value.length) * 100, 100)
})

function loadMyPoems() {
  const saved = getUserArrayStorage('reviewMyPoems')
  return Array.isArray(saved) ? saved : []
}

function createMyPoem(poemId, title, author, dynasty, content, translation, appreciation, status) {
  return {
    id: Date.now() + Math.random(),
    poemId,
    title,
    author,
    dynasty,
    content,
    translation,
    appreciation,
    status, // learning | mastered
    source: 'imported',
    reviewCount: 0,
    nextReview: null,
    interval: 0,
    sameDayReview: false,
    importedAt: Date.now()
  }
}

function searchCollections() {
  const kw = searchKeyword.value.trim()
  if (!kw) {
    searchResults.value = poemCollections
    return
  }
  searchResults.value = poemCollections.filter(collection =>
    collection.name.includes(kw) ||
    collection.grade.includes(kw) ||
    collection.theme.includes(kw) ||
    collection.poems.some(poem => poem.title.includes(kw) || poem.author.includes(kw) || poem.content.includes(kw))
  )
}

function openImport() {
  showImport.value = true
  searchCollections()
}

function isCollectionImported(collection) {
  return collection.poems.every(poem => importedIds.value.includes(poem.id))
}

function importCollection(collection) {
  const nextPoems = collection.poems.filter(poem => !importedIds.value.includes(poem.id))
  if (!nextPoems.length) return
  myPoems.value.push(...nextPoems.map(poem => createMyPoem(poem.id, poem.title, poem.author, poem.dynasty, poem.content, poem.translation, poem.appreciation, 'learning')))
  saveMyPoems()
  uni.showToast({ title: `已导入${nextPoems.length}首`, icon: 'success' })
}

function openPoemDetail(item) {
  detailPoem.value = item
}

function poemStatusLabel(poem) {
  if (poem.status === 'mastered') return '已掌握'
  if (poem.sameDayReview) return '待巩固'
  if (poem.nextReview && poem.nextReview > Date.now()) {
    const days = Math.max(1, Math.ceil((poem.nextReview - Date.now()) / (24 * 60 * 60 * 1000)))
    return days === 1 ? '明天复习' : `${days}天后复习`
  }
  return '待学习'
}

function importPoem(poem) {
  if (importedIds.value.includes(poem.id)) return
  myPoems.value.push(createMyPoem(poem.id, poem.title, poem.author, poem.dynasty, poem.content, poem.translation, poem.appreciation, 'learning'))
  saveMyPoems()
  uni.showToast({ title: '已导入', icon: 'success' })
}

function removePoem(item) {
  myPoems.value = myPoems.value.filter(p => p.id !== item.id)
  saveMyPoems()
}

function loadReviewQueue() {
  reviewQueue.value = getUserArrayStorage('levelReviewQueue')
}

function saveReviewQueue() {
  setUserStorage('levelReviewQueue', reviewQueue.value)
}

function queueItemKey(item, index) {
  return item.id || item.questionId || `${item.mode || 'level'}-${index}`
}

function typeName(type) {
  return ({ choice: '选择', fill: '填空', judge: '判断', match: '连线', select12: '12字选填', image: '图片匹配', translation: '中英译文', pinyin: '拼音补全' }[type] || '综合题')
}

function moduleName(mode) {
  return ({ poetry: '闲来寻诗韵', prose: '漫步拾文趣', overseas: '诗词传海外' }[mode] || '诗词过级')
}

function markWrongResolved(item, index) {
  const key = queueItemKey(item, index)
  reviewQueue.value = reviewQueue.value.filter((record, recordIndex) => queueItemKey(record, recordIndex) !== key)
  saveReviewQueue()
  uni.showToast({ title: '已标记掌握', icon: 'success' })
}

function retryWrong(item) {
  uni.navigateTo({ url: `/pages/level/exam?mode=${item.mode || 'poetry'}` })
}

function startWrongReview() {
  if (!reviewQueue.value.length) {
    uni.showToast({ title: '暂无过级错题', icon: 'none' })
    return
  }
  const item = reviewQueue.value[0]
  uni.showModal({
    title: item.source || moduleName(item.mode),
    content: `${item.question || item.content || '复习本级薄弱题型'}\n` + `正确答案：${item.correctAnswer || '按复习清单提示完成'}`,
    confirmText: '已掌握',
    cancelText: '继续保留',
    success: (res) => {
      if (res.confirm) markWrongResolved(item, 0)
    }
  })
}

function startReview() {
  if (!dueList.value.length) {
    uni.showToast({ title: '当前没有待学习的诗词', icon: 'none' })
    return
  }
  reviewing.value = true
  reviewIndex.value = 0
  reviewCards.value = [...dueList.value]
  cardFlipped.value = false
  reviewHistory.value = []
}

function markCard(result) {
  const card = currentCard.value
  if (!card) return
  reviewHistory.value.push({ id: card.id, title: card.title, result })

  const intervals = { forgot: 1, vague: 3, known: 7 }
  const addDays = intervals[result]
  card.reviewCount++
  card.interval = addDays
  card.nextReview = Date.now() + addDays * 24 * 60 * 60 * 1000
  card.status = result === 'known' ? 'mastered' : 'learning'
  card.sameDayReview = result !== 'known'

  saveMyPoems()

  cardFlipped.value = false
  setTimeout(() => {
    reviewIndex.value++
  }, 200)
}

function restartWeakReview() {
  const cards = weakReviewCards.value
  if (!cards.length) return
  reviewCards.value = [...cards]
  reviewIndex.value = 0
  cardFlipped.value = false
}

function saveMyPoems() {
  setUserStorage('reviewMyPoems', myPoems.value)
}

onLoad((query = {}) => {
  fromStudyEntry.value = query.study === '1'
  if (query.import === '1') {
    showImport.value = true
    searchCollections()
  }
})

onShow(loadReviewQueue)
</script>

<style lang="scss" scoped>
.page { min-height: 100vh; background: #F5F0E8; padding: 88rpx 24rpx 180rpx; box-sizing: border-box; }

.head, .summary view, .poem-row, .card-area, .done-area, .modal-card {
  background: #fff; border: 1rpx solid #E0D8CD; border-radius: 28rpx;
  padding: 26rpx; margin-bottom: 18rpx; box-shadow: 0 10rpx 26rpx rgba(74,59,50,.06);
}

.head text { display: block; }
.head text:first-child { font-size: 38rpx; font-weight: 900; }
.head text:last-child { margin-top: 8rpx; color: #7A6E64; font-size: 24rpx; }

.summary { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12rpx; }
.summary view { text-align: center; padding: 20rpx 6rpx; }
.summary text:first-child { display: block; font-size: 32rpx; font-weight: 900; }
.summary text:last-child { display: block; margin-top: 6rpx; color: #A09387; font-size: 20rpx; }

.study-guide-card { margin-bottom: 18rpx; padding: 28rpx; border-radius: 30rpx; background: linear-gradient(135deg,#26362D,#5F755F); box-shadow: 0 12rpx 30rpx rgba(74,59,50,.1); }
.study-guide-title,.study-guide-desc { display: block; }
.study-guide-title { color: #F5EDE0; font-size: 33rpx; font-weight: 900; }
.study-guide-desc { margin-top: 10rpx; color: rgba(245,237,224,.78); font-size: 24rpx; line-height: 1.55; }
.study-guide-actions { display: flex; justify-content: center; margin-top: 22rpx; }
.study-guide-actions text { width: 420rpx; max-width: 100%; height: 74rpx; border-radius: 22rpx; background: #F5EDE0; color: #26362D; text-align: center; line-height: 74rpx; font-size: 25rpx; font-weight: 900; }

.wrong-review-card { margin-bottom: 18rpx; padding: 26rpx; border-radius: 28rpx; background: #3f4e5d; box-shadow: 0 10rpx 26rpx rgba(74,59,50,.08); }
.wrong-head { display: flex; align-items: center; justify-content: space-between; gap: 20rpx; }
.wrong-card-title,.wrong-card-desc,.wrong-source,.wrong-question,.wrong-answer,.wrong-explain { display: block; }
.wrong-card-title { color: #F5EDE0; font-size: 31rpx; font-weight: 900; }
.wrong-card-desc { margin-top: 8rpx; color: rgba(245,237,224,.72); font-size: 23rpx; line-height: 1.5; }
.wrong-count { flex-shrink: 0; padding: 10rpx 16rpx; border-radius: 999rpx; background: rgba(255,255,255,.16); color: #F5EDE0; font-size: 22rpx; font-weight: 900; }
.wrong-empty { margin-top: 20rpx; padding: 22rpx; border-radius: 22rpx; background: rgba(255,255,255,.12); color: rgba(245,237,224,.74); font-size: 24rpx; text-align: center; }
.wrong-row { margin-top: 18rpx; padding: 22rpx; border-radius: 24rpx; background: rgba(255,255,255,.94); }
.wrong-source { color: #C84A31; font-size: 25rpx; font-weight: 900; }
.wrong-question { margin-top: 10rpx; color: #4A3B32; font-size: 27rpx; font-weight: 900; line-height: 1.55; }
.wrong-answer { margin-top: 8rpx; color: #5f755f; font-size: 24rpx; }
.wrong-explain { margin-top: 8rpx; color: #7A6E64; font-size: 23rpx; line-height: 1.5; }
.wrong-actions { display: flex; gap: 12rpx; margin-top: 18rpx; }
.wrong-actions text { flex: 1; height: 66rpx; border-radius: 20rpx; text-align: center; line-height: 66rpx; font-size: 24rpx; font-weight: 900; }
.wrong-actions text:first-child { background: #EDE8E0; color: #4A3B32; }
.wrong-actions text:last-child { background: #C84A31; color: #F5EDE0; }
.wrong-bulk { margin-top: 18rpx; height: 72rpx; border-radius: 22rpx; background: #F5EDE0; color: #3f4e5d; text-align: center; line-height: 72rpx; font-size: 26rpx; font-weight: 900; }

.import-bar { display: flex; gap: 12rpx; margin-bottom: 18rpx; }
.import-bar text { flex: 1; height: 80rpx; border-radius: 999rpx; text-align: center; line-height: 80rpx; font-weight: 800; font-size: 26rpx; }
.import-bar text:first-child { background: #EDE8E0; color: #C84A31; border: 2rpx solid #d4d9e0; }
.import-bar text:last-child { background: #C84A31; color: #F5EDE0; }

.tabs { display: flex; gap: 12rpx; margin-bottom: 18rpx; flex-wrap: wrap; }
.tabs view { padding: 14rpx 20rpx; border-radius: 999rpx; background: #fff; color: #7A6E64; font-size: 24rpx; }
.tabs .active { background: #C84A31; color: #F5EDE0; }

.poem-row { display: flex; align-items: center; justify-content: space-between; }
.poem-row view text { display: block; }
.poem-row view text:first-child { font-size: 29rpx; font-weight: 900; }
.poem-row view text:last-child { margin-top: 6rpx; color: #A09387; font-size: 22rpx; }
.remove-btn { color: #a64b42; font-size: 24rpx; }

.card-area { position: relative; padding: 18rpx 26rpx 36rpx; overflow: visible; }
.progress-track { height: 8rpx; border-radius: 999rpx; background: #E0D8CD; margin-bottom: 20rpx; position: relative; }
.progress-fill { height: 100%; border-radius: 999rpx; background: #C84A31; transition: width .3s; }
.progress-track text { position: absolute; top: -28rpx; right: 0; color: #A09387; font-size: 22rpx; }

.flip-card { min-height: 620rpx; margin-bottom: 26rpx; border-radius: 24rpx; perspective: 1000rpx; position: relative; cursor: pointer; }
.card-front, .card-back {
  position: absolute; top: 0; left: 0; right: 0; min-height: 620rpx;
  border-radius: 24rpx; padding: 36rpx; display: flex; flex-direction: column;
  align-items: center; justify-content: center;
  box-sizing: border-box;
  backface-visibility: hidden; transition: transform .4s;
}
.card-front { background: linear-gradient(135deg, #C84A31, #7B8FA8); color: #F5EDE0; z-index: 2; transform: rotateY(0); }
.card-back { align-items: stretch; justify-content: flex-start; background: #F5F0E8; border: 2rpx solid #d4d9e0; transform: rotateY(180deg); }
.flip-card.flipped .card-front { transform: rotateY(180deg); }
.flip-card.flipped .card-back { transform: rotateY(0); z-index: 3; }
.card-dynasty { font-size: 22rpx; opacity: .7; margin-bottom: 12rpx; }
.card-title { font-size: 44rpx; font-weight: 900; margin-bottom: 14rpx; }
.card-author { font-size: 28rpx; opacity: .85; }
.card-hint { margin-top: 40rpx; font-size: 22rpx; opacity: .5; }
.card-full-title { font-size: 30rpx; font-weight: 900; color: #4A3B32; margin-bottom: 16rpx; text-align: center; }
.card-content { font-size: 30rpx; color: #4A3B32; line-height: 1.8; text-align: center; margin-bottom: 18rpx; }
.card-translation { font-size: 24rpx; color: #7A6E64; line-height: 1.6; text-align: left; margin-bottom: 10rpx; }
.card-appreciation { font-size: 24rpx; color: #A09387; line-height: 1.6; text-align: left; font-style: italic; }

.card-actions { display: flex; gap: 16rpx; margin-top: 20rpx; }
.card-actions .action-btn { flex: 1; padding: 24rpx 12rpx; border-radius: 22rpx; text-align: center; border: 3rpx solid transparent; }
.action-btn text { display: block; }
.action-btn text:first-child { font-size: 38rpx; margin-bottom: 8rpx; }
.action-btn text:nth-child(2) { font-size: 28rpx; font-weight: 900; margin-bottom: 4rpx; }
.action-btn text:last-child { font-size: 20rpx; color: #A09387; }
.action-btn.forgot { background: #fef0ed; border-color: #e0b4a8; color: #9a5a4f; }
.action-btn.vague { background: #fef9ee; border-color: #d4ba8a; color: #8a6a3c; }
.action-btn.known { background: #edf5ec; border-color: #9cb89a; color: #4f7a5a; }
.action-btn:active { transform: scale(.97); }

.flip-hint { display: block; margin-top: 16rpx; text-align: center; color: #b5afa5; font-size: 24rpx; }

.done-area { text-align: center; padding: 60rpx 26rpx; }
.done-icon { font-size: 88rpx; }
.done-title { display: block; margin-top: 18rpx; font-size: 36rpx; font-weight: 900; }
.done-desc { display: block; margin-top: 8rpx; color: #7A6E64; font-size: 26rpx; }
.retry-btn { display: inline-block; margin-top: 30rpx; margin-right: 14rpx; height: 72rpx; padding: 0 48rpx; border-radius: 999rpx; background: #5F755F; color: #F5EDE0; line-height: 72rpx; font-weight: 900; }
.back-btn { display: inline-block; margin-top: 30rpx; height: 72rpx; padding: 0 48rpx; border-radius: 999rpx; background: #C84A31; color: #F5EDE0; line-height: 72rpx; font-weight: 900; }

.modal-mask { position: fixed; top: 0; left: 0; right: 0; bottom: 0; z-index: 100; background: rgba(0,0,0,.45); display: flex; align-items: flex-end; justify-content: center; }
.modal-card { width: 100%; max-height: 70vh; border-radius: 34rpx 34rpx 0 0; margin-bottom: 0; display: flex; flex-direction: column; }
.modal-title { font-size: 32rpx; font-weight: 900; margin-bottom: 18rpx; }
.modal-search { display: flex; gap: 12rpx; margin-bottom: 16rpx; }
.modal-search input { flex: 1; height: 64rpx; background: #F5F0E8; border-radius: 999rpx; padding: 0 20rpx; font-size: 26rpx; }
.modal-search text { height: 64rpx; line-height: 64rpx; padding: 0 24rpx; border-radius: 999rpx; background: #C84A31; color: #F5EDE0; font-size: 24rpx; }
.modal-list { flex: 1; min-height: 300rpx; }
.search-item { display: flex; align-items: center; justify-content: space-between; padding: 20rpx 10rpx; border-top: 1rpx solid #E0D8CD; }
.search-item view text { display: block; }
.search-item view text:first-child { font-size: 28rpx; font-weight: 900; }
.search-item view text:last-child { margin-top: 4rpx; color: #A09387; font-size: 22rpx; }
.collection-item { align-items: flex-start; gap: 18rpx; }
.collection-item view { flex: 1; min-width: 0; }
.collection-preview { margin-top: 8rpx !important; color: #7A6E64 !important; font-size: 23rpx !important; line-height: 1.4; }
.import-tag { padding: 8rpx 16rpx; border-radius: 999rpx; background: #C84A31; color: #F5EDE0; font-size: 22rpx; }
.imported-tag { padding: 8rpx 16rpx; border-radius: 999rpx; background: #d4d9e0; color: #A09387; font-size: 22rpx; }

.poem-detail-card { width: 100%; max-height: 78vh; padding: 30rpx 28rpx 26rpx; border-radius: 34rpx 34rpx 0 0; background: #fff; box-sizing: border-box; }
.detail-head { display: flex; align-items: flex-start; justify-content: space-between; gap: 18rpx; margin-bottom: 18rpx; }
.detail-head view { flex: 1; min-width: 0; }
.detail-title,.detail-dynasty,.detail-content,.detail-section,.detail-hint { display: block; }
.detail-title { color: #4A3B32; font-size: 34rpx; font-weight: 900; line-height: 1.4; }
.detail-dynasty { margin-top: 6rpx; color: #A09387; font-size: 23rpx; }
.detail-status { flex-shrink: 0; padding: 10rpx 16rpx; border-radius: 999rpx; background: #edf5ec; color: #4f7a5a; font-size: 22rpx; font-weight: 900; }
.poem-detail-body { max-height: 54vh; }
.detail-content { padding: 28rpx 22rpx; border-radius: 24rpx; background: #F5F0E8; color: #4A3B32; font-size: 31rpx; line-height: 1.9; text-align: center; }
.detail-section { margin-top: 18rpx; color: #6B5F55; font-size: 25rpx; line-height: 1.65; }
.detail-section.muted { color: #8D8074; }
.detail-hint { margin-top: 18rpx; color: #B4A89B; font-size: 22rpx; text-align: center; }
</style>
