import { defineStore } from 'pinia'
import axios from 'axios'
import request from '@/utils/request'

/**
 * 登录用户状态。
 *
 * accessToken / refreshToken / userInfo 持久化在 localStorage，
 * 刷新页面不丢登录态。
 */
export const useUserStore = defineStore('user', {
  state: () => ({
    accessToken: localStorage.getItem('accessToken') || '',
    refreshToken: localStorage.getItem('refreshToken') || '',
    userInfo: JSON.parse(localStorage.getItem('userInfo') || 'null')
  }),
  getters: {
    /** 是否已登录 */
    isLogin: state => !!state.accessToken && !!state.userInfo,
    /** 账号类型：USER / ADMIN */
    accountType: state => state.userInfo?.accountType || '',
    /** 展示用名称：优先昵称 */
    nickname: state => state.userInfo?.nickname || state.userInfo?.username || ''
  },
  actions: {
    /**
     * 保存登录结果（登录与刷新 Token 共用）。
     * @param {Object} data LoginResponse：accessToken / refreshToken / userInfo
     */
    setLogin(data) {
      this.accessToken = data.accessToken
      this.refreshToken = data.refreshToken
      if (data.userInfo) {
        this.userInfo = data.userInfo
        localStorage.setItem('userInfo', JSON.stringify(data.userInfo))
      }
      localStorage.setItem('accessToken', data.accessToken)
      localStorage.setItem('refreshToken', data.refreshToken)
    },

    /**
     * 用 refreshToken 换新 Token（后端 Refresh Token 轮换：两个 Token 一起更新）。
     * 直接裸调 axios，不经过封装的 request，避免刷新请求本身也走 401 重试逻辑造成死循环。
     */
    async refresh() {
      const { data } = await axios.post('/api/login/refresh', { refreshToken: this.refreshToken })
      if (data.code !== 200) throw new Error(data.msg || '刷新 Token 失败')
      this.setLogin(data.data)
    },

    /** 清空本地登录态 */
    clear() {
      this.accessToken = ''
      this.refreshToken = ''
      this.userInfo = null
      localStorage.removeItem('accessToken')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('userInfo')
    },

    /** 退出登录：先通知后端废弃 refreshToken，再清空本地 */
    async logout() {
      if (this.refreshToken) {
        try {
          await request.post('/login/logout', { refreshToken: this.refreshToken })
        } catch (e) {
          // 退出失败不阻塞本地清理
        }
      }
      this.clear()
    }
  }
})
