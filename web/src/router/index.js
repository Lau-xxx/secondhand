import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

/**
 * 路由表。
 *
 * meta 约定：
 * - requiresAuth：需要登录
 * - accountType：'USER' 仅普通用户可访问，'ADMIN' 仅管理员可访问（配在父路由上，子路由自动继承）
 */
const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { title: '登录' }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { title: '注册' }
  },
  {
    // 普通用户端（带顶部导航布局）
    path: '/',
    component: () => import('@/layout/UserLayout.vue'),
    children: [
      { path: '', name: 'Home', component: () => import('@/views/user/Home.vue'), meta: { title: '首页' } },
      { path: 'goods', name: 'GoodsList', component: () => import('@/views/user/GoodsList.vue'), meta: { title: '全部商品' } },
      // 注意：goods/publish、goods/edit/:id 是静态段，优先级高于 goods/:id，不会冲突
      { path: 'goods/publish', name: 'GoodsPublish', component: () => import('@/views/user/GoodsEdit.vue'), meta: { title: '发布商品', requiresAuth: true, accountType: 'USER' } },
      { path: 'goods/edit/:id', name: 'GoodsEdit', component: () => import('@/views/user/GoodsEdit.vue'), meta: { title: '编辑商品', requiresAuth: true, accountType: 'USER' } },
      { path: 'goods/:id', name: 'GoodsDetail', component: () => import('@/views/user/GoodsDetail.vue'), meta: { title: '商品详情' } },
      { path: 'my/goods', name: 'MyGoods', component: () => import('@/views/user/MyGoods.vue'), meta: { title: '我的发布', requiresAuth: true, accountType: 'USER' } },
      { path: 'my/collect', name: 'MyCollect', component: () => import('@/views/user/MyCollect.vue'), meta: { title: '我的收藏', requiresAuth: true, accountType: 'USER' } },
      { path: 'my/address', name: 'MyAddress', component: () => import('@/views/user/MyAddress.vue'), meta: { title: '收货地址', requiresAuth: true, accountType: 'USER' } },
      { path: 'order/confirm/:goodsId', name: 'OrderConfirm', component: () => import('@/views/user/OrderConfirm.vue'), meta: { title: '确认订单', requiresAuth: true, accountType: 'USER' } },
      { path: 'order/buy', name: 'OrderBuy', component: () => import('@/views/user/OrderList.vue'), props: { mode: 'buy' }, meta: { title: '我买到的', requiresAuth: true, accountType: 'USER' } },
      { path: 'order/sell', name: 'OrderSell', component: () => import('@/views/user/OrderList.vue'), props: { mode: 'sell' }, meta: { title: '我卖出的', requiresAuth: true, accountType: 'USER' } },
      { path: 'order/:id', name: 'OrderDetail', component: () => import('@/views/user/OrderDetail.vue'), meta: { title: '订单详情', requiresAuth: true, accountType: 'USER' } },
      { path: 'notice', name: 'NoticeList', component: () => import('@/views/user/NoticeList.vue'), meta: { title: '平台公告' } },
      { path: 'notice/:id', name: 'NoticeDetail', component: () => import('@/views/user/NoticeDetail.vue'), meta: { title: '公告详情' } },
      // 聊天页仅普通用户可用（后端 ChatController / WebSocket 握手都只放行 USER）
      { path: 'chat', name: 'Chat', component: () => import('@/views/user/Chat.vue'), meta: { title: '我的消息', requiresAuth: true, accountType: 'USER' } }
    ]
  },
  {
    // 后台管理端（带侧边栏布局），仅管理员可访问
    path: '/admin',
    component: () => import('@/layout/AdminLayout.vue'),
    meta: { requiresAuth: true, accountType: 'ADMIN' },
    children: [
      { path: '', name: 'AdminHome', component: () => import('@/views/admin/AdminHome.vue'), meta: { title: '后台首页' } },
      { path: 'notice', name: 'AdminNotice', component: () => import('@/views/admin/NoticeManage.vue'), meta: { title: '公告管理' } },
      { path: 'banner', name: 'AdminBanner', component: () => import('@/views/admin/BannerManage.vue'), meta: { title: '轮播图管理' } },
      { path: 'type', name: 'AdminType', component: () => import('@/views/admin/TypeManage.vue'), meta: { title: '分类管理' } },
      { path: 'goods', name: 'AdminGoods', component: () => import('@/views/admin/GoodsManage.vue'), meta: { title: '商品管理' } },
      { path: 'user', name: 'AdminUser', component: () => import('@/views/admin/UserManage.vue'), meta: { title: '用户管理' } },
      // 管理员管理只有超级管理员可访问（后端 @RequireAdminRole(SUPER_ADMIN)），meta.superAdmin 由路由守卫拦截
      { path: 'admin', name: 'AdminAdmin', component: () => import('@/views/admin/AdminManage.vue'), meta: { title: '管理员管理', superAdmin: true } },
      { path: 'statistics', name: 'AdminStatistics', component: () => import('@/views/admin/Statistics.vue'), meta: { title: '数据统计' } }
    ]
  },
  // 兜底：未知路径回首页
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

/**
 * 全局路由守卫：
 * 1. 需要登录的页面未登录 → 跳登录页并带上 redirect；
 * 2. 角色不匹配（如管理员访问用户专属页）→ 回自己角色的主页；
 * 3. 已登录访问登录/注册页 → 回自己角色的主页。
 */
router.beforeEach(to => {
  const store = useUserStore()
  document.title = (to.meta.title ? to.meta.title + ' - ' : '') + '校园二手交易平台'

  if (to.meta.requiresAuth) {
    if (!store.isLogin) {
      return { path: '/login', query: { redirect: to.fullPath } }
    }
    if (to.meta.accountType && store.accountType !== to.meta.accountType) {
      return store.accountType === 'ADMIN' ? '/admin' : '/'
    }
    // 仅超级管理员可访问的页面（如管理员管理）
    if (to.meta.superAdmin && store.userInfo?.adminRole !== 'super_admin') {
      return '/admin'
    }
  }

  if ((to.path === '/login' || to.path === '/register') && store.isLogin) {
    return store.accountType === 'ADMIN' ? '/admin' : '/'
  }

  return true
})

export default router
