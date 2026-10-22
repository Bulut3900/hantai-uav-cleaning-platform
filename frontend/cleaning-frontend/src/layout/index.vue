<template>
  <el-container style="height: 100vh">
    <el-aside width="200px" style="background-color: #304156">
      <div style="height: 60px; line-height: 60px; text-align: center; color: #fff; font-size: 16px; font-weight: bold; background-color: #2b3643;">
        涵泰清洗管理
      </div>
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
      <el-header style="background: #fff; border-bottom: 1px solid #e6e6e6; display: flex; align-items: center; justify-content: space-between; height: 50px;">
        <div style="font-size: 14px; color: #606266;">{{ $route.meta.title }}</div>
      </el-header>
      <el-main style="background: #f5f7fa; padding: 20px;">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>