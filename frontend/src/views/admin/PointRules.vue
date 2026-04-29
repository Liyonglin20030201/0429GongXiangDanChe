<template>
  <div class="point-rules-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>积分规则管理</span>
              <el-button type="primary" @click="handleAddRule">
                <el-icon><Plus /></el-icon>
                新增规则
              </el-button>
            </div>
          </template>
          
          <el-alert
            v-if="currentRule"
            :title="`当前启用规则: ${currentRule.ruleName}`"
            type="success"
            show-icon
            :closable="false"
            style="margin-bottom: 20px"
          />
          
          <el-table :data="rules" style="width: 100%" v-loading="loading">
            <el-table-column prop="ruleName" label="规则名称" />
            <el-table-column label="每笔骑行获得积分" width="180" align="center">
              <template #default="scope">
                <el-tag type="primary">{{ scope.row.ridePoints }} 积分</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="兑换优惠券所需积分" width="200" align="center">
              <template #default="scope">
                <el-tag type="warning">{{ scope.row.couponExchangePoints }} 积分</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="积分抵扣比例" width="180" align="center">
              <template #default="scope">
                <el-tag type="info">1积分 = ¥{{ scope.row.pointsToAmount }}</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="最大抵扣比例" width="150" align="center">
              <template #default="scope">
                <el-tag type="success">{{ scope.row.maxDeductionPercent }}%</el-tag>
              </template>
            </el-table-column>
            <el-table-column label="状态" width="120" align="center">
              <template #default="scope">
                <el-tag :type="scope.row.status === 1 ? 'success' : 'info'">
                  {{ scope.row.status === 1 ? '启用' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="updatedTime" label="更新时间" width="200" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="scope">
                <el-button 
                  v-if="scope.row.status === 0" 
                  type="success" 
                  link 
                  @click="handleEnableRule(scope.row)"
                >
                  启用
                </el-button>
                <el-button type="primary" link @click="handleEditRule(scope.row)">
                  编辑
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑积分规则' : '新增积分规则'"
      width="500px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="150px"
      >
        <el-form-item label="规则名称" prop="ruleName">
          <el-input v-model="form.ruleName" placeholder="请输入规则名称" />
        </el-form-item>
        <el-form-item label="每笔骑行获得积分" prop="ridePoints">
          <el-input-number
            v-model="form.ridePoints"
            :min="1"
            :max="100"
            :step="1"
            placeholder="每笔骑行获得积分"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="兑换优惠券所需积分" prop="couponExchangePoints">
          <el-input-number
            v-model="form.couponExchangePoints"
            :min="10"
            :max="1000"
            :step="10"
            placeholder="兑换优惠券所需积分"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="积分抵扣比例（1积分=多少元）" prop="pointsToAmount">
          <el-input-number
            v-model="form.pointsToAmount"
            :min="0.01"
            :max="1"
            :step="0.01"
            placeholder="积分抵扣比例"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="单次最大抵扣百分比" prop="maxDeductionPercent">
          <el-input-number
            v-model="form.maxDeductionPercent"
            :min="1"
            :max="100"
            :step="5"
            placeholder="单次最大抵扣百分比"
            style="width: 100%"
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
import { getPointRules, getCurrentRule, updateRule, enableRule } from '@/api/pointRules'

const rules = ref([])
const currentRule = ref(null)
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  ruleName: '',
  ridePoints: 5,
  couponExchangePoints: 100,
  pointsToAmount: 0.1,
  maxDeductionPercent: 30,
  status: 1
})

const formRules = {
  ruleName: [{ required: true, message: '请输入规则名称', trigger: 'blur' }],
  ridePoints: [{ required: true, message: '请输入每笔骑行获得积分', trigger: 'blur' }],
  couponExchangePoints: [{ required: true, message: '请输入兑换优惠券所需积分', trigger: 'blur' }],
  pointsToAmount: [{ required: true, message: '请输入积分抵扣比例', trigger: 'blur' }],
  maxDeductionPercent: [{ required: true, message: '请输入单次最大抵扣百分比', trigger: 'blur' }]
}

const loadPointRules = async () => {
  loading.value = true
  try {
    const response = await getPointRules()
    if (response.data.code === 200) {
      rules.value = response.data.data.records
    }
  } catch (error) {
    console.error('加载积分规则失败:', error)
  } finally {
    loading.value = false
  }
}

const loadCurrentRule = async () => {
  try {
    const response = await getCurrentRule()
    if (response.data.code === 200) {
      currentRule.value = response.data.data
    }
  } catch (error) {
    console.error('加载当前规则失败:', error)
  }
}

const handleAddRule = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    ruleName: '',
    ridePoints: 5,
    couponExchangePoints: 100,
    pointsToAmount: 0.1,
    maxDeductionPercent: 30,
    status: 1
  })
  dialogVisible.value = true
}

const handleEditRule = (rule) => {
  isEdit.value = true
  Object.assign(form, rule)
  dialogVisible.value = true
}

const handleEnableRule = async (rule) => {
  try {
    await ElMessageBox.confirm(`确认要启用规则「${rule.ruleName}」吗？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  try {
    const response = await enableRule(rule.id)
    if (response.data.code === 200) {
      ElMessage.success('启用成功')
      loadPointRules()
      loadCurrentRule()
    }
  } catch (error) {
    console.error('启用失败:', error)
  }
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    const response = await updateRule(form)
    if (response.data.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadPointRules()
      loadCurrentRule()
    }
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

onMounted(() => {
  loadPointRules()
  loadCurrentRule()
})
</script>

<style scoped>
.point-rules-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}
</style>
