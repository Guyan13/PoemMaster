import { cache } from '../utils/cache'

const SPRING_HOST = '8.141.96.143'
const SPRING_PORT = 8080
const WS_BASE_URL = `ws://${SPRING_HOST}:${SPRING_PORT}/ws`

const HEARTBEAT_INTERVAL = 10000
const RECONNECT_INTERVAL = 90000
const MAX_RECONNECT_ATTEMPTS = 5

class StompWebSocket {
  constructor() {
    this.socket = null
    this.connected = false
    this.connecting = false
    this.subscriptions = new Map()
    this.heartbeatTimer = null
    this.reconnectTimer = null
    this.reconnectAttempts = 0
    this.pendingMessages = []
    this.sessionId = null
  }

  connect(onConnect, onError) {
    if (this.connected || this.connecting) return
    this.connecting = true

    const token = cache.get('token')
    const url = token ? `${WS_BASE_URL}?access_token=${encodeURIComponent(token)}` : WS_BASE_URL

    this.socket = uni.connectSocket({
      url,
      header: {
        Authorization: token ? `Bearer ${token}` : undefined
      },
      success: () => {
        console.log('[WebSocket] connectSocket success')
      },
      fail: (err) => {
        console.error('[WebSocket] connectSocket fail', err)
        this.connecting = false
        if (onError) onError(err)
        this.scheduleReconnect(onConnect, onError)
      }
    })

    this.socket.onOpen(() => {
      console.log('[WebSocket] onOpen')
      this.sendFrame('CONNECT', {
        'accept-version': '1.2',
        host: 'poemaster',
        'heart-beat': `${HEARTBEAT_INTERVAL},${HEARTBEAT_INTERVAL}`,
        ...(token ? { Authorization: `Bearer ${token}` } : {})
      })
    })

    this.socket.onMessage((res) => {
      this.handleMessage(res.data, onConnect, onError)
    })

    this.socket.onClose(() => {
      console.log('[WebSocket] onClose')
      this.cleanup()
      this.scheduleReconnect(onConnect, onError)
    })

    this.socket.onError((err) => {
      console.error('[WebSocket] onError', err)
      this.cleanup()
      if (onError) onError(err)
      this.scheduleReconnect(onConnect, onError)
    })
  }

  handleMessage(data, onConnect, onError) {
    if (typeof data !== 'string') {
      try {
        const arrayBuffer = data
        data = new TextDecoder().decode(arrayBuffer)
      } catch (e) {
        console.error('[WebSocket] decode error', e)
        return
      }
    }

    const frames = data.split('\x00').filter(f => f.trim())
    for (const frame of frames) {
      this.parseFrame(frame, onConnect, onError)
    }
  }

  parseFrame(frame, onConnect, onError) {
    const lines = frame.split('\n')
    const command = lines[0].trim()
    const headers = {}
    let bodyStart = -1

    for (let i = 1; i < lines.length; i++) {
      const line = lines[i]
      if (line === '' && bodyStart === -1) {
        bodyStart = i + 1
        break
      }
      const colonIndex = line.indexOf(':')
      if (colonIndex > 0) {
        headers[line.substring(0, colonIndex)] = line.substring(colonIndex + 1)
      }
    }

    const body = bodyStart > 0 ? lines.slice(bodyStart).join('\n') : ''

    switch (command) {
      case 'CONNECTED':
        this.connected = true
        this.connecting = false
        this.reconnectAttempts = 0
        this.sessionId = headers['session'] || headers['session-id'] || null
        this.startHeartbeat()
        this.flushPendingMessages()
        if (onConnect) onConnect(headers)
        break
      case 'MESSAGE':
        this.handleServerMessage(headers, body)
        break
      case 'ERROR':
        console.error('[WebSocket] STOMP ERROR', headers, body)
        if (onError) onError(new Error(body || headers.message || 'STOMP error'))
        break
      case 'RECEIPT':
        console.log('[WebSocket] RECEIPT', headers['receipt-id'])
        break
    }
  }

  handleServerMessage(headers, body) {
    const destination = headers.destination
    if (!destination) return

    const callbacks = this.subscriptions.get(destination)
    if (callbacks) {
      let payload = body
      try {
        payload = JSON.parse(body)
      } catch (e) {
        // keep raw string
      }
      callbacks.forEach(cb => {
        try {
          cb(payload, headers)
        } catch (err) {
          console.error('[WebSocket] callback error', err)
        }
      })
    }
  }

  subscribe(destination, callback) {
    if (!this.subscriptions.has(destination)) {
      this.subscriptions.set(destination, new Set())
      if (this.connected) {
        this.sendFrame('SUBSCRIBE', {
          id: this.generateId(),
          destination
        })
      }
    }
    this.subscriptions.get(destination).add(callback)

    return () => {
      const cbs = this.subscriptions.get(destination)
      if (cbs) {
        cbs.delete(callback)
        if (cbs.size === 0) {
          this.subscriptions.delete(destination)
          if (this.connected) {
            this.sendFrame('UNSUBSCRIBE', { id: this.generateId() })
          }
        }
      }
    }
  }

  send(destination, body, headers = {}) {
    const frameHeaders = {
      destination,
      'content-type': 'application/json',
      ...headers
    }
    const payload = typeof body === 'string' ? body : JSON.stringify(body)
    if (this.connected) {
      this.sendFrame('SEND', frameHeaders, payload)
    } else {
      this.pendingMessages.push({ command: 'SEND', headers: frameHeaders, body: payload })
    }
  }

  sendFrame(command, headers = {}, body = '') {
    if (!this.socket || (!this.connected && command !== 'CONNECT')) return
    let frame = command + '\n'
    for (const [key, value] of Object.entries(headers)) {
      if (value !== undefined && value !== null) {
        frame += `${key}:${value}\n`
      }
    }
    frame += '\n' + body + '\x00'
    this.socket.send({ data: frame })
  }

  startHeartbeat() {
    this.stopHeartbeat()
    this.heartbeatTimer = setInterval(() => {
      if (this.connected && this.socket) {
        this.socket.send({ data: '\n' })
      }
    }, HEARTBEAT_INTERVAL)
  }

  stopHeartbeat() {
    if (this.heartbeatTimer) {
      clearInterval(this.heartbeatTimer)
      this.heartbeatTimer = null
    }
  }

  scheduleReconnect(onConnect, onError) {
    if (this.reconnectTimer) return
    if (this.reconnectAttempts >= MAX_RECONNECT_ATTEMPTS) {
      console.error('[WebSocket] max reconnect attempts reached')
      return
    }
    this.reconnectAttempts++
    console.log(`[WebSocket] reconnect in ${RECONNECT_INTERVAL}ms, attempt ${this.reconnectAttempts}`)
    this.reconnectTimer = setTimeout(() => {
      this.reconnectTimer = null
      this.connect(onConnect, onError)
    }, RECONNECT_INTERVAL)
  }

  flushPendingMessages() {
    while (this.pendingMessages.length > 0) {
      const msg = this.pendingMessages.shift()
      this.sendFrame(msg.command, msg.headers, msg.body)
    }
  }

  cleanup() {
    this.connected = false
    this.connecting = false
    this.stopHeartbeat()
    if (this.socket) {
      try {
        this.socket.close()
      } catch (e) {}
      this.socket = null
    }
  }

  disconnect() {
    this.cleanup()
    if (this.reconnectTimer) {
      clearTimeout(this.reconnectTimer)
      this.reconnectTimer = null
    }
    this.reconnectAttempts = MAX_RECONNECT_ATTEMPTS
    this.subscriptions.clear()
    this.pendingMessages = []
    console.log('[WebSocket] disconnected')
  }

  generateId() {
    return 'sub-' + Math.random().toString(36).substr(2, 9)
  }
}

let instance = null

export const getWebSocket = () => {
  if (!instance) {
    instance = new StompWebSocket()
  }
  return instance
}

export const connectWebSocket = (onConnect, onError) => {
  return getWebSocket().connect(onConnect, onError)
}

export const subscribeTopic = (destination, callback) => {
  return getWebSocket().subscribe(destination, callback)
}

export const sendMessage = (destination, body, headers) => {
  return getWebSocket().send(destination, body, headers)
}

export const disconnectWebSocket = () => {
  if (instance) {
    instance.disconnect()
    instance = null
  }
}

export default {
  getWebSocket,
  connectWebSocket,
  subscribeTopic,
  sendMessage,
  disconnectWebSocket
}
