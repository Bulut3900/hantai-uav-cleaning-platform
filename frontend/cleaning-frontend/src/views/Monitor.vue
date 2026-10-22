<template>
  <div class="monitor-container">
    <!-- 使用 :xs="24" 让手机端独占一行，:md="14" 让电脑端并排 -->
    <el-row :gutter="20" style="margin-bottom: 20px;">
      <!-- 左侧/上方：高德地图 -->
      <el-col :xs="24" :md="14" style="margin-bottom: 15px;">
        <div class="card-container">
          <div class="card-title">
            机队实时飞行监控
            <div class="legend">
              <span class="dot working"></span> 作业中
              <span class="dot idle"></span> 待命
              <span class="dot offline"></span> 断联
            </div>
          </div>
          <div id="amap-container" class="map-box"></div>
        </div>
      </el-col>

      <!-- 右侧/下方：实时图传 -->
      <el-col :xs="24" :md="10">
        <div class="card-container" style="height: 100%;">
          <div class="card-title">
            正在查看：{{ currentVideoSn ? currentVideoSn.toUpperCase() : '未选择' }} 图传
          </div>
          <div class="video-box">
            <div id="video-wrapper" class="video-wrapper"></div>
            <div id="video-loading" class="video-loading" v-show="!currentVideoSn">
              请点击地图或表格查看图传
            </div>
          </div>
        </div>
      </el-col>
    </el-row>

    <!-- 下方：实时数据表格 -->
    <div class="card-container">
      <div class="card-title">在线设备实时数据</div>
      <div class="table-wrapper">
        <el-table 
          :data="latestDataList" 
          border 
          stripe 
          size="default" 
          v-loading="loading" 
          style="width: 100%"
          @row-click="handleRowClick"
          highlight-current-row
        >
          <el-table-column prop="droneSn" label="设备编号" width="160">
            <template #default="{ row }">
              <el-tag :type="getStatusType(droneStatusMap[row.droneSn])" size="small" effect="dark">
                {{ row.droneSn }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="altitude" label="高度(m)" align="center" />
          <el-table-column prop="waterPressure" label="水压(MPa)" align="center" />
          <el-table-column label="操作" width="100" align="center" fixed="right">
            <template #default="{ row }">
              <el-button link type="primary" size="small" @click.stop="playVideo(row.droneSn)">
                查看图传
              </el-button>
            </template>
          </el-table-column>
        </el-table>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted } from 'vue'
import axios from 'axios'
import AMapLoader from '@amap/amap-jsapi-loader'
import flvjs from 'flv.js'

const latestDataList = ref([])
const loading = ref(false)
const droneStatusMap = ref({}) 
const currentVideoSn = ref('')
let flvPlayer = null
let map = null
let timer = null
const droneEntities = new Map()

window._AMapSecurityConfig = {
  securityJsCode: '6bac22ae8ccd298a0ff51c53b3fb7531',
}

// 图标 SVG (为了节省篇幅，请保留你原来的 svgWorking, svgIdle, svgOffline 字符串)
const svgWorking = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23409EFF" width="36" height="36"><path d="M12 2C9.79 2 8 3.79 8 6C8 6.35 8.05 6.68 8.15 7H15.85C15.95 6.68 16 6.35 16 6C16 3.79 14.21 2 12 2ZM12 4C12.55 4 13 4.45 13 5C13 5.55 12.55 6 12 6C11.45 6 11 5.55 11 5C11 4.45 11.45 4 12 4ZM7.85 9C6.95 9.32 6 9.34 5 9L3 14L5 15L7 10C8 10.5 9 10.5 10 10L12 15L14 10C15 10.5 16 10.5 17 10L19 15L21 14L19 9C18 9.34 17.05 9.32 16.15 9H7.85ZM11 16V22H13V16H11Z"/></svg>'
const svgIdle = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%2367C23A" width="36" height="36"><path d="M12 2C9.79 2 8 3.79 8 6C8 6.35 8.05 6.68 8.15 7H15.85C15.95 6.68 16 6.35 16 6C16 3.79 14.21 2 12 2ZM12 4C12.55 4 13 4.45 13 5C13 5.55 12.55 6 12 6C11.45 6 11 5.55 11 5C11 4.45 11.45 4 12 4ZM7.85 9C6.95 9.32 6 9.34 5 9L3 14L5 15L7 10C8 10.5 9 10.5 10 10L12 15L14 10C15 10.5 16 10.5 17 10L19 15L21 14L19 9C18 9.34 17.05 9.32 16.15 9H7.85ZM11 16V22H13V16H11Z"/></svg>'
const svgOffline = 'data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" viewBox="0 0 24 24" fill="%23F56C6C" width="36" height="36"><path d="M12 2C9.79 2 8 3.79 8 6C8 6.35 8.05 6.68 8.15 7H15.85C15.95 6.68 16 6.35 16 6C16 3.79 14.21 2 12 2ZM12 4C12.55 4 13 4.45 13 5C13 5.55 12.55 6 12 6C11.45 6 11 5.55 11 5C11 4.45 11.45 4 12 4ZM7.85 9C6.95 9.32 6 9.34 5 9L3 14L5 15L7 10C8 10.5 9 10.5 10 10L12 15L14 10C15 10.5 16 10.5 17 10L19 15L21 14L19 9C18 9.34 17.05 9.32 16.15 9H7.85ZM11 16V22H13V16H11Z"/></svg>'

const getIconByStatus = (status) => {
  if (status === 'WORKING') return svgWorking
  if (status === 'OFFLINE') return svgOffline
  return svgIdle
}
const getStatusType = (s) => ({ IDLE: 'success', WORKING: 'primary', OFFLINE: 'danger' }[s] || 'info')

const initMap = async () => {
  AMapLoader.load({
    key: 'c07d08c98d5caf538e6dabe1b902aa49',
    version: '2.0',
    plugins: ['AMap.Polyline', 'AMap.Marker', 'AMap.MoveAnimation'],
  }).then((AMap) => {
    map = new AMap.Map('amap-container', {
      zoom: 14,
      center: [87.616, 43.825],
      mapStyle: 'amap://styles/whitesmoke',
    })
    fetchAllData()
    timer = setInterval(fetchAllData, 2000)
  })
}

const playVideo = (sn) => {
  const wrapper = document.getElementById('video-wrapper')
  const loadingElement = document.getElementById('video-loading')
  if (!wrapper) return
  if (currentVideoSn.value === sn && flvPlayer) return

  if (flvPlayer) {
    try {
      flvPlayer.pause()
      flvPlayer.unload()
      flvPlayer.detachMediaElement()
      flvPlayer.destroy()
    } catch (e) {}
    flvPlayer = null
  }

  wrapper.innerHTML = ''
  currentVideoSn.value = sn
  if (loadingElement) {
    loadingElement.style.display = 'block'
    loadingElement.innerText = `正在连接 ${sn} 图传...`
  }

  const newVideo = document.createElement('video')
  newVideo.controls = true
  newVideo.autoplay = true
  newVideo.muted = true
  newVideo.style.width = '100%'
  newVideo.style.height = '100%'
  newVideo.style.objectFit = 'contain'
  wrapper.appendChild(newVideo)

  if (flvjs.isSupported()) {
    flvPlayer = flvjs.createPlayer({
      type: 'flv',
      isLive: true,
      url: `/live/${sn}.flv`, // 必须相对路径走 Nginx 代理
      hasAudio: false,
      enableStashBuffer: true,
      stashInitialSize: 128,
    })

    flvPlayer.attachMediaElement(newVideo)
    flvPlayer.load()
    
    const playPromise = flvPlayer.play()
    if (playPromise !== undefined) {
      playPromise.catch(error => console.warn('自动播放被拦截', error))
    }
    flvPlayer.on(flvjs.Events.ERROR, () => {
      if (loadingElement) loadingElement.innerText = `${sn} 图传拉流失败`
    })
    newVideo.onplaying = () => {
      if (loadingElement) loadingElement.style.display = 'none'
    }
  }
}

const handleRowClick = (row) => {
  playVideo(row.droneSn)
}

const fetchAllData = async () => {
  loading.value = true
  try {
    const [historyRes, latestRes, droneRes] = await Promise.all([
      axios.get('/api/telemetry/list'),
      axios.get('/api/telemetry/latest'),
      axios.get('/api/drone/list')
    ])

    if (droneRes.data.code === 200) {
      const statusMap = {}
      droneRes.data.data.forEach(d => { statusMap[d.sn] = d.status })
      droneStatusMap.value = statusMap
    }

    if (historyRes.data.code === 200 && latestRes.data.code === 200) {
      const historyData = historyRes.data.data.reverse()
      const latestData = latestRes.data.data
      latestDataList.value = latestData.sort((a, b) => a.droneSn.localeCompare(b.droneSn))

      const groupedPaths = new Map()
      historyData.forEach(item => {
        if (!groupedPaths.has(item.droneSn)) groupedPaths.set(item.droneSn, [])
        groupedPaths.get(item.droneSn).push([item.longitude, item.latitude])
      })
      latestData.forEach(item => {
        if (!groupedPaths.has(item.droneSn)) groupedPaths.set(item.droneSn, [])
        const path = groupedPaths.get(item.droneSn)
        const latestPos = [item.longitude, item.latitude]
        if (path.length === 0 || path[path.length-1][0] !== latestPos[0]) {
          path.push(latestPos)
        }
      })
      updateMap(groupedPaths)
    }
  } catch (error) {
    console.error('拉取数据失败', error)
  } finally {
    loading.value = false
  }
}

const updateMap = (groupedPaths) => {
  if (!map) return
  const colors = ['#409EFF', '#67C23A', '#E6A23C']
  let colorIndex = 0

  groupedPaths.forEach((path, sn) => {
    let entity = droneEntities.get(sn)
    const currentStatus = droneStatusMap.value[sn] || 'IDLE'
    const currentIcon = getIconByStatus(currentStatus)

    if (!entity) {
      const color = colors[colorIndex % colors.length]
      colorIndex++
      const polyline = new window.AMap.Polyline({
        path: path, strokeColor: color, strokeWeight: 4, lineJoin: 'round', showDir: true,
      })
      map.add(polyline)

      const marker = new window.AMap.Marker({
        position: path[path.length - 1],
        icon: new window.AMap.Icon({ image: currentIcon, size: new window.AMap.Size(36, 36), imageSize: new window.AMap.Size(36, 36) }),
        offset: new window.AMap.Pixel(-18, -18), title: sn,
      })
      marker.on('click', () => {
        playVideo(sn)
        map.setCenter(path[path.length - 1])
      })
      map.add(marker)
      entity = { polyline, marker, path: [] }
      droneEntities.set(sn, entity)
    } else {
      const currentImg = entity.marker.getIcon().image
      if (currentImg !== currentIcon) {
        entity.marker.setIcon(new window.AMap.Icon({ image: currentIcon, size: new window.AMap.Size(36, 36), imageSize: new window.AMap.Size(36, 36) }))
      }
    }
    entity.polyline.setPath(path)
    entity.marker.moveTo(path[path.length - 1], { duration: 1500 })
  })

  if (droneEntities.size > 0) map.setFitView()
}

onMounted(() => { initMap() })
onUnmounted(() => {
  if (timer) clearInterval(timer)
  if (flvPlayer) { try { flvPlayer.pause(); flvPlayer.unload(); flvPlayer.detachMediaElement(); flvPlayer.destroy(); } catch (e) {} }
  if (map) map.destroy()
})
</script>

<style scoped>
.monitor-container { display: flex; flex-direction: column; }
.card-container { background: #fff; padding: 20px; border-radius: 4px; box-shadow: 0 1px 4px rgba(0,21,41,.08); }
.card-title { font-size: 15px; font-weight: 500; margin-bottom: 15px; color: #303133; border-left: 4px solid #409EFF; padding-left: 10px; display: flex; justify-content: space-between; align-items: center; }
.legend { font-size: 13px; color: #606266; display: flex; align-items: center; gap: 15px; font-weight: normal; }
.dot { width: 10px; height: 10px; border-radius: 50%; display: inline-block; margin-right: 5px; }
.dot.working { background-color: #409EFF; }
.dot.idle { background-color: #67C23A; }
.dot.offline { background-color: #F56C6C; }

/* 地图和视频的固定高度 */
.map-box { width: 100%; height: 500px; border-radius: 4px; }
.video-box { background: #000; border-radius: 4px; height: 500px; display: flex; justify-content: center; align-items: center; position: relative; }
.video-wrapper { width: 100%; height: 100%; display: flex; justify-content: center; align-items: center; }
.video-loading { position: absolute; color: #fff; font-size: 14px; pointer-events: none; background: rgba(0,0,0,0.5); padding: 10px 20px; border-radius: 4px; }

/* 表格区域允许横向滑动 */
.table-wrapper { width: 100%; overflow-x: auto; }

/* 手机端优化：降低地图和视频的高度，防止一屏放不下 */
@media screen and (max-width: 768px) {
  .map-box { height: 300px; }
  .video-box { height: 250px; }
  .card-container { padding: 15px; }
}
</style>