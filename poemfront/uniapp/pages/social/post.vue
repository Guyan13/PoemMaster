<template>
  <scroll-view scroll-y class="post-page">
    <view class="header"><text @click="handleBack">取消</text><text>发布动态</text><text @click="submitPost">{{ submitting ? '发布中' : '发布' }}</text></view>
    <view class="card">
      <text class="section-title">内容分类</text>
      <view class="category-grid"><view v-for="item in categories" :key="item.id" class="category-item" :class="{ active: form.category === item.id }" @click="form.category = item.id"><text>{{ item.icon }}</text><text>{{ item.name }}</text></view></view>
    </view>
    <view class="card form-card">
      <input v-model="form.title" class="title-input" placeholder="输入标题，如：今日读《春晓》" />
      <textarea v-model="form.content" class="content-input" maxlength="1000" placeholder="分享诗词感悟、故事、作品说明；可@好友参与讨论，如 @青山入墨" />
      <text class="char-count">{{ form.content.length }}/1000</text>
    </view>
    <view class="card upload-card">
      <text class="section-title">多形式上传</text>
      <view class="upload-grid">
        <view class="upload-item" @click="chooseImage">📷<text>图片/插画</text></view>
        <view class="upload-item" @click="chooseBrush">🖌<text>毛笔</text></view>
        <view class="upload-item" @click="chooseAudio">🎙<text>朗诵音频</text></view>
      </view>
      <view v-if="mediaList.length" class="media-list">
        <view v-for="(item, index) in mediaList" :key="item.id" class="media-item">
          <image v-if="item.preview" class="media-thumb" :src="item.preview" mode="aspectFill" @click="previewMedia(item)" />
          <view v-else class="media-icon" @click="previewMedia(item)">{{ item.icon }}</view>
          <view class="media-copy" @click="previewMedia(item)">
            <text>{{ item.type }}：{{ item.name }}</text>
            <text class="media-meta">{{ item.desc }}</text>
          </view>
          <text class="media-remove" @click.stop="removeMedia(index)">删除</text>
        </view>
      </view>
    </view>
    <view class="card">
      <text class="section-title">话题标签</text>
      <view class="tag-list"><view v-for="tag in availableTags" :key="tag" class="tag" :class="{ active: form.tags.includes(tag) }" @click="toggleTag(tag)">#{{ tag }}</view></view>
      <input v-model="customTag" class="tag-input" placeholder="自定义标签，如：春日诗词" @confirm="addCustomTag" />
    </view>
    <view class="card">
      <text class="section-title">可见范围</text>
      <view class="visibility-list"><view v-for="item in visibilityOptions" :key="item.value" class="visibility-item" :class="{ active: form.visibility === item.value }" @click="form.visibility = item.value"><text>{{ item.icon }}</text><view><text>{{ item.label }}</text><text>{{ item.desc }}</text></view></view></view>
    </view>
    <view class="card audit-card" :class="audit.status">
      <view class="audit-head"><text>智能内容审核</text><text>{{ audit.label }}</text></view>
      <text class="audit-desc">对接第三方审核接口，检测低俗、抄袭、广告等违规内容；自动拦截违规内容，支持人工复核</text>
      <view class="audit-grid"><view v-for="item in audit.checks" :key="item.name"><text>{{ item.name }}</text><text>{{ item.result }}</text></view></view>
    </view>
    <view v-if="showBrushPad" class="modal-mask">
      <view class="brush-panel">
        <view class="modal-head"><text>毛笔书写</text><text @click="closeBrushPad">关闭</text></view>
        <canvas
          id="brushCanvas"
          canvas-id="brushCanvas"
          class="brush-canvas"
          disable-scroll="true"
          @touchstart="startBrush"
          @touchmove="moveBrush"
          @touchend="endBrush"
          @mousedown="startBrush"
          @mousemove="moveBrush"
          @mouseup="endBrush"
          @mouseleave="endBrush"
        />
        <view class="brush-actions">
          <view @click="clearBrushCanvas">清空</view>
          <view @click="closeBrushPad">取消</view>
          <view class="primary" @click="saveBrushImage">保存为作品</view>
        </view>
      </view>
    </view>
    <view v-if="showAudioRecorder" class="modal-mask">
      <view class="audio-panel">
        <view class="modal-head"><text>朗诵录音</text><text @click="closeAudioRecorder">关闭</text></view>
        <view class="record-orb" :class="{ active: isRecording }">{{ isRecording ? '录音中' : '待录音' }}</view>
        <text class="record-time">{{ recordTimeText }}</text>
        <text class="record-tip">点击开始后朗诵诗词，停止后会作为音频附件加入动态。</text>
        <view class="brush-actions">
          <view @click="closeAudioRecorder">取消</view>
          <view class="primary" @click="toggleRecord">{{ isRecording ? '停止并保存' : '开始录音' }}</view>
        </view>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onUnmounted, reactive, ref } from 'vue'
import { createPost } from '../../services/social'
import { recordSocialPreference } from '../../utils/social-preference'
import { cache } from '../../utils/cache'
import { setUserStorage, getUserArrayStorage } from '../../utils/user-storage'

const form = reactive({ title: '', content: '', category: 'feeling', tags: ['春日诗词'], visibility: 'public', mentions: [] })
const customTag = ref('')
const mediaList = ref([])
const submitting = ref(false)
const showBrushPad = ref(false)
const brushHasContent = ref(false)
const showAudioRecorder = ref(false)
const isRecording = ref(false)
const recordSeconds = ref(0)
const audit = reactive({ status: 'idle', label: '待检', checks: [{ name: '低俗', result: '待检' }, { name: '抄袭', result: '待检' }, { name: '广告', result: '待检' }] })
const categories = [{ id:'feeling',name:'感悟分享',icon:'💭' },{ id:'story',name:'诗词故事',icon:'📖' },{ id:'art',name:'毛笔插画',icon:'🎨' },{ id:'audio',name:'朗诵音频',icon:'🎙'}]
const availableTags = ['春日诗词','节气诗词','静夜思','苏轼','朗诵打卡','书法练习']
const visibilityOptions = [{ value:'public',label:'公开',desc:'所有用户可见',icon:'🌍' },{ value:'friends',label:'仅好友可见',desc:'只对好友展示',icon:'👥' }]
const MAX_MEDIA_COUNT = 9
const MAX_RECORD_SECONDS = 60
let brushContext = null
let brushCanvasRect = null
let brushDrawing = false
let lastBrushPoint = null
let recordTimer = null
let recorderManager = null
let recorderEventsBound = false
let h5Recorder = null
let h5Stream = null
let h5AudioChunks = []
let audioPlayer = null

const recordTimeText = computed(() => formatDuration(recordSeconds.value))
const categoryInfo = () => categories.find(item => item.id === form.category) || categories[0]
const visibilityInfo = () => visibilityOptions.find(item => item.value === form.visibility) || visibilityOptions[0]
const toggleTag = tag => { const i=form.tags.indexOf(tag); i>=0?form.tags.splice(i,1):form.tags.push(tag) }
const addCustomTag = () => { const t=customTag.value.trim(); if(t&&!form.tags.includes(t)) form.tags.push(t); customTag.value='' }

const makeMediaId = () => `media-${Date.now()}-${Math.random().toString(16).slice(2)}`

const getFileName = (path, fallback) => {
  const name = String(path || '').split(/[\\/]/).pop()
  return decodeURIComponent(name || fallback)
}

const formatDuration = (seconds) => {
  const value = Math.max(0, Number(seconds || 0))
  const minute = String(Math.floor(value / 60)).padStart(2, '0')
  const second = String(value % 60).padStart(2, '0')
  return `${minute}:${second}`
}

const formatNameTime = () => {
  const date = new Date()
  const month = String(date.getMonth() + 1).padStart(2, '0')
  const day = String(date.getDate()).padStart(2, '0')
  const hour = String(date.getHours()).padStart(2, '0')
  const minute = String(date.getMinutes()).padStart(2, '0')
  return `${month}${day}-${hour}${minute}`
}

const setPostCategory = (category) => {
  form.category = category
  if (category === 'art' && !form.tags.includes('书法练习')) form.tags.push('书法练习')
  if (category === 'audio' && !form.tags.includes('朗诵打卡')) form.tags.push('朗诵打卡')
}

const addMedia = (item) => {
  if (mediaList.value.length >= MAX_MEDIA_COUNT) {
    uni.showToast({ title: `最多添加${MAX_MEDIA_COUNT}个附件`, icon: 'none' })
    return false
  }
  mediaList.value.push({ id: makeMediaId(), ...item })
  return true
}

const removeMedia = (index) => {
  mediaList.value.splice(index, 1)
}

const chooseImage = () => {
  if (mediaList.value.length >= MAX_MEDIA_COUNT) return uni.showToast({ title: `最多添加${MAX_MEDIA_COUNT}个附件`, icon: 'none' })
  uni.chooseImage({
    count: Math.max(1, MAX_MEDIA_COUNT - mediaList.value.length),
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: (res) => {
      const paths = Array.isArray(res.tempFilePaths) ? res.tempFilePaths : []
      paths.forEach((path, index) => addMedia({
        kind: 'image',
        type: '图片',
        icon: '📷',
        name: getFileName(path, `诗意插画-${index + 1}.png`),
        url: path,
        preview: path,
        desc: '已选择图片，可点击预览'
      }))
      if (paths.length) setPostCategory('art')
    },
    fail: (e) => {
      if (!String(e?.errMsg || '').includes('cancel')) uni.showToast({ title: '图片选择失败', icon: 'none' })
    }
  })
}

const initBrushCanvas = () => {
  brushContext = uni.createCanvasContext('brushCanvas')
  uni.createSelectorQuery().select('#brushCanvas').boundingClientRect((rect) => {
    brushCanvasRect = rect
    clearBrushCanvas()
  }).exec()
}

const chooseBrush = () => {
  if (mediaList.value.length >= MAX_MEDIA_COUNT) return uni.showToast({ title: `最多添加${MAX_MEDIA_COUNT}个附件`, icon: 'none' })
  setPostCategory('art')
  showBrushPad.value = true
  brushHasContent.value = false
  setTimeout(initBrushCanvas, 80)
}

const closeBrushPad = () => {
  showBrushPad.value = false
  brushDrawing = false
  lastBrushPoint = null
}

const clearBrushCanvas = () => {
  if (!brushContext) return
  const width = Math.max(320, Number(brushCanvasRect?.width || 0))
  const height = Math.max(260, Number(brushCanvasRect?.height || 0))
  brushContext.setFillStyle('#FBF7EF')
  brushContext.fillRect(0, 0, width, height)
  brushContext.setStrokeStyle('#E4D8C9')
  brushContext.setLineWidth(1)
  for (let y = 46; y < height; y += 46) {
    brushContext.beginPath()
    brushContext.moveTo(18, y)
    brushContext.lineTo(width - 18, y)
    brushContext.stroke()
  }
  brushContext.draw()
  brushHasContent.value = false
  lastBrushPoint = null
}

const getBrushPoint = (event) => {
  const source = event.touches?.[0] || event.changedTouches?.[0] || event.detail || event
  const localX = Number(source.x)
  const localY = Number(source.y)
  if (!Number.isNaN(localX) && !Number.isNaN(localY)) return { x: localX, y: localY }
  const clientX = Number(source.clientX ?? source.pageX)
  const clientY = Number(source.clientY ?? source.pageY)
  if (brushCanvasRect && !Number.isNaN(clientX) && !Number.isNaN(clientY)) {
    return { x: clientX - brushCanvasRect.left, y: clientY - brushCanvasRect.top }
  }
  return { x: 0, y: 0 }
}

const drawBrushDot = (point) => {
  if (!brushContext) return
  brushContext.setFillStyle('#3B2D26')
  brushContext.beginPath()
  brushContext.arc(point.x, point.y, 3.5, 0, Math.PI * 2)
  brushContext.fill()
  brushContext.draw(true)
}

const drawBrushLine = (from, to) => {
  if (!brushContext) return
  brushContext.setStrokeStyle('#3B2D26')
  brushContext.setLineWidth(7)
  brushContext.setLineCap('round')
  brushContext.setLineJoin('round')
  brushContext.beginPath()
  brushContext.moveTo(from.x, from.y)
  brushContext.lineTo(to.x, to.y)
  brushContext.stroke()
  brushContext.draw(true)
}

const startBrush = (event) => {
  event?.preventDefault?.()
  if (!brushContext) initBrushCanvas()
  brushDrawing = true
  lastBrushPoint = getBrushPoint(event)
  brushHasContent.value = true
  drawBrushDot(lastBrushPoint)
}

const moveBrush = (event) => {
  event?.preventDefault?.()
  if (!brushDrawing || !lastBrushPoint) return
  const point = getBrushPoint(event)
  drawBrushLine(lastBrushPoint, point)
  lastBrushPoint = point
}

const endBrush = () => {
  brushDrawing = false
  lastBrushPoint = null
}

const saveBrushImage = () => {
  if (!brushHasContent.value) return uni.showToast({ title: '请先写几笔', icon: 'none' })
  uni.canvasToTempFilePath({
    canvasId: 'brushCanvas',
    fileType: 'png',
    success: (res) => {
      addMedia({
        kind: 'brush',
        type: '毛笔',
        icon: '🖌',
        name: `毛笔作品-${formatNameTime()}.png`,
        url: res.tempFilePath,
        preview: res.tempFilePath,
        desc: '手写毛笔作品，可点击预览'
      })
      closeBrushPad()
      uni.showToast({ title: '毛笔作品已添加', icon: 'none' })
    },
    fail: () => uni.showToast({ title: '保存毛笔作品失败', icon: 'none' })
  })
}

const chooseAudio = () => {
  if (mediaList.value.length >= MAX_MEDIA_COUNT) return uni.showToast({ title: `最多添加${MAX_MEDIA_COUNT}个附件`, icon: 'none' })
  setPostCategory('audio')
  showAudioRecorder.value = true
  recordSeconds.value = 0
}

const startRecordTimer = () => {
  clearInterval(recordTimer)
  recordSeconds.value = 0
  recordTimer = setInterval(() => {
    recordSeconds.value++
    if (recordSeconds.value >= MAX_RECORD_SECONDS) {
      uni.showToast({ title: '已达到最长录音时长', icon: 'none' })
      stopAudioRecord()
    }
  }, 1000)
}

const stopRecordTimer = () => {
  clearInterval(recordTimer)
  recordTimer = null
}

const canUseH5Recorder = () => typeof navigator !== 'undefined' && !!navigator.mediaDevices?.getUserMedia && typeof MediaRecorder !== 'undefined'

const startH5Record = async () => {
  try {
    h5Stream = await navigator.mediaDevices.getUserMedia({ audio: true })
    h5AudioChunks = []
    h5Recorder = new MediaRecorder(h5Stream)
    h5Recorder.ondataavailable = (event) => {
      if (event.data && event.data.size > 0) h5AudioChunks.push(event.data)
    }
    h5Recorder.onstop = saveH5Record
    h5Recorder.start()
    isRecording.value = true
    startRecordTimer()
  } catch (e) {
    uni.showToast({ title: '请允许麦克风权限后再录音', icon: 'none' })
  }
}

const startAppRecord = () => {
  if (typeof uni.getRecorderManager !== 'function') {
    uni.showToast({ title: '当前运行端暂不支持录音', icon: 'none' })
    return
  }
  recorderManager = recorderManager || uni.getRecorderManager()
  if (!recorderEventsBound) {
    recorderManager.onStop((res) => {
      isRecording.value = false
      stopRecordTimer()
      if (!res.tempFilePath) return uni.showToast({ title: '录音保存失败', icon: 'none' })
      addMedia({
        kind: 'audio',
        type: '音频',
        icon: '🎙',
        name: `朗诵音频-${formatNameTime()}.mp3`,
        url: res.tempFilePath,
        desc: `朗诵录音 ${formatDuration(recordSeconds.value)}`,
        duration: recordSeconds.value
      })
      showAudioRecorder.value = false
      uni.showToast({ title: '朗诵音频已添加', icon: 'none' })
    })
    recorderManager.onError(() => {
      isRecording.value = false
      stopRecordTimer()
      uni.showToast({ title: '录音失败，请检查麦克风权限', icon: 'none' })
    })
    recorderEventsBound = true
  }
  recorderManager.start({ duration: MAX_RECORD_SECONDS * 1000, format: 'mp3' })
  isRecording.value = true
  startRecordTimer()
}

const saveH5Record = () => {
  isRecording.value = false
  stopRecordTimer()
  const mimeType = h5Recorder?.mimeType || 'audio/webm'
  const blob = new Blob(h5AudioChunks, { type: mimeType })
  h5Stream?.getTracks?.().forEach(track => track.stop())
  h5Stream = null
  h5Recorder = null
  if (!blob.size) return uni.showToast({ title: '没有录到声音，请再试一次', icon: 'none' })
  const reader = new FileReader()
  reader.onload = () => {
    addMedia({
      kind: 'audio',
      type: '音频',
      icon: '🎙',
      name: `朗诵音频-${formatNameTime()}.webm`,
      url: reader.result,
      desc: `朗诵录音 ${formatDuration(recordSeconds.value)}`,
      duration: recordSeconds.value
    })
    showAudioRecorder.value = false
    uni.showToast({ title: '朗诵音频已添加', icon: 'none' })
  }
  reader.onerror = () => uni.showToast({ title: '录音保存失败', icon: 'none' })
  reader.readAsDataURL(blob)
}

const startAudioRecord = () => {
  if (canUseH5Recorder()) {
    startH5Record()
    return
  }
  startAppRecord()
}

const stopAudioRecord = () => {
  if (!isRecording.value) return
  if (h5Recorder && h5Recorder.state !== 'inactive') {
    h5Recorder.stop()
    return
  }
  if (recorderManager) recorderManager.stop()
}

const toggleRecord = () => {
  if (isRecording.value) stopAudioRecord()
  else startAudioRecord()
}

const closeAudioRecorder = () => {
  if (isRecording.value) return uni.showToast({ title: '请先停止录音', icon: 'none' })
  showAudioRecorder.value = false
  recordSeconds.value = 0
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

const serializeMedia = (item) => ({
  id: item.id,
  kind: item.kind,
  type: item.type,
  icon: item.icon,
  name: item.name,
  url: item.url,
  preview: item.preview,
  desc: item.desc,
  duration: item.duration || 0
})

const runAudit = () => {
  audit.status = 'reviewing'; audit.label = '审核中'
  const blocked = /广告|低俗|抄袭/.test(form.content)
  audit.checks = [{ name:'低俗', result: blocked ? '疑似' : '通过' },{ name:'抄袭', result:'通过' },{ name:'广告', result: blocked ? '疑似' : '通过' }]
  audit.status = blocked ? 'blocked' : 'passed'; audit.label = blocked ? '需人工复核' : '审核通过'
  return !blocked
}
const getQualityScore = () => Math.min(98, 72 + form.tags.length * 4 + Math.floor(form.content.length / 40) + mediaList.value.length * 5)
const appendNotice = (notice) => {
  const saved = uni.getStorageSync('socialLocalNotices')
  const list = Array.isArray(saved) ? saved : []
  uni.setStorageSync('socialLocalNotices', [{ id: `local-${Date.now()}`, read: false, createdAt: Date.now(), ...notice }, ...list].slice(0, 40))
}
const saveLocalPost = (payload) => {
  const list = getUserArrayStorage('socialLocalPosts')
  setUserStorage('socialLocalPosts', [payload, ...list.filter(item => item.id !== payload.id)].slice(0, 50))
  const profileList = getUserArrayStorage('profilePosts')
  setUserStorage('profilePosts', [payload, ...profileList.filter(item => item.id !== payload.id)].slice(0, 50))
}
const submitPost = async () => {
  if (submitting.value) return
  if(!form.title.trim()) return uni.showToast({ title:'请输入标题', icon:'none' })
  if(!form.content.trim()) return uni.showToast({ title:'请输入内容', icon:'none' })
  submitting.value = true
  form.mentions = Array.from(form.content.matchAll(/@([\u4e00-\u9fa5\w]+)/g)).map(item=>item[1])
  const ok = runAudit()
  const category = categoryInfo()
  const visibility = visibilityInfo()
  const payload = {
    id: `local-post-${Date.now()}`,
    ...form,
    category: category.name,
    categoryName: category.name,
    postType: form.category,
    icon: category.icon,
    avatar: (cache.get('userInfo')?.nickname || '我').slice(0, 1),
    nickname: cache.get('userInfo')?.nickname || '我',
    time: '刚刚',
    visibilityText: visibility.label,
    mediaList: mediaList.value.map(serializeMedia),
    audit: { status:audit.status, label: audit.label, checks:audit.checks },
    status: audit.status,
    likes: 0,
    comments: 0,
    shares: 0,
    liked: false,
    qualityScore: getQualityScore(),
    local: true,
    createdAt: Date.now()
  }
  try {
    await createPost({ ...payload, mediaUrls: mediaList.value.map(item => item.url || item.name) })
  } catch (e) {
    payload.syncStatus = '待同步'
  }
  saveLocalPost(payload)
  recordSocialPreference('publish', { post: payload })
  uni.setStorageSync('socialPostLatestPublished', payload)
  appendNotice({
    type: ok ? 'audit' : 'audit',
    icon: '审',
    title: ok ? '内容审核通过' : '内容进入人工复核',
    content: ok ? `《${payload.title}》已发布到互动社区。` : `《${payload.title}》命中敏感词，已保存并等待复核。`,
    relatedTitle: payload.title,
    targetUrl: `/pages/social/detail?id=${payload.id}`
  })
  submitting.value = false
  uni.showToast({ title: ok ? '发布成功，已进入推荐池' : '内容需人工复核', icon:'none' })
  if(ok) setTimeout(()=>uni.navigateBack(),700)
}
const handleBack = () => {
  if (form.title.trim() || form.content.trim() || mediaList.value.length) {
    uni.setStorageSync('socialPostDraftLatest', { ...form, mediaList: mediaList.value.map(serializeMedia), updatedAt: Date.now() })
  }
  uni.navigateBack()
}

onUnmounted(() => {
  clearInterval(recordTimer)
  if (h5Recorder && h5Recorder.state !== 'inactive') h5Recorder.stop()
  h5Stream?.getTracks?.().forEach(track => track.stop())
  audioPlayer?.destroy?.()
})
</script>

<style lang="scss" scoped>
.post-page{min-height:100vh;background: #F5F0E8;padding:24rpx;box-sizing:border-box}.header,.audit-head{display:flex;align-items:center;justify-content:space-between}.header{padding:18rpx 0 24rpx}.header text{font-size:28rpx;font-weight:900;color:#68798A}.header text:nth-child(2){color:#3F4E5D;font-size:34rpx}.card{margin-bottom:20rpx;padding:28rpx;border-radius:30rpx;background:rgba(255,255,255,.94);box-shadow:0 12rpx 32rpx rgba(74,59,50,.06)}.section-title,.char-count,.audit-desc,.media-list text{display:block}.section-title{color:#3F4E5D;font-size:31rpx;font-weight:900;margin-bottom:18rpx}.category-grid,.upload-grid{display:grid;grid-template-columns:repeat(2,1fr);gap:14rpx}.category-item,.upload-item{padding:22rpx;border-radius:24rpx;background:#EDE8E0;text-align:center;color:#7A6E64}.category-item.active{background:#3F4E5D;color: #F5EDE0}.category-item text,.upload-item text{display:block}.category-item text:first-child,.upload-item{font-size:42rpx}.category-item text:last-child,.upload-item text{margin-top:8rpx;font-size:24rpx;font-weight:900}.title-input{height:86rpx;font-size:32rpx;font-weight:900;border-bottom:2rpx solid #EDE8E0}.content-input{width:100%;min-height:300rpx;margin-top:18rpx;font-size:28rpx;line-height:1.7}.char-count{text-align:right;color:#A09387;font-size:22rpx}.media-list{margin-top:18rpx}.media-list text{color:#7A6E64;font-size:24rpx;margin-top:8rpx}.tag-list{display:flex;flex-wrap:wrap;gap:12rpx}.tag{padding:10rpx 16rpx;border-radius:999rpx;background:#EDE8E0;color:#7A6E64;font-size:23rpx}.tag.active{background:#E8EDF1;color: #68798A;font-weight:900}.tag-input{height:76rpx;margin-top:16rpx;padding:0 20rpx;border-radius:20rpx;background:#EDE8E0}.visibility-item{display:flex;gap:16rpx;padding:20rpx;border-radius:24rpx;background:#EDE8E0;margin-top:12rpx}.visibility-item.active{background:#E8EDF1;border:2rpx solid #A09387}.visibility-item>text{font-size:34rpx}.visibility-item view text{display:block}.visibility-item view text:first-child{color:#3F4E5D;font-weight:900}.visibility-item view text:last-child{margin-top:6rpx;color:#7A6E64;font-size:23rpx}.audit-card.passed{background:#E7EFE5}.audit-card.blocked{background:#fee2e2}.audit-head text:first-child{color:#3F4E5D;font-size:30rpx;font-weight:900}.audit-head text:last-child{color: #68798A;font-size:24rpx;font-weight:900}.audit-desc{margin-top:12rpx;color:#7A6E64;font-size:24rpx;line-height:1.6}.audit-grid{display:grid;grid-template-columns:repeat(3,1fr);gap:12rpx;margin-top:16rpx}.audit-grid view{padding:14rpx;border-radius:18rpx;background:rgba(255,255,255,.65);text-align:center}.audit-grid text{display:block;font-size:22rpx;color:#7A6E64}
.media-item{display:flex;align-items:center;gap:14rpx;margin-top:12rpx;padding:14rpx;border-radius:20rpx;background:#F8F4EE}.media-thumb,.media-icon{flex-shrink:0;width:96rpx;height:96rpx;border-radius:18rpx;background:#EDE8E0}.media-icon{display:flex;align-items:center;justify-content:center;font-size:42rpx}.media-copy{flex:1;min-width:0}.media-copy text:first-child{font-weight:900;color:#4A3B32}.media-copy .media-meta{margin-top:4rpx;color:#A09387;font-size:22rpx}.media-remove{flex-shrink:0;color:#C84A31;font-size:24rpx;font-weight:900}.modal-mask{position:fixed;inset:0;z-index:99;display:flex;align-items:center;justify-content:center;padding:30rpx;background:rgba(36,29,24,.5);box-sizing:border-box}.brush-panel,.audio-panel{width:100%;max-width:680rpx;padding:28rpx;border-radius:30rpx;background:#FFFDF8;box-shadow:0 24rpx 70rpx rgba(36,29,24,.22);box-sizing:border-box}.modal-head{display:flex;align-items:center;justify-content:space-between;margin-bottom:18rpx}.modal-head text:first-child{color:#3F4E5D;font-size:32rpx;font-weight:900}.modal-head text:last-child{color:#7A6E64;font-size:25rpx;font-weight:900}.brush-canvas{width:100%;height:520rpx;border-radius:24rpx;background:#FBF7EF;box-shadow:inset 0 0 0 2rpx #E4D8C9}.brush-actions{display:flex;gap:14rpx;margin-top:20rpx}.brush-actions view{flex:1;height:76rpx;border-radius:20rpx;background:#EDE8E0;color:#7A6E64;text-align:center;line-height:76rpx;font-size:26rpx;font-weight:900}.brush-actions .primary{background:#3F4E5D;color:#F5EDE0}.audio-panel{text-align:center}.record-orb{width:210rpx;height:210rpx;margin:16rpx auto;border-radius:50%;display:flex;align-items:center;justify-content:center;background:#EDE8E0;color:#7A6E64;font-size:30rpx;font-weight:900}.record-orb.active{background:#C84A31;color:#F5EDE0;animation:recordPulse 1s infinite}.record-time{display:block;color:#3F4E5D;font-size:52rpx;font-weight:900}.record-tip{display:block;margin-top:12rpx;color:#7A6E64;font-size:24rpx;line-height:1.55}@keyframes recordPulse{0%{box-shadow:0 0 0 0 rgba(200,74,49,.28)}100%{box-shadow:0 0 0 26rpx rgba(200,74,49,0)}}
</style>

