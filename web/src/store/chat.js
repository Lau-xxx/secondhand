import { defineStore } from 'pinia'
import { getChatHistory, getChatUnreadCount, listChatSessions, markChatRead } from '@/api/chat'
import { connectChat, disconnectChat, onWsEvent, sendChatMessage } from '@/utils/chatSocket'
import { useUserStore } from '@/store/user'

const HISTORY_PAGE_SIZE = 20

/**
 * 聊天状态：会话列表、各会话消息、未读数、WebSocket 连接状态。
 *
 * 只有普通用户（USER）登录时才初始化（init），退出登录时 reset。
 * 消息发送采用「本地回显 + ACK 替换」：发送后立即上屏（sending 状态），
 * 收到服务端 ACK 后替换成正式消息，收到 ERROR 则标记发送失败。
 */
export const useChatStore = defineStore('chat', {
  state: () => ({
    inited: false, // 是否已初始化（防止重复连接 WebSocket）
    connected: false, // WebSocket 是否在线
    sessions: [], // 会话列表（ChatSessionResponse）
    activePeerId: null, // 当前打开的会话对方用户 id
    messagesMap: {}, // { peerId: [消息...] }，按时间升序
    historyLoadedMap: {}, // { peerId: 是否已加载过完整历史 }（WS 推送会提前建 messagesMap，不能用它判断历史是否已加载）
    hasMoreMap: {}, // { peerId: 是否还有更早的历史消息 }
    loadingHistory: false,
    unreadTotal: 0, // 顶栏铃铛用的总未读数
    offListeners: [] // WebSocket 取消订阅函数集合
  }),

  getters: {
    /** 当前会话的消息列表 */
    activeMessages: state => state.messagesMap[state.activePeerId] || [],
    /** 当前会话对象 */
    activeSession: state => state.sessions.find(s => s.peerId === state.activePeerId) || null,
    /** 当前会话是否还有更早的历史 */
    activeHasMore: state => state.hasMoreMap[state.activePeerId] !== false
  },

  actions: {
    /** 初始化：连 WebSocket + 订阅事件 + 拉会话列表和总未读。整个登录周期只执行一次 */
    init() {
      const userStore = useUserStore()
      if (this.inited || !userStore.isLogin || userStore.accountType !== 'USER') return
      this.inited = true

      connectChat(() => useUserStore().accessToken)

      this.offListeners.push(
        onWsEvent('OPEN', () => { this.connected = true }),
        onWsEvent('CLOSE', () => { this.connected = false }),
        onWsEvent('MESSAGE', frame => this.onIncomingMessage(frame.data)),
        onWsEvent('ACK', frame => this.onAck(frame)),
        onWsEvent('ERROR', frame => this.onError(frame))
      )

      this.loadSessions()
      this.refreshUnread()
    },

    /** 拉取会话列表 */
    async loadSessions() {
      const res = await listChatSessions()
      this.sessions = res.data || []
    },

    /**
     * 静默刷新会话列表（在线状态轮询用）。
     * 以服务端数据为准，但保留本地有、服务端还没有的占位会话（刚发起还没有消息的新会话），
     * 不打断当前聊天、不弹加载态。
     * 同时用各会话未读数之和同步总未读角标，纠正本地计数与服务端的偏差。
     */
    async refreshPresence() {
      try {
        const res = await listChatSessions()
        const serverSessions = res.data || []
        const placeholders = this.sessions.filter(
          s => !serverSessions.find(x => x.peerId === s.peerId)
        )
        this.sessions = [...serverSessions, ...placeholders]
        this.unreadTotal = serverSessions.reduce(
          (sum, s) => sum + (Number(s.unreadCount) || 0),
          0
        )
      } catch (e) {
        // 轮询失败静默跳过，等下一轮
      }
    },

    /** 刷新总未读数 */
    async refreshUnread() {
      const res = await getChatUnreadCount()
      this.unreadTotal = res.data?.totalUnread || 0
    },

    /**
     * 打开一个会话：加载最近一页历史 + 标记已读。
     * 对方还不在会话列表时（刚发起的新会话），先补一条占位会话。
     */
    async openSession(peerId) {
      if (!peerId) return
      this.activePeerId = Number(peerId)

      if (!this.sessions.find(s => s.peerId === this.activePeerId)) {
        this.sessions.unshift({
          peerId: this.activePeerId,
          peerNickname: `用户 #${peerId}`,
          peerAvatar: '',
          lastMessage: '',
          lastMessageType: 0,
          lastMessageTime: null,
          unreadCount: 0,
          online: false
        })
        // 占位会话信息不全，异步刷新一次列表拿到昵称头像
        this.loadSessions()
      }

      // 用 historyLoadedMap 判断：messagesMap 可能已被 WS 推送提前创建（只有几条新消息，不是完整历史）
      if (!this.historyLoadedMap[this.activePeerId]) {
        await this.loadHistory()
      }
      await this.markActiveRead()
    },

    /** 加载历史：默认拉最近一页；loadMore 时用当前最早消息的 id 作游标往前翻 */
    async loadHistory(loadMore = false) {
      const peerId = this.activePeerId
      if (!peerId || this.loadingHistory) return
      this.loadingHistory = true
      try {
        const params = { peerId, size: HISTORY_PAGE_SIZE }
        const old = this.messagesMap[peerId] || []
        if (loadMore && old.length) {
          params.beforeId = old[0].id // 游标：查比最早一条更早的消息
        }
        const res = await getChatHistory(params)
        const list = res.data || []
        this.hasMoreMap[peerId] = list.length >= HISTORY_PAGE_SIZE
        if (loadMore) {
          this.messagesMap[peerId] = [...list, ...old]
        } else {
          // 合并而非覆盖：历史 + 已收到的 WS 推送，按 id 去重、按 id 升序排列
          const merged = [...list]
          for (const m of old) {
            if (!merged.find(x => x.id === m.id)) merged.push(m)
          }
          merged.sort((a, b) => a.id - b.id)
          this.messagesMap[peerId] = merged
          this.historyLoadedMap[peerId] = true
        }
      } finally {
        this.loadingHistory = false
      }
    },

    /**
     * 把当前会话标记为已读。
     * 无论本地未读计数是否为 0 都调服务端：正在查看会话时新到的消息，本地计数是 0，
     * 但服务端仍是未读，必须通知它置为已读，否则下次拉会话列表未读角标会"复活"。
     */
    async markActiveRead() {
      const peerId = this.activePeerId
      if (!peerId) return
      const session = this.sessions.find(s => s.peerId === peerId)
      if (session) {
        const cleared = Number(session.unreadCount) || 0
        session.unreadCount = 0
        if (cleared) {
          this.unreadTotal = Math.max(0, this.unreadTotal - cleared)
        }
      }
      try {
        await markChatRead(peerId)
      } catch (e) {
        // 已读失败不阻塞聊天，下次进入会话会重试
      }
    },

    /**
     * 发送消息：本地先回显一条 sending 状态的临时消息，ACK 到达后替换。
     *
     * @param {Object} p { content, msgType, goodsId? } msgType：0 文本，1 图片（content 为图片 URL）
     * @returns {boolean} 是否成功发出（WebSocket 未连接时返回 false）
     */
    sendMessage({ content, msgType = 0, goodsId = null }) {
      const peerId = this.activePeerId
      if (!peerId) return false
      const userStore = useUserStore()
      const requestId = sendChatMessage({ receiverId: peerId, goodsId, content, msgType })
      if (requestId === null) return false

      const echo = {
        id: `local-${requestId}`,
        requestId,
        senderId: userStore.userInfo?.id,
        receiverId: peerId,
        goodsId,
        content,
        msgType,
        isRead: 0,
        createTime: new Date().toISOString(),
        localStatus: 'sending' // sending → ACK 替换；failed → 发送失败
      }
      if (!this.messagesMap[peerId]) this.messagesMap[peerId] = []
      this.messagesMap[peerId].push(echo)
      this.bumpSession(peerId, echo)
      return true
    },

    /** 收到 ACK：发送成功，把临时消息替换为服务端正式消息 */
    onAck(frame) {
      const msg = frame.data
      // READ 的 ACK 数据是 { peerId }，没有消息体，直接忽略
      if (!msg || !msg.id) return
      const peerId = this.peerOf(msg)
      const list = this.messagesMap[peerId] || []
      const idx = list.findIndex(m => m.requestId === frame.requestId)
      if (idx >= 0) {
        list.splice(idx, 1, msg)
      } else if (!list.find(m => m.id === msg.id)) {
        list.push(msg)
      }
      this.bumpSession(peerId, msg)
    },

    /** 收到对方发来的新消息推送 */
    onIncomingMessage(msg) {
      if (!msg || !msg.id) return
      const peerId = this.peerOf(msg)
      if (!this.messagesMap[peerId]) this.messagesMap[peerId] = []
      if (!this.messagesMap[peerId].find(m => m.id === msg.id)) {
        this.messagesMap[peerId].push(msg)
      }
      this.bumpSession(peerId, msg)

      // 对方能发来消息，说明对方此刻必然在线，立即点亮在线状态
      const peerSession = this.sessions.find(s => s.peerId === peerId)
      if (peerSession) peerSession.online = true

      // 只有「发给我的」消息才计未读
      const myId = useUserStore().userInfo?.id
      if (msg.receiverId !== myId) return

      if (peerId === this.activePeerId) {
        this.markActiveRead() // 正在看这个会话：即时已读
      } else {
        this.unreadTotal += 1
        const session = this.sessions.find(s => s.peerId === peerId)
        if (session) {
          session.unreadCount = (Number(session.unreadCount) || 0) + 1
        } else {
          this.loadSessions() // 陌生会话：刷新列表拿完整信息
        }
      }
    },

    /** 收到错误帧：把对应的临时消息标记为发送失败 */
    onError(frame) {
      if (!frame?.requestId) return
      for (const peerId of Object.keys(this.messagesMap)) {
        const msg = this.messagesMap[peerId].find(m => m.requestId === frame.requestId)
        if (msg) {
          msg.localStatus = 'failed'
          return
        }
      }
    },

    /** 更新会话的最后一条消息并置顶 */
    bumpSession(peerId, msg) {
      const session = this.sessions.find(s => s.peerId === peerId)
      if (!session) {
        this.loadSessions()
        return
      }
      session.lastMessage = msg.msgType === 1 ? '[图片]' : msg.content
      session.lastMessageType = msg.msgType
      session.lastMessageTime = msg.createTime
      this.sessions = [session, ...this.sessions.filter(s => s.peerId !== peerId)]
    },

    /** 计算消息属于哪个会话（对方用户的 id） */
    peerOf(msg) {
      const myId = useUserStore().userInfo?.id
      return msg.senderId === myId ? msg.receiverId : msg.senderId
    },

    /** 退出登录时调用：断开 WebSocket、取消订阅、清空状态 */
    reset() {
      this.offListeners.forEach(off => off())
      this.offListeners = []
      disconnectChat()
      this.$reset()
    }
  }
})
