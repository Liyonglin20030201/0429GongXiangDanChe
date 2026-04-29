<template>
  <div class="analysis-container">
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
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>骑行趋势统计</span>
          </template>
          <div ref="ridingChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="8">
        <el-card shadow="hover">
          <template #header>
            <span>用户类型统计</span>
          </template>
          <div ref="userChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>高峰时段分析</span>
          </template>
          <div ref="peakChart" class="chart-container"></div>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover">
          <template #header>
            <span>车辆使用率排行</span>
          </template>
          <div ref="usageChart" class="chart-container"></div>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" style="margin-top: 20px;">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <span>站点实时状态</span>
          </template>
          <el-table :data="stationList" style="width: 100%">
            <el-table-column prop="stationName" label="站点名称" min-width="150" />
            <el-table-column prop="stationCode" label="站点编号" width="120" />
            <el-table-column label="容量" width="150">
              <template #default="scope">
                <span>{{ scope.row.availableBikes || 0 }} / {{ scope.row.totalCapacity }}</span>
              </template>
            </el-table-column>
            <el-table-column label="车辆使用率" min-width="200">
              <template #default="scope">
                <el-progress
                  :percentage="getPercentage(scope.row.availableBikes, scope.row.totalCapacity)"
                  :color="getProgressColor(scope.row.availableBikes, scope.row.totalCapacity)"
                />
              </template>
            </el-table-column>
            <el-table-column label="空车位" width="100" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.availableSpots > 5 ? 'success' : 'warning'">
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
          </el-table>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, onMounted, nextTick } from 'vue'
import * as echarts from 'echarts'
import { getOverview, getRidingStats, getPeakHours, getBikeUsage, getStationStatus, getUserStats } from '@/api/analysis'

const ridingChart = ref(null)
const peakChart = ref(null)
const userChart = ref(null)
const usageChart = ref(null)
const stationList = ref([])

const statsCards = ref([
  { label: '总用户数', value: 0, icon: 'UserFilled', color: '#409eff' },
  { label: '总车辆数', value: 0, icon: 'Bicycle', color: '#67c23a' },
  { label: '今日订单', value: 0, icon: 'Document', color: '#e6a23c' },
  { label: '今日收入', value: '¥0.00', icon: 'Wallet', color: '#f56c6c' }
])

const getPercentage = (value, total) => {
  if (!total) return 0
  return Math.round((value / total) * 100)
}

const getProgressColor = (value, total) => {
  const percentage = getPercentage(value, total)
  if (percentage < 30) return '#f56c6c'
  if (percentage < 60) return '#e6a23c'
  return '#67c23a'
}

const initRidingChart = (data) => {
  if (!ridingChart.value) return
  
  const chart = echarts.init(ridingChart.value)
  const dates = data.map(item => item.date.slice(5))
  const orderCounts = data.map(item => item.orderCount)
  const minutes = data.map(item => item.totalMinutes)
  
  const option = {
    tooltip: { trigger: 'axis' },
    legend: { data: ['订单数', '总骑行时长(分钟)'], top: 10 },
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
        itemStyle: { color: '#67c23a' },
        smooth: true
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
      type: 'line',
      data: counts,
      areaStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
          { offset: 0, color: 'rgba(102, 126, 234, 0.8)' },
          { offset: 1, color: 'rgba(102, 126, 234, 0.1)' }
        ])
      },
      smooth: true
    }]
  }
  
  chart.setOption(option)
  
  window.addEventListener('resize', () => chart.resize())
}

const initUserChart = (data) => {
  if (!userChart.value) return
  
  const chart = echarts.init(userChart.value)
  
  const option = {
    tooltip: { trigger: 'item' },
    legend: { orient: 'vertical', left: 'left' },
    series: [{
      type: 'pie',
      radius: ['40%', '70%'],
      avoidLabelOverlap: false,
      itemStyle: { borderRadius: 10, borderColor: '#fff', borderWidth: 2 },
      label: { show: false, position: 'center' },
      emphasis: {
        label: { show: true, fontSize: 16, fontWeight: 'bold' }
      },
      labelLine: { show: false },
      data: [
        { value: data.studentCount || 0, name: '学生', itemStyle: { color: '#409eff' } },
        { value: data.teacherCount || 0, name: '教职工', itemStyle: { color: '#67c23a' } }
      ]
    }]
  }
  
  chart.setOption(option)
  
  window.addEventListener('resize', () => chart.resize())
}

const initUsageChart = (data) => {
  if (!usageChart.value) return
  
  const chart = echarts.init(usageChart.value)
  const bikeCodes = data.map(item => item.bikeCode).reverse()
  const totalRides = data.map(item => item.totalRides).reverse()
  
  const option = {
    tooltip: { trigger: 'axis', axisPointer: { type: 'shadow' } },
    grid: { left: '3%', right: '4%', bottom: '3%', containLabel: true },
    xAxis: { type: 'value' },
    yAxis: { type: 'category', data: bikeCodes },
    series: [{
      type: 'bar',
      data: totalRides,
      itemStyle: {
        color: new echarts.graphic.LinearGradient(0, 0, 1, 0, [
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
    const [overviewRes, ridingRes, peakRes, bikeUsageRes, stationRes, userRes] = await Promise.all([
      getOverview(),
      getRidingStats(7),
      getPeakHours(),
      getBikeUsage(10),
      getStationStatus(),
      getUserStats()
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
    
    if (userRes.data.code === 200) {
      nextTick(() => initUserChart(userRes.data.data))
    }
    
    if (bikeUsageRes.data.code === 200) {
      nextTick(() => initUsageChart(bikeUsageRes.data.data))
    }
    
    if (stationRes.data.code === 200) {
      stationList.value = stationRes.data.data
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
.analysis-container {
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
