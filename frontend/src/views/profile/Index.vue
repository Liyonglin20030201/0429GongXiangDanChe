<template>
  <div class="profile-container">
    <el-row :gutter="20">
      <el-col :span="8">
        <el-card shadow="hover">
          <div class="user-info-card">
            <div class="user-avatar">
              <el-avatar :size="100" icon="UserFilled" />
            </div>
            <div class="user-name">{{ userStore.userInfo?.realName || '用户' }}</div>
            <div class="user-type">
              <el-tag :type="userStore.userInfo?.userType === 1 ? 'primary' : 'success'">
                {{ userStore.userInfo?.userType === 1 ? '学生' : '教职工' }}
              </el-tag>
            </div>
            <div class="user-balance">
              <span class="balance-label">账户余额</span>
              <span class="balance-value">¥{{ userStore.userInfo?.balance || '0.00' }}</span>
            </div>
            <el-button type="primary" @click="showRecharge = true">
              <el-icon><Wallet /></el-icon>
              充值
            </el-button>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="16">
        <el-card shadow="hover">
          <template #header>
            <span>个人信息</span>
          </template>
          
          <el-descriptions :column="2" border>
            <el-descriptions-item label="用户名/学号">
              {{ userStore.userInfo?.username || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="真实姓名">
              {{ userStore.userInfo?.realName || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="手机号码">
              {{ userStore.userInfo?.phone || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="邮箱">
              {{ userStore.userInfo?.email || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="学院/部门">
              {{ userStore.userInfo?.department || '-' }}
            </el-descriptions-item>
            <el-descriptions-item label="注册时间">
              {{ formatTime(userStore.userInfo?.createdTime) }}
            </el-descriptions-item>
          </el-descriptions>
          
          <el-divider>密码修改</el-divider>
          
          <el-form
            ref="passwordFormRef"
            :model="passwordForm"
            :rules="passwordRules"
            label-width="100px"
            style="max-width: 500px;"
          >
            <el-form-item label="原密码" prop="oldPassword">
              <el-input
                v-model="passwordForm.oldPassword"
                type="password"
                placeholder="请输入原密码"
                show-password
              />
            </el-form-item>
            <el-form-item label="新密码" prop="newPassword">
              <el-input
                v-model="passwordForm.newPassword"
                type="password"
                placeholder="请输入新密码"
                show-password
              />
            </el-form-item>
            <el-form-item label="确认密码" prop="confirmPassword">
              <el-input
                v-model="passwordForm.confirmPassword"
                type="password"
                placeholder="请再次输入新密码"
                show-password
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="passwordLoading" @click="handleUpdatePassword">
                确认修改
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
    
    <el-dialog v-model="showRecharge" title="余额充值" width="400px">
      <el-form :model="rechargeForm" label-width="80px">
        <el-form-item label="当前余额">
          <span style="color: #409eff; font-size: 24px; font-weight: bold;">
            ¥{{ userStore.userInfo?.balance || '0.00' }}
          </span>
        </el-form-item>
        <el-form-item label="充值金额">
          <el-select v-model="rechargeForm.amount" placeholder="选择充值金额" style="width: 100%;">
            <el-option :value="10" label="¥10" />
            <el-option :value="20" label="¥20" />
            <el-option :value="50" label="¥50" />
            <el-option :value="100" label="¥100" />
            <el-option :value="200" label="¥200" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showRecharge = false">取消</el-button>
        <el-button type="primary" :loading="rechargeLoading" @click="handleRecharge">
          确认充值
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/store/user'
import { updatePassword, recharge } from '@/api/auth'

const userStore = useUserStore()

const showRecharge = ref(false)
const rechargeLoading = ref(false)
const passwordLoading = ref(false)
const passwordFormRef = ref(null)

const rechargeForm = reactive({
  amount: 50
})

const passwordForm = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== passwordForm.newPassword) {
    return callback(new Error('两次输入的密码不一致'))
  }
  callback()
}

const passwordRules = {
  oldPassword: [{ required: true, message: '请输入原密码', trigger: 'blur' }],
  newPassword: [
    { required: true, message: '请输入新密码', trigger: 'blur' },
    { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认新密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

const formatTime = (time) => {
  if (!time) return '-'
  return new Date(time).toLocaleString('zh-CN')
}

const handleRecharge = async () => {
  if (!rechargeForm.value.amount || rechargeForm.value.amount < 10) {
    ElMessage.warning('请选择充值金额')
    return
  }
  
  rechargeLoading.value = true
  try {
    const response = await recharge({ amount: rechargeForm.value.amount })
    if (response.data.code === 200) {
      ElMessage.success('充值成功')
      showRecharge.value = false
      await userStore.fetchUserInfo()
      rechargeForm.value.amount = 50
    }
  } catch (error) {
    console.error('充值失败:', error)
  } finally {
    rechargeLoading.value = false
  }
}

const handleUpdatePassword = async () => {
  const valid = await passwordFormRef.value.validate().catch(() => false)
  if (!valid) return
  
  passwordLoading.value = true
  try {
    const response = await updatePassword({
      oldPassword: passwordForm.oldPassword,
      newPassword: passwordForm.newPassword
    })
    if (response.data.code === 200) {
      ElMessage.success('密码修改成功')
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
    }
  } catch (error) {
    console.error('密码修改失败:', error)
  } finally {
    passwordLoading.value = false
  }
}
</script>

<style scoped>
.profile-container {
  padding: 0;
}

.user-info-card {
  text-align: center;
  padding: 20px 0;
}

.user-avatar {
  margin-bottom: 20px;
}

.user-name {
  font-size: 20px;
  font-weight: bold;
  color: #303133;
  margin-bottom: 10px;
}

.user-type {
  margin-bottom: 20px;
}

.user-balance {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
}

.balance-label {
  display: block;
  color: #909399;
  font-size: 14px;
  margin-bottom: 5px;
}

.balance-value {
  display: block;
  color: #409eff;
  font-size: 28px;
  font-weight: bold;
}
</style>
