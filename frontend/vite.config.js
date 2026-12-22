import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// 后端地址：默认 8080；可用环境变量 VITE_API_TARGET 临时指定（比如 8080 被其它项目占用时）
const target = process.env.VITE_API_TARGET || 'http://127.0.0.1:8080'

export default defineConfig({
  plugins: [vue()],
  server: {
    port: 5173,
    proxy: {
      '/api': {
        target,
        changeOrigin: true
      },
      '/uploads': {
        target,
        changeOrigin: true
      },
      // 演示商品图（后端 static/images/**）
      '/images': {
        target,
        changeOrigin: true
      }
    }
  }
})
