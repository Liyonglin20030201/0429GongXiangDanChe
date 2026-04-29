<template>
  <div class="abnormal-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>异常记录列表</span>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="异常类型">
          <el-select
            v-model="searchForm.abnormalType"
            placeholder="异常类型"
            clearable
          >
            <el-option label="车辆故障" :value="1" />
            <el-option label="还车异常" :value="2" />
            <el-option label="其他异常" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="处理状态">
          <el-select
            v-model="searchForm.status"
            placeholder="处理状态"
            clearable
          >
            <el-option label="待处理" :value="0" />
            <el-option label="处理中" :value="1" />
            <el-option label="已解决" :value="2" />
            <el-option label="已驳回" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadRecords">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="recordList" style="width: 100%" v-loading="loading">
        <el-table-column prop="id" label="记录ID" width="100" />
        <el-table-column prop="userRealName" label="上报人" width="100" />
        <el-table-column prop="bikeCode" label="车辆编号" width="120" />
        <el-table-column label="异常类型" width="120" align="center">
          <template #default="scope">
            <el-tag :type="getAbnormalTypeTag(scope.row.abnormalType)">
              {{ getAbnormalTypeName(scope.row.abnormalType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="异常描述" show-overflow-tooltip />
        <el-table-column label="处理状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="handlerName" label="处理人" width="100" />
        <el-table-column label="上报时间" width="170">
          <template #default="scope">
            {{ formatTime(scope.row.createdTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="viewDetail(scope.row)">
              详情
            </el-button>
            <el-button
              v-if="scope.row.status === 0 || scope.row.status === 1"
              type="warning"
              link
              @click="handleProcess(scope.row)"
            >
              处理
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
        @size-change="loadRecords"
        @current-change="loadRecords"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
    
    <el-dialog v-model="detailVisible" title="异常详情" width="600px">
      <el-descriptions :column="1" border v-if="currentRecord">
        <el-descriptions-item label="记录ID">
          {{ currentRecord.id }}
        </el-descriptions-item>
        <el-descriptions-item label="上报人">
          {{ currentRecord.userRealName || '未知' }}
        </el-descriptions-item>
        <el-descriptions-item label="车辆编号">
          {{ currentRecord.bikeCode || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="异常类型">
          <el-tag :type="getAbnormalTypeTag(currentRecord.abnormalType)">
            {{ getAbnormalTypeName(currentRecord.abnormalType) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="异常描述">
          {{ currentRecord.description }}
        </el-descriptions-item>
        <el-descriptions-item label="处理状态">
          <el-tag :type="getStatusType(currentRecord.status)">
            {{ getStatusName(currentRecord.status) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="处理结果">
          {{ currentRecord.handleResult || '暂无' }}
        </el-descriptions-item>
        <el-descriptions-item label="上报时间">
          {{ formatTime(currentRecord.createdTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="处理时间">
          {{ formatTime(currentRecord.handleTime) || '暂无' }}
        </el-descriptions-item>
      </el-descriptions>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import request from '@/utils/request'

const loading = ref(false)
const detailVisible = ref(false)
const currentRecord = ref(null)

const searchForm = reactive({
  abnormalType: null,
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const recordList = ref([])

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const getAbnormalTypeTag = (type) => {
  switch (type) {
    case 1: return 'danger'
    case 2: return 'warning'
    case 3: return 'info'
    default: return 'info'
  }
}

const getAbnormalTypeName = (type) => {
  switch (type) {
    case 1: return '车辆故障'
    case 2: return '还车异常'
    case 3: return '其他异常'
    default: return '未知'
  }
}

const getStatusType = (status) => {
  switch (status) {
    case 0: return 'warning'
    case 1: return 'primary'
    case 2: return 'success'
    case 3: return 'danger'
    default: return 'info'
  }
}

const getStatusName = (status) => {
  switch (status) {
    case 0: return '待处理'
    case 1: return '处理中'
    case 2: return '已解决'
    case 3: return '已驳回'
    default: return '未知'
  }
}

const loadRecords = async () => {
  loading.value = true
  try {
    const response = await request.get('/bikes', {
      params: {
        page: pagination.current,
        size: pagination.size,
        ...searchForm
      }
    })
    if (response.data.code === 200) {
      const data = response.data.data
      recordList.value = data.records
      pagination.total = data.total
    }
  } catch (error) {
    console.error('加载记录失败:', error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.abnormalType = null
  searchForm.status = null
  pagination.current = 1
  loadRecords()
}

const viewDetail = (row) => {
  currentRecord.value = row
  detailVisible.value = true
}

const handleProcess = (row) => {
  console.log('处理记录:', row)
}

onMounted(() => {
  loadRecords()
})
</script>

<style scoped>
.abnormal-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.search-form {
  margin-bottom: 20px;
}
</style>
