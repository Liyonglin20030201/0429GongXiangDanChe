<template>
  <div class="points-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>我的积分</span>
            </div>
          </template>
          
          <div class="points-overview">
            <div class="points-card">
              <div class="points-icon">
                <el-icon size="48"><Star /></el-icon>
              </div>
              <div class="points-info">
                <h3>总积分</h3>
                <p class="points-value">{{ pointsInfo.totalPoints || 0 }}</p>
              </div>
            </div>
            <div class="points-card">
              <div class="points-icon">
                <el-icon size="48"><StarFilled /></el-icon>
              </div>
              <div class="points-info">
                <h3>可用积分</h3>
                <p class="points-value">{{ pointsInfo.availablePoints || 0 }}</p>
              </div>
            </div>
            <div class="points-card">
              <div class="points-icon">
                <el-icon size="48"><Gift /></el-icon>
              </div>
              <div class="points-info">
                <h3>优惠券</h3>
                <p class="points-value">{{ couponCount }}</p>
              </div>
            </div>
          </div>
          
          <el-divider>积分流水</el-divider>
          
          <el-table :data="pointRecords" style="width: 100%" v-loading="loading">
            <el-table-column prop="createdTime" label="时间" width="200">
              <template #default="scope">
                {{ formatTime(scope.row.createdTime) }}
              </template>
            </el-table-column>
            <el-table-column label="类型" width="120">
              <template #default="scope">
                <el-tag :type="getTypeTagType(scope.row.changeType)">
                  {{ getTypeName(scope.row.changeType) }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column label="积分" width="100" align="center">
              <template #default="scope">
                <span :class="{ 'text-success': scope.row.points > 0, 'text-danger': scope.row.points < 0 }">
                  {{ scope.row.points > 0 ? '+' : '' }}{{ scope.row.points }}
                </span>
              </template>
            </el-table-column>
            <el-table-column label="余额" width="100" align="center">
              <template #default="scope">
                <span class="points-balance">{{ scope.row.balance }}</span>
              </template>
            </el-table-column>
            <el-table-column prop="description" label="描述" />
          </el-table>
          
          <el-pagination
            v-model:current-page="pagination.current"
            v-model:page-size="pagination.size"
            :page-sizes="[10, 20, 50, 100]"
            :total="pagination.total"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="loadPointRecords"
            @current-change="loadPointRecords"
            style="margin-top: 20px; justify-content: flex-end;"
          />
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { getPointsInfo, getPointRecords, getUserCoupons } from '@/api/points'

const pointsInfo = ref({})
const pointRecords = ref([])
const couponCount = ref(0)
const loading = ref(false)

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

const loadPointsInfo = async () => {
  try {
    const response = await getPointsInfo()
    if (response.data.code === 200) {
      pointsInfo.value = response.data.data
    }
  } catch (error) {
    console.error('加载积分信息失败:', error)
  }
}

const loadPointRecords = async () => {
  loading.value = true
  try {
    const response = await getPointRecords({
      page: pagination.current,
      size: pagination.size
    })
    if (response.data.code === 200) {
      const data = response.data.data
      pointRecords.value = data.records
      pagination.total = data.total
    }
  } catch (error) {
    console.error('加载积分流水失败:', error)
  } finally {
    loading.value = false
  }
}

const loadUserCoupons = async () => {
  try {
    const response = await getUserCoupons({ status: 1 })
    if (response.data.code === 200) {
      couponCount.value = response.data.data.coupons.length
    }
  } catch (error) {
    console.error('加载优惠券失败:', error)
  }
}

const formatTime = (time) => {
  if (!time) return ''
  const date = new Date(time)
  return date.toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit'
  })
}

const getTypeTagType = (type) => {
  switch (type) {
    case 1:
      return 'success'
    case 2:
      return 'danger'
    case 3:
      return 'info'
    default:
      return 'primary'
  }
}

const getTypeName = (type) => {
  switch (type) {
    case 1:
      return '骑行获得'
    case 2:
      return '兑换消耗'
    case 3:
      return '活动奖励'
    default:
      return '其他'
  }
}

onMounted(() => {
  loadPointsInfo()
  loadPointRecords()
  loadUserCoupons()
})
</script>

<style scoped>
.points-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.points-overview {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  margin-bottom: 30px;
}

.points-card {
  display: flex;
  align-items: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  padding: 30px;
  border-radius: 12px;
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s, box-shadow 0.3s;
}

.points-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.15);
}

.points-icon {
  margin-right: 20px;
  opacity: 0.9;
}

.points-info h3 {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: 500;
  opacity: 0.9;
}

.points-value {
  margin: 0;
  font-size: 28px;
  font-weight: bold;
}

.points-balance {
  font-weight: 500;
  color: #409eff;
}

.text-success {
  color: #67c23a;
  font-weight: 500;
}

.text-danger {
  color: #f56c6c;
  font-weight: 500;
}
</style>
