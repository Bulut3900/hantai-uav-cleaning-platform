<template>
  <div class="table-container">
    <div style="margin-bottom: 15px; display: flex; justify-content: flex-end;">
      <el-button type="primary" size="default" @click="dialogVisible = true">录入新设备</el-button>
    </div>
    <el-table :data="drones" border stripe size="default" style="width: 100%" v-loading="loading">
      <el-table-column prop="sn" label="设备编号" width="150" />
      <el-table-column prop="model" label="设备型号" min-width="150" />
      <el-table-column prop="totalFlightHours" label="累计飞行时长(小时)" width="180" align="right">
        <template #default="{ row }">
          <span :style="{ color: row.totalFlightHours >= 100 ? '#F56C6C' : '#303133', fontWeight: row.totalFlightHours >= 100 ? 'bold' : 'normal' }">
            {{ row.totalFlightHours }} h
          </span>
          <el-tag v-if="row.totalFlightHours >= 100" type="danger" size="small" style="margin-left: 5px;">需维保</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="当前状态" width="120">
        <template #default="{ row }">
          <el-tag :type="getStatusType(row.status)" size="small">{{ getStatusText(row.status) }}</el-tag>
        </template>
      </el-table-column>
      
      <!-- 新增操作列 -->
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openAiAnalyze(row)">
            AI 体检
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- 录入新设备弹窗 -->
    <el-dialog v-model="dialogVisible" title="录入新设备" width="400px">
      <el-form :model="form" label-width="80px">
        <el-form-item label="设备编号" required>
          <el-input v-model="form.sn" placeholder="如 D15R-004" />
        </el-form-item>
        <el-form-item label="设备型号" required>
          <el-input v-model="form.model" placeholder="如 九思 D15R" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="submit">确认</el-button>
      </template>
    </el-dialog>

    <!-- 新增：AI 健康报告抽屉 -->
    <el-drawer v-model="drawerVisible" title="设备 AI 健康报告" size="400px">
      <div v-loading="analyzing" style="padding: 10px;">
        <template v-if="healthReport">
          <div style="text-align: center; margin-bottom: 20px;">
            <el-progress 
              type="dashboard" 
              :percentage="healthReport.health_score" 
              :color="healthReport.health_score >= 80 ? '#67C23A' : (healthReport.health_score >= 60 ? '#E6A23C' : '#F56C6C')"
            />
            <div style="margin-top: 10px; font-weight: bold; font-size: 16px;">
              {{ healthReport.need_maintenance ? '⚠️ 建议立即维保' : '✅ 状态良好' }}
            </div>
          </div>
          <div class="report-card">
            <div class="report-title">专家维保建议</div>
            <div class="report-content">{{ healthReport.suggestion }}</div>
          </div>
        </template>
        <el-empty v-else description="暂无数据" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const drones = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const form = reactive({ sn: '', model: '九思 D15R' })

// AI 分析相关状态
const drawerVisible = ref(false)
const analyzing = ref(false)
const healthReport = ref(null)

const getStatusType = (s) => ({ 
  IDLE: 'success', 
  WORKING: 'warning', 
  MAINTENANCE: 'danger', 
  OFFLINE: 'danger' // 断联用红色警告
}[s] || 'info')

const getStatusText = (s) => ({ 
  IDLE: '待命', 
  WORKING: '作业中', 
  MAINTENANCE: '维保中', 
  OFFLINE: '断联' 
}[s] || s)

const fetchData = async () => {
  loading.value = true
  try {
    const res = await axios.get('http://localhost:8090/api/drone/list')
    if (res.data.code === 200) drones.value = res.data.data
  } finally {
    loading.value = false
  }
}

const submit = async () => {
  if (!form.sn || !form.model) return ElMessage.warning('必填项不能为空')
  await axios.post('http://localhost:8090/api/drone', form)
  ElMessage.success('设备录入成功')
  dialogVisible.value = false
  form.sn = ''
  fetchData()
}

// 打开 AI 体检
const openAiAnalyze = async (row) => {
  drawerVisible.value = true
  healthReport.value = null
  analyzing.value = true
  try {
    const res = await axios.post(`http://localhost:8090/api/drone/${row.id}/analyze`)
    if (res.data.code === 200) {
      // 清理大模型可能返回的 Markdown 标记 (```json ... ```)
      let jsonStr = res.data.data
      jsonStr = jsonStr.replace(/```json/g, '').replace(/```/g, '').trim()
      healthReport.value = JSON.parse(jsonStr)
    } else {
      ElMessage.error(res.data.message || '分析失败')
    }
  } catch (e) {
    console.error(e)
    ElMessage.error('AI 分析请求失败，请检查后端日志或网络')
  } finally {
    analyzing.value = false
  }
}

onMounted(() => fetchData())
</script>

<style scoped>
.table-container { 
  background: #fff; 
  padding: 20px; 
  border-radius: 4px; 
  box-shadow: 0 1px 4px rgba(0,21,41,.08); 
}

/* AI 报告卡片样式 */
.report-card {
  background: #f8f9fa;
  border-radius: 4px;
  padding: 15px;
  border-left: 4px solid #409EFF;
}
.report-title {
  font-size: 14px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 8px;
}
.report-content {
  font-size: 13px;
  color: #606266;
  line-height: 1.6;
}
</style>