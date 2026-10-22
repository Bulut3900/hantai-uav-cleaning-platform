import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      // 后端接口代理
      '/api': {
        target: 'http://localhost:8090',
        changeOrigin: true
      },
      // 【新增】视频流代理：拦截 /live/ 开头的请求转发给 SRS
      '/live': {
        target: 'http://192.168.233.133:8088',
        changeOrigin: true
      }
    }
  }
})