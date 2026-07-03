<template>
  <view class="level-page">
    <scroll-view scroll-y class="level-scroll">
      <view class="top-more" @click="drawerOpen = true">···</view>

      <view class="card">
        <text class="section-title">选择过级版本</text>
        <view class="module-list">
          <view v-for="item in modules" :key="item.id" class="module-card" :class="{ active: activeMode === item.id }" @tap="activeMode = item.id">
            <view class="module-head">
              <view>
                <text class="module-title">{{ item.name }}</text>
                <text class="module-desc">{{ item.desc }}</text>
              </view>
              <text class="module-pass">{{ item.passScore }}分过</text>
            </view>
            <view class="module-meta">
              <text v-for="tag in item.tags" :key="tag">{{ tag }}</text>
            </view>
            <view class="module-actions">
              <view class="ghost-btn" @tap.stop="goReview(item.id)">先学习</view>
              <view class="primary-mini" @tap.stop="startExam(item.id)">开始考试</view>
            </view>
          </view>
        </view>
      </view>

      <FoldSection id="study" title="学古诗入口" icon="📚" summary="每天背一组古诗，稳步完成过级积累">
        <view class="study-grid">
          <view v-for="item in studyStats" :key="item.label" class="study-stat">
            <text>{{ item.value }}</text>
            <text>{{ item.label }}</text>
          </view>
        </view>
        <view class="study-actions">
          <view class="study-secondary" @tap="goStudyImport">导入古诗教材</view>
          <view class="study-primary" @tap="goStudy">开始学习</view>
        </view>
      </FoldSection>

      <FoldSection id="latest" title="最近一次考试" icon="📝" :summary="latestSummary">
        <view class="latest-body">
          <view>
            <text class="latest-score">{{ latestExam.score ?? '--' }}</text>
            <text class="latest-label">{{ latestExam.passed ? '已通过' : '待提升' }}</text>
          </view>
          <view class="latest-actions">
            <view class="ghost-btn" @tap="goReview()">复习清单</view>
            <view class="primary-mini" @tap="startExam(activeMode)">继续过级</view>
          </view>
        </view>
      </FoldSection>

      <SideDrawer :visible="drawerOpen" @close="drawerOpen = false">
        <view class="drawer-menu">
          <view class="drawer-item" @click="goHistory(); drawerOpen = false"><text>📜</text><text>考试记录</text></view>
          <view class="drawer-item" @click="goReview(); drawerOpen = false"><text>📝</text><text>复习清单</text></view>
        </view>
      </SideDrawer>
    </scroll-view>
    <MobileShell />
  </view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import MobileShell from '../../components/MobileShell.vue'
import FoldSection from '../../components/FoldSection.vue'
import SideDrawer from '../../components/SideDrawer.vue'
import { getLevelProfile } from '../../services/level'
import { getUserArrayStorage, getUserStorage } from '../../utils/user-storage'

const activeMode = ref('poetry')
const latestExam = ref({})
const examHistory = ref([])
const reviewQueue = ref([])
const certificates = ref([])
const profile = ref(null)
const studyPoems = ref([])
const drawerOpen = ref(false)

const modules = [
  { id: 'poetry', name: '闲来寻诗韵', desc: '古诗词背诵、名句填空、作者与背景辨析。', passScore: 80, tags: ['诗词版', '基础到进阶', '适合日常过级'] },
  { id: 'prose', name: '漫步拾文趣', desc: '诗文理解、译意匹配、篇章赏析与文化常识。', passScore: 80, tags: ['诗文版', '理解表达', '适合综合提升'] },
  { id: 'overseas', name: '诗词传海外', desc: '拼音、译文和图像匹配，降低留学生入门门槛。', passScore: 70, tags: ['留学生版', '中英辅助', '适合海外学习'] }
]

const heroStats = computed(() => [
  { label: '累计考试', value: examHistory.value.length },
  { label: '待复习错题', value: reviewQueue.value.length },
  { label: '证书数量', value: certificates.value.length }
])

const studyStats = computed(() => {
  const now = Date.now()
  const dueCount = studyPoems.value.filter(item => item.status !== 'mastered' && (!item.nextReview || item.nextReview <= now)).length
  return [
    { label: '今日待学', value: dueCount || studyPoems.value.length || 3 },
    { label: '教材诗词', value: studyPoems.value.length || 3 },
    { label: '已掌握', value: studyPoems.value.filter(item => item.status === 'mastered').length }
  ]
})

const activeModule = computed(() => modules.find(item => item.id === activeMode.value) || modules[0])
const passedCount = computed(() => examHistory.value.filter(item => item.passed).length)
const highestScore = computed(() => examHistory.value.length ? Math.max(...examHistory.value.map(item => Number(item.score || 0))) : '--')
const estimateLevel = computed(() => Math.max(1, Math.min(9, passedCount.value + 1)))
const progressState = computed(() => reviewQueue.value.length ? '需要复盘' : '可以考试')
const latestSummary = computed(() => latestExam.value.score ? `${latestExam.value.score}分${latestExam.value.passed ? '·已通过' : ''}` : '暂无记录')

const progressCards = computed(() => [
  { label: '已通过', value: passedCount.value },
  { label: '最高分', value: highestScore.value },
  { label: '下一版本', value: activeModule.value.name }
])

const normalizeHistory = () => {
  const history = getUserArrayStorage('levelExamHistory')
  const latest = getUserStorage('levelExamLatest', null)
  const list = Array.isArray(history) ? history : []
  latestExam.value = latest || list[0] || {}
  const merged = latest ? [latest, ...list] : list
  const seen = new Set()
  examHistory.value = merged.filter(item => {
    const id = item.id || `${item.mode || 'level'}-${item.createdAt || item.score}`
    if (seen.has(id)) return false
    seen.add(id)
    return true
  })
}

const loadLocalState = () => {
  normalizeHistory()
  reviewQueue.value = getUserArrayStorage('levelReviewQueue')
  certificates.value = getUserArrayStorage('levelCertificates')
  studyPoems.value = getUserArrayStorage('reviewMyPoems')
}

const loadProfile = async () => {
  try {
    const data = await getLevelProfile({ loading: false, showError: false })
    profile.value = data?.data || data
  } catch (e) { profile.value = null }
}

const startExam = (mode = activeMode.value) => {
  const targetMode = typeof mode === 'string' ? mode : activeMode.value
  uni.navigateTo({ url: `/pages/level/exam?mode=${targetMode}` })
}

const goReview = (mode = activeMode.value) => {
  const targetMode = typeof mode === 'string' ? mode : activeMode.value
  uni.navigateTo({ url: `/pages/level/review?mode=${targetMode}&study=1` })
}

const goStudy = () => uni.navigateTo({ url: `/pages/level/review?mode=${activeMode.value}&study=1` })
const goStudyImport = () => uni.navigateTo({ url: `/pages/level/review?mode=${activeMode.value}&study=1&import=1` })
const goHistory = () => uni.navigateTo({ url: '/pages/level/history' })

onShow(() => {
  loadLocalState()
  loadProfile()
})
</script>

<style lang="scss" scoped>
.level-page { min-height: 100vh; background: #f5f0e8; color: #4a3b32; }
.level-scroll { height: 100vh; box-sizing: border-box; padding: 28rpx 28rpx 128rpx; position: relative; }
.hero-card,.card,.module-card,.study-card { border-radius: 34rpx; box-shadow: 0 16rpx 42rpx rgba(74,59,50,.08); }
.hero-card { padding: 40rpx 32rpx; background: linear-gradient(135deg,#4a3b32,#c84a31); overflow: hidden; }
.hero-kicker { color: rgba(245,237,224,.75); font-size: 24rpx; display: block; }
.hero-title { margin-top: 12rpx; color: #f5ede0; font-size: 46rpx; font-weight: 900; line-height: 1.22; display: block; }
.hero-grid { display: flex; gap: 12rpx; margin-top: 30rpx; }
.hero-item { flex: 1; padding: 20rpx 8rpx; border-radius: 24rpx; background: rgba(255,255,255,.14); text-align: center; }
.hero-item text:first-child { color: #f5ede0; font-size: 34rpx; font-weight: 900; display: block; }
.hero-item text:last-child { margin-top: 6rpx; color: rgba(245,237,224,.68); font-size: 21rpx; display: block; }
.card { margin-top: 24rpx; padding: 30rpx; background: rgba(255,255,255,.94); }
.section-head { display: flex; align-items: center; justify-content: space-between; }
.section-title { color: #4A3B32; font-size: 28rpx; font-weight: 900; display: block; }
.state-pill { padding: 8rpx 20rpx; border-radius: 999rpx; background: #E9EDF3; color: #627487; font-size: 22rpx; font-weight: 900; }
.progress-grid { display: flex; gap: 12rpx; margin-top: 20rpx; }
.progress-item { flex: 1; padding: 14rpx 6rpx; border-radius: 18rpx; background: #f8f5ef; text-align: center; }
.progress-item text:first-child { color: #C84A31; font-size: 28rpx; font-weight: 900; display: block; }
.progress-item text:last-child { margin-top: 4rpx; color: #7A6E64; font-size: 20rpx; display: block; }
.module-list { display: flex; flex-direction: column; gap: 14rpx; margin-top: 20rpx; }
.module-card { padding: 22rpx 24rpx; background: rgba(255,255,255,.94); }
.module-card.active { border: 2rpx solid #C84A31; }
.module-head { display: flex; align-items: center; justify-content: space-between; }
.module-title { font-size: 26rpx; font-weight: 900; color: #4A3B32; display: block; }
.module-desc { font-size: 21rpx; color: #7A6E64; margin-top: 4rpx; display: block; }
.module-pass { padding: 6rpx 14rpx; border-radius: 12rpx; background: #E7EFE5; color: #6B8F71; font-size: 20rpx; font-weight: 900; }
.module-meta { display: flex; gap: 8rpx; margin-top: 10rpx; }
.module-meta text { font-size: 18rpx; color: #7A6E64; padding: 2rpx 10rpx; background: #f0e8dc; border-radius: 8rpx; }
.module-actions { display: flex; gap: 12rpx; margin-top: 14rpx; }
.ghost-btn { padding: 12rpx 24rpx; border-radius: 20rpx; background: #f5f0e8; color: #4A3B32; font-size: 24rpx; font-weight: 800; }
.primary-mini { padding: 12rpx 24rpx; border-radius: 20rpx; background: #C84A31; color: #fff; font-size: 24rpx; font-weight: 800; }
.study-grid { display: flex; gap: 12rpx; margin-top: 16rpx; }
.study-stat { flex: 1; padding: 14rpx 6rpx; border-radius: 18rpx; background: #f8f5ef; text-align: center; }
.study-stat text:first-child { color: #C84A31; font-size: 28rpx; font-weight: 900; display: block; }
.study-stat text:last-child { margin-top: 4rpx; color: #7A6E64; font-size: 20rpx; display: block; }
.study-actions { display: flex; gap: 12rpx; margin-top: 16rpx; }
.study-secondary { flex: 1; padding: 16rpx; border-radius: 20rpx; background: #f5f0e8; text-align: center; font-size: 26rpx; font-weight: 800; color: #4A3B32; }
.study-primary { flex: 1; padding: 16rpx; border-radius: 20rpx; background: #C84A31; text-align: center; font-size: 26rpx; font-weight: 800; color: #fff; }
.latest-body { display: flex; align-items: center; justify-content: space-between; margin-top: 16rpx; }
.latest-score { font-size: 48rpx; font-weight: 900; color: #4A3B32; display: block; }
.latest-label { font-size: 22rpx; color: #7A6E64; display: block; margin-top: 4rpx; }
.latest-actions { display: flex; gap: 12rpx; }
.top-more { position: absolute; top: 12rpx; right: 28rpx; width: 56rpx; height: 56rpx; border-radius: 18rpx; background: rgba(74,59,50,0.12); text-align: center; line-height: 46rpx; font-size: 30rpx; color: #4A3B32; font-weight: 900; z-index: 10; }
.drawer-menu { display: flex; flex-direction: column; gap: 16rpx; }
.drawer-item { display: flex; align-items: center; gap: 20rpx; padding: 24rpx; border-radius: 20rpx; background: #fff; }
.drawer-item text:last-child { font-size: 28rpx; font-weight: 800; color: #4A3B32; }
</style>
