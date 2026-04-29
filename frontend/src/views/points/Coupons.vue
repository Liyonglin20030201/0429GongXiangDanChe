<template>
  <div class="coupons-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>优惠券管理</span>
              <el-button type="primary" @click="handleAddCoupon">
                <el-icon><Plus /></el-icon>
                新增优惠券
              </el-button>
            </div>
          </template>
          
          <el-tabs v-model="activeTab">
            <el-tab-pane label="可兑换优惠券" name="exchange">
              <div class="coupon-grid">
                <div
                  v-for="coupon in availableCoupons"
                  :key="coupon.id"
                  class="coupon-card"
                >
                  <div class="coupon-header">
                    <div class="coupon-value">
                      <span class="value-symbol">¥</span>
                      <span class="value-number">{{ coupon.value }}</span>
                    </div>
                    <div class="coupon-info">
                      <h3>{{ coupon.couponName }}</h3>
                      <p v-if="coupon.minAmount">满{{ coupon.minAmount }}元可用</p>
                      <p class="coupon-valid">有效期：{{ formatDate(coupon.validFrom) }} - {{ formatDate(coupon.validTo) }}</p>
                      <p class="coupon-points">兑换所需：100积分</p>
                    </div>
                  </div>
                  <div class="coupon-footer">
                    <span v-if="coupon.stock <= 0" class="coupon-stock">已抢完</span>
                    <el-button 
                      v-else 
                      type="primary" 
                      size="small" 
                      @click="handleExchange(coupon)"
                      :disabled="pointsInfo.availablePoints < 100"
                    >
                      立即兑换
                    </el-button>
                  </div>
                </div>
              </div>
            </el-tab-pane>
            
            <el-tab-pane label="我的优惠券" name="my">
              <el-radio-group v-model="couponStatus" size="small" @change="loadUserCoupons">
                <el-radio-button label="1">未使用</el-radio-button>
                <el-radio-button label="2">已使用</el-radio-button>
                <el-radio-button label="3">已过期</el-radio-button>
              </el-radio-group>
              
              <div class="coupon-grid" style="margin-top: 20px;">
                <div
                  v-for="coupon in userCoupons"
                  :key="coupon.id"
                  class="coupon-card"
                  :class="getCouponClass(coupon.status)"
                >
                  <div class="coupon-header">
                    <div class="coupon-value">
                      <span class="value-symbol">¥</span>
                      <span class="value-number">{{ coupon.value }}</span>
                    </div>
                    <div class="coupon-info">
                      <h3>{{ coupon.couponName }}</h3>
                      <p v-if="coupon.minAmount">满{{ coupon.minAmount }}元可用</p>
                      <p class="coupon-valid">有效期：{{ formatDate(coupon.validFrom) }} - {{ formatDate(coupon.validTo) }}</p>
                      <p v-if="coupon.usedOrderNo" class="coupon-used">使用订单：{{ coupon.usedOrderNo }}</p>
                    </div>
                  </div>
                  <div class="coupon-footer">
                    <el-tag :type="getStatusTagType(coupon.status)">
                      {{ getStatusName(coupon.status) }}
                    </el-tag>
                  </div>
                </div>
              </div>
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog
      v-model="dialogVisible"
      :title="isEdit ? '编辑优惠券' : '新增优惠券'"
      width="500px"
    >
      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-width="100px"
      >
        <el-form-item label="优惠券名称" prop="couponName">
          <el-input v-model="form.couponName" placeholder="请输入优惠券名称" />
        </el-form-item>
        <el-form-item label="优惠券类型" prop="couponType">
          <el-radio-group v-model="form.couponType">
            <el-radio :value="1">固定金额</el-radio>
            <el-radio :value="2">折扣</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="优惠券价值" prop="value">
          <el-input-number
            v-model="form.value"
            :min="0.1"
            :max="100"
            :step="0.1"
            placeholder="优惠券价值"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="最低消费" prop="minAmount">
          <el-input-number
            v-model="form.minAmount"
            :min="0"
            :max="1000"
            :step="1"
            placeholder="最低消费金额"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="有效期开始" prop="validFrom">
          <el-date-picker
            v-model="form.validFrom"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="有效期结束" prop="validTo">
          <el-date-picker
            v-model="form.validTo"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="库存" prop="stock">
          <el-input-number
            v-model="form.stock"
            :min="1"
            :max="10000"
            :step="10"
            placeholder="库存数量"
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
import { ref, reactive, onMounted, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCoupons, getUserCoupons, exchangeCoupon, createCoupon, updateCoupon } from '@/api/points'
import { getPointsInfo } from '@/api/points'

const activeTab = ref('exchange')
const couponStatus = ref('1')
const availableCoupons = ref([])
const userCoupons = ref([])
const pointsInfo = ref({ availablePoints: 0 })
const dialogVisible = ref(false)
const isEdit = ref(false)
const submitLoading = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null,
  couponCode: '',
  couponName: '',
  couponType: 1,
  value: 5,
  minAmount: 0,
  validFrom: new Date(),
  validTo: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000),
  stock: 100
})

const rules = {
  couponName: [{ required: true, message: '请输入优惠券名称', trigger: 'blur' }],
  couponType: [{ required: true, message: '请选择优惠券类型', trigger: 'change' }],
  value: [{ required: true, message: '请输入优惠券价值', trigger: 'blur' }],
  validFrom: [{ required: true, message: '请选择有效期开始', trigger: 'change' }],
  validTo: [{ required: true, message: '请选择有效期结束', trigger: 'change' }],
  stock: [{ required: true, message: '请输入库存', trigger: 'blur' }]
}

const loadAvailableCoupons = async () => {
  try {
    const response = await getCoupons({ page: 1, size: 100 })
    if (response.data.code === 200) {
      availableCoupons.value = response.data.data.records
    }
  } catch (error) {
    console.error('加载优惠券失败:', error)
  }
}

const loadUserCoupons = async () => {
  try {
    const response = await getUserCoupons({ status: couponStatus.value })
    if (response.data.code === 200) {
      userCoupons.value = response.data.data.coupons
    }
  } catch (error) {
    console.error('加载用户优惠券失败:', error)
  }
}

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

const handleExchange = async (coupon) => {
  try {
    await ElMessageBox.confirm(`确认要使用100积分兑换「${coupon.couponName}」吗？`, '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  try {
    const response = await exchangeCoupon(coupon.id)
    if (response.data.code === 200) {
      ElMessage.success('兑换成功')
      loadAvailableCoupons()
      loadUserCoupons()
      loadPointsInfo()
    }
  } catch (error) {
    console.error('兑换失败:', error)
    ElMessage.error(error.response?.data?.message || '兑换失败')
  }
}

const handleAddCoupon = () => {
  isEdit.value = false
  Object.assign(form, {
    id: null,
    couponCode: '',
    couponName: '',
    couponType: 1,
    value: 5,
    minAmount: 0,
    validFrom: new Date(),
    validTo: new Date(Date.now() + 30 * 24 * 60 * 60 * 1000),
    stock: 100
  })
  dialogVisible.value = true
}

const handleSubmit = async () => {
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  
  submitLoading.value = true
  try {
    let response
    if (isEdit.value) {
      response = await updateCoupon(form)
    } else {
      response = await createCoupon(form)
    }
    
    if (response.data.code === 200) {
      ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
      dialogVisible.value = false
      loadAvailableCoupons()
    }
  } catch (error) {
    console.error('提交失败:', error)
  } finally {
    submitLoading.value = false
  }
}

const formatDate = (date) => {
  if (!date) return ''
  const d = new Date(date)
  return d.toLocaleDateString('zh-CN')
}

const getCouponClass = (status) => {
  switch (status) {
    case 1:
      return 'coupon-active'
    case 2:
      return 'coupon-used'
    case 3:
      return 'coupon-expired'
    default:
      return ''
  }
}

const getStatusTagType = (status) => {
  switch (status) {
    case 1:
      return 'success'
    case 2:
      return 'info'
    case 3:
      return 'danger'
    default:
      return 'warning'
  }
}

const getStatusName = (status) => {
  switch (status) {
    case 1:
      return '未使用'
    case 2:
      return '已使用'
    case 3:
      return '已过期'
    default:
      return '未知'
  }
}

watch(activeTab, (newTab) => {
  if (newTab === 'my') {
    loadUserCoupons()
  }
})

onMounted(() => {
  loadAvailableCoupons()
  loadPointsInfo()
  if (activeTab.value === 'my') {
    loadUserCoupons()
  }
})
</script>

<style scoped>
.coupons-container {
  padding: 0;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.coupon-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(350px, 1fr));
  gap: 20px;
}

.coupon-card {
  border: 1px solid #e4e7ed;
  border-radius: 8px;
  overflow: hidden;
  transition: all 0.3s;
  background: white;
}

.coupon-card:hover {
  box-shadow: 0 4px 16px rgba(0, 0, 0, 0.1);
  transform: translateY(-2px);
}

.coupon-card.coupon-active {
  border-left: 4px solid #67c23a;
}

.coupon-card.coupon-used {
  border-left: 4px solid #909399;
  opacity: 0.7;
}

.coupon-card.coupon-expired {
  border-left: 4px solid #f56c6c;
  opacity: 0.7;
}

.coupon-header {
  display: flex;
  padding: 20px;
  border-bottom: 1px solid #f0f0f0;
}

.coupon-value {
  display: flex;
  align-items: baseline;
  margin-right: 20px;
  color: #f56c6c;
  font-weight: bold;
}

.value-symbol {
  font-size: 18px;
  margin-right: 2px;
}

.value-number {
  font-size: 32px;
  line-height: 1;
}

.coupon-info {
  flex: 1;
}

.coupon-info h3 {
  margin: 0 0 10px 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.coupon-info p {
  margin: 5px 0;
  font-size: 14px;
  color: #606266;
}

.coupon-valid {
  font-size: 12px;
  color: #909399 !important;
  margin-top: 10px !important;
}

.coupon-used {
  font-size: 12px;
  color: #f56c6c !important;
  margin-top: 5px !important;
}

.coupon-points {
  color: #409eff !important;
  font-weight: 500;
}

.coupon-footer {
  padding: 15px 20px;
  display: flex;
  justify-content: flex-end;
  align-items: center;
  background: #fafafa;
}

.coupon-stock {
  color: #f56c6c;
  font-size: 14px;
  font-weight: 500;
}
</style>
