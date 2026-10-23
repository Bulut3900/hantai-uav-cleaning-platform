import { defineConfig, loadEnv } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig(({ mode }) => {
  // 读取环境变量，如果拿不到就用默认值
  const env = loadEnv(mode, process.cwd())

  return {
    plugins: [vue()],
    server: {
      proxy: {
        // 后端接口代理
        '/api': {
          // 本地开发时，代理到本地的后端
          target: env.VITE_API_TARGET || 'http://localhost:8090',
          changeOrigin: true
        },
        // 视频流代理
        '/live': {
          // 本地开发时，代理到你虚拟机的 SRS
          target: env.VITE_SRS_TARGET || 'http://192.168.233.133:8088',
          changeOrigin: true
        }
      }
    }
  }
})