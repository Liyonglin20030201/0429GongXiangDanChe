<template>
  <div class="bikes-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>车辆列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增车辆
          </el-button>
        </div>
      </template>
      
      <el-form :inline="true" :model="searchForm" class="search-form">
        <el-form-item label="车辆编号">
          <el-input
            v-model="searchForm.bikeCode"
            placeholder="车辆编号"
            clearable
            @keyup.enter="loadBikes"
          />
        </el-form-item>
        <el-form-item label="车辆状态">
          <el-select
            v-model="searchForm.status"
            placeholder="车辆状态"
            clearable
          >
            <el-option label="可用" :value="0" />
            <el-option label="借出" :value="1" />
            <el-option label="维护中" :value="2" />
            <el-option label="故障" :value="3" />
          </el-select>
        </el-form-item>
        <el-form-item label="当前站点">
          <el-select
            v-model="searchForm.stationId"
            placeholder="选择站点"
            clearable
            filterable
            style="width: 200px;"
          >
            <el-option
              v-for="station in stationList"
              :key="station.id"
              :label="station.stationName"
              :value="station.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="loadBikes">
            <el-icon><Search /></el-icon>
            搜索
          </el-button>
          <el-button @click="resetSearch">
            <el-icon><Refresh /></el-icon>
            重置
          </el-button>
        </el-form-item>
      </el-form>
      
      <el-table :data="bikeList" style="width: 100%" v-loading="loading">
        <el-table-column prop="bikeCode" label="车辆编号" width="120" />
        <el-table-column prop="bikeType" label="车辆类型" width="120" />
        <el-table-column prop="brand" label="品牌" width="100" />
        <el-table-column prop="model" label="型号" width="100" />
        <el-table-column prop="currentStationName" label="当前站点" />
        <el-table-column prop="totalRides" label="骑行次数" width="100" align="center" />
        <el-table-column label="总里程" width="120" align="center">
          <template #default="scope">
            {{ scope.row.totalDistance?.toFixed(2) || 0 }} km
          </template>
        </el-table-column>
        <el-table-column label="状态" width="100" align="center">
          <template #default="scope">
            <el-tag :type="getStatusType(scope.row.status)">
              {{ getStatusName(scope.row.status) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-dropdown @command="(command) => handleStatusChange(scope.row, command)">
              <el-button type="warning" link>
                更改状态
                <el-icon class="el-icon--right"><ArrowDown /></el-icon>
              </el-button>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="0">可用</el-dropdown-item>
                  <el-dropdown-item command="2">维护中</el-dropdown-item>
                  <el-dropdown-item command="3">故障</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
            <el-button type="danger" link @click="handleDelete(scope.row)">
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
        @size-change="loadBikes"
        @current-change="loadBikes"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑车辆' : '新增车辆'"
      width="600px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="车辆编号" prop="bikeCode">
          <el-input v-model="form.bikeCode" placeholder="请输入车辆编号" :disabled="isEdit" />
        </el-form-item>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="车辆类型">
              <el-input v-model="form.bikeType" placeholder="车辆类型" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="品牌">
              <el-input v-model="form.brand" placeholder="品牌" />
            </el-form-item>
          </el-col>
        </el-row>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-form-item label="型号">
              <el-input v-model="form.model" placeholder="型号" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="状态" prop="status">
              <el-select v-model="form.status" placeholder="选择状态" style="width: 100%;">
                <el-option label="可用" :value="0" />
                <el-option label="借出" :value="1" />
                <el-option label="维护中" :value="2" />
                <el-option label="故障" :value="3" />
              </el-select>
            </el-form-item>
          </el-col>
        </el-row>
        <el-form-item label="当前站点">
          <el-select
            v-model="form.currentStationId"
            placeholder="选择站点"
            clearable
            filterable
            style="width: 100%;"
          >
            <el-option
              v-for="station in stationList"
              :key="station.id"
              :label="station.stationName"
              :value="station.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="购买日期">
          <el-date-picker
            v-model="form.purchaseDate"
            type="date"
            placeholder="选择购买日期"
            value-format="YYYY-MM-DD"
            style="width: 100%;"
          />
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getBikes, createBike, updateBike, updateBikeStatus, deleteBike } from '@/api/bikes'
import { getAllStations } from '@/api/stations'

const loading = ref(false)
const dialogVisible = ref(false)
const submitLoading = ref(false)
const isEdit = ref(false)
const formRef = ref(null)
const stationList = ref([])

const searchForm = reactive({
  bikeCode: '',
  status: null,
  stationId: null
})

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const bikeList = ref([])

const form = reactive({
  id: null,
  bikeCode: '',
  bikeType: '',
  brand: '',
  model: '',
  status: 0,
  currentStationId: null,
  purchaseDate: '',
  remark: ''
})

const rules = {
  bikeCode: [{ required: true, message: '请输入车辆编号', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const getStatusType = (status) => {
  switch (status) {
    case 0: return 'success'
    case 1: return 'primary'
    case 2: return 'warning'
    case 3: return 'danger'
    default: return 'info'
  }
}

const getStatusName = (status) => {
  switch (status) {
    case 0: return '可用'
    case 1: return '借出'
    case 2: return '维护中'
    case 3: return '故障'
    default: return '未知'
  }
}

const loadStations = async () => {
  try {
    const response = await getAllStations()
    if (response.data.code === 200) {
      stationList.value = response.data.data
    }
  } catch (error) {
    console.error('加载站点失败:', error)
  }
}

const loadBikes = async () => {
  loading.value = true
  try {
    const response = await getBikes({
      page: pagination.current,
      size: pagination.size,
      bikeCode: searchForm.bikeCode,
      status: searchForm.status,
      stationId: searchForm.stationId
    })
    if (response.data.code === 200) {
      const data = response.data.data
      bikeList.value = data.records
      pagination.total = data.total
    }
  } catch (error) {
    console.error('加载车辆失败:', error)
  } finally {
    loading.value = false
  }
}

const resetSearch = () => {
  searchForm.bikeCode = ''
  searchForm.status = null
  searchForm.stationId = null
  pagination.current = 1
  loadBikes()
}

const handleAdd = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    bikeCode: '',
    bikeType: '普通单车',
    brand: '',
    model: '',
    status: 0,
    currentStationId: null,
    purchaseDate: '',
    remark: ''
  })
  dialogVisible.value = true
}

const handleEdit = (row) => {
  isEdit.value = true
  Object.assign(form, row)
  dialogVisible.value = true
}

const handleStatusChange = async (row, newStatus) => {
  const statusName = getStatusName(Number(newStatus))
  
  try {
    await ElMessageBox.confirm(`确认要将车辆状态更改为"${statusName}"吗？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  try {
    const response = await updateBikeStatus(row.id, { status: Number(newStatus) })
    if (response.data.code === 200) {
      ElMessage.success('状态更新成功')
      loadBikes()
    }
  } catch (error) {
    console.error('操作失败:', error)
  }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确认要删除该车辆吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  try {
    const response = await deleteBike(row.id)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      loadBikes()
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
      response = await updateBike(form.id, form)
    } else {
      response = await createBike(form)
    }
    
    if (response.data.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadBikes()
    }
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadStations()
  loadBikes()
})
</script>

<style scoped>
.bikes-container {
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
