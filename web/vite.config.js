import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

// 后端接口没有 /api 前缀（/login、/goods 等），
// 前端统一用 /api 前缀发请求，由 Vite 代理重写掉前缀后转发到 8080。
// 图片访问路径 /files/** 原样代理到后端。
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true,
        rewrite: path => path.replace(/^\/api/, '')
      },
      '/files': {
        target: 'http://localhost:8080',
        changeOrigin: true
      },
      // WebSocket 聊天连接：/ws/** 代理到后端，ws:true 开启协议升级（修改后需重启 dev server）
      '/ws': {
        target: 'http://localhost:8080',
        ws: true,
        changeOrigin: true
      }
    }
  }
})
