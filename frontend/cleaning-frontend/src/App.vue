<template>
  <router-view />
</template>
<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const tasks = ref([])
const loading = ref(false)

// 状态映射
const getStatusType = (status) => {
  const map = {
    PENDING: 'info',
    ASSIGNED: 'primary',
    IN_PROGRESS: 'warning',
    DONE: 'success',
    ACCEPTED: 'success'
  }
  return map[status] || 'info'
}

const getStatusText = (status) => {
  const map = {
    PENDING: '待分配',
    ASSIGNED: '已分配',
    IN_PROGRESS: '进行中',
    DONE: '已完成',
    ACCEPTED: '已验收'
  }
  return map[status] || status
}

// 获取列表数据
const fetchTasks = async () => {
  loading.value = true
  try {
    // 【核心修改】：改为相对路径 /api/task/list
    const res = await axios.get('/api/task/list')
    if (res.data.code === 200) {
      tasks.value = res.data.data || []
    } else {
      ElMessage.error(res.data.message || '获取数据失败')
    }
  } catch (error) {
    console.warn('首次加载数据可能超时，稍后重试', error)
    // 【核心修改】：改成调用 fetchTasks 而不是 fetchData
    setTimeout(() => {
      fetchTasks() 
    }, 2000)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchTasks()
})
</script>

<style>
.el-table th.el-table__cell {
  background-color: #f8f8f9 !important;
  color: #515a6e;
  font-weight: 500;
}
.el-menu-item {
  height: 50px;
  line-height: 50px;
}
</style>