import { createApp } from 'vue'
import ElementPlus from 'element-plus'
import 'element-plus/dist/index.css'
import App from './App.vue'
import router from './router'
import axios from 'axios' // 确保引入了 axios
import { ElMessage } from 'element-plus'

// ==========================================
// 【核心修改】：全局配置 axios
// 把所有请求的 baseURL 变成相对路径
// ==========================================
axios.defaults.baseURL = '/api' 
// 设置超时时间，防止后端冷启动时直接报错
axios.defaults.timeout = 10000 

// 全局响应拦截器（统一处理错误，不用每个页面写 catch 了）
axios.interceptors.response.use(
  response => response,
  error => {
    // 如果是超时或网络错误，静默处理
    console.warn('网络请求异常:', error.message)
    return Promise.reject(error)
  }
)

const app = createApp(App)
app.use(ElementPlus)
app.use(router)
app.mount('#app')