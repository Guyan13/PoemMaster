const ENV = {
  dev: {
    baseUrl: 'http://localhost:3000/api',
    wsUrl: 'ws://localhost:3000/ws',
    uploadUrl: 'http://localhost:3000/api/upload'
  },
  prod: {
    baseUrl: 'http://8.141.96.143:8080/api/v1',
    wsUrl: 'ws://8.141.96.143:8080/ws',
    uploadUrl: 'http://8.141.96.143:8080/api/v1/upload'
  }
}

const currentEnv = process.env.NODE_ENV === 'production' ? 'prod' : 'dev'

export default ENV[currentEnv]
