<template>
  <div>
    <el-card shadow="never" class="welcome-card">
      <h2>欢迎回来，{{ store.nickname }}</h2>
      <p>
        你当前的身份是
        <el-tag :type="isSuper ? 'danger' : 'primary'" size="small">
          {{ isSuper ? '超级管理员' : '管理员' }}
        </el-tag>
      </p>
      <p class="tip">通过左侧菜单管理平台内容：公告、轮播图、商品分类、商品、用户和数据统计。</p>
    </el-card>

    <el-row :gutter="16" class="section">
      <el-col :span="6" v-for="item in entries" :key="item.path">
        <el-card shadow="hover" class="entry-card" @click="$router.push(item.path)">
          <el-icon :size="32" :color="item.color"><component :is="item.icon" /></el-icon>
          <div class="entry-name">{{ item.name }}</div>
          <div class="entry-desc">{{ item.desc }}</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useUserStore } from '@/store/user'

const store = useUserStore()
const isSuper = computed(() => store.userInfo?.adminRole === 'super_admin')

const allEntries = [
  { path: '/admin/notice', name: '公告管理', desc: '发布、置顶、删除公告', icon: 'Bell', color: '#409eff' },
  { path: '/admin/banner', name: '轮播图管理', desc: '维护首页轮播图', icon: 'Picture', color: '#67c23a' },
  { path: '/admin/type', name: '分类管理', desc: '维护商品分类与排序', icon: 'Files', color: '#e6a23c' },
  { path: '/admin/goods', name: '商品管理', desc: '查询商品、强制下架', icon: 'Goods', color: '#f56c6c' },
  { path: '/admin/user', name: '用户管理', desc: '查询用户、禁用、重置密码', icon: 'User', color: '#909399' },
  // 管理员管理仅超级管理员可见（与侧边菜单、路由守卫保持一致）
  { path: '/admin/admin', name: '管理员管理', desc: '新增管理员、修改角色', icon: 'Avatar', color: '#b88230', superOnly: true },
  { path: '/admin/statistics', name: '数据统计', desc: '平台数据看板与趋势', icon: 'DataAnalysis', color: '#626aef' }
]

// 普通管理员不展示「管理员管理」入口卡片
const entries = computed(() => allEntries.filter(item => !item.superOnly || isSuper.value))
</script>

<style scoped>
.welcome-card h2 {
  margin-top: 0;
}

.tip {
  color: #909399;
}

.entry-card {
  cursor: pointer;
  text-align: center;
  padding: 12px 0;
}

.entry-name {
  margin-top: 10px;
  font-size: 16px;
  font-weight: 600;
}

.entry-desc {
  margin-top: 6px;
  color: #909399;
  font-size: 13px;
}
</style>
