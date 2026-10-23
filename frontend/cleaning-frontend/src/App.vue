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
    PENDING: 'info',       // 灰色
    ASSIGNED: 'primary',   // 蓝色
    IN_PROGRESS: 'warning',// 橙色
    DONE: 'success',       // 绿色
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
    const res = await axios.get('http://localhost:8090/api/task/list')
    if (res.data.code === 200) {
      tasks.value = res.data.data || []
    } else {
      ElMessage.error(res.data.message || '获取数据失败')
    }
  } catch (error) {
      console.warn('首次加载数据可能超时，稍后重试', error)
      // 如果你想用户无感知，就不弹窗，或者改成 setTimeout 延时重试一次
      setTimeout(() => {
      fetchData() // 延迟 2 秒后偷偷重试一次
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
/* 覆盖 Element Plus 的一些默认样式，让表格更紧凑清爽 */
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