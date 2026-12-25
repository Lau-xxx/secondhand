import request from '@/utils/request'

/**
 * 聊天 REST 接口。
 *
 * WebSocket 负责实时收发消息，REST 负责会话列表、历史记录、已读和未读查询。
 * 所有接口仅普通用户（USER）可用。
 */

/** 从商品详情页发起聊天会话（接收者由后端根据商品发布者确定） */
export const startChat = data => request.post('/chat/start', data)

/** 当前用户的会话列表 */
export const listChatSessions = () => request.get('/chat/sessions')

/** 聊天历史：peerId 必传；beforeId 游标（查更早的消息）；size 默认 20，最大 50 */
export const getChatHistory = params => request.get('/chat/history', { params })

/** 把指定用户发来的消息标记为已读 */
export const markChatRead = peerId => request.put(`/chat/read/${peerId}`)

/** 当前用户总未读消息数 */
export const getChatUnreadCount = () => request.get('/chat/unread/count')
