import { createRouter, createWebHistory } from 'vue-router'
import Layout from '../layout/index.vue'
import TaskList from '../views/TaskList.vue'
import WorkRecordList from '../views/WorkRecordList.vue'
import DroneList from '../views/DroneList.vue'
import Monitor from '../views/Monitor.vue'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      component: Layout,
      redirect: '/task',
      children: [
        { path: 'task', name: 'Task', component: TaskList, meta: { title: '任务管理' } },
        { path: 'work-record', name: 'WorkRecord', component: WorkRecordList, meta: { title: '作业记录' } },
        { path: 'drone', name: 'Drone', component: DroneList, meta: { title: '设备管理' } },
        { path: 'monitor', name: 'Monitor', component: Monitor, meta: { title: '实时监控 (MQTT)' } }
      ]
    }
  ]
})

export default router