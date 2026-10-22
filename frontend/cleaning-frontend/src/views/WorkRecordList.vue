<template>
  <div class="table-container">
    <el-table :data="records" border stripe size="default" style="width: 100%" v-loading="loading">
      <el-table-column label="关联任务" min-width="160">
        <template #default="{ row }">
          <span style="font-weight: 500;">{{ getTaskName(row.taskId) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="droneSn" label="设备编号" width="120">
        <template #default="{ row }">
          <el-tag size="small" type="info">{{ row.droneSn || '未知' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="areaCleaned" label="实际面积(㎡)" width="120" align="right" />
      <el-table-column prop="durationMin" label="用时(分)" width="100" align="right" />
      <el-table-column prop="issues" label="异常情况" min-width="150" show-overflow-tooltip />
      <el-table-column label="AI 分析" width="120">
        <template #default="{ row }">
          <el-tag v-if="row.aiAnalysis" type="success" size="small" effect="plain">已分析</el-tag>
          <span v-else style="color: #909399; font-size: 13px;">未分析</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="120" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" size="small" @click="openAnalysis(row)" :disabled="!row.durationMin">
            {{ row.aiAnalysis ? '查看报告' : 'AI 分析' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>

    <!-- AI 分析抽屉 -->
    <el-drawer v-model="drawerVisible" title="智能分析报告" size="450px">
      <div v-loading="analyzing">
        <template v-if="currentAnalysis">
          <div style="margin-bottom: 20px; padding-bottom: 15px; border-bottom: 1px solid #ebeef5;">
            <div style="font-size: 13px; color: #909399; margin-bottom: 8px;">作业基础数据</div>
            <div style="font-size: 14px; line-height: 1.8; color: #303133;">
              <div>使用设备：{{ currentRow.droneSn || '未知' }}</div>
              <div>清洗面积：{{ currentRow.areaCleaned }} ㎡</div>
              <div>作业时长：{{ currentRow.durationMin }} 分钟</div>
              <div>现场异常：{{ currentRow.issues || '无' }}</div>
            </div>
          </div>
          <div>
            <div style="font-size: 13px; color: #909399; margin-bottom: 15px;">AI 评估结论</div>
            <el-descriptions :column="1" border size="small">
              <el-descriptions-item label="作业效率">
                <el-tag :type="getEfficiencyType(currentAnalysis.efficiency)" size="small">
                  {{ getEfficiencyText(currentAnalysis.efficiency) }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="异常标记">
                <el-tag :type="currentAnalysis.has_issue ? 'danger' : 'success'" size="small">
                  {{ currentAnalysis.has_issue ? '发现异常' : '运转正常' }}
                </el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="总结建议">
                <div style="line-height: 1.6; color: #303133;">{{ currentAnalysis.summary }}</div>
              </el-descriptions-item>
            </el-descriptions>
          </div>
        </template>
        <el-empty v-else description="暂无数据" />
      </div>
    </el-drawer>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const records = ref([])
const taskOptions = ref([])
const loading = ref(false)

const drawerVisible = ref(false)
const analyzing = ref(false)
const currentRow = ref({})
const currentAnalysis = ref(null)

const getEfficiencyType = (e) => ({ fast: 'success', normal: 'success', slow: 'warning', unknown: 'info' }[e] || 'info')
const getEfficiencyText = (e) => ({ fast: '偏快', normal: '正常', slow: '偏低', unknown: '未知' }[e] || '未知')

const getTaskName = (taskId) => {
  const task = taskOptions.value.find(t => t.id === taskId)
  return task ? task.buildingName : `未知任务 (ID: ${taskId})`
}

const fetchData = async () => {
  loading.value = true
  try {
    const [recordRes, taskRes] = await Promise.all([
      axios.get('http://localhost:8090/api/work-record/list'),
      axios.get('http://localhost:8090/api/task/list')
    ])
    if (taskRes.data.code === 200) taskOptions.value = taskRes.data.data || []
    if (recordRes.data.code === 200) {
      records.value = recordRes.data.data || []
      records.value.forEach(r => {
        if (r.aiAnalysis && typeof r.aiAnalysis === 'string') {
          try { r.aiAnalysis = JSON.parse(r.aiAnalysis) } catch(e){}
        }
      })
    }
  } catch (error) {
    ElMessage.error('无法加载数据')
  } finally {
    loading.value = false
  }
}

const openAnalysis = async (row) => {
  currentRow.value = row
  drawerVisible.value = true
  if (row.aiAnalysis) {
    currentAnalysis.value = row.aiAnalysis
    return
  }
  currentAnalysis.value = null
  analyzing.value = true
  try {
    const res = await axios.post(`http://localhost:8090/api/work-record/${row.id}/analyze`)
    if (res.data.code === 200) {
      const parsed = JSON.parse(res.data.data)
      currentAnalysis.value = parsed
      row.aiAnalysis = parsed
      ElMessage.success('分析完成')
    } else {
      ElMessage.error(res.data.message)
    }
  } finally { analyzing.value = false }
}

onMounted(() => fetchData())
</script>

<style scoped>
.table-container {
  background: #fff; padding: 20px; border-radius: 4px; box-shadow: 0 1px 4px rgba(0,21,41,.08);
}
</style>