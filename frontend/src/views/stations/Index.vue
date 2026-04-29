<template>
  <div class="stations-container">
    <el-card shadow="hover">
      <template #header>
        <div class="card-header">
          <span>站点列表</span>
          <el-button type="primary" @click="handleAdd">
            <el-icon><Plus /></el-icon>
            新增站点
          </el-button>
        </div>
      </template>
      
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
      
      <el-table :data="stationList" style="width: 100%" v-loading="loading">
        <el-table-column prop="stationCode" label="站点编号" width="120" />
        <el-table-column prop="stationName" label="站点名称" />
        <el-table-column prop="locationDetail" label="详细位置" show-overflow-tooltip />
        <el-table-column prop="longitude" label="经度" width="120" />
        <el-table-column prop="latitude" label="纬度" width="120" />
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
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button type="primary" link @click="handleEdit(scope.row)">
              编辑
            </el-button>
            <el-button
              :type="scope.row.status === 1 ? 'warning' : 'success'"
              link
              @click="handleToggleStatus(scope.row)"
            >
              {{ scope.row.status === 1 ? '关闭' : '开放' }}
            </el-button>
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
        @size-change="loadStations"
        @current-change="loadStations"
        style="margin-top: 20px; justify-content: flex-end;"
      />
    </el-card>
    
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
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getStations, createStation, updateStation, updateStationStatus, deleteStation } from '@/api/stations'

const loading = ref(false)
const dialogVisible = ref(false)
const submitLoading = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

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
  longitude: 0,
  latitude: 0,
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
    }
  } catch (error) {
    console.error('加载站点失败:', error)
  } finally {
    loading.value = false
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
    longitude: 0,
    latitude: 0,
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

onMounted(() => {
  loadStations()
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

.search-form {
  margin-bottom: 20px;
}
</style>
