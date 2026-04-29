<template>
  <div class="rental-container">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>当前状态</span>
          </template>
          
          <div v-if="activeOrder" class="riding-status">
            <el-alert type="warning" show-icon style="margin-bottom: 20px;">
              <template #title>
                <span style="font-weight: bold;">正在骑行中</span>
              </template>
            </el-alert>
            
            <el-descriptions :column="1" border>
              <el-descriptions-item label="车辆编号">
                <el-tag type="primary" size="large">{{ activeOrder.bikeCode || '未知' }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="借车站点">
                {{ activeOrder.startStationName || '未知' }}
              </el-descriptions-item>
              <el-descriptions-item label="借车时间">
                {{ formatTime(activeOrder.startTime) }}
              </el-descriptions-item>
              <el-descriptions-item label="当前时长">
                <el-tag type="warning" size="large">{{ currentDuration }}</el-tag>
              </el-descriptions-item>
              <el-descriptions-item label="预计费用">
                <span style="color: #f56c6c; font-size: 20px; font-weight: bold;">
                  ¥{{ estimatedPrice }}
                </span>
              </el-descriptions-item>
            </el-descriptions>
            
            <el-divider>还车操作</el-divider>
            
            <el-form :model="returnForm" label-width="100px">
              <el-form-item label="还车站点">
                <el-select
                  v-model="returnForm.stationId"
                  placeholder="请选择还车站点"
                  style="width: 100%"
                >
                  <el-option
                    v-for="station in availableStations"
                    :key="station.id"
                    :label="station.stationName"
                    :value="station.id"
                    :disabled="station.availableSpots <= 0"
                  >
                    <span>{{ station.stationName }}</span>
                    <span style="float: right; color: #8492a6; font-size: 13px;">
                      空车位: {{ station.availableSpots }}
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>
              
              <el-form-item label="积分抵扣">
                <div class="points-deduction">
                  <el-button 
                    type="info" 
                    @click="showPointsDialog = true"
                    style="width: 100%"
                  >
                    可用积分: {{ userPoints }} (价值: ¥{{ pointsValue.toFixed(2) }})
                  </el-button>
                  <div v-if="returnForm.pointsToDeduct > 0" class="deduction-info">
                    <el-tag type="success">已选择抵扣 {{ returnForm.pointsToDeduct }} 积分</el-tag>
                    <el-button type="text" @click="returnForm.pointsToDeduct = 0">取消</el-button>
                  </div>
                </div>
              </el-form-item>
            </el-form>
            
            <el-button
              type="primary"
              size="large"
              :loading="returnLoading"
              @click="handleReturn"
              style="width: 100%; margin-top: 10px;"
            >
              确认还车
            </el-button>
            
            <!-- 积分抵扣弹窗 -->
            <el-dialog
              v-model="showPointsDialog"
              title="积分抵扣"
              width="400px"
            >
              <div class="points-dialog">
                <div class="points-info">
                  <p>您当前可用积分: <span style="font-size: 24px; font-weight: bold; color: #67c23a;">{{ userPoints }}</span></p>
                  <p>积分价值: <span style="font-size: 16px; color: #f56c6c;">¥{{ pointsValue.toFixed(2) }}</span></p>
                  <p class="tips">1积分 = ¥0.1，最多可抵扣订单金额的30%</p>
                </div>
                
                <el-slider
                  v-model="returnForm.pointsToDeduct"
                  :min="0"
                  :max="userPoints"
                  :step="10"
                  show-input
                  :format-tooltip="value => `${value} 积分`"
                />
                
                <div class="deduction-preview">
                  <p>抵扣金额: <span style="color: #67c23a;">¥{{ (returnForm.pointsToDeduct * 0.1).toFixed(2) }}</span></p>
                </div>
              </div>
              <template #footer>
                <span class="dialog-footer">
                  <el-button @click="showPointsDialog = false">取消</el-button>
                  <el-button type="primary" @click="showPointsDialog = false">确定</el-button>
                </span>
              </template>
            </el-dialog>
          </div>
          
          <div v-else class="rent-status">
            <el-alert type="success" show-icon style="margin-bottom: 20px;">
              <template #title>
                <span style="font-weight: bold;">当前无骑行订单</span>
              </template>
            </el-alert>
            
            <el-divider>扫码借车</el-divider>
            
            <el-form :model="rentForm" label-width="100px">
              <el-form-item label="车辆编码">
                <el-input
                  v-model="rentForm.bikeCode"
                  placeholder="请输入车辆编码或扫描二维码"
                  size="large"
                >
                  <template #append>
                    <el-button type="primary" @click="handleScan">
                      <el-icon><Camera /></el-icon>
                      扫码
                    </el-button>
                  </template>
                </el-input>
              </el-form-item>
              
              <el-form-item label="借车站点">
                <el-select
                  v-model="rentForm.stationId"
                  placeholder="请选择借车站点"
                  style="width: 100%"
                  size="large"
                >
                  <el-option
                    v-for="station in availableStations"
                    :key="station.id"
                    :label="station.stationName"
                    :value="station.id"
                    :disabled="station.availableBikes <= 0"
                  >
                    <span>{{ station.stationName }}</span>
                    <span style="float: right; color: #8492a6; font-size: 13px;">
                      可用车辆: {{ station.availableBikes }}
                    </span>
                  </el-option>
                </el-select>
              </el-form-item>
            </el-form>
            
            <el-button
              type="primary"
              size="large"
              :loading="rentLoading"
              @click="handleRent"
              style="width: 100%; margin-top: 10px;"
            >
              确认借车
            </el-button>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>站点状态</span>
          </template>
          
          <el-table :data="availableStations" style="width: 100%">
            <el-table-column prop="stationName" label="站点名称" />
            <el-table-column label="状态" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
                  {{ scope.row.status === 1 ? '开放' : '关闭' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="可用车辆" width="120" align="center">
              <template #default="scope">
                <el-progress
                  :percentage="getPercentage(scope.row.availableBikes, scope.row.totalCapacity)"
                  :color="scope.row.availableBikes > 5 ? '#67c23a' : '#e6a23c'"
                />
              </template>
            </el-table-column>
            <el-table-column label="空车位" width="120" align="center">
              <template #default="scope">
                <el-progress
                  :percentage="getPercentage(scope.row.availableSpots, scope.row.totalCapacity)"
                  :color="scope.row.availableSpots > 5 ? '#67c23a' : '#e6a23c'"
                />
              </template>
            </el-table-column>
            <el-table-column prop="locationDetail" label="位置" show-overflow-tooltip />
          </el-table>
        </el-card>
        
        <el-card shadow="hover" style="margin-top: 20px;">
          <template #header>
            <span>异常上报</span>
          </template>
          
          <el-form :model="abnormalForm" label-width="100px">
            <el-form-item label="异常类型">
              <el-select
                v-model="abnormalForm.abnormalType"
                placeholder="请选择异常类型"
                style="width: 100%"
              >
                <el-option label="车辆故障" :value="1" />
                <el-option label="还车异常" :value="2" />
                <el-option label="其他异常" :value="3" />
              </el-select>
            </el-form-item>
            <el-form-item label="异常描述">
              <el-input
                v-model="abnormalForm.description"
                type="textarea"
                :rows="3"
                placeholder="请详细描述异常情况"
              />
            </el-form-item>
          </el-form>
          
          <el-button
            type="warning"
            :loading="abnormalLoading"
            @click="handleAbnormal"
          >
            <el-icon><Warning /></el-icon>
            上报异常
          </el-button>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getAvailableStations } from '@/api/stations'
import { getActiveOrder, rentBike, returnBike, reportAbnormal } from '@/api/rental'
import { getPointsInfo } from '@/api/points'

const activeOrder = ref(null)
const availableStations = ref([])

const rentForm = ref({
  bikeCode: '',
  stationId: null
})

const returnForm = ref({
  stationId: null,
  pointsToDeduct: 0
})

const userPoints = ref(0)
const pointsValue = ref(0)
const showPointsDialog = ref(false)

const abnormalForm = ref({
  abnormalType: null,
  description: ''
})

const rentLoading = ref(false)
const returnLoading = ref(false)
const abnormalLoading = ref(false)
const currentDuration = ref('0分钟')
const estimatedPrice = ref('0.00')
let durationTimer = null

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const getPercentage = (value, total) => {
  if (!total) return 0
  return Math.round((value / total) * 100)
}

const calculateDuration = () => {
  if (!activeOrder.value || !activeOrder.value.startTime) {
    currentDuration.value = '0分钟'
    return
  }
  
  const startTime = new Date(activeOrder.value.startTime).getTime()
  const now = Date.now()
  const minutes = Math.floor((now - startTime) / 60000)
  
  if (minutes < 60) {
    currentDuration.value = `${minutes}分钟`
  } else if (minutes < 1440) {
    const hours = Math.floor(minutes / 60)
    const remainingMinutes = minutes % 60
    currentDuration.value = `${hours}小时${remainingMinutes}分钟`
  } else {
    const days = Math.floor(minutes / 1440)
    const hours = Math.floor((minutes % 1440) / 60)
    currentDuration.value = `${days}天${hours}小时`
  }
  
  const basePrice = 0.5
  const additionalPrice = 0.5
  const baseMinutes = 30
  
  if (minutes <= baseMinutes) {
    estimatedPrice.value = basePrice.toFixed(2)
  } else {
    const extraMinutes = minutes - baseMinutes
    const extraUnits = Math.ceil(extraMinutes / 30)
    const totalPrice = basePrice + extraUnits * additionalPrice
    estimatedPrice.value = totalPrice.toFixed(2)
  }
}

const loadActiveOrder = async () => {
  try {
    const response = await getActiveOrder()
    if (response.data.code === 200) {
      activeOrder.value = response.data.data
      if (activeOrder.value) {
        calculateDuration()
        durationTimer = setInterval(calculateDuration, 60000)
      }
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  }
}

const loadStations = async () => {
  try {
    const response = await getAvailableStations()
    if (response.data.code === 200) {
      availableStations.value = response.data.data
    }
  } catch (error) {
    console.error('加载站点失败:', error)
  }
}

const loadUserPoints = async () => {
  try {
    const response = await getPointsInfo()
    if (response.data.code === 200) {
      userPoints.value = response.data.data?.availablePoints || 0
      pointsValue.value = userPoints.value * 0.1
    }
  } catch (error) {
    console.error('加载积分失败:', error)
  }
}

const handleScan = () => {
  ElMessage.info('扫码功能演示，请手动输入车辆编码')
}

const handleRent = async () => {
  if (!rentForm.value.bikeCode) {
    ElMessage.warning('请输入车辆编码')
    return
  }
  if (!rentForm.value.stationId) {
    ElMessage.warning('请选择借车站点')
    return
  }
  
  try {
    await ElMessageBox.confirm('确认要借出该车辆吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  rentLoading.value = true
  try {
    const response = await rentBike(rentForm.value)
    if (response.data.code === 200) {
      ElMessage.success('借车成功！')
      rentForm.value.bikeCode = ''
      rentForm.value.stationId = null
      await loadActiveOrder()
      await loadStations()
    }
  } catch (error) {
    console.error('借车失败:', error)
  } finally {
    rentLoading.value = false
  }
}

const handleReturn = async () => {
  if (!returnForm.value.stationId) {
    ElMessage.warning('请选择还车站点')
    return
  }
  
  try {
    await ElMessageBox.confirm('确认要在该站点还车吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  returnLoading.value = true
  try {
    const response = await returnBike({
      orderId: activeOrder.value.id,
      stationId: returnForm.value.stationId,
      pointsToDeduct: returnForm.value.pointsToDeduct
    })
    if (response.data.code === 200) {
      ElMessage.success('还车成功！')
      if (activeOrder.value) {
        activeOrder.value = null
        returnForm.value.stationId = null
        returnForm.value.pointsToDeduct = 0
        if (durationTimer) {
          clearInterval(durationTimer)
        }
        await loadStations()
        await loadUserPoints()
      }
    }
  } catch (error) {
    console.error('还车失败:', error)
  } finally {
    returnLoading.value = false
  }
}

const handleAbnormal = async () => {
  if (!abnormalForm.value.abnormalType) {
    ElMessage.warning('请选择异常类型')
    return
  }
  if (!abnormalForm.value.description) {
    ElMessage.warning('请输入异常描述')
    return
  }
  
  abnormalLoading.value = true
  try {
    const data = {
      orderId: activeOrder.value?.id,
      bikeId: null,
      ...abnormalForm.value
    }
    
    const response = await reportAbnormal(data)
    if (response.data.code === 200) {
      ElMessage.success('异常上报成功')
      abnormalForm.value.abnormalType = null
      abnormalForm.value.description = ''
    }
  } catch (error) {
    console.error('上报失败:', error)
  } finally {
    abnormalLoading.value = false
  }
}

onMounted(() => {
  loadActiveOrder()
  loadStations()
  loadUserPoints()
})

onUnmounted(() => {
  if (durationTimer) {
    clearInterval(durationTimer)
  }
})
</script>

<style scoped>
.rental-container {
  padding: 0;
}

.riding-status, .rent-status {
  padding: 10px 0;
}

.points-deduction {
  margin-top: 5px;
}

.deduction-info {
  margin-top: 10px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.points-dialog {
  padding: 20px 0;
}

.points-info {
  margin-bottom: 20px;
}

.tips {
  color: #909399;
  font-size: 14px;
  margin-top: 10px;
}

.deduction-preview {
  margin-top: 20px;
  padding: 15px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.deduction-preview p {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
}
</style>
