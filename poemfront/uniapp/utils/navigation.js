export const SECTION_ROUTES = {
  home: { url: '/pages/home/index', tab: true },
  contest: { url: '/pages/contest/index', tab: true },
  map: { url: '/pages/map/index', tab: true },
  level: { url: '/pages/level/index', tab: true },
  social: { url: '/pages/social/index', tab: true },
  profile: { url: '/pages/profile/index', tab: true },
  feihualing: { url: '/pages/home/feihualing' },
  creation: { url: '/pages/home/creation' },
  guess: { url: '/pages/home/guess' },
  rank: { url: '/pages/profile/rank' },
  notice: { url: '/pages/social/notice' },
  post: { url: '/pages/social/post' }
}

const buildQuery = (query = {}) => {
  const pairs = Object.keys(query)
    .filter(key => query[key] !== undefined && query[key] !== null && query[key] !== '')
    .map(key => `${encodeURIComponent(key)}=${encodeURIComponent(query[key])}`)
  return pairs.length ? `?${pairs.join('&')}` : ''
}

const openErrorPage = (title, message, type = '404') => {
  const url = `/pages/error?type=${type}&title=${encodeURIComponent(title)}&message=${encodeURIComponent(message)}`
  uni.navigateTo({
    url,
    fail: () => uni.switchTab({ url: '/pages/home/index' })
  })
}

export const safeNavigate = ({ url, query = {}, tab = false, replace = false } = {}) => {
  if (!url) {
    openErrorPage('页面走丢了', '目标页面地址为空，请返回首页后重试。')
    return
  }

  const targetUrl = `${url}${buildQuery(query)}`
  const method = tab ? 'switchTab' : replace ? 'redirectTo' : 'navigateTo'

  uni[method]({
    url: targetUrl,
    fail: () => openErrorPage('页面暂未开放', `目标页面 ${url} 暂不可用，请稍后重试。`)
  })
}

export const openSection = (section, query = {}) => {
  const route = SECTION_ROUTES[section]
  if (!route) {
    openErrorPage('功能正在建设', `「${section}」暂未配置入口。`)
    return
  }

  safeNavigate({ ...route, query })
}
