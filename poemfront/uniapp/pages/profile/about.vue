<template>
  <scroll-view scroll-y class="page">
    <view class="hero-card">
      <text class="hero-kicker">关于诗达人</text>
      <text class="hero-title">诗词学习与创作成长系统</text>
      <text class="hero-desc">围绕背诵、飞花令、猜诗、创作、赛事、地图和社区互动，形成可记录、可复盘、可激励的学习闭环。</text>
      <view class="version-row">
        <view v-for="item in versionStats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="section-card" v-for="item in sections" :key="item.title" @click="handleSection(item)">
      <view>
        <text class="section-title">{{ item.title }}</text>
        <text class="section-desc">{{ item.desc }}</text>
      </view>
      <text class="section-action">{{ item.action }}</text>
    </view>

    <view class="section-card roadmap-card">
      <view class="card-head">
        <view>
          <text class="section-title">版本路线</text>
          <text class="section-desc">当前版本继续补齐 P1/P2 页面功能深度。</text>
        </view>
      </view>
      <view v-for="item in roadmap" :key="item.name" class="roadmap-item">
        <text>{{ item.name }}</text>
        <view><view :style="{ width: `${item.progress}%` }"></view></view>
        <text>{{ item.progress }}%</text>
      </view>
    </view>

    <view class="feedback-card">
      <text class="section-title">意见反馈</text>
      <text class="section-desc">提交后会生成本地记录，便于继续跟踪处理状态。</text>
      <textarea v-model="feedback" placeholder="告诉我们你的建议、问题或页面体验" />
      <view class="feedback-actions">
        <view class="ghost-btn" @click="copyServiceEmail">复制客服邮箱</view>
        <view class="primary-btn" @click="submit">提交反馈</view>
      </view>
    </view>

    <view v-for="item in feedbacks" :key="item.id" class="feedback-item">
      <text>{{ item.content }}</text>
      <text>{{ item.status }} · {{ item.time }}</text>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'

const feedback = ref('')
const feedbacks = ref([])

const sections = [
  { title: 'APP介绍', desc: '背诵、竞技、创作、赛事、地图与社区构建学习闭环', action: '查看', type: 'intro' },
  { title: '使用说明', desc: '从首页进入训练，从过级专区完成测评，从个人中心管理记录与权益', action: '指南', type: 'guide' },
  { title: '联系客服', desc: '客服邮箱 service@shidaren.app，工作日 9:00-18:00', action: '复制', type: 'service' },
  { title: '隐私政策', desc: '严格保护用户资料、学习记录、实名赛事信息与互动内容', action: '阅读', type: 'privacy' },
  { title: '用户协议', desc: '说明账号、内容发布、赛事报名、文旅权益等使用规则', action: '阅读', type: 'terms' }
]

const roadmap = [
  { name: '核心训练', progress: 0 },
  { name: '地图与文旅', progress: 0 },
  { name: '个人中心', progress: 0 },
  { name: '赛事与社区', progress: 0 }
]

const versionStats = computed(() => [
  { label: '版本', value: '3.0' },
  { label: '功能区', value: 7 },
  { label: '页面', value: 39 },
  { label: '服务模块', value: 14 }
])

const defaultFeedbacks = []

const handleSection = (item) => {
  if (item.type === 'service') {
    copyServiceEmail()
    return
  }
  uni.showModal({ title: item.title, content: item.desc, showCancel: false })
}

const copyServiceEmail = () => {
  uni.setClipboardData({ data: 'service@shidaren.app', success: () => uni.showToast({ title: '客服邮箱已复制', icon: 'none' }) })
}

const submit = () => {
  const content = feedback.value.trim()
  if (!content) {
    uni.showToast({ title: '请输入反馈内容', icon: 'none' })
    return
  }
  feedbacks.value.unshift({ id: Date.now(), content, status: '已提交', time: '刚刚' })
  feedback.value = ''
  uni.setStorageSync('aboutFeedbacks', feedbacks.value)
  uni.showToast({ title: '反馈已提交', icon: 'success' })
}

onMounted(() => {
  const local = uni.getStorageSync('aboutFeedbacks')
  feedbacks.value = Array.isArray(local) && local.length ? local : defaultFeedbacks
})
</script>

<style scoped lang="scss">
.page { min-height: 100vh; background: #f5f0e8; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.hero-card,.section-card,.feedback-card,.feedback-item { background: rgba(255,255,255,.94); border: 1rpx solid #e0d8cd; border-radius: 30rpx; padding: 28rpx; margin-bottom: 18rpx; box-shadow: 0 10rpx 26rpx rgba(74,59,50,.06); }
.hero-card { background: linear-gradient(135deg,#3f4e5d,#9a6b46); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.version-row text,.section-title,.section-desc,.section-action,.roadmap-item text,.feedback-item text { display: block; }
.hero-kicker { color: rgba(255,255,255,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 44rpx; line-height: 1.25; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.65; }
.version-row { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12rpx; margin-top: 26rpx; }
.version-row view { padding: 16rpx 6rpx; border-radius: 20rpx; background: rgba(255,255,255,.15); text-align: center; }
.version-row text:first-child { font-size: 30rpx; font-weight: 900; }
.version-row text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.72); font-size: 20rpx; }
.section-card { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.section-card > view { flex: 1; min-width: 0; }
.section-title { font-size: 30rpx; font-weight: 900; }
.section-desc { margin-top: 8rpx; color: #7a6e64; font-size: 24rpx; line-height: 1.55; }
.section-action { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: #ede2d4; color: #8e3f2b; font-size: 23rpx; font-weight: 900; }
.roadmap-card { display: block; }
.roadmap-item { display: grid; grid-template-columns: 150rpx 1fr 80rpx; align-items: center; gap: 14rpx; margin-top: 18rpx; }
.roadmap-item text:first-child { color: #3d2817; font-size: 24rpx; font-weight: 900; }
.roadmap-item > view { height: 14rpx; border-radius: 999rpx; background: #ede2d4; overflow: hidden; }
.roadmap-item > view view { height: 100%; background: linear-gradient(90deg,#8e3f2b,#d69861); }
.roadmap-item text:last-child { color: #8e3f2b; text-align: right; font-size: 22rpx; font-weight: 900; }
.feedback-card textarea { width: 100%; min-height: 180rpx; background: #f5f0e8; border-radius: 22rpx; padding: 18rpx; box-sizing: border-box; margin-top: 16rpx; font-size: 26rpx; }
.feedback-actions { display: flex; gap: 14rpx; margin-top: 16rpx; }
.primary-btn,.ghost-btn { flex: 1; height: 76rpx; border-radius: 999rpx; text-align: center; line-height: 76rpx; font-weight: 900; }
.primary-btn { background: #8e3f2b; color: #fff8e8; }
.ghost-btn { background: #3f4e5d; color: #fff8e8; }
.feedback-item text:first-child { color: #3d2817; font-size: 26rpx; font-weight: 900; }
.feedback-item text:last-child { margin-top: 8rpx; color: #7a6e64; font-size: 23rpx; }
</style>
