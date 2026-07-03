<template>
  <scroll-view scroll-y class="page">
    <view class="palace-head">
      <view class="ribbon"><text>{{ activeTabName }}</text></view>
      <view class="podium">
        <view class="podium-player second">
          <view class="title-badge blue">诗韵新锐</view>
          <view class="avatar-frame"><text>{{ podium[1]?.avatar }}</text></view>
          <view class="podium-card"><text>2</text><text>{{ podium[1]?.name }}</text><text>{{ metricText(podium[1]) }}</text></view>
        </view>
        <view class="podium-player first">
          <view class="title-badge gold">青莲榜首</view>
          <view class="avatar-frame crown"><text>{{ podium[0]?.avatar }}</text></view>
          <view class="podium-card"><text>1</text><text>{{ podium[0]?.name }}</text><text>{{ metricText(podium[0]) }}</text></view>
        </view>
        <view class="podium-player third">
          <view class="title-badge purple">飞花王者</view>
          <view class="avatar-frame"><text>{{ podium[2]?.avatar }}</text></view>
          <view class="podium-card"><text>3</text><text>{{ podium[2]?.name }}</text><text>{{ metricText(podium[2]) }}</text></view>
        </view>
      </view>
    </view>

    <view class="rank-board">
      <view class="region-tabs">
        <view v-for="r in regions" :key="r" :class="{ active: region === r, province: r === selectedProvince, city: r === selectedCity }" @click="changeRegion(r)">
          <text>{{ r }}</text>
          <text v-if="r === selectedProvince" class="region-arrow" @click.stop="openProvincePicker">⌄</text>
          <text v-else-if="r === selectedCity && cityOptions.length > 1" class="region-arrow" @click.stop="openCityPicker">⌄</text>
        </view>
      </view>

      <view v-for="item in listWithoutPodium" :key="item.id" class="rank-row">
        <view class="rank-no">{{ item.rank }}</view>
        <view class="avatar-box"><text>{{ item.avatar }}</text></view>
        <view class="player-info"><text>{{ item.name }}</text><text>{{ item.title }} · Lv.{{ item.level }}</text></view>
        <view class="stage-text">{{ metricText(item) }}</view>
        <view class="like-pill">{{ metricIcon }}<text>{{ metricValue(item) }}</text></view>
      </view>

      <view v-if="!ranking.length" class="rank-empty">
        <text>暂无实时榜单</text>
        <text>完成学习、过级或赛事后，后端会生成你的排名。</text>
      </view>

      <view class="rank-row mine">
        <view class="rank-no mine">{{ myRankView.rank }}</view>
        <view class="avatar-box mine"><text>{{ myRankView.avatar }}</text></view>
        <view class="player-info"><text>{{ myRankView.name }}</text><text>{{ region }} · {{ myRankView.title }}</text></view>
        <view class="stage-text">{{ metricText(myRankView) }}</view>
        <view class="like-pill mine">{{ metricIcon }}<text>{{ metricValue(myRankView) }}</text></view>
      </view>
    </view>

    <view class="insight-card">
      <view class="insight-head">
        <view>
          <text class="insight-title">我的冲榜差距</text>
          <text class="insight-desc">{{ gapText }}</text>
        </view>
        <text class="insight-pill">{{ activeTabName }}</text>
      </view>
      <view class="insight-grid">
        <view v-for="item in rankSummary" :key="item.label">
          <text>{{ item.value }}</text>
          <text>{{ item.label }}</text>
        </view>
      </view>
      <view class="progress-line"><view :style="{ width: rankProgress + '%' }"></view></view>
      <view class="insight-action" @click="goImprove">{{ improvementAction }}</view>
    </view>

    <view class="bottom-tabs">
      <view v-for="tab in tabs" :key="tab.id" :class="{ active: activeTab === tab.id }" @click="activeTab = tab.id">
        <text>{{ tab.icon }}</text><text>{{ tab.name }}</text>
      </view>
    </view>

    <view v-if="showProvincePicker" class="province-mask" @click="closeProvincePicker">
      <view class="province-panel" @click.stop>
        <view class="province-panel-head">
          <view>
            <text class="province-title">更改省份</text>
            <text class="province-sub">选择后查看对应省份排行榜</text>
          </view>
          <text class="province-close" @click="closeProvincePicker">关闭</text>
        </view>
        <scroll-view scroll-y class="province-list">
          <view
            v-for="item in provinces"
            :key="item.name"
            class="province-row"
            :class="{ active: selectedProvince === item.name }"
            @click="selectProvince(item.name)"
          >
            <view>
              <text>{{ item.name }}</text>
              <text>{{ item.city }} 排名</text>
            </view>
            <text>{{ selectedProvince === item.name ? '已选' : '切换' }}</text>
          </view>
        </scroll-view>
      </view>
    </view>

    <view v-if="showCityPicker" class="province-mask" @click="closeCityPicker">
      <view class="province-panel" @click.stop>
        <view class="province-panel-head">
          <view>
            <text class="province-title">更改城市</text>
            <text class="province-sub">当前省份：{{ selectedProvince }}</text>
          </view>
          <text class="province-close" @click="closeCityPicker">关闭</text>
        </view>
        <scroll-view scroll-y class="province-list">
          <view
            v-for="city in cityOptions"
            :key="city"
            class="province-row"
            :class="{ active: selectedCity === city }"
            @click="selectCity(city)"
          >
            <view>
              <text>{{ city }}</text>
              <text>{{ selectedProvince }} 城市榜</text>
            </view>
            <text>{{ selectedCity === city ? '已选' : '切换' }}</text>
          </view>
        </scroll-view>
      </view>
    </view>
  </scroll-view>
</template>

<script setup>
import { computed, onMounted, ref, watch } from 'vue'
import { onShow } from '@dcloudio/uni-app'
import { getLevelLeaderboard } from '../../services/level'

const selectedProvince = ref('河北省')
const showProvincePicker = ref(false)
const showCityPicker = ref(false)
const provinceCityOptions = {
  河北省: ['石家庄市', '唐山市', '保定市', '邯郸市', '秦皇岛市', '廊坊市'],
  北京市: ['北京市'],
  天津市: ['天津市'],
  山西省: ['太原市', '大同市', '运城市', '临汾市', '晋中市', '长治市'],
  内蒙古自治区: ['呼和浩特市', '包头市', '赤峰市', '鄂尔多斯市', '通辽市', '呼伦贝尔市'],
  辽宁省: ['沈阳市', '大连市', '鞍山市', '抚顺市', '锦州市', '丹东市'],
  吉林省: ['长春市', '吉林市', '延边朝鲜族自治州', '四平市', '通化市', '白山市'],
  黑龙江省: ['哈尔滨市', '齐齐哈尔市', '大庆市', '牡丹江市', '佳木斯市', '黑河市'],
  上海市: ['上海市'],
  江苏省: ['南京市', '苏州市', '无锡市', '常州市', '扬州市', '南通市'],
  广东省: ['广州市', '深圳市', '佛山市', '东莞市', '珠海市', '汕头市'],
  浙江省: ['杭州市', '宁波市', '温州市', '绍兴市', '嘉兴市', '金华市'],
  安徽省: ['合肥市', '芜湖市', '安庆市', '黄山市', '阜阳市', '蚌埠市'],
  福建省: ['福州市', '厦门市', '泉州市', '漳州市', '莆田市', '宁德市'],
  江西省: ['南昌市', '九江市', '赣州市', '上饶市', '景德镇市', '宜春市'],
  山东省: ['济南市', '青岛市', '烟台市', '潍坊市', '临沂市', '济宁市'],
  河南省: ['郑州市', '洛阳市', '开封市', '南阳市', '安阳市', '新乡市'],
  湖北省: ['武汉市', '襄阳市', '宜昌市', '荆州市', '黄冈市', '十堰市'],
  湖南省: ['长沙市', '岳阳市', '衡阳市', '株洲市', '湘潭市', '常德市'],
  广西壮族自治区: ['南宁市', '柳州市', '桂林市', '北海市', '玉林市', '梧州市'],
  海南省: ['海口市', '三亚市', '儋州市', '琼海市', '文昌市', '万宁市'],
  重庆市: ['重庆市'],
  四川省: ['成都市', '绵阳市', '乐山市', '宜宾市', '德阳市', '泸州市'],
  贵州省: ['贵阳市', '遵义市', '六盘水市', '安顺市', '毕节市', '铜仁市'],
  云南省: ['昆明市', '大理白族自治州', '丽江市', '曲靖市', '玉溪市', '红河哈尼族彝族自治州'],
  西藏自治区: ['拉萨市', '日喀则市', '林芝市', '昌都市', '山南市', '那曲市'],
  陕西省: ['西安市', '咸阳市', '宝鸡市', '渭南市', '延安市', '汉中市'],
  甘肃省: ['兰州市', '天水市', '酒泉市', '张掖市', '武威市', '平凉市'],
  青海省: ['西宁市', '海东市', '海西蒙古族藏族自治州', '海南藏族自治州', '海北藏族自治州', '黄南藏族自治州'],
  宁夏回族自治区: ['银川市', '石嘴山市', '吴忠市', '固原市', '中卫市'],
  新疆维吾尔自治区: ['乌鲁木齐市', '克拉玛依市', '喀什地区', '伊犁哈萨克自治州', '吐鲁番市', '哈密市'],
  香港特别行政区: ['香港特别行政区'],
  澳门特别行政区: ['澳门特别行政区'],
  台湾省: ['台北市', '新北市', '台中市', '台南市', '高雄市', '花莲县']
}
const provinceCities = Object.keys(provinceCityOptions).reduce((map, name) => {
  map[name] = provinceCityOptions[name][0]
  return map
}, {})
const provinces = Object.keys(provinceCities).map(name => ({ name, city: provinceCities[name] }))
const selectedCity = ref(provinceCities[selectedProvince.value])
const region = ref(selectedProvince.value)
const cityOptions = computed(() => provinceCityOptions[selectedProvince.value] || [])
const regions = computed(() => {
  const city = selectedCity.value
  return city && city !== selectedProvince.value ? ['全国', selectedProvince.value, city] : ['全国', selectedProvince.value]
})
const activeTab = ref('regional')
const tabs = [
  { id: 'regional', name: '区域榜', icon: '📍' },
  { id: 'level', name: '过级榜', icon: '📚' },
  { id: 'contest', name: '赛事榜', icon: '🏆' }
]

const activeTabName = computed(() => tabs.find(item => item.id === activeTab.value)?.name || '区域榜')
const metricIcon = computed(() => activeTab.value === 'contest' ? '胜' : activeTab.value === 'level' ? '级' : '分')

const emptyMyRank = () => ({ id: 'me', rank: '--', avatar: '我', name: '我', title: '初学诗友', level: 1, passedLevel: 0, totalPoints: 0, feihuaPoints: 0, contestWinRate: 0, contestWins: 0, progress: 0, winRate: 0, likes: 0 })
const ranking = ref([])
const myRank = ref(emptyMyRank())

const visibleRanking = computed(() => withRanks(sortByActive([...ranking.value])))
const podium = computed(() => visibleRanking.value.slice(0, 3))
const listWithoutPodium = computed(() => visibleRanking.value.filter(item => item.rank > 3))
const fullRanking = computed(() => withRanks(sortByActive([...ranking.value, myRank.value])))
const myRankView = computed(() => fullRanking.value.find(item => item.id === myRank.value.id) || myRank.value)
const nextTarget = computed(() => fullRanking.value.find(item => item.rank === myRankView.value.rank - 1) || podium.value[2] || podium.value[0] || {})
const currentMetric = computed(() => metricNumber(myRankView.value))
const targetMetric = computed(() => metricNumber(nextTarget.value))
const metricGap = computed(() => Math.max(0, targetMetric.value - currentMetric.value))
const rankProgress = computed(() => targetMetric.value ? Math.min(100, Math.round((currentMetric.value / targetMetric.value) * 100)) : 0)
const rankSummary = computed(() => [
  { label: '当前名次', value: myRankView.value.rank || '--' },
  { label: '当前指标', value: metricValue(myRankView.value) },
  { label: '前一名差距', value: metricGap.value }
])
const gapText = computed(() => {
  if (!nextTarget.value?.id || metricGap.value <= 0) return '当前已经达到本榜单前列，保持训练节奏即可。'
  return `距离前一名 ${nextTarget.value.name || '诗友'} 还差 ${metricGap.value}${metricUnit.value}。`
})
const metricUnit = computed(() => activeTab.value === 'contest' ? '个百分点' : activeTab.value === 'level' ? '级' : '分')
const improvementAction = computed(() => ({ regional: '去赚积分', level: '去过级考试', contest: '去赛事练习' }[activeTab.value] || '继续提升'))

const withRanks = (list) => list.map((item, index) => ({ ...item, rank: index + 1 }))
const sortByActive = (list) => {
  if (activeTab.value === 'level') return list.sort((a, b) => b.passedLevel - a.passedLevel)
  if (activeTab.value === 'contest') return list.sort((a, b) => b.contestWinRate - a.contestWinRate || b.contestWins - a.contestWins)
  return list.sort((a, b) => b.totalPoints - a.totalPoints)
}

const metricText = (item = {}) => {
  if (activeTab.value === 'level') return `通过${item.passedLevel || 0}级`
  if (activeTab.value === 'contest') return `胜率${item.contestWinRate || 0}% · ${item.contestWins || 0}胜`
  return `总积分${item.totalPoints || 0}`
}

const metricValue = (item = {}) => {
  if (activeTab.value === 'level') return item.passedLevel || 0
  if (activeTab.value === 'contest') return `${item.contestWinRate || 0}%`
  return item.totalPoints || 0
}

const metricNumber = (item = {}) => {
  if (activeTab.value === 'level') return Number(item.passedLevel || 0)
  if (activeTab.value === 'contest') return Number(item.contestWinRate || 0)
  return Number(item.totalPoints || 0)
}

const changeRegion = (value) => {
  region.value = value
  loadRankings()
}

const openProvincePicker = () => {
  showProvincePicker.value = true
}

const closeProvincePicker = () => {
  showProvincePicker.value = false
}

const openCityPicker = () => {
  showCityPicker.value = true
}

const closeCityPicker = () => {
  showCityPicker.value = false
}

const selectProvince = (value) => {
  selectedProvince.value = value
  selectedCity.value = provinceCities[value] || value
  region.value = value
  closeProvincePicker()
  closeCityPicker()
  loadRankings()
}

const selectCity = (value) => {
  selectedCity.value = value
  region.value = value
  closeCityPicker()
  loadRankings()
}

const goImprove = () => {
  const map = {
    regional: '/pages/profile/score',
    level: '/pages/level/index',
    contest: '/pages/contest/practice'
  }
  uni.navigateTo({ url: map[activeTab.value] || '/pages/profile/index' })
}

const loadRankings = async () => {
  try {
    const data = await getLevelLeaderboard({ loading: false, showError: false })
    const list = Array.isArray(data) ? data : (data?.list || [])
    ranking.value = list.map((item, index) => ({
      id: item.userId || item.id || `r${index}`,
      rank: item.rank || index + 1,
      avatar: (item.nickname || '诗').slice(0, 1),
      name: item.nickname || '诗友',
      title: `Lv.${item.level || 0}`,
      level: item.level || 0,
      totalPoints: item.totalPoints || 0,
      passedLevel: item.level || 0,
      likes: 0,
      winRate: 0,
      contestWins: 0,
      contestWinRate: 0,
      feihuaPoints: 0
    }))
    const myId = uni.getStorageSync('userInfo')?.id || uni.getStorageSync('userInfo')?.userId
    myRank.value = ranking.value.find(item => String(item.id) === String(myId))
      || { ...emptyMyRank(), rank: '--' }
  } catch (e) {
    ranking.value = []
    myRank.value = emptyMyRank()
  }
}

onMounted(loadRankings)
onShow(loadRankings)
watch(activeTab, loadRankings)
</script>

<style scoped lang="scss">
.page{min-height:100vh;background:#183f53;padding-bottom:122rpx;box-sizing:border-box;color:#4A3B32}.palace-head{position:relative;min-height:536rpx;padding:44rpx 24rpx 0;background:linear-gradient(180deg,#b86a58 0%,#e0ae73 70%,#204b61 100%);overflow:hidden}.palace-head::before{content:"";position:absolute;left:78rpx;right:78rpx;top:0;height:470rpx;border-radius:0 0 52rpx 52rpx;background:linear-gradient(180deg,rgba(255,232,185,.72),rgba(255,245,220,.52));box-shadow:inset 0 -8rpx 0 rgba(124,78,39,.18)}.palace-head::after{content:"";position:absolute;left:132rpx;right:132rpx;top:138rpx;height:280rpx;border-radius:44rpx 44rpx 0 0;background:rgba(255,251,245,.55)}.ribbon{position:relative;z-index:3;width:410rpx;height:82rpx;margin:0 auto;border-radius:20rpx;background:#e7b95f;border:6rpx solid #8d6330;box-shadow:0 8rpx 0 #9a6834;text-align:center;line-height:72rpx}.ribbon text{color:#fff7dc;font-size:36rpx;font-weight:900;text-shadow:0 3rpx 0 rgba(86,54,22,.35)}.podium{position:relative;z-index:4;display:flex;align-items:flex-end;justify-content:space-between;margin-top:58rpx}.podium-player{width:31%;text-align:center}.podium-player.first{transform:translateY(-34rpx)}.title-badge{display:inline-block;padding:8rpx 16rpx;border-radius:999rpx;color:#fff7dc;font-size:20rpx;font-weight:900;border:3rpx solid rgba(255,255,255,.72);box-shadow:0 5rpx 0 rgba(63,44,26,.24)}.title-badge.gold{background:#9d6a23}.title-badge.blue{background:#5d83b3}.title-badge.purple{background:#9970aa}.avatar-frame{width:122rpx;height:122rpx;margin:12rpx auto;border-radius:30rpx;background:#fff6df;border:7rpx solid #b97938;box-shadow:0 8rpx 0 rgba(92,58,24,.24);display:flex;align-items:center;justify-content:center}.avatar-frame text{font-size:62rpx}.avatar-frame.crown{width:154rpx;height:154rpx;border-color:#d59a31}.avatar-frame.crown text{font-size:78rpx}.podium-card{min-height:116rpx;border-radius:22rpx 22rpx 0 0;padding:14rpx 8rpx;background:#bd5d51;color:#fff7dc;box-shadow:inset 0 7rpx 0 rgba(255,255,255,.18)}.podium-card text{display:block;text-align:center}.podium-card text:first-child{font-size:24rpx;font-weight:900}.podium-card text:nth-child(2){font-size:26rpx;font-weight:900;margin-top:6rpx}.podium-card text:last-child{font-size:20rpx;margin-top:4rpx}.podium-player.second .podium-card{background:#6b8bb8}.podium-player.third .podium-card{background:#b88656}.rank-board{margin-top:-42rpx;border-radius:38rpx 38rpx 0 0;background:#fff8e8;padding:32rpx 24rpx}.region-tabs{display:flex;gap:14rpx;border-radius:18rpx;background:#e8dcc9;padding:8rpx}.region-tabs view{flex:1;padding:16rpx 12rpx;border-radius:14rpx;text-align:center;font-size:25rpx;font-weight:900;color:#7a6e64}.region-tabs view.active{background:#8e3f2b;color:#fff8e8}.rank-row{display:flex;align-items:center;gap:16rpx;padding:20rpx 0;border-bottom:1rpx solid #eadccd}.rank-row:last-child{border-bottom:none}.rank-row.mine{background:linear-gradient(90deg,rgba(142,63,43,.15) 0%,rgba(142,63,43,.08) 100%)}.rank-no{width:52rpx;height:52rpx;border-radius:50%;background:#f0ebe4;color:#7a6e64;text-align:center;line-height:52rpx;font-size:24rpx;font-weight:900}.rank-no.mine{background:#8e3f2b;color:#fff8e8}.avatar-box{width:76rpx;height:76rpx;border-radius:22rpx;background:#8e3f2b;color:#fff8e8;text-align:center;line-height:76rpx;font-size:36rpx;font-weight:900}.avatar-box.mine{border:3rpx solid #8e3f2b;background:#fff8e8;color:#8e3f2b}.player-info{flex:1;min-width:0}.player-info text{display:block}.player-info text:first-child{font-size:27rpx;font-weight:900;color:#3d2817}.rank-row.mine .player-info text:first-child{color:#8e3f2b}.player-info text:last-child{font-size:22rpx;color:#8b7b6d;margin-top:4rpx;overflow:hidden;text-overflow:ellipsis;white-space:nowrap}.stage-text{font-size:23rpx;color:#7a6e64}.like-pill{display:flex;align-items:center;gap:6rpx;padding:10rpx 16rpx;border-radius:999rpx;background:#f5f0e8;color:#8e3f2b;font-size:23rpx;font-weight:900}.like-pill.mine{background:#8e3f2b;color:#fff8e8}.insight-card{margin:22rpx 24rpx 130rpx;padding:26rpx;border-radius:30rpx;background:#fff8e8;box-shadow:0 14rpx 36rpx rgba(12,33,45,.18)}.insight-head{display:flex;align-items:center;justify-content:space-between;gap:18rpx}.insight-title,.insight-desc,.insight-grid text{display:block}.insight-title{color:#3f4e5d;font-size:31rpx;font-weight:900}.insight-desc{margin-top:8rpx;color:#7a6e64;font-size:24rpx;line-height:1.5}.insight-pill{flex-shrink:0;padding:10rpx 16rpx;border-radius:999rpx;background:#3f4e5d;color:#fff8e8;font-size:22rpx;font-weight:900}.insight-grid{display:flex;gap:12rpx;margin-top:22rpx}.insight-grid view{flex:1;padding:18rpx 8rpx;border-radius:20rpx;background:#ede2d4;text-align:center}.insight-grid text:first-child{color:#8e3f2b;font-size:29rpx;font-weight:900}.insight-grid text:last-child{margin-top:6rpx;color:#7b6a58;font-size:20rpx}.progress-line{height:16rpx;margin-top:20rpx;border-radius:999rpx;background:#e0d8cd;overflow:hidden}.progress-line view{height:100%;border-radius:inherit;background:linear-gradient(90deg,#8e3f2b,#d69861)}.insight-action{margin-top:22rpx;height:76rpx;border-radius:24rpx;background:#8e3f2b;color:#fff8e8;text-align:center;line-height:76rpx;font-size:27rpx;font-weight:900}.bottom-tabs{position:fixed;bottom:0;left:0;right:0;display:flex;height:100rpx;border-radius:32rpx 32rpx 0 0;background:#183f53;box-shadow:0 -8rpx 32rpx rgba(0,0,0,.24)}.bottom-tabs view{flex:1;display:flex;flex-direction:column;align-items:center;justify-content:center;gap:4rpx}.bottom-tabs text{display:block}.bottom-tabs text:first-child{font-size:32rpx}.bottom-tabs text:last-child{font-size:20rpx;color:#9cb8c9}.bottom-tabs view.active text:last-child{color:#fff8e8}.bottom-tabs view.active{position:relative}.bottom-tabs view.active::before{content:"";position:absolute;top:0;left:50%;transform:translateX(-50%);width:60rpx;height:6rpx;border-radius:0 0 999rpx 999rpx;background:#e7b95f}
.page { padding-bottom: 100rpx; }
.insight-card { margin-bottom: 18rpx; }
.rank-empty { margin: 18rpx 0; padding: 28rpx 20rpx; border-radius: 26rpx; background: rgba(255, 248, 232, .72); text-align: center; }
.rank-empty text:first-child { display: block; color: #3f3027; font-size: 28rpx; font-weight: 900; }
.rank-empty text:last-child { display: block; margin-top: 8rpx; color: #8a7664; font-size: 22rpx; line-height: 1.45; }
.region-tabs view.province, .region-tabs view.city { padding-right: 8rpx; }
.region-arrow { display: inline-flex; align-items: center; justify-content: center; width: 44rpx; height: 44rpx; margin-left: 8rpx; border-radius: 50%; background: rgba(255, 248, 232, .36); color: inherit; font-size: 28rpx; font-weight: 900; line-height: 44rpx; }
.province-mask { position: fixed; left: 0; right: 0; top: 0; bottom: 0; z-index: 90; display: flex; align-items: flex-end; background: rgba(12, 28, 38, .54); }
.province-panel { width: 100%; max-height: 76vh; padding: 28rpx 26rpx 34rpx; border-radius: 36rpx 36rpx 0 0; background: linear-gradient(180deg, #fff7e6 0%, #efe2cf 100%); box-shadow: 0 -16rpx 44rpx rgba(23, 38, 48, .24); box-sizing: border-box; }
.province-panel-head { display: flex; align-items: flex-start; justify-content: space-between; margin-bottom: 22rpx; }
.province-panel-head view { display: flex; flex-direction: column; gap: 8rpx; }
.province-title { color: #3f3027; font-size: 32rpx; font-weight: 900; }
.province-sub { color: #8a7664; font-size: 22rpx; font-weight: 700; }
.province-close { padding: 10rpx 20rpx; border-radius: 999rpx; background: rgba(71, 84, 91, .12); color: #4f5d62; font-size: 24rpx; font-weight: 900; }
.province-list { max-height: 56vh; }
.province-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 14rpx; padding: 22rpx 24rpx; border-radius: 24rpx; background: rgba(255, 255, 255, .74); border: 2rpx solid rgba(134, 103, 65, .12); box-shadow: 0 8rpx 20rpx rgba(72, 55, 35, .08); }
.province-row view { display: flex; flex-direction: column; gap: 6rpx; }
.province-row view text:first-child { color: #3f3027; font-size: 28rpx; font-weight: 900; }
.province-row view text:last-child { color: #9a846f; font-size: 22rpx; font-weight: 700; }
.province-row > text { min-width: 86rpx; height: 44rpx; border-radius: 999rpx; background: #47545b; color: #fff8e8; font-size: 22rpx; font-weight: 900; line-height: 44rpx; text-align: center; }
.province-row.active { background: linear-gradient(135deg, #47545b, #263d4b); border-color: rgba(255, 231, 179, .62); }
.province-row.active view text:first-child { color: #fff8e8; }
.province-row.active view text:last-child { color: rgba(255, 248, 232, .72); }
.province-row.active > text { background: #e3b55f; color: #4c3522; }
</style>
