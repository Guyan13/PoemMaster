export const formatPoetry = (content, lineLength = 10) => {
  if (!content) return ''
  const lines = content.split(/[，。！？；：]/).filter(line => line.trim())
  return lines.map(line => line.trim()).join('\n')
}

export const formatAuthor = (author, dynasty) => {
  if (!author) return ''
  if (!dynasty) return author
  return `${dynasty}·${author}`
}

export const formatScore = (score) => {
  if (!score && score !== 0) return '0'
  return Number(score).toLocaleString()
}

export const formatNumber = (num) => {
  if (!num && num !== 0) return '0'
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return Number(num).toLocaleString()
}

export const formatLevelName = (level) => {
  const names = ['童生', '秀才', '举人', '进士', '状元']
  return names[level] || names[0]
}

export const formatLevelColor = (level) => {
  const colors = ['#999999', '#52C41A', '#FAAD14', '#FF6B6B', '#8B4513']
  return colors[level] || colors[0]
}

export const truncateText = (text, maxLength = 50) => {
  if (!text) return ''
  if (text.length <= maxLength) return text
  return text.slice(0, maxLength) + '...'
}

export const highlightKeyword = (text, keyword) => {
  if (!text || !keyword) return text
  const regex = new RegExp(`(${keyword})`, 'gi')
  return text.replace(regex, '<mark>$1</mark>')
}

export const formatDuration = (seconds) => {
  if (!seconds || seconds < 0) return '0秒'
  const mins = Math.floor(seconds / 60)
  const secs = seconds % 60
  if (mins > 0) {
    return `${mins}分${secs}秒`
  }
  return `${secs}秒`
}

export const formatPoetryType = (type) => {
  const types = {
    'shi': '诗',
    'ci': '词',
    'qu': '曲',
    'fu': '赋'
  }
  return types[type] || type
}

export const formatDynasty = (dynasty) => {
  const dynasties = {
    'tang': '唐',
    'song': '宋',
    'ming': '明',
    'qing': '清',
    'yuan': '元',
    'han': '汉'
  }
  return dynasties[dynasty] || dynasty
}

export const formatDifficulty = (level) => {
  const levels = ['简单', '普通', '困难', '挑战', '地狱']
  return levels[level] || levels[0]
}

export const formatDifficultyColor = (level) => {
  const colors = ['#52C41A', '#1890FF', '#FAAD14', '#FF6B6B', '#722ED1']
  return colors[level] || colors[0]
}