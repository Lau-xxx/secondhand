/**
 * 聊天 WebSocket 连接管理器（单例）。
 *
 * 后端协议（见 ChatWebSocketHandler / ChatSocketRequest / ChatSocketResponse）：
 * - 连接地址：/ws/chat?token=<accessToken>，握手时从 URL 取 token 鉴权
 * - 客户端发送帧：{ type: 'SEND' | 'READ' | 'PING', requestId, receiverId?, goodsId?, content?, msgType?, peerId? }
 * - 服务端响应帧：{ type: 'CONNECTED' | 'MESSAGE' | 'ACK' | 'PONG' | 'ERROR', requestId, code, msg, data }
 *
 * 功能：自动心跳、断线自动重连（重连时取最新 token）、事件订阅。
 */

const HEARTBEAT_INTERVAL = 25000 // 心跳间隔 25 秒
const RECONNECT_DELAY = 3000 // 断线重连间隔 3 秒

let socket = null
let heartbeatTimer = null
let reconnectTimer = null
let manualClose = false
let tokenProvider = null // 取最新 accessToken 的回调（重连时 token 可能已刷新）
let requestSeq = 0

// 事件监听表：{ CONNECTED: [cb...], MESSAGE: [cb...], ... }
const listeners = {}

function emit(type, frame) {
  ;(listeners[type] || []).forEach(cb => cb(frame))
}

/**
 * 订阅 WebSocket 事件。
 *
 * 服务端帧类型：CONNECTED / MESSAGE / ACK / PONG / ERROR；
 * 另有本地事件：OPEN（连接建立）/ CLOSE（连接断开）。
 *
 * @param {string} type 事件类型
 * @param {Function} cb 回调，参数为完整响应帧（本地事件无参数）
 * @returns {Function} 取消订阅函数
 */
export function onWsEvent(type, cb) {
  if (!listeners[type]) listeners[type] = []
  listeners[type].push(cb)
  return () => {
    listeners[type] = listeners[type].filter(f => f !== cb)
  }
}

/** 生成连接地址：经过 Vite /ws 代理转发到后端 8080 */
function buildUrl(token) {
  const protocol = location.protocol === 'https:' ? 'wss' : 'ws'
  return `${protocol}://${location.host}/ws/chat?token=${encodeURIComponent(token)}`
}

/**
 * 建立 WebSocket 连接。
 *
 * @param {Function} getToken 返回当前最新 accessToken 的函数
 */
export function connectChat(getToken) {
  tokenProvider = getToken
  manualClose = false
  doConnect()
}

function doConnect() {
  const token = tokenProvider?.()
  if (!token) return
  // 已连接或正在连接中，不重复建连
  if (socket && (socket.readyState === WebSocket.OPEN || socket.readyState === WebSocket.CONNECTING)) return

  socket = new WebSocket(buildUrl(token))

  socket.onopen = () => {
    emit('OPEN')
    startHeartbeat()
  }

  socket.onmessage = event => {
    let frame
    try {
      frame = JSON.parse(event.data)
    } catch (e) {
      return // 非 JSON 帧直接忽略
    }
    if (frame?.type) {
      emit(frame.type, frame)
    }
  }

  socket.onclose = () => {
    stopHeartbeat()
    socket = null
    emit('CLOSE')
    // 非手动断开且仍处于登录态 → 自动重连（重连时用最新 token）
    if (!manualClose && tokenProvider?.()) {
      reconnectTimer = setTimeout(doConnect, RECONNECT_DELAY)
    }
  }

  socket.onerror = () => {
    // 出错后浏览器会接着触发 onclose，重连逻辑统一放在 onclose
    socket?.close()
  }
}

function startHeartbeat() {
  stopHeartbeat()
  heartbeatTimer = setInterval(() => {
    sendFrame({ type: 'PING', requestId: nextRequestId() })
  }, HEARTBEAT_INTERVAL)
}

function stopHeartbeat() {
  if (heartbeatTimer) {
    clearInterval(heartbeatTimer)
    heartbeatTimer = null
  }
}

/** 主动断开连接（退出登录时调用），断开后不再自动重连 */
export function disconnectChat() {
  manualClose = true
  tokenProvider = null
  stopHeartbeat()
  if (reconnectTimer) {
    clearTimeout(reconnectTimer)
    reconnectTimer = null
  }
  socket?.close()
  socket = null
}

/** 生成客户端请求编号：时间戳 + 自增序号，用于匹配 ACK 与原始请求 */
function nextRequestId() {
  requestSeq += 1
  return `${Date.now()}-${requestSeq}`
}

/** 连接是否已建立且可发送 */
export function isWsOpen() {
  return socket?.readyState === WebSocket.OPEN
}

/** 发送原始帧；连接未就绪时返回 false */
export function sendFrame(frame) {
  if (!isWsOpen()) return false
  socket.send(JSON.stringify(frame))
  return true
}

/**
 * 发送聊天消息。
 *
 * @param {Object} p { receiverId, goodsId?, content, msgType } msgType：0 文本，1 图片（content 为图片 URL）
 * @returns {string|null} 成功返回 requestId（用于匹配 ACK），失败返回 null
 */
export function sendChatMessage({ receiverId, goodsId = null, content, msgType = 0 }) {
  const requestId = nextRequestId()
  const ok = sendFrame({ type: 'SEND', requestId, receiverId, goodsId, content, msgType })
  return ok ? requestId : null
}

/** WebSocket 方式标记已读（REST 的 PUT /chat/read/{peerId} 之外的备选通道） */
export function sendChatRead(peerId) {
  return sendFrame({ type: 'READ', requestId: nextRequestId(), peerId })
}
