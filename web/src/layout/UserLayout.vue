<template>
  <el-container class="user-layout">
    <el-header class="header" height="60px">
      <div class="header-inner">
        <div class="logo" @click="$router.push('/')">校园二手交易平台</div>
        <el-menu
          mode="horizontal"
          :default-active="activeMenu"
          router
          :ellipsis="false"
          class="nav-menu"
        >
          <el-menu-item index="/">首页</el-menu-item>
          <el-menu-item index="/goods">全部商品</el-menu-item>
          <el-menu-item index="/notice">平台公告</el-menu-item>
        </el-menu>
        <div class="header-right">
          <el-input
            v-model="keyword"
            placeholder="搜索商品"
            clearable
            class="search-input"
            @keyup.enter="onSearch"
          >
            <template #append>
              <el-button @click="onSearch"><el-icon><Search /></el-icon></el-button>
            </template>
          </el-input>

          <!-- 普通用户已登录 -->
          <template v-if="store.isLogin && store.accountType === 'USER'">
            <!-- 消息入口：未读数角标，点击进聊天页 -->
            <el-badge
              :value="chatStore.unreadTotal"
              :hidden="!chatStore.unreadTotal"
              :max="99"
              class="msg-badge"
            >
              <el-icon :size="22" class="msg-icon" title="我的消息" @click="$router.push('/chat')">
                <ChatDotRound />
              </el-icon>
            </el-badge>
            <el-button type="primary" @click="$router.push('/goods/publish')">发布商品</el-button>
            <el-dropdown @command="onCommand">
              <span class="user-name">
                <el-avatar :size="28" :src="store.userInfo?.avatar || undefined">
                  {{ avatarText }}
                </el-avatar>
                <span class="nickname">{{ store.nickname }}</span>
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="/my/goods">我的发布</el-dropdown-item>
                  <el-dropdown-item command="/my/collect">我的收藏</el-dropdown-item>
                  <el-dropdown-item command="/my/address">收货地址</el-dropdown-item>
                  <el-dropdown-item command="/order/buy">我买到的</el-dropdown-item>
                  <el-dropdown-item command="/order/sell">我卖出的</el-dropdown-item>
                  <el-dropdown-item command="/chat">我的消息</el-dropdown-item>
                  <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </template>

          <!-- 管理员已登录，但停留在前台页面 -->
          <template v-else-if="store.isLogin && store.accountType === 'ADMIN'">
            <el-button type="primary" @click="$router.push('/admin')">进入后台管理</el-button>
            <el-button @click="onLogout">退出登录</el-button>
          </template>

          <!-- 未登录 -->
          <template v-else>
            <el-button @click="$router.push('/login')">登录</el-button>
            <el-button type="primary" @click="$router.push('/register')">注册</el-button>
          </template>
        </div>
      </div>
    </el-header>

    <el-main class="main">
      <router-view />
    </el-main>

    <el-footer class="footer" height="48px">校园二手交易平台 · 毕业设计</el-footer>
  </el-container>
</template>

<script setup>
import { computed, onUnmounted, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { ChatDotRound } from '@element-plus/icons-vue'
import { useUserStore } from '@/store/user'
import { useChatStore } from '@/store/chat'

const route = useRoute()
const router = useRouter()
const store = useUserStore()
const chatStore = useChatStore()

/**
 * 未读角标定时对账：
 * WS 推送只是本地 +1，多窗口、断连、丢帧都会让本地计数和服务端脱节，
 * 所以每 60 秒用服务端真实未读数校准一次（页面隐藏时跳过），窗口聚焦时立即校准。
 * 注意：这两个声明必须放在 watch 之前，否则 immediate 回调里调用会命中暂时性死区报错。
 */
const UNREAD_POLL_INTERVAL = 60000
let unreadTimer = null

/**
 * 登录状态变化时初始化/清理聊天：
 * 普通用户登录 → 连接 WebSocket 并拉取未读数；退出或切换账号 → 断开并清空。
 */
watch(
  () => [store.isLogin, store.accountType],
  ([isLogin, type]) => {
    if (isLogin && type === 'USER') {
      chatStore.init()
      startUnreadPolling()
    } else {
      stopUnreadPolling()
      chatStore.reset()
    }
  },
  { immediate: true }
)

function onWindowVisible() {
  if (!document.hidden && store.isLogin && store.accountType === 'USER') {
    chatStore.refreshUnread()
  }
}

function startUnreadPolling() {
  stopUnreadPolling()
  unreadTimer = setInterval(() => {
    if (!document.hidden) {
      chatStore.refreshUnread()
    }
  }, UNREAD_POLL_INTERVAL)
  document.addEventListener('visibilitychange', onWindowVisible)
}

function stopUnreadPolling() {
  if (unreadTimer) {
    clearInterval(unreadTimer)
    unreadTimer = null
  }
  document.removeEventListener('visibilitychange', onWindowVisible)
}

onUnmounted(stopUnreadPolling)

const keyword = ref('')

/** 顶部菜单高亮：详情页等子路径归到对应主菜单 */
const activeMenu = computed(() => {
  if (route.path.startsWith('/goods')) return '/goods'
  if (route.path.startsWith('/notice')) return '/notice'
  return '/'
})

/** 头像没有图片时显示昵称首字 */
const avatarText = computed(() => store.nickname?.charAt(0) || 'U')

/** 搜索：跳商品列表页并带关键词 */
function onSearch() {
  router.push({ path: '/goods', query: keyword.value ? { keyword: keyword.value } : {} })
}

/** 用户下拉菜单命令：路径直接跳转，logout 退出 */
function onCommand(command) {
  if (command === 'logout') {
    onLogout()
  } else {
    router.push(command)
  }
}

async function onLogout() {
  await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
  await store.logout()
  router.push('/login')
}
</script>

<style scoped>
.user-layout {
  min-height: 100vh;
}

.header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  padding: 0;
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  height: 100%;
  display: flex;
  align-items: center;
  gap: 24px;
}

.logo {
  font-size: 18px;
  font-weight: 700;
  color: #409eff;
  cursor: pointer;
  white-space: nowrap;
}

.nav-menu {
  flex: 1;
  border-bottom: none;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 12px;
}

.search-input {
  width: 220px;
}

.msg-badge {
  display: flex;
  align-items: center;
}

.msg-icon {
  cursor: pointer;
  color: #606266;
  transition: color 0.15s;
}

.msg-icon:hover {
  color: #409eff;
}

.user-name {
  display: flex;
  align-items: center;
  gap: 6px;
  cursor: pointer;
  color: #303133;
}

.nickname {
  max-width: 90px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.main {
  padding: 20px;
}

.footer {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #909399;
  font-size: 13px;
}
</style>
