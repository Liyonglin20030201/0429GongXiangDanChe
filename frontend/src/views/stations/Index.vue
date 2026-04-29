<template>
  <div class="stations-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>站点地图</span>
              <div class="map-actions">
                <el-radio-group v-model="mapViewType" size="small">
                  <el-radio-button label="all">全部站点</el-radio-button>
                  <el-radio-button label="hot">热门站点</el-radio-button>
                  <el-radio-button label="normal">普通站点</el-radio-button>
                </el-radio-group>
                <el-button type="primary" link @click="handleAdd">
                  <el-icon><Plus /></el-icon>
                  新增站点
                </el-button>
              </div>
            </div>
          </template>
          
          <div class="map-wrapper">
            <div ref="mapContainer" class="map-container"></div>
            
            <div class="map-legend">
              <div class="legend-item">
                <div class="legend-icon hot"></div>
                <span>热门站点</span>
              </div>
              <div class="legend-item">
                <div class="legend-icon normal"></div>
                <span>普通站点</span>
              </div>
              <div class="legend-item">
                <div class="legend-icon warning"></div>
                <span>空车位不足</span>
              </div>
            </div>
          </div>
          
          <el-divider>站点列表</el-divider>
          
          <el-form :inline="true" :model="searchForm" class="search-form">
            <el-form-item label="站点名称">
              <el-input
                v-model="searchForm.stationName"
                placeholder="站点名称"
                clearable
                @keyup.enter="loadStations"
              />
            </el-form-item>
            <el-form-item label="站点状态">
              <el-select
                v-model="searchForm.status"
                placeholder="站点状态"
                clearable
              >
                <el-option label="开放" :value="1" />
                <el-option label="关闭" :value="0" />
              </el-select>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="loadStations">
                <el-icon><Search /></el-icon>
                搜索
              </el-button>
              <el-button @click="resetSearch">
                <el-icon><Refresh /></el-icon>
                重置
              </el-button>
            </el-form-item>
          </el-form>
          
          <el-table :data="stationList" style="width: 100%" v-loading="loading" @row-click="handleRowClick">
            <el-table-column prop="stationCode" label="站点编号" width="120" />
            <el-table-column prop="stationName" label="站点名称" />
            <el-table-column prop="locationDetail" label="详细位置" show-overflow-tooltip />
            <el-table-column label="经纬度" width="220">
              <template #default="scope">
                <span>{{ scope.row.longitude }}, {{ scope.row.latitude }}</span>
              </template>
            </el-table-column>
            <el-table-column label="容量" width="150" align="center">
              <template #default="scope">
                <span>{{ scope.row.availableBikes || 0 }} / {{ scope.row.totalCapacity }}</span>
                <el-progress
                  :percentage="getPercentage(scope.row.availableBikes, scope.row.totalCapacity)"
                  :stroke-width="10"
                  style="width: 100px; margin-top: 5px;"
                />
              </template>
            </el-table-column>
            <el-table-column label="空车位" width="100" align="center">
              <template #default="scope">
                <el-tag :type="getSpotTagType(scope.row.availableSpots)">
                  {{ scope.row.availableSpots || 0 }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="80" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '开放' : '关闭' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <el-button type="primary" link @click.stop="handleLocateOnMap(scope.row)">
                  定位
                </el-button>
                <el-button type="primary" link @click.stop="handleEdit(scope.row)">
                  编辑
                </el-button>
                <el-button
                  :type="scope.row.status === 1 ? 'warning' : 'success'"
                  link
                  @click.stop="handleToggleStatus(scope.row)"
                >
                  {{ scope.row.status === 1 ? '关闭' : '开放' }}
                </el-button>
                <el-button type="danger" link @click.stop="handleDelete(scope.row)">
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
          
          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :page-sizes="[10, 20, 50, 100]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadStations"
            @current-change="loadStations"
            style="margin-top: 20px; justify-content: flex-end;"
          />
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑站点' : '新增站点'"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="站点编号" prop="stationCode">
          <el-input v-model="form.stationCode" placeholder="请输入站点编号" :disabled="isEdit" />
        </el-form-item>
        <el-form-item label="站点名称" prop="stationName">
          <el-input v-model="form.stationName" placeholder="请输入站点名称" />
        </el-form-item>
        <el-form-item label="详细位置" prop="locationDetail">
          <el-input
            v-model="form.locationDetail"
            type="textarea"
            :rows="2"
            placeholder="请输入详细位置描述"
          />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="经度" prop="longitude">
              <el-input-number
                v-model="form.longitude"
                :precision="7"
                :min="-180"
                :max="180"
                placeholder="经度"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="纬度" prop="latitude">
              <el-input-number
                v-model="form.latitude"
                :precision="7"
                :min="-90"
                :max="90"
                placeholder="纬度"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="总容量" prop="totalCapacity">
              <el-input-number
                v-model="form.totalCapacity"
                :min="1"
                :max="1000"
                placeholder="总容量"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="可用车位" prop="availableSpots">
              <el-input-number
                v-model="form.availableSpots"
                :min="0"
                :max="form.totalCapacity || 1000"
                placeholder="可用车位"
                style="width: 100%"
              />
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="可用车辆">
          <el-input-number
            v-model="form.availableBikes"
            :min="0"
            :max="form.totalCapacity || 1000"
            placeholder="可用车辆数"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="form.status">
            <el-radio :value="1">开放</el-radio>
            <el-radio :value="0">关闭</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="备注">
          <el-input
            v-model="form.remark"
            type="textarea"
            :rows="2"
            placeholder="备注信息"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="submitLoading" @click="handleSubmit">
          确定
        </el-button>
      </template>
    </el-dialog>
    
    <el-dialog v-model="infoWindowVisible" title="站点详情" width="450px">
      <div v-if="selectedStation">
        <el-descriptions :column="1" border size="small">
          <el-descriptions-item label="站点编号">
            <el-tag type="primary">{{ selectedStation.stationCode }}</el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="站点名称">
            {{ selectedStation.stationName }}
          </el-descriptions-item>
          <el-descriptions-item label="详细位置">
            {{ selectedStation.locationDetail }}
          </el-descriptions-item>
          <el-descriptions-item label="经纬度">
            {{ selectedStation.longitude }}, {{ selectedStation.latitude }}
          </el-descriptions-item>
          <el-descriptions-item label="总容量">
            <el-progress
              :percentage="getPercentage(selectedStation.availableBikes, selectedStation.totalCapacity)"
              :format="() => `${selectedStation.availableBikes || 0} / ${selectedStation.totalCapacity} 辆`"
            />
          </el-descriptions-item>
          <el-descriptions-item label="空车位">
            <el-tag :type="getSpotTagType(selectedStation.availableSpots)" size="large">
              {{ selectedStation.availableSpots || 0 }} 个
            </el-tag>
          </el-descriptions-item>
          <el-descriptions-item label="站点状态">
            <el-tag :type="selectedStation.status === 1 ? 'success' : 'danger'" size="large">
              {{ selectedStation.status === 1 ? '开放中' : '已关闭' }}
            </el-tag>
          </el-descriptions-item>
        </el-descriptions>
        
        <el-divider>操作</el-divider>
        <div style="text-align: center;">
          <el-button type="primary" @click="handleEdit(selectedStation)">
            编辑站点
          </el-button>
          <el-button @click="infoWindowVisible = false">
            关闭
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, nextTick, watch, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStations, createStation, updateStation, updateStationStatus, deleteStation } from '@/api/stations'
import { getHeatPrediction } from '@/api/analysis'

const mapContainer = ref(null)
const loading = ref(false)
const dialogVisible = ref(false)
const infoWindowVisible = ref(false)
const submitLoading = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const mapInstance = ref(null)
const markers = ref([])
const selectedStation = ref(null)
const hotStations = ref([])
const normalStations = ref([])
const mapViewType = ref('all')

const searchForm = reactive({
  stationName: '',
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const stationList = ref([])

const form = reactive({
  id: null,
  stationCode: '',
  stationName: '',
  locationDetail: '',
  longitude: 116.397428,
  latitude: 39.90923,
  totalCapacity: 50,
  availableSpots: 50,
  availableBikes: 0,
  status: 1,
  remark: ''
})

const rules = {
  stationCode: [{ required: true, message: '请输入站点编号', trigger: 'blur' }],
  stationName: [{ required: true, message: '请输入站点名称', trigger: 'blur' }],
  locationDetail: [{ required: true, message: '请输入详细位置', trigger: 'blur' }],
  longitude: [{ required: true, message: '请输入经度', trigger: 'blur' }],
  latitude: [{ required: true, message: '请输入纬度', trigger: 'blur' }],
  totalCapacity: [{ required: true, message: '请输入总容量', trigger: 'blur' }],
  availableSpots: [{ required: true, message: '请输入可用车位', trigger: 'blur' }]
}

const getPercentage = (value, total) => {
  if (!total) return 0
  return Math.round((value / total) * 100)
}

const getSpotTagType = (spots) => {
  if (!spots || spots <= 0) return 'danger'
  if (spots <= 5) return 'warning'
  return 'success'
}

const getMarkerColor = (station) => {
  if (!station.availableSpots || station.availableSpots <= 0) return 'warning'
  
  const stationName = station.stationName || ''
  if (stationName.includes('图书馆') || 
      stationName.includes('教学楼') || 
      stationName.includes('食堂') ||
      hotStations.value.some(s => s.stationCode === station.stationCode)) {
    return 'hot'
  }
  return 'normal'
}

const initMap = () => {
  if (!mapContainer.value) return
  
  if (typeof AMap !== 'undefined') {
    mapInstance.value = new AMap.Map(mapContainer.value, {
      resizeEnable: true,
      zoom: 13,
      center: [116.397428, 39.90923],
      mapStyle: 'amap://styles/normal'
    })
    
    AMap.plugin(['AMap.ToolBar', 'AMap.Scale'], () => {
      mapInstance.value.addControl(new AMap.ToolBar())
      mapInstance.value.addControl(new AMap.Scale())
    })
    
    updateMapMarkers()
  } else {
    initMockMap()
  }
}

const initMockMap = () => {
  if (!mapContainer.value) return
  
  const container = mapContainer.value
  container.innerHTML = `
    <div style="width: 100%; height: 100%; display: flex; flex-direction: column; align-items: center; justify-content: center; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: white;">
      <el-icon size="48" style="margin-bottom: 16px;"><MapLocation /></el-icon>
      <h3 style="margin-bottom: 8px;">高德地图需要配置API Key</h3>
      <p style="margin-bottom: 16px; opacity: 0.8;">请按以下步骤配置高德地图API</p>
      <div style="text-align: left; background: rgba(255,255,255,0.1); padding: 20px; border-radius: 8px; max-width: 600px;">
        <p><strong>步骤1:</strong> 访问高德开放平台：https://lbs.amap.com/</p>
        <p><strong>步骤2:</strong> 注册账号并申请Web端(JS API)密钥</p>
        <p><strong>步骤3:</strong> 在index.html中添加：</p>
        <code style="display: block; background: rgba(0,0,0,0.2); padding: 10px; border-radius: 4px; margin: 8px 0;">
          &lt;script type="text/javascript" src="https://webapi.amap.com/maps?v=2.0&key=您的Key"&gt;&lt;/script&gt;
        </code>
        <p><strong>当前模式:</strong> 模拟地图展示（点击表格中的"定位"查看效果）</p>
      </div>
    </div>
  `
}

const updateMapMarkers = () => {
  if (!mapInstance.value || stationList.value.length === 0) return
  
  markers.value.forEach(marker => marker.setMap(null))
  markers.value = []
  
  let filteredStations = [...stationList.value]
  
  if (mapViewType.value === 'hot') {
    const hotCodes = hotStations.value.map(s => s.stationCode)
    filteredStations = stationList.value.filter(s => 
      hotCodes.includes(s.stationCode) ||
      (s.stationName && (s.stationName.includes('图书馆') || 
       s.stationName.includes('教学楼') || 
       s.stationName.includes('食堂')))
    )
  } else if (mapViewType.value === 'normal') {
    const hotCodes = hotStations.value.map(s => s.stationCode)
    filteredStations = stationList.value.filter(s => 
      !hotCodes.includes(s.stationCode) &&
      !(s.stationName && (s.stationName.includes('图书馆') || 
       s.stationName.includes('教学楼') || 
       s.stationName.includes('食堂')))
    )
  }
  
  if (filteredStations.length > 0) {
    const firstStation = filteredStations[0]
    mapInstance.value.setCenter([firstStation.longitude, firstStation.latitude])
  }
  
  filteredStations.forEach(station => {
    const markerColor = getMarkerColor(station)
    
    let iconStyle
    switch (markerColor) {
      case 'hot':
        iconStyle = new AMap.Icon({
          image: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_r.png',
          size: new AMap.Size(25, 34),
          imageSize: new AMap.Size(25, 34)
        })
        break
      case 'warning':
        iconStyle = new AMap.Icon({
          image: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_y.png',
          size: new AMap.Size(25, 34),
          imageSize: new AMap.Size(25, 34)
        })
        break
      default:
        iconStyle = new AMap.Icon({
          image: 'https://webapi.amap.com/theme/v1.3/markers/n/mark_b.png',
          size: new AMap.Size(25, 34),
          imageSize: new AMap.Size(25, 34)
        })
    }
    
    const marker = new AMap.Marker({
      position: [station.longitude, station.latitude],
      icon: iconStyle,
      title: station.stationName,
      offset: new AMap.Pixel(-13, -34)
    })
    
    marker.stationData = station
    
    marker.on('click', () => {
      showStationInfo(station)
    })
    
    marker.setMap(mapInstance.value)
    markers.value.push(marker)
  })
  
  if (markers.value.length > 0) {
    mapInstance.value.setFitView(markers.value, false, [60, 60, 60, 60])
  }
}

const showStationInfo = (station) => {
  selectedStation.value = station
  infoWindowVisible.value = true
}

const handleLocateOnMap = (station) => {
  if (mapInstance.value && station.longitude && station.latitude) {
    mapInstance.value.setCenter([station.longitude, station.latitude])
    mapInstance.value.setZoom(15)
  }
  showStationInfo(station)
}

const handleRowClick = (row) => {
  handleLocateOnMap(row)
}

const loadStations = async () => {
  loading.value = true
  try {
    const response = await getStations({
      page: pagination.current,
      size: pagination.size,
      stationName: searchForm.stationName,
      status: searchForm.status
    })
    if (response.data.code === 200) {
      const data = response.data.data
      stationList.value = data.records
      pagination.total = data.total
      
      nextTick(() => {
        updateMapMarkers()
      })
    }
  } catch (error) {
    console.error('加载站点失败:', error)
  } finally {
    loading.value = false
  }
}

const loadHeatPrediction = async () => {
  try {
    const response = await getHeatPrediction()
    if (response.data.code === 200) {
      const data = response.data.data
      hotStations.value = data.stationHeat?.hotStations || []
      normalStations.value = data.stationHeat?.coldStations || []
    }
  } catch (error) {
    console.error('加载热度预测失败:', error)
  }
}

const resetSearch = () => {
  searchForm.stationName = ''
  searchForm.status = null
  pagination.current = 1
  loadStations()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    stationCode: '',
    stationName: '',
    locationDetail: '',
    longitude: 116.397428,
    latitude: 39.90923,
    totalCapacity: 50,
    availableSpots: 50,
    availableBikes: 0,
    status: 1,
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
  infoWindowVisible.value = false
}

const handleToggleStatus = async (row) => {
  const newStatus = row.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '开放' : '关闭'
  
  try {
    await ElMessageBox.confirm(`确认要${action}该站点吗？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  try {
    const response = await updateStationStatus(row.id, { status: newStatus })
    if (response.data.code === 200) {
      ElMessage.success(`${action}成功`)
      loadStations()
    }
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认要删除该站点吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  try {
    const response = await deleteStation(row.id)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      loadStations()
    }
  } catch (error) {
    console.error('删除失败:', error)
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    let response
    if (isEdit.value) {
      response = await updateStation(form.id, form)
    } else {
      response = await createStation(form)
    }
    
    if (response.data.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadStations()
    }
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

watch(mapViewType, () => {
  updateMapMarkers()
})

onMounted(() => {
  loadHeatPrediction()
  loadStations()
  nextTick(() => {
    initMap()
  })
})

onUnmounted(() => {
  if (mapInstance.value) {
    mapInstance.value.destroy()
    mapInstance.value = null
  }
})
</script>

<style scoped>
.stations-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.map-actions {
  display: flex;
  align-items: center;
  gap: 15px;
}

.search-form {
  margin-bottom: 20px;
}

.map-wrapper {
  position: relative;
  border-radius: 8px;
  overflow: hidden;
}

.map-container {
  width: 100%;
  height: 400px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.map-legend {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(255, 255, 255, 0.95);
  padding: 10px 15px;
  border-radius: 8px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
  z-index: 100;
}

.legend-item {
  display: flex;
  align-items: center;
  margin: 5px 0;
  font-size: 12px;
  color: #606266;
}

.legend-icon {
  width: 16px;
  height: 16px;
  border-radius: 50%;
  margin-right: 8px;
}

.legend-icon.hot {
  background-color: #f56c6c;
}

.legend-icon.normal {
  background-color: #409eff;
}

.legend-icon.warning {
  background-color: #e6a23c;
}
</style>
