<template>
  <scroll-view scroll-y class="page">
    <view class="hero-card">
      <text class="hero-kicker">个人资料</text>
      <text class="hero-title">编辑个人资料</text>
      <text class="hero-desc">头像、昵称、签名会同步到个人主页、互动区、赛事报名和文旅核验场景。</text>
      <view class="complete-row">
        <view><view :style="{ width: `${completePercent}%` }"></view></view>
        <text>{{ completePercent }}%</text>
      </view>
    </view>

    <view class="form-card">
      <text class="section-title">基础信息</text>
      <view class="avatar-block">
        <view class="avatar-wrapper" @click="chooseAvatar">
          <image v-if="form.avatarUrl" :src="form.avatarUrl" class="avatar-image" mode="aspectFill" />
          <view v-else class="avatar-text">{{ form.avatarText || '诗' }}</view>
          <view class="avatar-edit-icon">+</view>
        </view>
        <view class="avatar-actions">
          <text @click="chooseAvatar">从相册选择</text>
          <text @click="clearAvatar">使用字符头像</text>
        </view>
        <view v-if="!form.avatarUrl" class="avatar-list">
          <text v-for="item in avatarOptions" :key="item" :class="{ active: form.avatarText === item }" @click="selectAvatarText(item)">{{ item }}</text>
        </view>
      </view>
      <view class="field">
        <text>昵称</text>
        <input v-model="form.nickname" maxlength="16" placeholder="请输入昵称" />
      </view>
      <view class="field">
        <text>个性签名</text>
        <textarea v-model="form.signature" maxlength="80" placeholder="写一句介绍自己的诗词签名" />
      </view>
      <view class="field">
        <text>所在城市</text>
        <input v-model="form.city" placeholder="用于地图挑战和同城推荐" />
      </view>
      <view class="field">
        <text>偏好方向</text>
        <view class="tag-list">
          <text v-for="item in preferenceOptions" :key="item" :class="{ active: form.preferences.includes(item) }" @click="togglePreference(item)">{{ item }}</text>
        </view>
      </view>
    </view>

    <view class="form-card verify-card">
      <view class="verify-head">
        <view>
          <text class="section-title">实名认证</text>
          <text class="section-desc">用于赛事报名、免票核验和奖项领取，仅展示脱敏信息。</text>
        </view>
        <text>{{ verifyStatusText }}</text>
      </view>
      <view class="field">
        <text>真实姓名</text>
        <input v-model="verify.realName" placeholder="请输入真实姓名" />
      </view>
      <view class="field">
        <text>证件号</text>
        <input v-model="verify.idCard" maxlength="18" placeholder="仅用于核验，不在页面明文展示" />
      </view>
      <view class="field">
        <text>手机号</text>
        <input v-model="verify.phone" maxlength="11" placeholder="用于核验通知" />
      </view>
      <view class="verify-btn" @click="submitVerify">提交认证</view>
    </view>

    <view class="save" :class="{ disabled: saving }" @click="save">{{ saving ? '保存中...' : '保存资料' }}</view>
  </scroll-view>
</template>

<script setup>
import { computed, reactive, ref } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { identityVerify, updateProfile, uploadAvatar } from '../../services/profile'
import { useUserStore } from '../../store/user'

const userStore = useUserStore()
const saving = ref(false)
const verified = ref(false)
const avatarOptions = ['诗', '青', '月', '竹', '云', '松', '砚', '荷']
const preferenceOptions = ['唐诗', '宋词', '飞花令', '创作', '过级', '地图']

const form = reactive({ avatarText: '诗', avatarUrl: '', nickname: '', signature: '', city: '', preferences: [] })
const verify = reactive({ realName: '', idCard: '', phone: '' })

const completePercent = computed(() => {
  const checks = [form.avatarText, form.nickname, form.signature, form.city, form.preferences.length, verified.value]
  return Math.round((checks.filter(Boolean).length / checks.length) * 100)
})
const verifyStatusText = computed(() => verified.value ? '已提交' : '未认证')

const syncForm = () => {
  const info = userStore.userInfo || {}
  form.avatarText = info.avatarText || '诗'
  form.avatarUrl = info.avatarUrl || ''
  form.nickname = info.nickname || ''
  form.signature = info.signature || info.bio || ''
  form.city = info.city || ''
  form.preferences = Array.isArray(info.preferences) ? info.preferences : []
  verified.value = !!info.verified || !!uni.getStorageSync('profileVerifyStatus')
}

const chooseAvatar = () => {
  uni.chooseImage({
    count: 1,
    sizeType: ['compressed'],
    sourceType: ['album', 'camera'],
    success: async (res) => {
      const tempFilePath = res.tempFilePaths[0]
      try {
        const avatarUrl = await uploadAvatar(tempFilePath)
        form.avatarUrl = avatarUrl
        uni.showToast({ title: '头像上传成功', icon: 'success' })
      } catch (e) {
        form.avatarUrl = tempFilePath
        uni.showToast({ title: '已保存本地头像', icon: 'none' })
      }
    }
  })
}

const selectAvatarText = (item) => {
  form.avatarText = item
  form.avatarUrl = ''
}

const clearAvatar = () => {
  form.avatarUrl = ''
}

const togglePreference = (item) => {
  form.preferences = form.preferences.includes(item)
    ? form.preferences.filter(target => target !== item)
    : [...form.preferences, item]
}

const validateProfile = () => {
  if (!form.nickname.trim()) return '请输入昵称'
  if (form.nickname.trim().length < 2) return '昵称至少2个字'
  if (form.signature.trim().length > 80) return '签名不能超过80个字'
  return ''
}

const save = async () => {
  if (saving.value) return
  const error = validateProfile()
  if (error) {
    uni.showToast({ title: error, icon: 'none' })
    return
  }
  saving.value = true
  const payload = {
    nickname: form.nickname.trim(),
    avatarText: form.avatarText,
    avatarUrl: form.avatarUrl,
    signature: form.signature.trim(),
    city: form.city.trim(),
    preferences: form.preferences
  }
  try {
    const result = await updateProfile(payload)
    userStore.updateUserInfo(result || payload)
    uni.showToast({ title: '资料已同步', icon: 'success' })
    setTimeout(() => uni.navigateBack(), 600)
  } catch (e) {
    userStore.updateUserInfo(payload)
    uni.showToast({ title: '已保存到本地', icon: 'none' })
  } finally {
    saving.value = false
  }
}

const submitVerify = async () => {
  if (!verify.realName.trim() || !verify.idCard.trim() || !verify.phone.trim()) {
    uni.showToast({ title: '请补全认证信息', icon: 'none' })
    return
  }
  try {
    await identityVerify(verify.realName.trim(), verify.idCard.trim(), verify.phone.trim())
  } catch (e) {}
  verified.value = true
  uni.setStorageSync('profileVerifyStatus', { realName: verify.realName.trim(), submittedAt: Date.now() })
  userStore.updateUserInfo({ verified: true })
  uni.showToast({ title: '认证资料已提交', icon: 'success' })
}

onShow(syncForm)
</script>

<style scoped lang="scss">
.page { min-height: 100vh; background: #f5f0e8; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.hero-card,.form-card { background: rgba(255,255,255,.94); border: 1rpx solid #e0d8cd; border-radius: 30rpx; padding: 28rpx; margin-bottom: 18rpx; box-shadow: 0 10rpx 26rpx rgba(74,59,50,.06); }
.hero-card { background: linear-gradient(135deg,#8e3f2b,#d69861); color: #fff8e8; }
.hero-kicker,.hero-title,.hero-desc,.complete-row text,.section-title,.section-desc,.field text { display: block; }
.hero-kicker { color: rgba(255,255,255,.72); font-size: 24rpx; }
.hero-title { margin-top: 10rpx; font-size: 46rpx; font-weight: 900; }
.hero-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.65; }
.complete-row { display: flex; align-items: center; gap: 16rpx; margin-top: 24rpx; }
.complete-row > view { flex: 1; height: 16rpx; border-radius: 999rpx; background: rgba(255,255,255,.24); overflow: hidden; }
.complete-row > view view { height: 100%; background: #fff8e8; }
.complete-row text { font-size: 25rpx; font-weight: 900; }
.section-title { font-size: 31rpx; font-weight: 900; }
.section-desc { margin-top: 8rpx; color: #7a6e64; font-size: 23rpx; line-height: 1.5; }
.avatar-block { margin-top: 22rpx; }
.avatar-wrapper { position: relative; width: 120rpx; height: 120rpx; border-radius: 36rpx; overflow: hidden; }
.avatar-image { width: 100%; height: 100%; }
.avatar-text { width: 100%; height: 100%; background: #8e3f2b; color: #fff8e8; text-align: center; line-height: 120rpx; font-size: 46rpx; font-weight: 900; }
.avatar-edit-icon { position: absolute; right: 0; bottom: 0; width: 40rpx; height: 40rpx; background: rgba(0,0,0,.5); color: #fff; text-align: center; line-height: 40rpx; font-size: 32rpx; border-radius: 0 0 36rpx 0; }
.avatar-actions { display: flex; gap: 20rpx; margin-top: 14rpx; }
.avatar-actions text { padding: 10rpx 20rpx; border-radius: 999rpx; background: #f5f0e8; color: #7a6e64; font-size: 23rpx; }
.avatar-list,.tag-list { display: flex; gap: 10rpx; flex-wrap: wrap; margin-top: 16rpx; }
.avatar-list text,.tag-list text { padding: 10rpx 16rpx; border-radius: 999rpx; background: #f5f0e8; color: #7a6e64; font-size: 23rpx; font-weight: 900; }
.avatar-list text.active,.tag-list text.active { background: #3f4e5d; color: #fff8e8; }
.field { margin-top: 20rpx; }
.field > text { margin-bottom: 10rpx; color: #7a6e64; font-size: 23rpx; font-weight: 900; }
.field input,.field textarea { width: 100%; box-sizing: border-box; background: #f5f0e8; border-radius: 22rpx; padding: 0 20rpx; font-size: 28rpx; }
.field input { height: 84rpx; }
.field textarea { height: 170rpx; padding-top: 18rpx; }
.verify-head { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.verify-head > view { flex: 1; min-width: 0; }
.verify-head > text { flex-shrink: 0; padding: 10rpx 18rpx; border-radius: 999rpx; background: #ede2d4; color: #8e3f2b; font-size: 23rpx; font-weight: 900; }
.verify-btn,.save { height: 84rpx; border-radius: 999rpx; text-align: center; line-height: 84rpx; font-weight: 900; }
.verify-btn { margin-top: 22rpx; background: #3f4e5d; color: #fff8e8; }
.save { margin: 24rpx 0 10rpx; background: #8e3f2b; color: #fff8e8; font-size: 28rpx; }
.save.disabled { opacity: .62; }
</style>
