<template>
  <scroll-view scroll-y class="page">
    <view class="card hero-card">
      <text class="hero-kicker">账号与偏好</text>
      <text class="hero-title">设置中心</text>
      <text class="hero-desc">集中管理显示模式、学习提醒、互动通知、账号安全和本地缓存。</text>
      <view class="hero-grid">
        <view v-for="item in summary" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
    </view>

    <view class="card theme-card">
      <text class="section-title">显示模式</text>
      <view class="setting-row">
        <view class="setting-texts">
          <text class="setting-label">跟随系统</text>
          <text class="setting-desc">启动时读取系统深浅色偏好，避免页面闪烁。</text>
        </view>
        <switch :checked="appStore.themeMode === 'system'" color="#C84A31" @change="toggleSystemMode" />
      </view>
      <view class="setting-row">
        <view class="setting-texts">
          <text class="setting-label">深色模式</text>
          <text class="setting-desc">当前生效：{{ appStore.activeTheme === 'dark' ? '深色' : '浅色' }}</text>
        </view>
        <switch :checked="appStore.activeTheme === 'dark'" :disabled="appStore.themeMode === 'system'" color="#C84A31" @change="toggleDarkMode" />
      </view>
    </view>

    <view class="card" v-for="group in groups" :key="group.title">
      <text class="section-title">{{ group.title }}</text>
      <view v-for="item in group.items" :key="item.label" class="setting-row">
        <view class="setting-texts">
          <text class="setting-label">{{ item.label }}</text>
          <text class="setting-desc">{{ item.desc }}</text>
        </view>
        <switch :checked="item.enabled" color="#C84A31" @change="toggleSetting(item, $event.detail.value)" />
      </view>
    </view>

    <view class="card">
      <text class="section-title">账号安全</text>
      <view v-for="item in accountItems" :key="item.label" class="setting-row action-row" @click="handleAccountAction(item)">
        <view class="setting-texts">
          <text class="setting-label">{{ item.label }}</text>
          <text class="setting-desc">{{ item.desc }}</text>
        </view>
        <text class="row-action">{{ item.action }}</text>
      </view>
    </view>

    <view class="card">
      <text class="section-title">本地数据</text>
      <view class="setting-row action-row" @click="clearAppCache">
        <view class="setting-texts">
          <text class="setting-label">清理缓存</text>
          <text class="setting-desc">当前估算 {{ cacheSize }}，仅清除临时数据，不影响账号云端记录。</text>
        </view>
        <text class="row-action">清理</text>
      </view>
      <view class="setting-row action-row" @click="exportSettings">
        <view class="setting-texts">
          <text class="setting-label">导出设置摘要</text>
          <text class="setting-desc">复制当前偏好配置，方便客服定位问题。</text>
        </view>
        <text class="row-action">复制</text>
      </view>
    </view>

    <view class="logout-btn" @click="logout">退出登录</view>
  </scroll-view>
</template>

<script setup>
import { computed, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { useAppStore } from '../../store/app'
import { useUserStore } from '../../store/user'
import { updateUserSettings } from '../../services/profile'
import { cache } from '../../utils/cache'

const appStore = useAppStore()
const userStore = useUserStore()
const cacheSize = ref('约 3.2MB')

const backendStatus = ref('ECS Spring 后端')
const loadBackendUrl = () => {
  uni.removeStorageSync('springBaseUrl')
  uni.removeStorageSync('useSpringBackend')
  backendStatus.value = 'ECS Spring 后端'
}
const checkBackendHealth = async () => {
  backendStatus.value = '检测中...'
  try {
    const res = await new Promise((resolve, reject) => {
      uni.request({ url: 'http://8.141.96.143/api/v1/health', timeout: 8000, success: resolve, fail: reject })
    })
    backendStatus.value = res.statusCode === 200 ? 'ECS 可用' : 'ECS 异常'
  } catch (e) {
    backendStatus.value = 'ECS 不可达'
  }
}

const toggleSystemMode = (event) => {
  appStore.setTheme(event.detail.value ? 'system' : appStore.activeTheme)
}

const toggleDarkMode = (event) => {
  appStore.setTheme(event.detail.value ? 'dark' : 'light')
}

const groups = ref([
  {
    title: '学习提醒',
    items: [
      { label: '每日背诵提醒', desc: '按学习计划推送今日诗目', enabled: true },
      { label: '过级复习提醒', desc: '登录后自动生成易错清单', enabled: true }
    ]
  },
  {
    title: '互动设置',
    items: [
      { label: '点赞评论通知', desc: '收到互动时在通知区提示', enabled: true },
      { label: '仅好友可见默认', desc: '发帖时默认采用更私密的可见范围', enabled: false }
    ]
  },
  {
    title: '无障碍辅',
    items: [
      { label: '朗读辅助', desc: '诗词详情页支持更清晰的阅读节奏', enabled: true },
      { label: '双语提示', desc: '留学生版显示中英辅助说明', enabled: true }
    ]
  }
])

const accountItems = [
  { label: '绑定手机号', desc: '用于登录与安全验证', action: '更换', type: 'phone' },
  { label: '实名认证', desc: '用于赛事报名、免票核验和奖项领取', action: '去认证', type: 'verify' },
  { label: '隐私可见范围', desc: '控制主页、创作、学习记录的默认可见范围', action: '设置', type: 'privacy' }
]

const enabledCount = computed(() => groups.value.reduce((sum, group) => sum + group.items.filter(item => item.enabled).length, 0))
const totalCount = computed(() => groups.value.reduce((sum, group) => sum + group.items.length, 0))
const summary = computed(() => [
  { label: '当前主题', value: appStore.activeTheme === 'dark' ? '深色' : '浅色' },
  { label: '提醒开启', value: `${enabledCount.value}/${totalCount.value}` },
  { label: '语言', value: appStore.language === 'zh-CN' ? '中文' : appStore.language }
])

const persistSettings = async () => {
  const settings = groups.value.reduce((result, group) => {
    group.items.forEach(item => { result[item.label] = item.enabled })
    return result
  }, { themeMode: appStore.themeMode, language: appStore.language })
  uni.setStorageSync('profileSettings', settings)
  try { await updateUserSettings(settings) } catch (e) {}
}

const toggleSetting = async (item, enabled) => {
  item.enabled = enabled
  await persistSettings()
}

const handleAccountAction = (item) => {
  if (item.type === 'verify') {
    uni.navigateTo({ url: '/pages/profile/edit?verify=1' })
    return
  }
  uni.showToast({ title: `${item.label}设置已打开`, icon: 'none' })
}

const clearAppCache = () => {
  uni.showModal({
    title: '清理缓存',
    content: '确认清理临时缓存？登录态和云端数据不会被删除。',
    success: (res) => {
      if (!res.confirm) return
      ;['historyReviewQueue', 'favoriteReviewQueue', 'freeTicketVouchers'].forEach(key => uni.removeStorageSync(key))
      cacheSize.value = '0KB'
      uni.showToast({ title: '缓存已清理', icon: 'success' })
    }
  })
}

const exportSettings = () => {
  const payload = JSON.stringify({ theme: appStore.themeMode, activeTheme: appStore.activeTheme, enabled: enabledCount.value, language: appStore.language })
  uni.setClipboardData({ data: payload, success: () => uni.showToast({ title: '设置摘要已复制', icon: 'none' }) })
}

const logout = () => {
  uni.showModal({
    title: '退出登录',
    content: '确认退出当前账号？',
    success: (res) => {
      if (!res.confirm) return
      userStore.logout()
      cache.clear()
      uni.reLaunch({ url: '/pages/login/index' })
    }
  })
}

onShow(() => { loadBackendUrl() })
</script>

<style lang="scss" scoped>
.page {
  min-height: 100vh;
  background: #f5f5dc;
  padding: 24rpx;
  box-sizing: border-box;
  color: #3d2817;
}

.card {
  background: #fff;
  border-radius: 24rpx;
  padding: 28rpx;
  box-shadow: 0 8rpx 24rpx rgba(67, 37, 13, 0.08);
  margin-bottom: 18rpx;
}
.hero-card { background: linear-gradient(135deg,#3f4e5d,#8e3f2b); color: #fff8e8; }

.section-title,
.hero-kicker,
.hero-title,
.hero-desc,
.hero-grid text,
.setting-label,
.setting-desc {
  display: block;
}

.hero-kicker { color: rgba(255,255,255,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 50rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.6; }
.hero-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12rpx; margin-top: 26rpx; }
.hero-grid view { padding: 16rpx 6rpx; border-radius: 20rpx; background: rgba(255,255,255,.15); text-align: center; }
.hero-grid text:first-child { font-size: 28rpx; font-weight: 900; }
.hero-grid text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.72); font-size: 20rpx; }

.section-title {
  font-size: 30rpx;
  font-weight: 600;
  color: #3d2817;
}

.setting-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 18rpx;
  padding: 24rpx 0;
  border-bottom: 1rpx solid #f0e6d5;
}

.setting-row:last-child {
  border-bottom: 0;
  padding-bottom: 0;
}

.setting-texts {
  flex: 1;
}

.setting-label {
  font-size: 28rpx;
  color: #3d2817;
  font-weight: 600;
}

.setting-desc {
  margin-top: 10rpx;
  font-size: 24rpx;
  line-height: 1.6;
  color: #8a7a67;
}
.backend-card { background: linear-gradient(180deg, #fffaf0 0%, #f3eadb 100%); }
.backend-url-row { display: flex; align-items: center; gap: 14rpx; padding: 18rpx 0; border-bottom: 1rpx solid #eadcca; }
.backend-url-row text { flex-shrink: 0; color: #6f5a45; font-size: 24rpx; font-weight: 900; }
.backend-input { flex: 1; height: 72rpx; padding: 0 18rpx; border-radius: 18rpx; background: #fff; color: #3d2817; font-size: 24rpx; }
.backend-actions { display: grid; grid-template-columns: repeat(3, 1fr); gap: 12rpx; margin-top: 18rpx; }
.backend-actions view { min-height: 68rpx; padding: 0 8rpx; border-radius: 20rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 68rpx; font-size: 23rpx; font-weight: 900; }
.backend-actions view:nth-child(2) { background: #8e3f2b; }
.backend-actions view:nth-child(3) { background: #b8763b; }
.backend-status { display: block; margin-top: 16rpx; color: #6f5a45; font-size: 23rpx; line-height: 1.5; }
.action-row { cursor: pointer; }
.row-action { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: #ede2d4; color: #8e3f2b; font-size: 23rpx; font-weight: 900; }
.logout-btn { height: 84rpx; margin: 26rpx 0 10rpx; border-radius: 999rpx; background: #8e3f2b; color: #fff8e8; text-align: center; line-height: 84rpx; font-size: 28rpx; font-weight: 900; }
</style>

