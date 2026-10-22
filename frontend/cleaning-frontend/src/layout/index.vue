<template>
  <el-container class="app-container">
    <!-- 电脑端：左侧导航 -->
    <el-aside width="200px" class="desktop-aside">
      <div class="logo">涵泰清洗管理</div>
      <el-menu
        :default-active="$route.path"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
        style="border-right: none;"
        router
      >
        <el-menu-item index="/task">任务管理</el-menu-item>
        <el-menu-item index="/work-record">作业记录</el-menu-item>
        <el-menu-item index="/drone">设备管理</el-menu-item>
        <el-menu-item index="/monitor">实时监控</el-menu-item>
      </el-menu>
    </el-aside>

    <el-container>
      <!-- 电脑端：顶部面包屑 -->
      <el-header class="desktop-header">
        <div style="font-size: 14px; color: #606266;">{{ $route.meta.title }}</div>
      </el-header>

      <!-- 手机端：顶部导航 -->
      <el-header class="mobile-header">
        <div class="logo-mobile">涵泰清洗</div>
        <el-dropdown @command="handleCommand">
          <span class="el-dropdown-link">
            菜单<el-icon class="el-icon--right"><arrow-down /></el-icon>
          </span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item command="/task">任务管理</el-dropdown-item>
              <el-dropdown-item command="/work-record">作业记录</el-dropdown-item>
              <el-dropdown-item command="/drone">设备管理</el-dropdown-item>
              <el-dropdown-item command="/monitor">实时监控</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </el-header>

      <!-- 主体内容区 -->
      <el-main style="background: #f5f7fa; padding: 15px;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { ArrowDown } from '@element-plus/icons-vue'
import { useRouter } from 'vue-router'

const router = useRouter()

const handleCommand = (path) => {
  router.push(path)
}
</script>

<style scoped>
.app-container { height: 100vh; }
.logo { height: 60px; line-height: 60px; text-align: center; color: #fff; font-size: 16px; font-weight: bold; background-color: #2b3643; }
.desktop-header { background: #fff; border-bottom: 1px solid #e6e6e6; display: flex; align-items: center; justify-content: space-between; height: 50px; }

/* 手机端头部默认隐藏 */
.mobile-header { display: none; background: #304156; color: #fff; height: 50px; align-items: center; justify-content: space-between; padding: 0 20px; }
.logo-mobile { font-size: 16px; font-weight: bold; }
.el-dropdown-link { color: #fff; cursor: pointer; display: flex; align-items: center; gap: 5px; }

/* 响应式媒体查询：屏幕小于 768px 时生效 */
@media screen and (max-width: 768px) {
  .desktop-aside { display: none; }
  .desktop-header { display: none; }
  .mobile-header { display: flex; }
  .el-main { padding: 10px; }
}
</style>