<template>
  <div>
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <el-col :span="8">
        <div class="stat-card">
          <div class="stat-title">总任务量</div>
          <div class="stat-value">{{ stats.totalTasks || 0 }}</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card">
          <div class="stat-title">进行中</div>
          <div class="stat-value" style="color: #E6A23C;">{{ stats.inProgress || 0 }}</div>
        </div>
      </el-col>
      <el-col :span="8">
        <div class="stat-card">
          <div class="stat-title">已完成</div>
          <div class="stat-value" style="color: #67C23A;">{{ stats.completed || 0 }}</div>
        </div>
      </el-col>
    </el-row>

    <div class="table-container">
      <div style="margin-bottom: 15px; display: flex; justify-content: flex-end;">
        <el-button type="primary" size="default" @click="openCreateDialog">新建任务</el-button>
      </div>
      <el-table :data="tasks" border stripe size="default" style="width: 100%" v-loading="loading">
        <el-table-column prop="buildingName" label="楼宇名称" min-width="160" />
        <el-table-column prop="clientName" label="客户名称" min-width="120" />
        <el-table-column prop="cleanType" label="类型" width="90" />
        <el-table-column prop="areaSqm" label="预估面积(㎡)" width="120" align="right" />
        <el-table-column prop="scheduledDate" label="计划日期" width="110" />
        <el-table-column prop="pilotName" label="飞手" width="90" />
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)" size="small" effect="plain">
              {{ getStatusText(row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="{ row }">
            <el-button v-if="row.status !== 'DONE'" link type="primary" size="small" @click="openCompleteDialog(row)">
              录入数据/结单
            </el-button>
            <span v-else style="color: #909399; font-size: 13px;">已结单</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- 新建任务弹窗 -->
    <el-dialog v-model="createVisible" title="新建清洗任务" width="500px">
      <el-form :model="createForm" label-width="80px" size="default">
        <el-form-item label="楼宇名称" required>
          <el-input v-model="createForm.buildingName" />
        </el-form-item>
        <el-form-item label="客户名称" required>
          <el-input v-model="createForm.clientName" />
        </el-form-item>
        <el-form-item label="清洗类型">
          <el-select v-model="createForm.cleanType" style="width: 100%">
            <el-option label="幕墙" value="幕墙" />
            <el-option label="光伏" value="光伏" />
          </el-select>
        </el-form-item>
        <el-form-item label="预估面积">
          <el-input-number v-model="createForm.areaSqm" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="计划日期">
          <el-date-picker v-model="createForm.scheduledDate" type="date" value-format="YYYY-MM-DD" style="width: 100%" />
        </el-form-item>
        <el-form-item label="飞手">
          <el-input v-model="createForm.pilotName" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="createVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitCreate">确认创建</el-button>
      </template>
    </el-dialog>

    <!-- 录入实际数据弹窗 -->
    <el-dialog v-model="completeVisible" title="录入实际作业数据" width="500px" :close-on-click-modal="false">
      <el-form :model="workForm" label-width="90px" size="default">
        <!-- 动态设备选择 -->
        <el-form-item label="使用设备" required>
          <el-select v-model="workForm.droneSn" placeholder="请选择清洗无人机" style="width: 100%">
            <el-option 
              v-for="d in drones" 
              :key="d.id" 
              :label="`${d.sn} (${d.model})`" 
              :value="d.sn" 
            />
          </el-select>
        </el-form-item>
        <el-form-item label="清洗面积" required>
          <el-input-number v-model="workForm.areaCleaned" :min="0" style="width: 100%" />
        </el-form-item>
        <el-form-item label="用时(分钟)" required>
          <el-input-number v-model="workForm.durationMin" :min="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="水压(MPa)">
          <el-input-number v-model="workForm.waterPressure" :min="0" :precision="1" style="width: 100%" />
        </el-form-item>
        <el-form-item label="异常情况">
          <el-input v-model="workForm.issues" type="textarea" rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="completeVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="submitComplete">
          确认结单
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import axios from 'axios'
import { ElMessage } from 'element-plus'

const tasks = ref([])
const stats = ref({})
const loading = ref(false)
const submitting = ref(false)

// 新增：设备列表变量
const drones = ref([])

const createVisible = ref(false)
const createForm = reactive({ buildingName: '', clientName: '', cleanType: '幕墙', areaSqm: 1000, scheduledDate: '', pilotName: '' })

const completeVisible = ref(false)
const currentTask = ref({})
const workForm = reactive({ id: null, droneSn: '', areaCleaned: 1000, durationMin: 60, waterPressure: 20, issues: '' })

const getStatusType = (s) => ({ PENDING: 'info', DONE: 'success' }[s] || 'info')
const getStatusText = (s) => ({ PENDING: '待执行', DONE: '已完成' }[s] || s)

// 获取任务和统计
const fetchData = async () => {
  loading.value = true
  try {
    const [taskRes, statsRes] = await Promise.all([
      axios.get('http://localhost:8090/api/task/list'),
      axios.get('http://localhost:8090/api/task/stats')
    ])
    if (taskRes.data.code === 200) tasks.value = taskRes.data.data || []
    if (statsRes.data.code === 200) stats.value = statsRes.data.data || {}
  } catch (error) {
    ElMessage.error('无法加载数据')
  } finally {
    loading.value = false
  }
}

// 获取设备列表（只保留空闲的）
const fetchDrones = async () => {
  try {
    const res = await axios.get('http://localhost:8090/api/drone/list')
    if (res.data.code === 200) {
      drones.value = res.data.data.filter(d => d.status === 'IDLE')
    }
  } catch (error) {
    console.error('加载设备失败', error)
  }
}

const openCreateDialog = () => {
  Object.assign(createForm, { buildingName: '', clientName: '', cleanType: '幕墙', areaSqm: 1000, scheduledDate: '', pilotName: '' })
  createVisible.value = true
}

const submitCreate = async () => {
  if (!createForm.buildingName || !createForm.clientName) return ElMessage.warning('必填项不能为空')
  submitting.value = true
  try {
    await axios.post('http://localhost:8090/api/task', createForm)
    ElMessage.success('创建成功')
    createVisible.value = false
    fetchData()
  } finally { submitting.value = false }
}

const openCompleteDialog = (row) => {
  currentTask.value = row
  // 动态默认值：如果拉取到了空闲设备，默认选第一台
  const defaultSn = drones.value.length > 0 ? drones.value[0].sn : ''
  
  Object.assign(workForm, {
    id: Number(row.remark),
    droneSn: defaultSn, 
    areaCleaned: row.areaSqm || 1000,
    durationMin: 60,
    waterPressure: 20,
    issues: ''
  })
  completeVisible.value = true
}

const submitComplete = async () => {
  if (!workForm.droneSn) return ElMessage.warning('请选择作业设备')
  
  submitting.value = true
  try {
    const res = await axios.post('http://localhost:8090/api/work-record/complete', workForm)
    if (res.data.code === 200) {
      ElMessage.success('数据已保存，任务结单')
      completeVisible.value = false
      fetchData()
      fetchDrones() // 结单后刷新设备列表，因为设备时长增加了
    } else {
      ElMessage.error(res.data.message)
    }
  } catch (error) {
    ElMessage.error('结单失败，请检查网络')
  } finally { submitting.value = false }
}

onMounted(() => {
  fetchData()
  fetchDrones() // 初始化加载设备
})
</script>

<style scoped>
.stat-card { background: #fff; padding: 20px; border-radius: 4px; box-shadow: 0 1px 4px rgba(0,21,41,.08); }
.stat-title { color: #909399; font-size: 14px; margin-bottom: 10px; }
.stat-value { font-size: 28px; color: #303133; font-weight: 500; }
.table-container { background: #fff; padding: 20px; border-radius: 4px; box-shadow: 0 1px 4px rgba(0,21,41,.08); }
</style>