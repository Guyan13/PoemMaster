import { getUserStorage, setUserStorage } from './user-storage'

const STORAGE_KEY = 'socialPreferenceProfile'
const MAX_KEYS = 40
const MAX_EVENTS = 120

const ACTION_WEIGHT = {
  view: 2,
  like: 7,
  comment: 6,
  share: 5,
  follow: 5,
  category: 4,
  search: 4,
  publish: 5
}

const emptyProfile = () => ({
  categories: {},
  tags: {},
  authors: {},
  keywords: {},
  events: [],
  updatedAt: Date.now()
})

const normalizeProfile = (profile = {}) => ({
  ...emptyProfile(),
  ...profile,
  categories: profile.categories || {},
  tags: profile.tags || {},
  authors: profile.authors || {},
  keywords: profile.keywords || {},
  events: Array.isArray(profile.events) ? profile.events : []
})

const cleanKey = (value) => String(value || '').trim().replace(/^#/, '')

const topEntries = (map = {}, limit = MAX_KEYS) => Object.entries(map)
  .filter(([, value]) => Number(value) > 0)
  .sort((a, b) => Number(b[1]) - Number(a[1]))
  .slice(0, limit)

const trimMap = (map = {}) => Object.fromEntries(topEntries(map))

const bump = (map, key, weight) => {
  const normalized = cleanKey(key)
  if (!normalized) return
  map[normalized] = Number(map[normalized] || 0) + weight
}

const extractTextKeywords = (post = {}) => {
  const text = `${post.title || ''} ${post.content || ''}`
  const terms = text.match(/[\u4e00-\u9fa5A-Za-z0-9]{2,12}/g) || []
  return terms.slice(0, 12)
}

export const getSocialPreference = () => normalizeProfile(getUserStorage(STORAGE_KEY, emptyProfile()))

export const recordSocialPreference = (action, payload = {}) => {
  const profile = getSocialPreference()
  const weight = ACTION_WEIGHT[action] || 1
  const post = payload.post || {}

  bump(profile.categories, payload.category || post.categoryName || post.category, weight)
  bump(profile.authors, payload.author || post.nickname, Math.max(1, Math.round(weight / 2)))
  ;(Array.isArray(post.tags) ? post.tags : []).forEach(tag => bump(profile.tags, tag, weight))
  ;(payload.tags || []).forEach(tag => bump(profile.tags, tag, weight))
  if (payload.keyword) bump(profile.keywords, payload.keyword, weight)
  if (action !== 'view') extractTextKeywords(post).forEach(keyword => bump(profile.keywords, keyword, 1))

  profile.categories = trimMap(profile.categories)
  profile.tags = trimMap(profile.tags)
  profile.authors = trimMap(profile.authors)
  profile.keywords = trimMap(profile.keywords)
  profile.events = [{ action, id: post.id || payload.id || '', createdAt: Date.now() }, ...profile.events].slice(0, MAX_EVENTS)
  profile.updatedAt = Date.now()
  setUserStorage(STORAGE_KEY, profile)
  return profile
}

export const hasSocialPreference = (profile = getSocialPreference()) => {
  return ['categories', 'tags', 'authors', 'keywords'].some(key => topEntries(profile[key], 1).length > 0)
}

export const scoreSocialPost = (post = {}, profile = getSocialPreference()) => {
  const quality = Number(post.qualityScore || 80)
  const hot = Number(post.likes || 0) * 0.7 + Number(post.comments || 0) * 1.1 + Number(post.shares || 0) * 1.4
  let interest = 0

  interest += Number(profile.categories?.[post.category] || profile.categories?.[post.categoryName] || 0) * 8
  interest += Number(profile.authors?.[post.nickname] || 0) * 4
  ;(Array.isArray(post.tags) ? post.tags : []).forEach(tag => {
    interest += Number(profile.tags?.[tag] || 0) * 10
  })

  const text = `${post.title || ''}${post.content || ''}${(post.tags || []).join('')}`
  topEntries(profile.keywords, 12).forEach(([keyword, value]) => {
    if (keyword && text.includes(keyword)) interest += Number(value) * 5
  })

  return quality + hot + interest
}

export const getPreferenceSummary = (profile = getSocialPreference()) => {
  const parts = [
    ...topEntries(profile.categories, 2).map(([name]) => name),
    ...topEntries(profile.tags, 2).map(([name]) => `#${name}`),
    ...topEntries(profile.keywords, 2).map(([name]) => name)
  ]
  return parts.length ? parts.join(' · ') : '先浏览、点赞或搜索几条内容，推荐会越来越准'
}
