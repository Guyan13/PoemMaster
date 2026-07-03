export const formatDate = (date, format = 'YYYY-MM-DD HH:mm:ss') => {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = String(d.getMonth() + 1).padStart(2, '0')
  const day = String(d.getDate()).padStart(2, '0')
  const hours = String(d.getHours()).padStart(2, '0')
  const minutes = String(d.getMinutes()).padStart(2, '0')
  const seconds = String(d.getSeconds()).padStart(2, '0')

  return format
    .replace('YYYY', year)
    .replace('MM', month)
    .replace('DD', day)
    .replace('HH', hours)
    .replace('mm', minutes)
    .replace('ss', seconds)
}

export const formatRelativeTime = (timestamp) => {
  const now = Date.now()
  const diff = now - timestamp
  const minute = 60 * 1000
  const hour = 60 * minute
  const day = 24 * hour
  const week = 7 * day
  const month = 30 * day

  if (diff < minute) {
    return '刚刚'
  } else if (diff < hour) {
    return `${Math.floor(diff / minute)}分钟前`
  } else if (diff < day) {
    return `${Math.floor(diff / hour)}小时前`
  } else if (diff < week) {
    return `${Math.floor(diff / day)}天前`
  } else if (diff < month) {
    return `${Math.floor(diff / week)}周前`
  } else {
    return formatDate(timestamp, 'YYYY-MM-DD')
  }
}

export const formatCountdown = (seconds) => {
  const hours = Math.floor(seconds / 3600)
  const minutes = Math.floor((seconds % 3600) / 60)
  const secs = seconds % 60

  if (hours > 0) {
    return `${String(hours).padStart(2, '0')}:${String(minutes).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
  }
  return `${String(minutes).padStart(2, '0')}:${String(secs).padStart(2, '0')}`
}

export const getChineseDate = (date) => {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = d.getMonth() + 1
  const day = d.getDate()
  return `${year}年${month}月${day}日`
}

export const getSeason = (month) => {
  const seasons = ['春', '春', '春', '夏', '夏', '夏', '秋', '秋', '秋', '冬', '冬', '冬']
  return seasons[month - 1]
}

export const getSolarTerm = (date) => {
  const d = new Date(date)
  const year = d.getFullYear()
  const month = d.getMonth() + 1
  const day = d.getDate()
  
  const terms = [
    { term: '立春', date: '02-04' },
    { term: '雨水', date: '02-19' },
    { term: '惊蛰', date: '03-06' },
    { term: '春分', date: '03-21' },
    { term: '清明', date: '04-05' },
    { term: '谷雨', date: '04-20' },
    { term: '立夏', date: '05-06' },
    { term: '小满', date: '05-21' },
    { term: '芒种', date: '06-06' },
    { term: '夏至', date: '06-22' },
    { term: '小暑', date: '07-07' },
    { term: '大暑', date: '07-23' },
    { term: '立秋', date: '08-08' },
    { term: '处暑', date: '08-23' },
    { term: '白露', date: '09-08' },
    { term: '秋分', date: '09-23' },
    { term: '寒露', date: '10-08' },
    { term: '霜降', date: '10-24' },
    { term: '立冬', date: '11-08' },
    { term: '小雪', date: '11-22' },
    { term: '大雪', date: '12-07' },
    { term: '冬至', date: '12-22' },
    { term: '小寒', date: '01-06' },
    { term: '大寒', date: '01-20' }
  ]

  const currentDate = `${String(month).padStart(2, '0')}-${String(day).padStart(2, '0')}`
  
  for (let i = 0; i < terms.length; i++) {
    const nextTerm = terms[(i + 1) % terms.length]
    const nextDate = nextTerm.date
    let nextYear = year
    if (nextTerm.date < terms[i].date) {
      nextYear = year + 1
    }
    
    if (currentDate >= terms[i].date && currentDate < nextDate) {
      return terms[i].term
    }
  }
  return ''
}