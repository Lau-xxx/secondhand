<template>
  <el-container class="admin-layout">
    <el-aside width="220px" class="aside">
      <div class="admin-logo">二手平台后台</div>
      <el-menu
        :default-active="$route.path"
        router
        background-color="#001529"
        text-color="rgba(255, 255, 255, 0.65)"
        active-text-color="#ffffff"
      >
        <el-menu-item index="/admin">
          <el-icon><HomeFilled /></el-icon><span>后台首页</span>
        </el-menu-item>
        <el-menu-item index="/admin/notice">
          <el-icon><Bell /></el-icon><span>公告管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/banner">
          <el-icon><Picture /></el-icon><span>轮播图管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/type">
          <el-icon><Files /></el-icon><span>分类管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/goods">
          <el-icon><Goods /></el-icon><span>商品管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/user">
          <el-icon><User /></el-icon><span>用户管理</span>
        </el-menu-item>
        <!-- 管理员管理仅超级管理员可见 -->
        <el-menu-item v-if="isSuper" index="/admin/admin">
          <el-icon><Avatar /></el-icon><span>管理员管理</span>
        </el-menu-item>
        <el-menu-item index="/admin/statistics">
          <el-icon><DataAnalysis /></el-icon><span>数据统计</span>
        </el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <el-header class="admin-header" height="60px">
        <span class="page-title">{{ $route.meta.title }}</span>
        <el-dropdown @command="onCommand">
          <span class="admin-info">
            {{ store.nickname }}
            <el-tag size="small" :type="isSuper ? 'danger' : 'primary'" class="role-tag">
              {{ isSuper ? '超级管理员' : '管理员' }}
            </el-tag>
            <el-icon><ArrowDown /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="front">返回前台首页</el-dropdown-item>
              <el-dropdown-item divided command="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>
      <el-main class="admin-main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'

const router = useRouter()
const store = useUserStore()

const isSuper = computed(() => store.userInfo?.adminRole === 'super_admin')

async function onCommand(command) {
  if (command === 'front') {
    router.push('/')
    return
  }
  if (command === 'logout') {
    await ElMessageBox.confirm('确定退出登录吗？', '提示', { type: 'warning' })
    await store.logout()
    router.push('/login')
  }
}
</script>

<style scoped>
.admin-layout {
  /* 布局锁死为一屏高：页面本身不滚动，只有右侧内容区自己滚，左侧菜单自然固定 */
  height: 100vh;
}

.aside {
  background-color: #001529;
  height: 100vh;
  /* 菜单项太多超出屏幕时，侧边栏自己滚动，不挤右侧内容 */
  overflow-y: auto;
}

.admin-logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 17px;
  font-weight: 700;
}

.aside :deep(.el-menu) {
  border-right: none;
}

.admin-header {
  background: #fff;
  border-bottom: 1px solid #e4e7ed;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.page-title {
  font-size: 16px;
  font-weight: 600;
}

.admin-info {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
}

.admin-main {
  background: #f5f7fa;
  /* 内容区高度 = 屏幕高 - 顶栏高，超出部分在内容区内部滚动 */
  height: calc(100vh - 60px);
  overflow-y: auto;
}
</style>
