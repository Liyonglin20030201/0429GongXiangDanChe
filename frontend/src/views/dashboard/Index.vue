<template>
  <div class="dashboard-container">
    <el-row :gutter="20">
      <el-col :span="6" v-for="(item, index) in statsCards" :key="index">
        <el-card class="stats-card" shadow="hover">
          <div class="stats-content">
            <div class="stats-icon" :style="{ background: item.color }">
              <el-icon :size="30" :color="#fff">
                <component :is="item.icon" />
              </el-icon>
            </div>
            <div class="stats-info">
              <div class="stats-value">{{ item.value }}</div>
              <div class="stats-label">{{ item.label }}</div>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>骑行趋势（近7天）</span>
          </template>
          <div ref="ridingChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>高峰时段统计</span>
          </template>
          <div ref="peakChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>站点状态</span>
          </template>
          <el-table :data="stationList" style="width: 100%">
            <el-table-column prop="stationName" label="站点名称" />
            <el-table-column prop="totalCapacity" label="总容量" align="center" />
            <el-table-column prop="availableBikes" label="可用车辆" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.availableBikes > 5 ? 'success' : 'warning'">
                  {{ scope.row.availableBikes }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="availableSpots" label="空车位" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.availableSpots > 5 ? 'success' : 'warning'">
                  {{ scope.row.availableSpots }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>车辆使用率排名</span>
          </template>
          <el-table :data="bikeUsageList" style="width: 100%">
            <el-table-column prop="bikeCode" label="车辆编号" align="center" />
            <el-table-column prop="totalRides" label="骑行次数" align="center" />
            <el-table-column prop="totalDistance" label="总里程(km)" align="center">
              <template #default="scope">
                {{ scope.row.totalDistance?.toFixed(2) || 0 }}
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getOverview, getRidingStats, getPeakHours, getBikeUsage, getStationStatus } from '@/api/analysis'

const ridingChart = ref(null)
const peakChart = ref(null)

const statsCards = ref([
  { label: '总用户数', value: 0, icon: 'UserFilled', color: '#409eff' },
  { label: '总车辆数', value: 0, icon: 'Bicycle', color: '#67c23a' },
  { label: '今日订单', value: 0, icon: 'Document', color: '#e6a23c' },
  { label: '今日收入', value: '¥0.00', icon: 'Wallet', color: '#f56c6c' }
])

const stationList = ref([])
const bikeUsageList = ref([])

const initRidingChart = (data) => {
  if (!ridingChart.value) return
  
  const chart = echarts.init(ridingChart.value)
  const dates = data.map(item => item.date.slice(5))
  const orderCounts = data.map(item => item.orderCount)
  const minutes = data.map(item => item.totalMinutes)
  
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单数', '总骑行时长(分钟)'] },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: dates },
    yAxis: [{ type: 'value', name: '订单数' }, { type: 'value', name: '时长(分)' }],
    series: [
      {
        name: '订单数',
        type: 'bar',
        data: orderCounts,
        itemStyle: { color: '#409eff' }
      },
      {
        name: '总骑行时长(分钟)',
        type: 'line',
        yAxisIndex: 1,
        data: minutes,
        itemStyle: { color: '#67c23a' }
      }
    ]
  }
  
  chart.setOption(option)
  
  window.addEventListener('resize', () => chart.resize())
}

const initPeakChart = (data) => {
  if (!peakChart.value) return
  
  const chart = echarts.init(peakChart.value)
  const hours = data.map(item => item.hour)
  const counts = data.map(item => item.count)
  
  const option = {
    tooltip: { trigger: 'axis' },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'category', data: hours, axisLabel: { rotate: 45 } },
    yAxis: { type: 'value', name: '订单数' },
    series: [{
      type: 'bar',
      data: counts,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: '#83bff6' },
          { offset: 0.5, color: '#188df0' },
          { offset: 1, color: '#188df0' }
        ])
      }
    }]
  }
  
  chart.setOption(option)
  
  window.addEventListener('resize', () => chart.resize())
}

const loadData = async () => {
  try {
    const [overviewRes, ridingRes, peakRes, bikeUsageRes, stationRes] = await Promise.all([
      getOverview(),
      getRidingStats(7),
      getPeakHours(),
      getBikeUsage(10),
      getStationStatus()
    ])
    
    if (overviewRes.data.code === 200) {
      const data = overviewRes.data.data
      statsCards.value[0].value = data.totalUsers
      statsCards.value[1].value = data.totalBikes
      statsCards.value[2].value = data.todayOrders
      statsCards.value[3].value = `¥${data.todayRevenue?.toFixed(2) || '0.00'}`
    }
    
    if (ridingRes.data.code === 200) {
      nextTick(() => initRidingChart(ridingRes.data.data))
    }
    
    if (peakRes.data.code === 200) {
      nextTick(() => initPeakChart(peakRes.data.data))
    }
    
    if (bikeUsageRes.data.code === 200) {
      bikeUsageList.value = bikeUsageRes.data.data
    }
    
    if (stationRes.data.code === 200) {
      stationList.value = stationRes.data.data.slice(0, 5)
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.dashboard-container {
  padding: 0;
}

.stats-card {
  margin-bottom: 20px;
}

.stats-content {
  display: flex;
  align-items: center;
}

.stats-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin-right: 20px;
}

.stats-info {
  flex: 1;
}

.stats-value {
  font-size: 28px;
  font-weight: bold;
  color: #303133;
}

.stats-label {
  font-size: 14px;
  color: #909399;
  margin-top: 5px;
}

.chart-container {
  height: 350px;
  width: 100%;
}
</style>
