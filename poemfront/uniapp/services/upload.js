import { get } from './request'

/**
 * 获取上传 Token (OSS STS)
 * @param {string} [type='image'] 上传类型 (image/audio)
 */
export const getUploadToken = (type = 'image', ext) => {
  const fallbackExt = type === 'audio' ? 'mp3' : 'jpg'
  return get('/oss/presigned-url', { fileType: type, ext: ext || fallbackExt })
}

const getFileExt = (filePath, fallback) => {
  const cleanPath = String(filePath || '').split('?')[0]
  const matched = cleanPath.match(/\.([a-zA-Z0-9]+)$/)
  return matched ? matched[1].toLowerCase() : fallback
}

const uploadByToken = (filePath, type, duration = 0) => {
  const ext = getFileExt(filePath, type === 'audio' ? 'mp3' : 'jpg')
  return new Promise((resolve, reject) => {
    getUploadToken(type, ext).then((credential) => {
      if (credential.presignedUrl) {
        uni.uploadFile({
          url: credential.presignedUrl,
          filePath,
          name: 'file',
          success: (res) => {
            if (res.statusCode >= 200 && res.statusCode < 300) {
              resolve({ url: credential.cdnUrl || credential.presignedUrl.split('?')[0], duration })
            } else {
              reject(new Error('上传失败'))
            }
          },
          fail: reject
        })
        return
      }

      const { token, key } = credential
      uni.uploadFile({
        url: 'https://oss-cn-hangzhou.aliyuncs.com',
        filePath,
        name: 'file',
        formData: {
          OSSAccessKeyId: token.AccessKeyId,
          policy: token.policy,
          signature: token.signature,
          key,
          success_action_status: '200'
        },
        success: (res) => {
          if (res.statusCode === 200) {
            resolve({ url: `https://poemaster.oss-cn-hangzhou.aliyuncs.com/${key}`, duration })
          } else {
            reject(new Error('上传失败'))
          }
        },
        fail: reject
      })
    }).catch(reject)
  })
}

/**
 * 上传图片
 * @param {string} filePath 文件路径
 * @returns {Promise<{ url: string }>}
 */
export const uploadImage = (filePath) => {
  return uploadByToken(filePath, 'image')
}

/**
 * 上传音频
 * @param {string} filePath 文件路径
 * @param {number} [duration=0] 音频时长(秒)
 * @returns {Promise<{ url: string, duration: number }>}
 */
export const uploadAudio = (filePath, duration = 0) => {
  return uploadByToken(filePath, 'audio', duration)
}

/**
 * 批量上传文件
 * @param {string[]} filePaths 文件路径数组
 * @param {string} [type='image'] 上传类型 (image/audio)
 * @returns {Promise<Array<{ url: string }>>}
 */
export const uploadFiles = (filePaths, type = 'image') => {
  const promises = filePaths.map(filePath => {
    if (type === 'image') {
      return uploadImage(filePath)
    } else if (type === 'audio') {
      return uploadAudio(filePath, 0)
    }
    return Promise.resolve()
  })
  return Promise.all(promises)
}
