<template>
  <view class="create-page">
    <view class="top-bar">
      <view class="back-btn" @click="goBack">‹</view>
      <text class="page-title">诗词创作</text>
      <view class="save-btn" @click="savePoem">保存</view>
    </view>

    <view class="main-box">
      <view class="input-group">
        <text class="label">主题</text>
        <input v-model="theme" class="theme-input" placeholder="春天、月亮、友情..." />
      </view>

      <view class="template-chips">
        <view v-for="tpl in templates" :key="tpl.id"
          class="chip" :class="{ active: selectedTemplate.id === tpl.id }"
          @click="selectTemplate(tpl)">{{ tpl.name }}</view>
      </view>

      <view class="poem-box">
        <textarea v-model="myPoem" class="poem-textarea"
          :placeholder="selectedTemplate.pattern ? selectedTemplate.pattern.join('\n') : '写下你的诗句...'" />
        <view class="count-row">
          <text>{{ charCount }} 字 · {{ lineCount }} 行</text>
          <text class="small-btn" :class="{ disabled: isGenerating || !theme }" @click="generateWithAI">
            {{ isGenerating ? '生成中...' : 'AI 灵感' }}
          </text>
        </view>
      </view>

      <view v-if="aiSuggestion" class="ai-result">
        <text class="ai-poem">{{ aiSuggestion.poem }}</text>
        <view class="ai-actions">
          <text @click="useAISuggestion">使用</text>
          <text @click="regenerate">换一个</text>
        </view>
      </view>

      <view class="publish-row">
        <view class="publish-btn" :class="{ disabled: !myPoem }" @click="publishPoem()">发布作品</view>
      </view>
    </view>

    <view class="side-dock">
      <view class="dock-item" @click="goMyCreations">
        <text class="dock-icon">✍️</text>
        <text>我的创作</text>
      </view>
      <view class="dock-item" @click="runFullReview">
        <text class="dock-icon">⭐</text>
        <text>评分</text>
      </view>
      <view class="dock-item" @click="clearAll">
        <text class="dock-icon">🗑</text>
        <text>清空</text>
      </view>
    </view>

    <view v-if="scoreResult" class="score-modal" @click="scoreResult = null">
      <view class="score-card" @click.stop>
        <text class="score-title">AI 评分</text>
        <view class="score-circle"><text class="score-num">{{ scoreResult.total }}</text></view>
        <view v-for="item in scoreResult.items" :key="item.label" class="score-row">
          <text>{{ item.label }}</text>
          <text>{{ item.value }}分</text>
        </view>
        <text class="score-close" @click="scoreResult = null">关闭</text>
      </view>
    </view>
  </view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { generateCreationWithAI, reviewCreationWithAI, submitCreation, publishCreation } from '../../services/game'

const activeTab = ref('create')
const theme = ref('')
const title = ref('')
const myPoem = ref('')
const selectedTemplate = ref({ id: '', name: '自由体', pattern: [] })
const selectedMode = ref('ai')
const isGenerating = ref(false)
const isReviewing = ref(false)
const isPublishing = ref(false)
const aiSuggestion = ref(null)
const scoreResult = ref(null)

const templates = [
  { id: 'free', name: '自由体', pattern: [] },
  { id: 'qiyan', name: '七言绝句', pattern: ['仄仄平平仄仄平', '平平仄仄仄平平', '平平仄仄平平仄', '仄仄平平仄仄平'] },
  { id: 'wuyan', name: '五言律诗', pattern: ['仄仄平平仄', '平平仄仄平', '平平平仄仄', '仄仄仄平平'] },
  { id: 'yulinling', name: '雨霖铃', pattern: ['寒蝉凄切', '对长亭晚', '骤雨初歇', '都门帐饮无绪'] },
  { id: 'manjianghong', name: '满江红', pattern: ['怒发冲冠', '凭栏处', '潇潇雨歇'] },
  { id: 'shuidiaogetou', name: '水调歌头', pattern: ['明月几时有', '把酒问青天', '不知天上宫阙', '今夕是何年'] }
]

const charCount = computed(() => myPoem.value.length)
const lineCount = computed(() => myPoem.value ? myPoem.value.split('\n').filter(l => l.trim()).length : 0)

const selectTemplate = (tpl) => { selectedTemplate.value = tpl }

const generateWithAI = async () => {
  if (isGenerating.value || !theme.value) return
  isGenerating.value = true
  try {
    const res = await generateCreationWithAI({
      theme: theme.value,
      mode: selectedMode.value,
      templateName: selectedTemplate.value.name
    })
    aiSuggestion.value = res
  } catch (e) {
    uni.showToast({ title: '生成失败，请重试', icon: 'none' })
  }
  isGenerating.value = false
}

const regenerate = () => generateWithAI()
const useAISuggestion = () => {
  if (aiSuggestion.value?.poem) myPoem.value = aiSuggestion.value.poem
  aiSuggestion.value = null
}

const runFullReview = async () => {
  if (isReviewing.value || !myPoem.value) return
  isReviewing.value = true
  try {
    const res = await reviewCreationWithAI({ theme: theme.value, content: myPoem.value, templateName: selectedTemplate.value.name })
    scoreResult.value = res
  } catch (e) {
    uni.showToast({ title: '评分失败', icon: 'none' })
  }
  isReviewing.value = false
}

const publishPoem = async (mode = 'publish') => {
  if (isPublishing.value || !myPoem.value) return
  isPublishing.value = true
  console.log('[创作发布] 开始发布, theme:', theme.value, 'title:', title.value, 'content长度:', myPoem.value.length)
  try {
    const res = await submitCreation({ theme: theme.value, title: title.value || theme.value, content: myPoem.value })
    console.log('[创作发布] 创建成功, id:', res?.id, res)
    if (res && res.id) {
      await publishCreation(res.id)
      console.log('[创作发布] 发布成功, id:', res.id)
    }
    uni.showToast({ title: '已发布', icon: 'success' })
    setTimeout(() => { uni.navigateBack() }, 1200)
  } catch (e) {
    const errMsg = e?.message || String(e)
    console.error('[创作发布] 失败:', errMsg, e)
    uni.showToast({ title: '发布失败: ' + errMsg, icon: 'none', duration: 4000 })
  }
  isPublishing.value = false
}

const savePoem = () => {
  const drafts = uni.getStorageSync('poemDrafts') || []
  drafts.unshift({ theme: theme.value, title: title.value, content: myPoem.value, template: selectedTemplate.value.name, time: Date.now() })
  uni.setStorageSync('poemDrafts', drafts.slice(0, 10))
  uni.showToast({ title: '已保存', icon: 'success' })
}

const clearAll = () => { myPoem.value = ''; theme.value = ''; aiSuggestion.value = null; scoreResult.value = null }
const goMyCreations = () => uni.navigateTo({ url: '/pages/profile/creation' })
const goBack = () => uni.navigateBack()
</script>

<style lang="scss" scoped>
.create-page { min-height: 100vh; background: #f5f0e8; padding: 20rpx 28rpx 40rpx; position: relative; }
.top-bar { display: flex; align-items: center; justify-content: space-between; padding: 10rpx 0 20rpx; }
.back-btn { width: 64rpx; height: 64rpx; border-radius: 20rpx; background: #fff; text-align: center; line-height: 56rpx; font-size: 44rpx; color: #4A3B32; }
.page-title { font-size: 36rpx; font-weight: 900; color: #4A3B32; }
.save-btn { padding: 12rpx 24rpx; border-radius: 20rpx; background: #4A3B32; color: #F5EDE0; font-size: 24rpx; }
.main-box { margin-top: 16rpx; }
.input-group { margin-bottom: 20rpx; }
.label { display: block; font-size: 26rpx; font-weight: 800; color: #4A3B32; margin-bottom: 10rpx; }
.theme-input { width: 100%; height: 72rpx; padding: 0 20rpx; border-radius: 18rpx; background: #fff; font-size: 28rpx; }
.template-chips { display: flex; gap: 12rpx; overflow-x: auto; margin-bottom: 20rpx; padding-bottom: 8rpx; }
.chip { flex-shrink: 0; padding: 10rpx 22rpx; border-radius: 20rpx; background: #fff; font-size: 24rpx; color: #7A6E64; }
.chip.active { background: #4A3B32; color: #F5EDE0; }
.poem-box { background: #fff; border-radius: 24rpx; padding: 20rpx; }
.poem-textarea { width: 100%; min-height: 280rpx; font-size: 30rpx; line-height: 1.8; color: #4A3B32; }
.count-row { display: flex; justify-content: space-between; align-items: center; margin-top: 12rpx; font-size: 22rpx; color: #7A6E64; }
.small-btn { padding: 8rpx 20rpx; border-radius: 16rpx; background: #C84A31; color: #fff; font-size: 22rpx; }
.small-btn.disabled { opacity: 0.5; }
.ai-result { margin-top: 16rpx; padding: 20rpx; border-radius: 20rpx; background: #fff; border-left: 6rpx solid #C84A31; }
.ai-poem { display: block; font-size: 28rpx; line-height: 1.8; color: #4A3B32; }
.ai-actions { display: flex; gap: 20rpx; margin-top: 12rpx; }
.ai-actions text { font-size: 24rpx; color: #C84A31; font-weight: 800; }
.publish-row { margin-top: 24rpx; }
.publish-btn { width: 100%; height: 88rpx; border-radius: 24rpx; background: #C84A31; color: #fff; text-align: center; line-height: 88rpx; font-size: 30rpx; font-weight: 900; }
.publish-btn.disabled { opacity: 0.5; }
.side-dock { position: fixed; right: 20rpx; top: 50%; transform: translateY(-50%); display: flex; flex-direction: column; gap: 16rpx; z-index: 90; }
.dock-item { width: 100rpx; padding: 16rpx 8rpx; border-radius: 20rpx; background: rgba(255,255,255,0.94); box-shadow: 0 8rpx 24rpx rgba(0,0,0,0.08); text-align: center; }
.dock-icon { display: block; font-size: 36rpx; margin-bottom: 4rpx; }
.dock-item text:last-child { font-size: 20rpx; color: #7A6E64; font-weight: 800; }
.score-modal { position: fixed; inset: 0; background: rgba(0,0,0,0.4); z-index: 100; display: flex; align-items: center; justify-content: center; }
.score-card { width: 540rpx; padding: 40rpx; border-radius: 28rpx; background: #fff; }
.score-title { font-size: 32rpx; font-weight: 900; color: #4A3B32; }
.score-circle { width: 120rpx; height: 120rpx; margin: 20rpx auto; border-radius: 50%; background: #C84A31; display: flex; align-items: center; justify-content: center; }
.score-num { font-size: 48rpx; color: #fff; font-weight: 900; }
.score-row { display: flex; justify-content: space-between; padding: 14rpx 0; border-bottom: 1rpx solid #f0e8dc; font-size: 26rpx; }
.score-close { display: block; margin-top: 20rpx; text-align: center; color: #7A6E64; font-size: 26rpx; }
</style>
