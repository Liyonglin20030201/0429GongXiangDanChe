<template>
  <div class="orders-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>订单列表</span>
          <el-select
            v-model="searchForm.status"
            placeholder="订单状态"
            clearable
            style="width: 120px;"
          >
            <el-option label="进行中" :value="0" />
            <el-option label="已完成" :value="1" />
            <el-option label="已取消" :value="2" />
            <el-option label="异常" :value="3" />
          </el-select>
          <el-button type="primary" @click="loadOrders">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
        </div>
      </template>
      
      <el-table :data="orderList" style="width: 100%" v-loading="loading">
        <el-table-column prop="orderNo" label="订单编号" width="200" />
        <el-table-column prop="bikeCode" label="车辆编号" width="120" />
        <el-table-column prop="startStationName" label="借车站点" show-overflow-tooltip />
        <el-table-column prop="endStationName" label="还车站点" show-overflow-tooltip />
        <el-table-column label="借车时间" width="170">
          <template #default="scope">
            {{ formatTime(scope.row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column label="还车时间" width="170">
          <template #default="scope">
            {{ formatTime(scope.row.endTime) || '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="durationMinutes" label="时长(分钟)" width="100" align="center">
          <template #default="scope">
            {{ scope.row.durationMinutes || '-' }}
          </template>
        </el-table-column>
        <el-table-column label="金额" width="100" align="center">
          <template #default="scope">
            <span :style="{ color: scope.row.actualAmount > 0 ? '#f56c6c' : '#67c23a' }">
              ¥{{ scope.row.actualAmount?.toFixed(2) || '0.00' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="支付状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.payStatus, true)">
              {{ getStatusName(scope.row.payStatus, true) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="订单状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status, false)">
              {{ getStatusName(scope.row.status, false) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="viewDetail(scope.row)">
              详情
            </el-button>
            <el-button
              v-if="scope.row.payStatus === 0 && scope.row.status === 1"
              type="warning"
              link
              @click="handlePay(scope.row)"
            >
              支付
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
        @size-change="loadOrders"
        @current-change="loadOrders"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
    
    <el-dialog v-model="detailVisible" title="订单详情" width="600px">
      <el-descriptions :column="1" border v-if="currentOrder">
        <el-descriptions-item label="订单编号">
          {{ currentOrder.orderNo }}
        </el-descriptions-item>
        <el-descriptions-item label="车辆编号">
          {{ currentOrder.bikeCode }}
        </el-descriptions-item>
        <el-descriptions-item label="借车站点">
          {{ currentOrder.startStationName }}
        </el-descriptions-item>
        <el-descriptions-item label="还车站点">
          {{ currentOrder.endStationName || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="借车时间">
          {{ formatTime(currentOrder.startTime) }}
        </el-descriptions-item>
        <el-descriptions-item label="还车时间">
          {{ formatTime(currentOrder.endTime) || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="骑行时长">
          {{ currentOrder.durationMinutes ? currentOrder.durationMinutes + '分钟' : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="骑行距离">
          {{ currentOrder.distanceKm ? currentOrder.distanceKm + '公里' : '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="订单金额">
          <span style="color: #f56c6c; font-size: 18px; font-weight: bold;">
            ¥{{ currentOrder.totalAmount?.toFixed(2) || '0.00' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="优惠金额">
          ¥{{ currentOrder.discountAmount?.toFixed(2) || '0.00' }}
        </el-descriptions-item>
        <el-descriptions-item label="实付金额">
          <span style="color: #f56c6c; font-size: 18px; font-weight: bold;">
            ¥{{ currentOrder.actualAmount?.toFixed(2) || '0.00' }}
          </span>
        </el-descriptions-item>
        <el-descriptions-item label="支付状态">
          <el-tag :type="getStatusType(currentOrder.payStatus, true)">
            {{ getStatusName(currentOrder.payStatus, true) }}
          </el-tag>
        </el-descriptions-item>
        <el-descriptions-item label="支付时间">
          {{ formatTime(currentOrder.payTime) || '-' }}
        </el-descriptions-item>
        <el-descriptions-item label="订单状态">
          <el-tag :type="getStatusType(currentOrder.status, false)">
            {{ getStatusName(currentOrder.status, false) }}
          </el-tag>
        </el-descriptions-item>
      </el-descriptions>
      
      <template #footer v-if="currentOrder?.payStatus === 0 && currentOrder?.status === 1">
        <el-button @click="detailVisible = false">取消</el-button>
        <el-button type="primary" @click="handlePay(currentOrder)">
          去支付
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getMyOrders, payOrder } from '@/api/orders'

const loading = ref(false)
const detailVisible = ref(false)
const currentOrder = ref(null)

const searchForm = reactive({
  status: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const orderList = ref([])

const formatTime = (time) => {
  if (!time) return ''
  return new Date(time).toLocaleString('zh-CN')
}

const getStatusType = (status, isPay) => {
  if (isPay) {
    switch (status) {
      case 0: return 'warning'
      case 1: return 'success'
      case 2: return 'info'
      default: return 'info'
    }
  } else {
    switch (status) {
      case 0: return 'primary'
      case 1: return 'success'
      case 2: return 'info'
      case 3: return 'danger'
      default: return 'info'
    }
  }
}

const getStatusName = (status, isPay) => {
  if (isPay) {
    switch (status) {
      case 0: return '未支付'
      case 1: return '已支付'
      case 2: return '退款'
      default: return '未知'
    }
  } else {
    switch (status) {
      case 0: return '进行中'
      case 1: return '已完成'
      case 2: return '已取消'
      case 3: return '异常'
      default: return '未知'
    }
  }
}

const loadOrders = async () => {
  loading.value = true
  try {
    const response = await getMyOrders({
      page: pagination.current,
      size: pagination.size,
      status: searchForm.status
    })
    if (response.data.code === 200) {
      const data = response.data.data
      orderList.value = data.records
      pagination.total = data.total
    }
  } catch (error) {
    console.error('加载订单失败:', error)
  } finally {
    loading.value = false
  }
}

const viewDetail = (row) => {
  currentOrder.value = row
  detailVisible.value = true
}

const handlePay = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确认支付订单金额 ¥${row.actualAmount?.toFixed(2) || '0.00'}？`,
      '确认支付',
      {
        confirmButtonText: '确认支付',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
  } catch {
    return
  }
  
  try {
    const response = await payOrder(row.id)
    if (response.data.code === 200) {
      ElMessage.success('支付成功')
      detailVisible.value = false
      loadOrders()
    }
  } catch (error) {
    console.error('支付失败:', error)
  }
}

onMounted(() => {
  loadOrders()
})
</script>

<style scoped>
.orders-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 10px;
}

.card-header span {
  margin-right: auto;
}
</style>
