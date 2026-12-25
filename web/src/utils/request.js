import axios from 'axios'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import router from '@/router'

/**
 * axios 实例
 *
 * 约定（与后端 GlobalExceptionHandler 对齐）：
 * - 所有响应 HTTP 状态都是 200，业务结果看 body 里的 code；
 * - code === 200 成功，返回整个 Result（调用方取 res.data 拿业务数据）；
 * - code === 401 未登录/Token 失效，自动用 refreshToken 换新后重试一次；
 * - 其他 code 统一弹错误消息。
 */
const request = axios.create({
  baseURL: '/api',
  timeout: 15000
})

// 请求拦截器：自动携带 accessToken
request.interceptors.request.use(config => {
  const store = useUserStore()
  if (store.accessToken) {
    config.headers.Authorization = `Bearer ${store.accessToken}`
  }
  return config
})

// 刷新 Token 的单例 Promise，避免并发请求同时触发多次刷新
let refreshingPromise = null

// 响应拦截器：统一解包 Result
request.interceptors.response.use(
  async response => {
    const result = response.data
    if (result.code === 200) {
      return result
    }

    // 401：accessToken 失效，尝试刷新后重试原请求一次
    if (result.code === 401) {
      const store = useUserStore()
      const config = response.config
      if (!config._retry && store.refreshToken) {
        config._retry = true
        refreshingPromise =
          refreshingPromise || store.refresh().finally(() => { refreshingPromise = null })
        try {
          await refreshingPromise
          // 刷新成功，带着新 token 重发原请求
          return request(config)
        } catch (e) {
          // 刷新也失败，走下面的强制下线逻辑
        }
      }
      store.clear()
      ElMessage.error(result.msg || '登录已过期，请重新登录')
      if (router.currentRoute.value.path !== '/login') {
        router.push({ path: '/login', query: { redirect: router.currentRoute.value.fullPath } })
      }
      return Promise.reject(new Error(result.msg || '未登录'))
    }

    ElMessage.error(result.msg || '请求失败')
    return Promise.reject(new Error(result.msg || '请求失败'))
  },
  error => {
    ElMessage.error(error.response?.data?.msg || '网络异常，请稍后重试')
    return Promise.reject(error)
  }
)

export default request
