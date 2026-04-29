<template>
  <div class="dispatch-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>运维调度中心</span>
              <div class="header-actions">
                <el-button type="primary" @click="handleGenerateSuggestions">
                  <el-icon><MagicStick /></el-icon>
                  生成调度建议
                </el-button>
                <el-button type="success" @click="handleAddTask">
                  <el-icon><Plus /></el-icon>
                  手动创建任务
                </el-button>
              </div>
            </div>
          </template>
          
          <el-tabs v-model="activeTab" @tab-change="handleTabChange">
            <el-tab-pane label="站点状态" name="station-status">
              <div class="station-status-section">
                <div class="status-overview">
                  <div class="overview-card">
                    <div class="overview-icon">
                      <el-icon size="32"><Location /></el-icon>
                    </div>
                    <div class="overview-info">
                      <h4>总站点数</h4>
                      <p class="overview-value">{{ stations.length }}</p>
                    </div>
                  </div>
                  <div class="overview-card">
                    <div class="overview-icon">
                      <el-icon size="32"><Warning /></el-icon>
                    </div>
                    <div class="overview-info">
                      <h4>车辆不足</h4>
                      <p class="overview-value">{{ undersupplyCount }}</p>
                    </div>
                  </div>
                  <div class="overview-card">
                    <div class="overview-icon">
                      <el-icon size="32"><WarningFilled /></el-icon>
                    </div>
                    <div class="overview-info">
                      <h4>车辆饱和</h4>
                      <p class="overview-value">{{ oversupplyCount }}</p>
                    </div>
                  </div>
                </div>
                
                <el-table :data="stations" style="width: 100%" v-loading="loading">
                  <el-table-column prop="stationName" label="站点名称" />
                  <el-table-column prop="stationCode" label="站点编号" width="120" />
                  <el-table-column label="车辆状态" width="200">
                    <template #default="scope">
                      <div class="station-status">
                        <span>{{ scope.row.availableBikes }} / {{ scope.row.totalCapacity }}</span>
                        <el-progress
                          :percentage="scope.row.bikeRate * 100"
                          :stroke-width="10"
                          :color="getBikeRateColor(scope.row.bikeRate)"
                          style="width: 100px; margin-top: 5px;"
                        />
                      </div>
                    </template>
                  </el-table-column>
                  <el-table-column label="空车位" width="100" align="center">
                    <template #default="scope">
                      <el-tag :type="getSpotTagType(scope.row.availableSpots)">
                        {{ scope.row.availableSpots }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" link @click="handleCreateTaskFromStation(scope.row)">
                        调度
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="调度任务" name="tasks">
              <div class="task-section">
                <el-form :inline="true" :model="taskSearch" class="task-search">
                  <el-form-item label="任务状态">
                    <el-select
                      v-model="taskSearch.status"
                      placeholder="任务状态"
                      clearable
                    >
                      <el-option label="待处理" :value="0" />
                      <el-option label="处理中" :value="1" />
                      <el-option label="已完成" :value="2" />
                      <el-option label="已取消" :value="3" />
                    </el-select>
                  </el-form-item>
                  <el-form-item label="优先级">
                    <el-select
                      v-model="taskSearch.priority"
                      placeholder="优先级"
                      clearable
                    >
                      <el-option label="紧急" :value="1" />
                      <el-option label="普通" :value="2" />
                      <el-option label="低" :value="3" />
                    </el-select>
                  </el-form-item>
                  <el-form-item>
                    <el-button type="primary" @click="loadTasks">
                      <el-icon><Search /></el-icon>
                      搜索
                    </el-button>
                    <el-button @click="resetTaskSearch">
                      <el-icon><Refresh /></el-icon>
                      重置
                    </el-button>
                  </el-form-item>
                </el-form>
                
                <el-table :data="tasks" style="width: 100%" v-loading="loading">
                  <el-table-column prop="taskCode" label="任务编号" width="150" />
                  <el-table-column label="任务类型" width="120">
                    <template #default="scope">
                      <el-tag :type="getTaskTypeTagType(scope.row.taskType)">
                        {{ getTaskTypeName(scope.row.taskType) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="源站点" width="180">
                    <template #default="scope">
                      {{ scope.row.sourceStationName || 'N/A' }}
                    </template>
                  </el-table-column>
                  <el-table-column label="目标站点" width="180">
                    <template #default="scope">
                      {{ scope.row.targetStationName || 'N/A' }}
                    </template>
                  </el-table-column>
                  <el-table-column label="车辆数量" width="100" align="center">
                    <template #default="scope">
                      {{ scope.row.bikeCount }}
                    </template>
                  </el-table-column>
                  <el-table-column label="优先级" width="100" align="center">
                    <template #default="scope">
                      <el-tag :type="getPriorityTagType(scope.row.priority)">
                        {{ getPriorityName(scope.row.priority) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="状态" width="100" align="center">
                    <template #default="scope">
                      <el-tag :type="getStatusTagType(scope.row.status)">
                        {{ getStatusName(scope.row.status) }}
                      </el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column prop="assignedPerson" label="指派人员" width="120" />
                  <el-table-column prop="createdTime" label="创建时间" width="180" />
                  <el-table-column label="操作" width="200" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" link @click="handleViewTask(scope.row)">
                        查看
                      </el-button>
                      <el-button 
                        v-if="scope.row.status === 0" 
                        type="success" 
                        link 
                        @click="handleAssignTask(scope.row)"
                      >
                        分配
                      </el-button>
                      <el-button 
                        v-if="scope.row.status === 0" 
                        type="warning" 
                        link 
                        @click="handleStartTask(scope.row)"
                      >
                        开始
                      </el-button>
                      <el-button 
                        v-if="scope.row.status === 1" 
                        type="success" 
                        link 
                        @click="handleCompleteTask(scope.row)"
                      >
                        完成
                      </el-button>
                      <el-button 
                        v-if="scope.row.status < 2" 
                        type="danger" 
                        link 
                        @click="handleCancelTask(scope.row)"
                      >
                        取消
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
                  @size-change="loadTasks"
                  @current-change="loadTasks"
                  style="margin-top: 20px; justify-content: flex-end;"
                />
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="调度建议" name="suggestions">
              <div class="suggestions-section">
                <div class="suggestions-overview">
                  <div class="overview-card">
                    <div class="overview-icon">
                      <el-icon size="32"><MagicStick /></el-icon>
                    </div>
                    <div class="overview-info">
                      <h4>建议数量</h4>
                      <p class="overview-value">{{ suggestions.length }}</p>
                    </div>
                  </div>
                </div>
                
                <el-table :data="suggestions" style="width: 100%" v-loading="loading">
                  <el-table-column prop="sourceStationName" label="源站点" />
                  <el-table-column label="源站点车辆" width="120" align="center">
                    <template #default="scope">
                      {{ scope.row.sourceBikeCount }}
                    </template>
                  </el-table-column>
                  <el-table-column prop="targetStationName" label="目标站点" />
                  <el-table-column label="目标站点车辆" width="120" align="center">
                    <template #default="scope">
                      {{ scope.row.targetBikeCount }}
                    </template>
                  </el-table-column>
                  <el-table-column label="建议调度数" width="120" align="center">
                    <template #default="scope">
                      <el-tag type="primary">{{ scope.row.suggestedCount }}</el-tag>
                    </template>
                  </el-table-column>
                  <el-table-column label="操作" width="120" fixed="right">
                    <template #default="scope">
                      <el-button type="primary" link @click="handleCreateTaskFromSuggestion(scope.row)">
                        生成任务
                      </el-button>
                    </template>
                  </el-table-column>
                </el-table>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="每日统计" name="stats">
              <div class="stats-section">
                <div class="stats-overview">
                  <div class="overview-card">
                    <div class="overview-icon">
                      <el-icon size="32"><Timer /></el-icon>
                    </div>
                    <div class="overview-info">
                      <h4>今日任务数</h4>
                      <p class="overview-value">{{ dailyStats.totalTasks }}</p>
                    </div>
                  </div>
                  <div class="overview-card">
                    <div class="overview-icon">
                      <el-icon size="32"><Check /></el-icon>
                    </div>
                    <div class="overview-info">
                      <h4>完成任务数</h4>
                      <p class="overview-value">{{ dailyStats.completedTasks }}</p>
                    </div>
                  </div>
                  <div class="overview-card">
                    <div class="overview-icon">
                      <el-icon size="32"><TrendCharts /></el-icon>
                    </div>
                    <div class="overview-info">
                      <h4>完成率</h4>
                      <p class="overview-value">{{ dailyStats.completionRate.toFixed(1) }}%</p>
                    </div>
                  </div>
                  <div class="overview-card">
                    <div class="overview-icon">
                      <el-icon size="32"><Bicycle /></el-icon>
                    </div>
                    <div class="overview-info">
                      <h4>调度车辆数</h4>
                      <p class="overview-value">{{ dailyStats.totalBikesDispatched }}</p>
                    </div>
                  </div>
                </div>
                
                <el-card shadow="hover" style="margin-top: 20px;">
                  <template #header>
                    <div class="card-header">
                      <span>近7天完成率趋势</span>
                    </div>
                  </template>
                  <div ref="trendChart" class="trend-chart"></div>
                </el-card>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="任务类型" prop="taskType">
          <el-radio-group v-model="form.taskType">
            <el-radio :value="1">车辆调度</el-radio>
            <el-radio :value="2">站点维护</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="源站点" prop="sourceStationId" v-if="form.taskType === 1">
          <el-select
            v-model="form.sourceStationId"
            placeholder="选择源站点"
            style="width: 100%"
          >
            <el-option
              v-for="station in stations"
              :key="station.stationId"
              :label="station.stationName"
              :value="station.stationId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="目标站点" prop="targetStationId" v-if="form.taskType === 1">
          <el-select
            v-model="form.targetStationId"
            placeholder="选择目标站点"
            style="width: 100%"
          >
            <el-option
              v-for="station in stations"
              :key="station.stationId"
              :label="station.stationName"
              :value="station.stationId"
              :disabled="station.stationId === form.sourceStationId"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="车辆数量" prop="bikeCount" v-if="form.taskType === 1">
          <el-input-number
            v-model="form.bikeCount"
            :min="1"
            :max="100"
            :step="1"
            placeholder="车辆数量"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-select
            v-model="form.priority"
            placeholder="选择优先级"
            style="width: 100%"
          >
            <el-option label="紧急" :value="1" />
            <el-option label="普通" :value="2" />
            <el-option label="低" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="任务描述" prop="description">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="任务描述"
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted, computed, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStationStatus, getTasks, generateSuggestions, createTask, assignTask, startTask, completeTask, cancelTask, getDailyStats } from '@/api/dispatch'

const activeTab = ref('station-status')
const stations = ref([])
const tasks = ref([])
const suggestions = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const dialogTitle = ref('创建调度任务')
const submitLoading = ref(false)
const formRef = ref(null)

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

const taskSearch = reactive({
  status: null,
  priority: null
})

const dailyStats = reactive({
  totalTasks: 0,
  completedTasks: 0,
  completionRate: 0,
  totalBikesDispatched: 0,
  weeklyTrend: []
})

const trendChart = ref(null)
let trendChartInstance = null

const form = reactive({
  taskType: 1,
  sourceStationId: null,
  sourceStationName: '',
  targetStationId: null,
  targetStationName: '',
  bikeCount: 5,
  priority: 2,
  description: ''
})

const rules = {
  taskType: [{ required: true, message: '请选择任务类型', trigger: 'change' }],
  sourceStationId: [{ required: true, message: '请选择源站点', trigger: 'change' }],
  targetStationId: [{ required: true, message: '请选择目标站点', trigger: 'change' }],
  bikeCount: [{ required: true, message: '请输入车辆数量', trigger: 'blur' }],
  priority: [{ required: true, message: '请选择优先级', trigger: 'change' }]
}

const undersupplyCount = computed(() => {
  return stations.value.filter(s => s.availableBikes < s.totalCapacity * 0.2).length
})

const oversupplyCount = computed(() => {
  return stations.value.filter(s => s.availableBikes > s.totalCapacity * 0.8).length
})

const loadStationStatus = async () => {
  loading.value = true
  try {
    const response = await getStationStatus()
    if (response.data.code === 200) {
      stations.value = response.data.data.stations
    }
  } catch (error) {
    console.error('加载站点状态失败:', error)
  } finally {
    loading.value = false
  }
}

const loadTasks = async () => {
  loading.value = true
  try {
    const response = await getTasks({
      page: pagination.current,
      size: pagination.size,
      status: taskSearch.status,
      priority: taskSearch.priority
    })
    if (response.data.code === 200) {
      const data = response.data.data
      tasks.value = data.records
      pagination.total = data.total
    }
  } catch (error) {
    console.error('加载任务失败:', error)
  } finally {
    loading.value = false
  }
}

const loadSuggestions = async () => {
  loading.value = true
  try {
    const response = await generateSuggestions()
    if (response.data.code === 200) {
      suggestions.value = response.data.data.suggestions
    }
  } catch (error) {
    console.error('生成建议失败:', error)
  } finally {
    loading.value = false
  }
}

const loadDailyStats = async () => {
  try {
    const response = await getDailyStats()
    if (response.data.code === 200) {
      Object.assign(dailyStats, response.data.data)
      nextTick(() => {
        updateTrendChart()
      })
    }
  } catch (error) {
    console.error('加载统计数据失败:', error)
  }
}

const initTrendChart = () => {
  if (!trendChart.value) return
  
  trendChartInstance = echarts.init(trendChart.value)
  updateTrendChart()
}

const updateTrendChart = () => {
  if (!trendChartInstance) return
  
  const trendData = dailyStats.weeklyTrend || []
  const dates = trendData.map(item => item.date)
  const completionRates = trendData.map(item => item.completionRate)
  const totalTasks = trendData.map(item => item.totalTasks)
  
  const option = {
    tooltip: {
      trigger: 'axis',
      axisPointer: {
        type: 'cross',
        crossStyle: {
          color: '#999'
        }
      }
    },
    legend: {
      data: ['完成率', '任务数']
    },
    xAxis: [
      {
        type: 'category',
        data: dates,
        axisPointer: {
          type: 'shadow'
        }
      }
    ],
    yAxis: [
      {
        type: 'value',
        name: '完成率(%)',
        min: 0,
        max: 100,
        interval: 20,
        axisLabel: {
          formatter: '{value}%'
        }
      },
      {
        type: 'value',
        name: '任务数',
        min: 0,
        axisLabel: {
          formatter: '{value}'
        }
      }
    ],
    series: [
      {
        name: '完成率',
        type: 'line',
        data: completionRates,
        itemStyle: {
          color: '#67c23a'
        },
        lineStyle: {
          width: 3
        },
        symbol: 'circle',
        symbolSize: 8,
        markLine: {
          silent: true,
          lineStyle: {
            color: '#999'
          },
          data: [
            {
              type: 'average',
              name: '平均值'
            }
          ]
        }
      },
      {
        name: '任务数',
        type: 'bar',
        yAxisIndex: 1,
        data: totalTasks,
        itemStyle: {
          color: '#409eff'
        }
      }
    ]
  }
  
  trendChartInstance.setOption(option)
}

const handleResize = () => {
  if (trendChartInstance) {
    trendChartInstance.resize()
  }
}

const handleGenerateSuggestions = () => {
  loadSuggestions()
  activeTab.value = 'suggestions'
}

const handleAddTask = () => {
  dialogTitle.value = '创建调度任务'
  Object.assign(form, {
    taskType: 1,
    sourceStationId: null,
    sourceStationName: '',
    targetStationId: null,
    targetStationName: '',
    bikeCount: 5,
    priority: 2,
    description: ''
  })
  dialogVisible.value = true
}

const handleCreateTaskFromStation = (station) => {
  dialogTitle.value = '创建调度任务'
  Object.assign(form, {
    taskType: 1,
    sourceStationId: station.stationId,
    sourceStationName: station.stationName,
    targetStationId: null,
    targetStationName: '',
    bikeCount: Math.min(station.availableBikes, 10),
    priority: 2,
    description: `从${station.stationName}调度车辆`
  })
  dialogVisible.value = true
}

const handleCreateTaskFromSuggestion = (suggestion) => {
  dialogTitle.value = '创建调度任务'
  Object.assign(form, {
    taskType: 1,
    sourceStationId: suggestion.sourceStationId,
    sourceStationName: suggestion.sourceStationName,
    targetStationId: suggestion.targetStationId,
    targetStationName: suggestion.targetStationName,
    bikeCount: suggestion.suggestedCount,
    priority: 2,
    description: `从${suggestion.sourceStationName}向${suggestion.targetStationName}调度${suggestion.suggestedCount}辆车辆`
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    const station = stations.value.find(s => s.stationId === form.sourceStationId)
    const targetStation = stations.value.find(s => s.stationId === form.targetStationId)
    
    const taskData = {
      taskType: form.taskType,
      sourceStationId: form.sourceStationId,
      sourceStationName: station?.stationName,
      targetStationId: form.targetStationId,
      targetStationName: targetStation?.stationName,
      bikeCount: form.bikeCount,
      priority: form.priority,
      description: form.description
    }
    
    const response = await createTask(taskData)
    if (response.data.code === 200) {
      ElMessage.success('任务创建成功')
      dialogVisible.value = false
      loadTasks()
    }
  } catch (error) {
    console.error('创建任务失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const handleAssignTask = async (task) => {
  const { value: assignedPerson } = await ElMessageBox.prompt('请输入指派人员', '分配任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '运维人员姓名'
  }).catch(() => ({ value: null }))
  
  if (assignedPerson) {
    try {
      const response = await assignTask(task.id, assignedPerson)
      if (response.data.code === 200) {
        ElMessage.success('分配成功')
        loadTasks()
      }
    } catch (error) {
      console.error('分配失败:', error)
    }
  }
}

const handleStartTask = async (task) => {
  const { value: operator } = await ElMessageBox.prompt('请输入操作人', '开始任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '操作人姓名'
  }).catch(() => ({ value: null }))
  
  if (operator) {
    try {
      const response = await startTask(task.id, operator)
      if (response.data.code === 200) {
        ElMessage.success('任务已开始')
        loadTasks()
      }
    } catch (error) {
      console.error('开始任务失败:', error)
    }
  }
}

const handleCompleteTask = async (task) => {
  const { value: formData } = await ElMessageBox.confirm(`确认要完成任务 ${task.taskCode} 吗？`, '完成任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).catch(() => ({ value: null }))
  
  if (formData) {
    try {
      const response = await completeTask(task.id, {
        operator: '运维人员',
        bikeCount: task.bikeCount,
        beforeSourceBikes: 0,
        afterSourceBikes: 0,
        beforeTargetBikes: 0,
        afterTargetBikes: 0,
        remarks: '任务完成'
      })
      if (response.data.code === 200) {
        ElMessage.success('任务已完成')
        loadTasks()
        loadStationStatus()
      }
    } catch (error) {
      console.error('完成任务失败:', error)
    }
  }
}

const handleCancelTask = async (task) => {
  const { value: remarks } = await ElMessageBox.prompt('请输入取消原因', '取消任务', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    inputPlaceholder: '取消原因'
  }).catch(() => ({ value: null }))
  
  if (remarks) {
    try {
      const response = await cancelTask(task.id, {
        operator: '运维人员',
        remarks
      })
      if (response.data.code === 200) {
        ElMessage.success('任务已取消')
        loadTasks()
      }
    } catch (error) {
      console.error('取消任务失败:', error)
    }
  }
}

const handleViewTask = (task) => {
  // 查看任务详情
  console.log('查看任务:', task)
}

const handleTabChange = (tab) => {
  activeTab.value = tab
  if (tab === 'tasks') {
    loadTasks()
  } else if (tab === 'suggestions') {
    loadSuggestions()
  } else if (tab === 'stats') {
    loadDailyStats()
    nextTick(() => {
      initTrendChart()
    })
  }
}

const resetTaskSearch = () => {
  taskSearch.status = null
  taskSearch.priority = null
  loadTasks()
}

const getBikeRateColor = (rate) => {
  if (rate < 0.2) return '#f56c6c'
  if (rate > 0.8) return '#e6a23c'
  return '#67c23a'
}

const getSpotTagType = (spots) => {
  if (spots <= 0) return 'danger'
  if (spots <= 5) return 'warning'
  return 'success'
}

const getTaskTypeTagType = (type) => {
  return type === 1 ? 'primary' : 'info'
}

const getTaskTypeName = (type) => {
  return type === 1 ? '车辆调度' : '站点维护'
}

const getPriorityTagType = (priority) => {
  switch (priority) {
    case 1:
      return 'danger'
    case 2:
      return 'warning'
    case 3:
      return 'info'
    default:
      return 'primary'
  }
}

const getPriorityName = (priority) => {
  switch (priority) {
    case 1:
      return '紧急'
    case 2:
      return '普通'
    case 3:
      return '低'
    default:
      return '未知'
  }
}

const getStatusTagType = (status) => {
  switch (status) {
    case 0:
      return 'warning'
    case 1:
      return 'info'
    case 2:
      return 'success'
    case 3:
      return 'danger'
    default:
      return 'primary'
  }
}

const getStatusName = (status) => {
  switch (status) {
    case 0:
      return '待处理'
    case 1:
      return '处理中'
    case 2:
      return '已完成'
    case 3:
      return '已取消'
    default:
      return '未知'
  }
}

onMounted(() => {
  loadStationStatus()
  loadDailyStats()
  
  if (activeTab.value === 'stats') {
    nextTick(() => {
      initTrendChart()
    })
  }
  
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', handleResize)
  if (trendChartInstance) {
    trendChartInstance.dispose()
    trendChartInstance = null
  }
})
</script>

<style scoped>
.dispatch-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.header-actions {
  display: flex;
  gap: 10px;
}

.station-status-section,
.task-section,
.suggestions-section,
.stats-section {
  min-height: 400px;
}

.status-overview,
.task-search,
.suggestions-overview,
.stats-overview {
  margin-bottom: 20px;
}

.overview-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 20px;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
}

.overview-card:hover {
  transform: translateY(-2px);
}

.overview-icon {
  margin-right: 15px;
  opacity: 0.9;
}

.overview-info h4 {
  margin: 0 0 5px 0;
  font-size: 14px;
  font-weight: 500;
  opacity: 0.9;
}

.overview-value {
  margin: 0;
  font-size: 24px;
  font-weight: bold;
}

.status-overview,
.stats-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(250px, 1fr));
  gap: 15px;
}

.task-search {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  align-items: flex-end;
}

.station-status {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.station-status span {
  margin-bottom: 5px;
  font-size: 14px;
  font-weight: 500;
}

.trend-chart {
  width: 100%;
  height: 400px;
}
</style>
