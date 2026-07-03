<template>
  <scroll-view scroll-y class="team-page">
    <view class="team-card">
      <text class="team-label">群雄争天下 · 组队攻城</text>
      <text class="team-name">{{ team.name }}</text>
      <text class="team-desc">先通过邀请码或随机匹配凑齐3-5人队伍，再回到地图匹配2-3队同场对局。</text>
      <view class="team-code">
        <view><text>邀请码</text><text>{{ team.inviteCode }}</text></view>
        <text class="copy-btn" @click="copyInvite">复制</text>
      </view>
      <view class="match-entry" @click="goMatchBattle">去地图匹配对局</view>
      <view class="team-actions">
        <view class="team-btn" @click="handleLeaveTeam">离开队伍</view>
        <view class="team-btn danger" @click="handleDisbandTeam">解散队伍</view>
      </view>
    </view>

    <view class="stats-grid">
      <view v-for="item in stats" :key="item.label" class="stat-card">
        <text>{{ item.value }}</text>
        <text>{{ item.label }}</text>
      </view>
    </view>

    <view class="card create-card">
      <view class="section-header">
        <view>
          <text class="section-title">组队操作</text>
          <text class="section-sub">可创建新队、输入邀请码加入，或随机补齐队友；对局匹配在地图页发起。</text>
        </view>
      </view>
      <view class="form-row">
        <input v-model="newTeamName" class="input" placeholder="输入队伍名称" />
        <view class="small-btn" @click="handleCreateTeam">创建</view>
      </view>
      <view class="form-row">
        <input v-model="joinCode" class="input" placeholder="输入邀请码" />
        <view class="small-btn blue" @click="handleJoinByCode">加入</view>
      </view>
    </view>

    <view class="card">
      <view class="section-header">
        <view>
          <text class="section-title">成员列表</text>
          <text class="section-sub">队长可移除离线成员，普通成员可复制邀请码邀请好友。</text>
        </view>
        <text v-if="members.length > 0" class="section-action" @click="handleInviteMember">邀请好友</text>
      </view>
      <view v-if="members.length > 0">
        <view v-for="member in members" :key="member.id" class="member-item">
          <view class="avatar">{{ member.avatar }}</view>
          <view class="member-info">
            <text class="member-name">{{ member.name }}</text>
            <text class="member-meta">{{ member.role }} · 今日贡献{{ member.score }} · {{ member.statusText }}</text>
          </view>
          <view class="member-actions">
            <view class="status-dot" :class="member.status"></view>
            <text v-if="member.role !== '队长'" @click="handleRemoveMember(member)">移除</text>
          </view>
        </view>
      </view>
      <view v-else class="empty-state">
        <text>暂无队伍成员</text>
        <text>请先创建队伍或加入其他队伍</text>
      </view>
    </view>

    <view class="card">
      <view class="section-header">
        <view>
          <text class="section-title">随机补齐队伍</text>
          <text class="section-sub">匹配缺人的3-5人队伍，组好队后再进入地图匹配同场对局。</text>
        </view>
        <text class="section-action" @click="randomMatch">匹配队友</text>
      </view>
      <view v-for="item in matchPool" :key="item.id || item.name" class="match-item">
        <view>
          <text>{{ item.name }}</text>
          <text>{{ item.members }}/{{ item.maxMembers }}人 · 均分{{ item.avgScore }} · {{ item.mode }}</text>
        </view>
        <view class="join-btn" :class="{ disabled: item.members >= item.maxMembers }" @click="joinMatchTeam(item)">补位</view>
      </view>
    </view>

    <view class="card">
      <view class="section-header"><text class="section-title">团队目标</text></view>
      <view v-for="goal in goals" :key="goal.name" class="goal-item">
        <view class="goal-top"><text>{{ goal.name }}</text><text>{{ goal.current }}/{{ goal.total }}</text></view>
        <view class="progress-bar"><view class="progress-fill" :style="{ width: `${Math.min(100, goal.current / goal.total * 100)}%` }"></view></view>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { createTeam, getMyTeam, getTeamList, inviteMember as inviteMapMember, joinTeam, joinTeamByCode, removeMember } from '../../services/map'
import { post } from '../../services/request'

const team = ref({ id: '', name: '', inviteCode: '', memberCount: 0, maxMembers: 5, cityCount: 0, defense: 0, totalPoints: 0 })
const members = ref([])
const matchPool = ref([])
const goals = ref([])
const newTeamName = ref('')
const joinCode = ref('')

const stats = computed(() => [
  { label: '成员', value: `${members.value.length}/${team.value.maxMembers || 5}` },
  { label: '占城', value: team.value.cityCount || 0 },
  { label: '防御', value: team.value.defense || 0 },
  { label: '总分', value: team.value.totalPoints || 0 }
])

const normalizeMember = (item, index) => ({
  id: item.id || item.userId || index + 1,
  name: item.name || item.nickname || `队员${index + 1}`,
  role: item.role || (index === 0 ? '队长' : '成员'),
  score: Number(item.score || item.contribution || 0),
  status: item.status === 'answering' ? 'busy' : item.status || 'online',
  statusText: item.statusText || (item.status === 'answering' ? '挑战' : item.status === 'offline' ? '离线' : '在线'),
  avatar: item.avatar || item.avatarUrl || (item.nickname || item.name || '诗').slice(0, 1)
})

const normalizeTeam = (item) => ({
  id: item.id || item.teamId,
  name: item.name || '诗词先锋',
  inviteCode: item.inviteCode || 'POEM26',
  memberCount: Number(item.memberCount || item.members?.length || 1),
  maxMembers: Number(item.maxMembers || 5),
  cityCount: Number(item.cityCount || 0),
  defense: Number(item.defense || 0),
  totalPoints: Number(item.totalPoints || item.score || 0)
})

const loadTeam = async () => {
  try {
    const data = await getMyTeam()
    const teamData = data?.team || data
    if (teamData) team.value = normalizeTeam(teamData)
    if (Array.isArray(data?.members)) members.value = data.members.map(normalizeMember)
    if (Array.isArray(data?.goals)) goals.value = data.goals
  } catch (e) {}
  try {
    const teams = await getTeamList(1, 20)
    const list = Array.isArray(teams) ? teams : teams?.list
    if (Array.isArray(list) && list.length) {
      matchPool.value = list.map(item => ({
        id: item.id || item.teamId,
        name: item.name,
        members: Number(item.memberCount || item.members || 1),
        maxMembers: Number(item.maxMembers || 5),
        avgScore: Number(item.avgScore || item.score || item.totalPoints || 0),
        mode: Number(item.memberCount || item.members || 1) >= Number(item.maxMembers || 5) ? '已满' : '可加入同场'
      }))
    }
  } catch (e) {}
}

const copyInvite = () => {
  uni.setClipboardData({ data: team.value.inviteCode, success: () => uni.showToast({ title: '邀请码已复制', icon: 'none' }) })
}

const handleCreateTeam = async () => {
  const name = newTeamName.value.trim()
  if (!name) {
    uni.showToast({ title: '请输入队伍名称', icon: 'none' })
    return
  }
  try {
    const created = await createTeam({ name })
    team.value = normalizeTeam(created?.team || created)
    const apiMembers = created?.members || created?.team?.members || []
    if (apiMembers.length) {
      members.value = apiMembers.map((m, i) => normalizeMember(m, i))
    } else {
      const userInfo = uni.getStorageSync('userInfo') || {}
      members.value = [normalizeMember({ name: userInfo.nickname || '我', role: '队长' }, 0)]
    }
  } catch (e) {
    uni.showToast({ title: e.message || '创建失败', icon: 'none' })
    return
  }
  newTeamName.value = ''
  uni.showToast({ title: '队伍已创建', icon: 'success' })
}

const handleJoinByCode = async () => {
  const code = joinCode.value.trim()
  if (!code) {
    uni.showToast({ title: '请输入邀请码', icon: 'none' })
    return
  }
  try {
    const list = await getTeamList(1, 100)
    const teams = Array.isArray(list) ? list : (list?.records || [])
    const target = teams.find(t => String(t.inviteCode).toUpperCase() === code.toUpperCase())
    if (!target) {
      uni.showToast({ title: '邀请码无效', icon: 'none' })
      return
    }
    await joinTeam(target.id || target.teamId, code)
  } catch (e) {
    uni.showToast({ title: '加入失败，请稍后重试', icon: 'none' })
    return
  }
  joinCode.value = ''
  uni.showToast({ title: '已加入队伍', icon: 'success' })
}

const handleInviteMember = async () => {
  try {
    await inviteMapMember(`invite-${Date.now()}`)
  } catch (e) {}
  copyInvite()
}

const handleRemoveMember = async (member) => {
  uni.showModal({
    title: '移除成员',
    content: `确认移除 ${member.name}？`,
    success: async (res) => {
      if (!res.confirm) return
      try {
        await removeMember(team.value.id, member.id || member.userId)
        members.value = members.value.filter(item => (item.id || item.userId) !== (member.id || member.userId))
        team.value.memberCount = Math.max(0, (team.value.memberCount || 1) - 1)
      } catch (e) {
        uni.showToast({ title: e.message || '移除失败', icon: 'none' })
      }
    }
  })
}

const randomMatch = () => {
  const target = matchPool.value.find(item => item.members < item.maxMembers)
  if (target) joinMatchTeam(target)
}

const goMatchBattle = () => {
  if (members.value.length < 3) {
    uni.showToast({ title: '至少3人组队后再匹配对局', icon: 'none' })
    return
  }
  uni.switchTab({ url: '/pages/map/index' })
}

const joinMatchTeam = async (item) => {
  if (item.members >= item.maxMembers) return
  try { 
    const joined = await joinTeam(item.id, item.inviteCode)
    if (joined?.team) {
      team.value = normalizeTeam(joined.team)
      members.value = Array.isArray(joined?.members) ? joined.members.map(normalizeMember) : []
      uni.showToast({ title: `已补位${item.name}`, icon: 'success' })
      return
    }
  } catch (e) {}
  item.members += 1
  team.value = normalizeTeam({ 
    ...item, 
    id: item.id, 
    inviteCode: `T${Date.now().toString().slice(-5)}`,
    memberCount: item.members + 1,
    totalPoints: item.avgScore * (item.members + 1)
  })
  members.value = [
    { id: 0, name: '我', role: '成员', score: 0, status: 'online', statusText: '在线', avatar: '我' },
    ...Array.from({ length: item.members }, (_, i) => ({
      id: i + 1,
      name: `队员${i + 1}`,
      role: '成员',
      score: Math.floor(item.avgScore / (item.members + 1)),
      status: 'online',
      statusText: '在线',
      avatar: String.fromCharCode(65 + i)
    }))
  ]
  uni.showToast({ title: `已补位${item.name}`, icon: 'success' })
}

const handleLeaveTeam = () => {
  uni.showModal({
    title: '离开队伍',
    content: '确定要离开当前队伍吗？',
    success: async (res) => {
      if (!res.confirm) return
      try { 
        await post('/map/teams/leave', {})
        resetToNoTeam()
        uni.showToast({ title: '已离开队伍', icon: 'none' })
      } catch (e) {
        uni.showToast({ title: e.message || '操作失败', icon: 'none' })
      }
    }
  })
}

const handleDisbandTeam = () => {
  uni.showModal({
    title: '解散队伍',
    content: '确定要解散当前队伍吗？此操作不可撤销。',
    confirmColor: '#ef4444',
    success: async (res) => {
      if (!res.confirm) return
      try { 
        await post(`/map/teams/${team.value.id}/dissolve`, {})
        resetToNoTeam()
        uni.showToast({ title: '队伍已解散', icon: 'none' })
      } catch (e) {
        uni.showToast({ title: e.message || '操作失败', icon: 'none' })
      }
    }
  })
}

const resetToNoTeam = () => {
  team.value = { id: '', name: '暂无队伍', inviteCode: '', memberCount: 0, maxMembers: 5, cityCount: 0, defense: 0, totalPoints: 0 }
  members.value = []
}

onMounted(loadTeam)
</script>

<style lang="scss" scoped>
.team-page { min-height: 100vh; padding: 24rpx; background: #f4eadb; box-sizing: border-box; color: #3d2817; }
.team-card,.card,.stat-card { background: rgba(255,255,255,.94); border-radius: 32rpx; box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.team-card { padding: 38rpx; background: linear-gradient(135deg,#4f6b4f,#3f4e5d); color: #fff8e8; }
.team-label,.team-name,.team-desc,.team-code text,.stat-card text,.section-title,.section-sub,.member-name,.member-meta,.match-item text,.goal-top text { display: block; }
.team-label { color: rgba(255,255,255,.72); font-size: 24rpx; }
.team-name { margin-top: 10rpx; font-size: 48rpx; font-weight: 900; }
.team-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 26rpx; line-height: 1.7; }
.team-code { display: flex; align-items: center; justify-content: space-between; margin-top: 24rpx; padding: 20rpx 24rpx; border-radius: 24rpx; background: rgba(255,255,255,.16); }
.match-entry { margin-top: 18rpx; height: 82rpx; border-radius: 24rpx; background: #d69861; color: #fff8e8; text-align: center; line-height: 82rpx; font-size: 28rpx; font-weight: 900; }
.team-actions { display: flex; gap: 16rpx; margin-top: 24rpx; }
.team-btn { flex: 1; height: 76rpx; border-radius: 22rpx; background: rgba(255,255,255,.18); color: #fff8e8; text-align: center; line-height: 76rpx; font-size: 26rpx; font-weight: 900; }
.team-btn.danger { background: rgba(239,68,68,.8); }
.team-code view text:first-child { color: rgba(255,255,255,.7); font-size: 22rpx; }
.team-code view text:last-child { margin-top: 6rpx; font-size: 34rpx; font-weight: 900; }
.copy-btn { padding: 10rpx 18rpx; border-radius: 999rpx; background: rgba(255,255,255,.18); font-size: 23rpx; font-weight: 900; }
.stats-grid { display: grid; grid-template-columns: repeat(4, 1fr); gap: 12rpx; margin: 22rpx 0; }
.stat-card { padding: 20rpx 6rpx; text-align: center; }
.stat-card text:first-child { color: #4f6b4f; font-size: 32rpx; font-weight: 900; }
.stat-card text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 21rpx; }
.card { padding: 28rpx; margin-bottom: 22rpx; }
.section-header,.member-item,.goal-top,.form-row,.match-item { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; }
.section-title { color: #3d2817; font-size: 31rpx; font-weight: 900; }
.section-sub { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.5; }
.section-action { flex-shrink: 0; color: #4f6b4f; font-size: 25rpx; font-weight: 900; }
.form-row { margin-top: 18rpx; }
.input { flex: 1; height: 82rpx; padding: 0 22rpx; border-radius: 22rpx; background: #f4eadb; color: #3d2817; font-size: 27rpx; }
.small-btn { width: 118rpx; height: 82rpx; border-radius: 22rpx; background: #4f6b4f; color: #fff8e8; text-align: center; line-height: 82rpx; font-size: 26rpx; font-weight: 900; }
.small-btn.blue { background: #3f4e5d; }
.member-item { padding: 22rpx 0; border-bottom: 2rpx solid #ede2d4; }
.avatar { flex-shrink: 0; width: 76rpx; height: 76rpx; border-radius: 50%; background: #e7efe5; color: #4f6b4f; text-align: center; line-height: 76rpx; font-weight: 900; }
.member-info { flex: 1; min-width: 0; }
.member-name { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.member-meta { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; }
.member-actions { display: flex; align-items: center; gap: 14rpx; }
.member-actions text { color: #8e3f2b; font-size: 22rpx; font-weight: 900; }
.status-dot { width: 18rpx; height: 18rpx; border-radius: 50%; background: #a09387; }
.status-dot.online { background: #6b8f71; }
.status-dot.busy { background: #f59e0b; }
.match-item { padding: 20rpx 0; border-top: 2rpx solid #ede2d4; }
.match-item text:first-child { color: #3d2817; font-size: 28rpx; font-weight: 900; }
.match-item text:last-child { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; }
.join-btn { flex-shrink: 0; padding: 12rpx 20rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 23rpx; font-weight: 900; }
.join-btn.disabled { background: #d8cbbd; color: #7b6a58; }
.goal-item { margin-top: 20rpx; }
.goal-top text:first-child { font-size: 26rpx; font-weight: 900; }
.goal-top text:last-child { color: #4f6b4f; font-size: 24rpx; font-weight: 900; }
.progress-bar { height: 16rpx; margin-top: 12rpx; border-radius: 999rpx; background: #ede2d4; overflow: hidden; }
.progress-fill { height: 100%; background: linear-gradient(90deg,#4f6b4f,#d69861); }
.empty-state { padding: 48rpx; text-align: center; }
.empty-state text:first-child { color: #7b6a58; font-size: 28rpx; font-weight: 900; }
.empty-state text:last-child { margin-top: 12rpx; color: #a09387; font-size: 24rpx; }
</style>
