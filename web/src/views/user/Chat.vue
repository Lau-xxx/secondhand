<template>
  <div class="page">
    <el-card shadow="never" class="chat-card" :body-style="{ padding: 0, height: '100%' }">
      <div class="chat-wrap">
        <!-- 左侧：会话列表 -->
        <aside class="session-list">
          <div class="session-header">
            <span class="title">消息</span>
            <span class="conn" :class="{ on: chatStore.connected }">
              <i class="conn-dot" />{{ chatStore.connected ? '已连接' : '连接中' }}
            </span>
          </div>
          <el-scrollbar class="session-scroll">
            <div
              v-for="s in chatStore.sessions"
              :key="s.peerId"
              class="session-item"
              :class="{ active: s.peerId === chatStore.activePeerId }"
              @click="onSelectSession(s)"
            >
              <el-badge :value="s.unreadCount" :hidden="!s.unreadCount" :max="99">
                <el-avatar :size="42" :src="s.peerAvatar || undefined">
                  {{ (s.peerNickname || 'U').charAt(0) }}
                </el-avatar>
              </el-badge>
              <div class="session-main">
                <div class="session-top">
                  <span class="name">{{ s.peerNickname || `用户 #${s.peerId}` }}</span>
                  <span class="time">{{ formatChatTime(s.lastMessageTime) }}</span>
                </div>
                <div class="session-bottom">
                  <span class="preview">
                    {{ s.lastMessageType === 1 ? '[图片]' : (s.lastMessage || '暂无消息') }}
                  </span>
                  <i class="online-dot" :class="{ on: s.online }" :title="s.online ? '在线' : '离线'" />
                </div>
              </div>
            </div>
            <el-empty v-if="!chatStore.sessions.length" description="还没有会话，去商品详情页联系卖家吧" :image-size="70" />
          </el-scrollbar>
        </aside>

        <!-- 右侧：聊天窗口 -->
        <section class="chat-main">
          <template v-if="chatStore.activeSession">
            <header class="chat-header">
              <span class="peer-name">
                {{ chatStore.activeSession.peerNickname || `用户 #${chatStore.activePeerId}` }}
              </span>
              <span class="peer-status" :class="{ on: chatStore.activeSession.online }">
                {{ chatStore.activeSession.online ? '在线' : '离线' }}
              </span>
            </header>

            <!-- 消息区 -->
            <div ref="msgBox" class="msg-box" @scroll="onScroll">
              <div v-if="chatStore.activeHasMore" class="load-more">
                <el-button link type="primary" :loading="chatStore.loadingHistory" @click="onLoadMore">
                  加载更早的消息
                </el-button>
              </div>
              <div
                v-for="m in chatStore.activeMessages"
                :key="m.id"
                class="msg-row"
                :class="{ mine: m.senderId === myId }"
              >
                <div class="msg-col">
                  <div class="bubble" :class="{ image: m.msgType === 1, failed: m.localStatus === 'failed' }">
                    <el-image
                      v-if="m.msgType === 1"
                      :src="m.content"
                      fit="cover"
                      class="msg-img"
                      :preview-src-list="[m.content]"
                      preview-teleported
                    />
                    <template v-else>{{ m.content }}</template>
                  </div>
                  <div class="msg-meta">
                    <template v-if="m.localStatus === 'sending'">发送中…</template>
                    <template v-else-if="m.localStatus === 'failed'"><span class="fail-text">发送失败</span></template>
                    <template v-else>{{ formatChatTime(m.createTime) }}</template>
                  </div>
                </div>
              </div>
            </div>

            <!-- 输入区 -->
            <footer class="input-area">
              <el-input
                v-model="draft"
                type="textarea"
                :rows="3"
                resize="none"
                maxlength="1000"
                placeholder="输入消息，Enter 发送，Shift+Enter 换行"
                @keydown.enter.exact.prevent="onSendText"
              />
              <div class="input-bar">
                <el-button :icon="Picture" circle title="发送图片" @click="fileInput.click()" />
                <input ref="fileInput" type="file" accept="image/*" hidden @change="onSendImage" />
                <span class="count">{{ draft.length }}/1000</span>
                <el-button type="primary" :disabled="!draft.trim()" @click="onSendText">发送</el-button>
              </div>
            </footer>
          </template>

          <el-empty v-else description="选择左侧会话开始聊天" class="empty-main" />
        </section>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { nextTick, onMounted, onUnmounted, ref, watch } from 'vue'
import { useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Picture } from '@element-plus/icons-vue'
import { useChatStore } from '@/store/chat'
import { useUserStore } from '@/store/user'
import { uploadImage } from '@/api/upload'
import { formatChatTime } from '@/utils/dict'

const route = useRoute()
const chatStore = useChatStore()
const userStore = useUserStore()

const myId = userStore.userInfo?.id
const draft = ref('')
const msgBox = ref(null)
const fileInput = ref(null)
/** 用户是否停留在消息区底部附近：自己发消息或本来就在底部时才自动滚到底 */
const nearBottom = ref(true)

/** 在线状态轮询间隔（后端 online 字段只在拉会话列表时计算，没有上下线推送，只能定时刷新） */
const PRESENCE_INTERVAL = 30000
let presenceTimer = null

/** 浏览器窗口重新可见时立刻刷新一次在线状态 */
function onWindowVisible() {
  if (!document.hidden) {
    chatStore.refreshPresence()
  }
}

onMounted(async () => {
  chatStore.init()
  // 每次进聊天页都刷新一次会话列表（init 只在登录后第一次调用）
  await chatStore.loadSessions()
  // 从商品详情页「联系卖家」跳进来时带 peerId，直接打开对应会话
  if (route.query.peerId) {
    await openPeer(Number(route.query.peerId))
  }
  // 每 30 秒静默刷新一次在线状态；离开聊天页时停止
  presenceTimer = setInterval(() => chatStore.refreshPresence(), PRESENCE_INTERVAL)
  document.addEventListener('visibilitychange', onWindowVisible)
})

onUnmounted(() => {
  if (presenceTimer) {
    clearInterval(presenceTimer)
    presenceTimer = null
  }
  document.removeEventListener('visibilitychange', onWindowVisible)
})

/** 地址栏 peerId 变化（再次从详情页发起聊天）时切换会话 */
watch(() => route.query.peerId, async val => {
  if (val && Number(val) !== chatStore.activePeerId) {
    await openPeer(Number(val))
  }
})

/** 消息数量变化时，只有用户本来就在底部附近才自动滚到底 */
watch(() => chatStore.activeMessages.length, async () => {
  if (nearBottom.value) {
    await scrollToBottom()
  }
})

async function openPeer(peerId) {
  await chatStore.openSession(peerId)
  nearBottom.value = true
  await scrollToBottom()
}

function onSelectSession(session) {
  if (session.peerId !== chatStore.activePeerId) {
    openPeer(session.peerId)
  }
}

/** 加载更早历史：保持当前滚动位置，不被顶回最上面 */
async function onLoadMore() {
  const el = msgBox.value
  const prevHeight = el?.scrollHeight || 0
  await chatStore.loadHistory(true)
  await nextTick()
  if (el) {
    el.scrollTop = el.scrollHeight - prevHeight
  }
}

function onScroll() {
  const el = msgBox.value
  if (!el) return
  nearBottom.value = el.scrollHeight - el.scrollTop - el.clientHeight < 80
}

async function scrollToBottom() {
  await nextTick()
  const el = msgBox.value
  if (el) el.scrollTop = el.scrollHeight
}

/** 发送文本消息 */
function onSendText() {
  const content = draft.value.trim()
  if (!content) return
  if (!chatStore.connected) {
    ElMessage.warning('连接已断开，正在自动重连，请稍后再试')
    return
  }
  if (chatStore.sendMessage({ content, msgType: 0 })) {
    draft.value = ''
    nearBottom.value = true
    scrollToBottom()
  }
}

/** 发送图片消息：先走上传接口拿 URL，再以 msgType=1 发送 */
async function onSendImage(e) {
  const file = e.target.files?.[0]
  e.target.value = '' // 清空选择，允许重复选同一张图
  if (!file) return
  if (!file.type.startsWith('image/')) {
    ElMessage.warning('只能选择图片文件')
    return
  }
  if (!chatStore.connected) {
    ElMessage.warning('连接已断开，正在自动重连，请稍后再试')
    return
  }
  const res = await uploadImage(file)
  chatStore.sendMessage({ content: res.data.url, msgType: 1 })
  nearBottom.value = true
  scrollToBottom()
}
</script>

<style scoped>
.chat-card {
  height: calc(100vh - 148px);
  min-height: 480px;
}

.chat-wrap {
  display: flex;
  height: 100%;
}

/* ---- 左侧会话列表 ---- */
.session-list {
  width: 280px;
  flex-shrink: 0;
  border-right: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
}

.session-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 16px;
  border-bottom: 1px solid #e4e7ed;
}

.session-header .title {
  font-weight: 600;
  font-size: 15px;
}

.conn {
  font-size: 12px;
  color: #f56c6c;
  display: flex;
  align-items: center;
  gap: 4px;
}

.conn.on {
  color: #67c23a;
}

.conn-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: currentColor;
  display: inline-block;
}

.session-scroll {
  flex: 1;
}

.session-item {
  display: flex;
  gap: 10px;
  padding: 12px 16px;
  cursor: pointer;
  transition: background 0.15s;
}

.session-item:hover {
  background: #f5f7fa;
}

.session-item.active {
  background: #ecf5ff;
}

.session-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
  justify-content: center;
  gap: 4px;
}

.session-top {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.session-top .name {
  font-size: 14px;
  color: #303133;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.session-top .time {
  font-size: 12px;
  color: #909399;
  flex-shrink: 0;
}

.session-bottom {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.session-bottom .preview {
  font-size: 12px;
  color: #909399;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.online-dot {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  background: #c0c4cc;
  flex-shrink: 0;
}

.online-dot.on {
  background: #67c23a;
}

/* ---- 右侧聊天窗口 ---- */
.chat-main {
  flex: 1;
  min-width: 0;
  display: flex;
  flex-direction: column;
}

.chat-header {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 20px;
  border-bottom: 1px solid #e4e7ed;
}

.peer-name {
  font-weight: 600;
  font-size: 15px;
}

.peer-status {
  font-size: 12px;
  color: #909399;
}

.peer-status.on {
  color: #67c23a;
}

.msg-box {
  flex: 1;
  overflow-y: auto;
  padding: 16px 20px;
  background: #f7f8fa;
}

.load-more {
  text-align: center;
  margin-bottom: 8px;
}

.msg-row {
  display: flex;
  margin-bottom: 14px;
}

.msg-row.mine {
  justify-content: flex-end;
}

.msg-col {
  max-width: 60%;
  display: flex;
  flex-direction: column;
}

.msg-row.mine .msg-col {
  align-items: flex-end;
}

.bubble {
  padding: 10px 14px;
  border-radius: 10px;
  background: #fff;
  color: #303133;
  font-size: 14px;
  line-height: 1.6;
  word-break: break-word;
  white-space: pre-wrap;
  box-shadow: 0 1px 2px rgba(0, 0, 0, 0.06);
}

.msg-row.mine .bubble {
  background: #409eff;
  color: #fff;
}

.bubble.image {
  padding: 4px;
  background: transparent;
  box-shadow: none;
}

.bubble.failed {
  opacity: 0.6;
}

.msg-img {
  width: 180px;
  height: 180px;
  border-radius: 8px;
  display: block;
}

.msg-meta {
  font-size: 12px;
  color: #a8abb2;
  margin-top: 4px;
}

.fail-text {
  color: #f56c6c;
}

/* ---- 输入区 ---- */
.input-area {
  border-top: 1px solid #e4e7ed;
  padding: 12px 16px;
}

.input-area :deep(.el-textarea__inner) {
  box-shadow: none;
  background: #f7f8fa;
}

.input-bar {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 10px;
}

.input-bar .count {
  flex: 1;
  text-align: right;
  font-size: 12px;
  color: #c0c4cc;
}

.empty-main {
  margin: auto;
}
</style>
