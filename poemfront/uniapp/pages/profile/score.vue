<template>
  <scroll-view scroll-y class="page">
    <view class="wallet-card">
      <text class="wallet-kicker">积分账户</text>
      <text class="wallet-balance">{{ balance }}</text>
      <text class="wallet-desc">积分可兑换功能权限、学习资源和赛事权益，兑换后实时扣减余额。</text>
      <view class="wallet-grid">
        <view v-for="item in walletStats" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view v-if="privileges.length" class="wallet-rights">
        <text>当前激活：{{ privileges[0].name }} · {{ privileges[0].expireText }}</text>
      </view>
    </view>

    <view class="task-card card">
      <view class="section-head">
        <view>
          <text class="section-title">今日赚积分</text>
          <text class="section-sub">完成任务可领取积分，用于选拔报名、训练权益和商城兑换。</text>
        </view>
      </view>
      <view class="task-list">
        <view v-for="task in pointTasks" :key="task.id" class="task-item" :class="{ claimed: task.claimed }">
          <view>
            <text class="task-title">{{ task.title }}</text>
            <text class="task-desc">{{ task.desc }}</text>
          </view>
          <view class="task-reward" @click="claimTask(task)">{{ task.claimed ? '已领' : `+${task.points}` }}</view>
        </view>
      </view>
    </view>

    <view class="tabs">
      <view v-for="tab in tabs" :key="tab.id" :class="{ active: activeTab === tab.id }" @click="activeTab = tab.id">{{ tab.name }}</view>
    </view>

    <view class="deal-card card">
      <text>限时福利</text>
      <text>端午特惠：学习资源类 8 折兑换，等级达标用户额外推送赛事权益提醒。</text>
    </view>

    <view class="card rights-card">
      <view class="section-head">
        <view>
          <text class="section-title">已激活权益</text>
          <text class="section-sub">兑换成功后的功能权限、学习资源和赛事券会沉淀到这里。</text>
        </view>
      </view>
      <view v-if="privileges.length" class="rights-list">
        <view v-for="item in privileges" :key="item.id" class="right-item">
          <view>
            <text>{{ item.name }}</text>
            <text>{{ item.cat }} · {{ item.expireText }}</text>
          </view>
          <view @click="usePrivilege(item)">{{ item.action }}</view>
        </view>
      </view>
      <view v-else class="empty-tip">暂无激活权益，可先兑换提示技能包或学习资源。</view>
    </view>

    <view v-for="item in filteredGoods" :key="item.id" class="goods-card card" :class="{ disabled: item.stock === 0 }">
      <view class="goods-icon">{{ item.icon }}</view>
      <view class="goods-body" @click="previewGoods(item)">
        <text>{{ item.name }}</text>
        <text>{{ item.desc }}</text>
        <text>规则：{{ item.rule }}</text>
        <view class="goods-tags">
          <text>{{ item.cat }}</text>
          <text>{{ getStockText(item) }}</text>
        </view>
      </view>
      <view class="exchange">
        <text>{{ item.points }}</text>
        <view @click="exchange(item)">{{ item.stock === 0 ? '售罄' : '兑换' }}</view>
      </view>
    </view>

    <view class="card records-card">
      <view class="section-head">
        <view>
          <text class="section-title">积分明细</text>
          <text class="section-sub">展示兑换、训练、任务奖励等积分流水。</text>
        </view>
      </view>
      <view v-for="record in records" :key="record.id" class="record-card">
        <view>
          <text>{{ record.name }}</text>
          <text>{{ record.time }}</text>
        </view>
        <text :class="record.points > 0 ? 'income' : 'expense'">{{ record.points > 0 ? '+' : '' }}{{ record.points }}</text>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, ref } from 'vue'
import { claimPointTask, exchangeItem, getExchangeRecords, getPointTasks, getPointsBalance, getPointsLogs, getShopItems } from '../../services/points'
import { getUserArrayStorage, getUserStorage, setUserStorage } from '../../utils/user-storage'

const balance = ref(0)
const activeTab = ref('all')
const privileges = ref([])
const goods = ref([])
const records = ref([])
const pointTasks = ref([])

const tabs = [
  { id: 'all', name: '全部' },
  { id: '功能权限', name: '功能权限' },
  { id: '学习资源', name: '学习资源' },
  { id: '赛事权益', name: '赛事权益' }
]

const filteredGoods = computed(() => activeTab.value === 'all' ? goods.value : goods.value.filter(item => item.cat === activeTab.value))
const walletStats = computed(() => [
  { label: '可兑换商品', value: goods.value.length },
  { label: '今日可领', value: pointTasks.value.filter(item => !item.claimed).length },
  { label: '已兑换', value: records.value.filter(item => item.points < 0).length },
  { label: '激活权益', value: privileges.value.length }
])

const categoryMap = {
  permission: '功能权限',
  resource: '学习资源',
  event: '赛事权益',
  '功能权限': '功能权限',
  '学习资源': '学习资源',
  '赛事权益': '赛事权益'
}

const iconMap = {
  vip: '权',
  book: '读',
  brush: '写',
  ticket: '赛',
  audio: '听',
  clean: '净',
  lecture: '讲'
}

const normalizeGoods = (item) => ({
  id: item.id,
  cat: categoryMap[item.cat || item.category] || '学习资源',
  icon: iconMap[item.icon] || item.icon || '礼',
  name: item.name,
  desc: item.desc || item.description || '',
  rule: item.rule || '有效期内可兑换',
  points: Number(item.points ?? item.price ?? 0),
  stock: Number(item.stock ?? -1),
  expireText: item.expireText || item.rule || '兑换后可用',
  action: item.action || (categoryMap[item.cat || item.category] === '赛事权益' ? '去报名' : categoryMap[item.cat || item.category] === '学习资源' ? '去学习' : '去使用')
})

const normalizeRecord = (item) => ({
  id: item.id || `${item.sourceType}-${item.sourceId}-${item.createdAt}`,
  name: item.name || item.itemName || item.description || '积分变动',
  points: Number(item.points || 0),
  time: formatTime(item.time || item.createdAt)
})

const formatTime = (value) => {
  if (!value) return '刚刚'
  const date = new Date(value)
  if (Number.isNaN(date.getTime())) return value
  return `${date.getMonth() + 1}月${date.getDate()}日 ${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`
}

const getStockText = (item) => item.stock < 0 ? '不限量' : item.stock === 0 ? '已售罄' : `剩余${item.stock}`

const getExpireText = (item) => {
  const match = String(item.rule || '').match(/(\d+)天/)
  if (match) return `剩余${match[1]}天`
  return String(item.rule || '').includes('永久') ? '永久有效' : '兑换后可用'
}

const syncLocal = () => {
  setUserStorage('pointsPrivileges', privileges.value)
  setUserStorage('pointsRecords', records.value)
  setUserStorage('pointsTasks', pointTasks.value)
  setUserStorage('pointsBalance', balance.value)
}

const loadData = async () => {
  const localPrivileges = getUserArrayStorage('pointsPrivileges')
  if (Array.isArray(localPrivileges) && localPrivileges.length) privileges.value = localPrivileges
  const localRecords = getUserArrayStorage('pointsRecords')
  if (Array.isArray(localRecords) && localRecords.length) records.value = localRecords
  const localTasks = getUserArrayStorage('pointsTasks')
  if (Array.isArray(localTasks) && localTasks.length) pointTasks.value = localTasks
  const localBalance = getUserStorage('pointsBalance', null)
  if (localBalance !== '' && localBalance !== null && localBalance !== undefined) balance.value = Number(localBalance)

  const today = new Date().toDateString()
  const lastResetDate = getUserStorage('pointsLastResetDate', '')
  if (lastResetDate !== today) {
    pointTasks.value = pointTasks.value.map(t => ({ ...t, claimed: false }))
    setUserStorage('pointsLastResetDate', today)
    setUserStorage('pointsTasks', pointTasks.value)
  }
  try {
    const bal = await getPointsBalance()
    const apiValue = Number(bal?.balance ?? bal ?? 0)
    if (apiValue > 0 || !localBalance) {
      balance.value = apiValue
      setUserStorage('pointsBalance', balance.value)
    }
  } catch (e) {
    console.error('获取积分余额失败:', e?.message || e)
  }
  try {
    const items = await getShopItems({ size: 50 })
    const list = Array.isArray(items) ? items : (items?.records || items?.list)
    if (Array.isArray(list) && list.length) goods.value = list.map(normalizeGoods)
  } catch (e) {
    console.error('获取商城商品失败:', e?.message || e)
  }
  try {
    const [logs, exchanges, tasks] = await Promise.all([getPointsLogs(1, 10), getExchangeRecords(1, 10), getPointTasks()])
    const logList = Array.isArray(logs) ? logs : (logs?.records || logs?.list)
    const exchangeList = Array.isArray(exchanges) ? exchanges : (exchanges?.records || exchanges?.list)
    const merged = [
      ...(Array.isArray(logList) ? logList.map(normalizeRecord) : []),
      ...(Array.isArray(exchangeList) ? exchangeList.map(item => normalizeRecord({ ...item, points: -Math.abs(item.points || item.price || 0) })) : [])
    ]
    if (merged.length) records.value = merged.sort((a, b) => b.id > a.id ? 1 : -1).slice(0, 12)
    const taskList = Array.isArray(tasks) ? tasks : tasks?.list
    if (Array.isArray(taskList) && taskList.length) pointTasks.value = taskList
  } catch (e) {
    console.error('获取积分日志/任务失败:', e?.message || e)
  }
}

const claimTask = async (task) => {
  if (task.claimed) return
  try {
    await claimPointTask(task.id)
  } catch (e) {
    console.error('领取积分任务失败:', e?.message || e)
  }
  task.claimed = true
  balance.value += Number(task.points || 0)
  records.value.unshift({ id: `task-${Date.now()}`, name: task.title, points: Number(task.points || 0), time: '刚刚' })
  syncLocal()
  uni.showToast({ title: `已领取 +${task.points}`, icon: 'success' })
}

const previewGoods = (item) => {
  uni.showModal({
    title: item.name,
    content: `${item.desc}\n\n分类：${item.cat}\n库存：${getStockText(item)}\n规则：${item.rule}`,
    showCancel: false
  })
}

const usePrivilege = (item) => {
  uni.showToast({ title: `${item.name}已进入使用队列`, icon: 'none' })
}

const exchange = async (item) => {
  if (item.stock === 0) return
  if (balance.value < item.points) {
    uni.showToast({ title: '积分不足', icon: 'none' })
    return
  }
  uni.showModal({
    title: '确认兑换',
    content: `将消耗 ${item.points} 积分兑换「${item.name}」。`,
    confirmText: '兑换',
    success: async (res) => {
      if (!res.confirm) return
      try {
        await exchangeItem(item.id)
      } catch (e) {}
      balance.value -= item.points
      if (item.stock > 0) item.stock -= 1
      records.value.unshift({ id: `ex-${Date.now()}`, name: item.name, points: -item.points, time: '刚刚' })
      privileges.value.unshift({ id: `right-${Date.now()}`, name: item.name, cat: item.cat, expireText: getExpireText(item), action: item.action })
      syncLocal()
      uni.showToast({ title: '兑换成功', icon: 'success' })
    }
  })
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.page { min-height: 100vh; background: #f4eadb; padding: 24rpx; box-sizing: border-box; color: #3d2817; }
.wallet-card,.card { border-radius: 32rpx; box-shadow: 0 14rpx 38rpx rgba(74,59,50,.08); }
.wallet-card { padding: 36rpx; background: linear-gradient(135deg,#8e3f2b,#d69861); color: #fff8e8; }
.wallet-kicker,.wallet-balance,.wallet-desc,.wallet-grid text,.wallet-rights text,.section-title,.section-sub,.task-title,.task-desc,.deal-card text,.right-item text,.goods-body text,.goods-tags text,.record-card text,.empty-tip { display: block; }
.wallet-kicker { color: rgba(255,255,255,.72); font-size: 24rpx; }
.wallet-balance { margin-top: 10rpx; font-size: 72rpx; font-weight: 900; line-height: 1; }
.wallet-desc { margin-top: 14rpx; color: rgba(255,255,255,.86); font-size: 25rpx; line-height: 1.6; }
.wallet-grid,.section-head,.task-item,.goods-card,.record-card { display: flex; align-items: center; }
.wallet-grid { gap: 14rpx; margin-top: 28rpx; }
.wallet-grid view { flex: 1; padding: 18rpx 8rpx; border-radius: 22rpx; background: rgba(255,255,255,.16); text-align: center; }
.wallet-grid text:first-child { font-size: 30rpx; font-weight: 900; }
.wallet-grid text:last-child { margin-top: 6rpx; color: rgba(255,255,255,.7); font-size: 21rpx; }
.wallet-rights { margin-top: 20rpx; padding: 16rpx 18rpx; border-radius: 22rpx; background: rgba(255,255,255,.14); }
.wallet-rights text { color: rgba(255,255,255,.86); font-size: 23rpx; line-height: 1.4; }
.card { margin-top: 20rpx; padding: 26rpx; background: rgba(255,255,255,.93); }
.section-head { justify-content: space-between; }
.section-title { font-size: 31rpx; font-weight: 900; }
.section-sub { margin-top: 8rpx; color: #7b6a58; font-size: 23rpx; line-height: 1.5; }
.task-list { margin-top: 18rpx; }
.task-item { justify-content: space-between; gap: 18rpx; padding: 18rpx 0; border-bottom: 1rpx solid #eadccd; }
.task-item.claimed { opacity: .58; }
.task-title { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.task-desc { margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; }
.task-reward { flex-shrink: 0; min-width: 84rpx; padding: 12rpx 14rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; text-align: center; font-size: 24rpx; font-weight: 900; }
.tabs { display: flex; gap: 12rpx; overflow-x: auto; margin: 22rpx 0 2rpx; }
.tabs view { flex-shrink: 0; padding: 14rpx 20rpx; border-radius: 999rpx; background: #fff; color: #7b6a58; font-size: 24rpx; font-weight: 800; }
.tabs .active { background: #8e3f2b; color: #fff8e8; }
.deal-card text:first-child { font-size: 30rpx; font-weight: 900; }
.deal-card text:last-child { margin-top: 8rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.6; }
.rights-list { margin-top: 18rpx; }
.right-item { display: flex; align-items: center; justify-content: space-between; gap: 18rpx; padding: 18rpx 0; border-bottom: 1rpx solid #eadccd; }
.right-item text:first-child { color: #3d2817; font-size: 27rpx; font-weight: 900; }
.right-item text:last-child { margin-top: 6rpx; color: #7b6a58; font-size: 22rpx; }
.right-item > view:last-child { flex-shrink: 0; padding: 12rpx 18rpx; border-radius: 999rpx; background: #3f4e5d; color: #fff8e8; font-size: 23rpx; font-weight: 900; }
.goods-card { gap: 18rpx; }
.goods-card.disabled { opacity: .55; }
.goods-icon { flex-shrink: 0; width: 78rpx; height: 78rpx; border-radius: 24rpx; background: #3f4e5d; color: #fff8e8; text-align: center; line-height: 78rpx; font-size: 30rpx; font-weight: 900; }
.goods-body { flex: 1; min-width: 0; }
.goods-body text:first-child { font-size: 29rpx; font-weight: 900; }
.goods-body text:nth-child(2),.goods-body text:nth-child(3) { margin-top: 6rpx; color: #8b7b6d; font-size: 23rpx; line-height: 1.45; }
.goods-tags { display: flex; gap: 10rpx; flex-wrap: wrap; margin-top: 12rpx; }
.goods-tags text { padding: 8rpx 12rpx; border-radius: 999rpx; background: #f4eadb; color: #8e3f2b; font-size: 20rpx; font-weight: 900; }
.exchange { flex-shrink: 0; text-align: right; }
.exchange text { display: block; font-size: 30rpx; font-weight: 900; color: #8e3f2b; }
.exchange view { margin-top: 10rpx; padding: 10rpx 18rpx; border-radius: 999rpx; background: #8e3f2b; color: #fff8e8; font-size: 22rpx; font-weight: 900; }
.records-card { padding-bottom: 10rpx; }
.record-card { justify-content: space-between; gap: 20rpx; padding: 18rpx 0; border-bottom: 1rpx solid #eadccd; }
.record-card view text:first-child { font-size: 26rpx; font-weight: 900; }
.record-card view text:last-child { margin-top: 6rpx; color: #8b7b6d; font-size: 22rpx; }
.record-card > text { font-size: 29rpx; font-weight: 900; }
.income { color: #5f755f; }
.expense { color: #8e3f2b; }
.empty-tip { margin-top: 18rpx; color: #7b6a58; font-size: 24rpx; line-height: 1.5; }
</style>
