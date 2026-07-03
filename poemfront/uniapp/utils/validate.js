export const validatePhone = (phone) => {
  const regex = /^1[3-9]\d{9}$/
  return regex.test(phone)
}

export const validateEmail = (email) => {
  const regex = /^[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\.[a-zA-Z]{2,}$/
  return regex.test(email)
}

export const validatePassword = (password) => {
  if (!password || password.length < 6) return false
  if (password.length > 32) return false
  return true
}

export const validateNickname = (nickname) => {
  if (!nickname || nickname.length < 2) return false
  if (nickname.length > 20) return false
  const regex = /^[\u4e00-\u9fa5a-zA-Z0-9_]+$/
  return regex.test(nickname)
}

export const validateRealName = (name) => {
  if (!name || name.length < 2) return false
  const regex = /^[\u4e00-\u9fa5]{2,10}$/
  return regex.test(name)
}

export const validateIDCard = (idCard) => {
  if (!idCard) return false
  const regex = /^[1-9]\d{5}(18|19|20)\d{2}(0[1-9]|1[0-2])(0[1-9]|[12]\d|3[01])\d{3}[\dXx]$/
  return regex.test(idCard)
}

export const validateScore = (score) => {
  const num = parseFloat(score)
  return !isNaN(num) && num >= 0 && num <= 100
}

export const validateContent = (content) => {
  if (!content || content.trim().length === 0) return false
  if (content.length > 5000) return false
  return true
}

export const containsSensitiveWord = (text) => {
  const sensitiveWords = ['敏感词1', '敏感词2', '敏感词3']
  return sensitiveWords.some(word => text.includes(word))
}

export const validatePoetry = (content) => {
  if (!validateContent(content)) return false
  if (containsSensitiveWord(content)) return false
  return true
}

export const validateImageSize = (size) => {
  const maxSize = 10 * 1024 * 1024
  return size <= maxSize
}

export const validateAudioDuration = (duration) => {
  const maxDuration = 120
  return duration <= maxDuration
}

export const validateTeamName = (name) => {
  if (!name || name.length < 2) return false
  if (name.length > 20) return false
  const regex = /^[\u4e00-\u9fa5a-zA-Z0-9_]+$/
  return regex.test(name)
}

export const validateInviteCode = (code) => {
  if (!code || code.length !== 6) return false
  const regex = /^[A-Za-z0-9]{6}$/
  return regex.test(code)
}

export const validatePlanTitle = (title) => {
  if (!title || title.length < 2) return false
  if (title.length > 50) return false
  return true
}

export const validatePlanDays = (days) => {
  const num = parseInt(days)
  return !isNaN(num) && num >= 1 && num <= 365
}