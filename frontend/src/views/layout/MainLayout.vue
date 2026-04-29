<template>
  <el-container class="main-container">
    <el-aside :width="isCollapse ? '64px' : '200px'" class="sidebar">
      <div class="logo">
        <span v-show="!isCollapse">共享单车管理</span>
        <el-icon v-show="isCollapse" :size="28"><Bicycle /></el-icon>
      </div>
      
      <el-menu
        :default-active="activeMenu"
        :collapse="isCollapse"
        :collapse-transition="false"
        router
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409eff"
      >
        <el-menu-item index="/dashboard">
          <el-icon><HomeFilled /></el-icon>
          <template #title>首页</template>
        </el-menu-item>
        
        <el-menu-item index="/rental">
          <el-icon><Bicycle /></el-icon>
          <template #title>借还车</template>
        </el-menu-item>
        
        <el-menu-item index="/orders">
          <el-icon><Document /></el-icon>
          <template #title>我的订单</template>
        </el-menu-item>
        
        <el-menu-item index="/stations">
          <el-icon><Location /></el-icon>
          <template #title>站点管理</template>
        </el-menu-item>
        
        <el-menu-item index="/bikes">
          <el-icon><Goods /></el-icon>
          <template #title>车辆管理</template>
        </el-menu-item>
        
        <el-menu-item index="/users">
          <el-icon><UserFilled /></el-icon>
          <template #title>用户管理</template>
        </el-menu-item>
        
        <el-menu-item index="/abnormal">
          <el-icon><Warning /></el-icon>
          <template #title>异常管理</template>
        </el-menu-item>
        
        <el-menu-item index="/analysis">
          <el-icon><DataAnalysis /></el-icon>
          <template #title>数据分析</template>
        </el-menu-item>
      </el-menu>
    </el-aside>
    
    <el-container>
      <el-header class="header">
        <div class="header-left">
          <el-icon
            class="collapse-btn"
            @click="toggleCollapse"
          >
            <component :is="isCollapse ? 'Expand' : 'Fold'" />
          </el-icon>
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentPageTitle }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        
        <div class="header-right">
          <el-dropdown @command="handleCommand">
            <span class="user-info">
              <el-icon><UserFilled /></el-icon>
              {{ userStore.userInfo?.realName || '用户' }}
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item command="profile">
                  <el-icon><User /></el-icon>
                  个人中心
                </el-dropdown-item>
                <el-dropdown-item command="recharge">
                  <el-icon><Wallet /></el-icon>
                  余额充值
                </el-dropdown-item>
                <el-dropdown-item divided command="logout">
                  <el-icon><SwitchButton /></el-icon>
                  退出登录
                </el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      
      <el-main class="main">
        <router-view v-slot="{ Component }">
          <transition name="fade" mode="out-in">
            <component :is="Component" />
          </transition>
        </router-view>
      </el-main>
    </el-container>
    
    <el-dialog v-model="rechargeDialogVisible" title="余额充值" width="400px">
      <el-form :model="rechargeForm" label-width="80px">
        <el-form-item label="充值金额">
          <el-input-number
            v-model="rechargeForm.amount"
            :min="10"
            :max="1000"
            :step="10"
            style="width: 100%"
          />
        </el-form-item>
        <el-form-item label="当前余额">
          <span style="color: #409eff; font-size: 18px; font-weight: bold;">
            ¥{{ userStore.userInfo?.balance || 0 }}
          </span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="rechargeDialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="rechargeLoading" @click="handleRecharge">
          确认充值
        </el-button>
      </template>
    </el-dialog>
  </el-container>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { useUserStore } from '@/store/user'
import { recharge } from '@/api/auth'

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const isCollapse = ref(false)
const rechargeDialogVisible = ref(false)
const rechargeLoading = ref(false)

const rechargeForm = ref({
  amount: 50
})

const activeMenu = computed(() => route.path)

const currentPageTitle = computed(() => {
  const titleMap = {
    '/dashboard': '首页',
    '/rental': '借还车',
    '/orders': '我的订单',
    '/stations': '站点管理',
    '/bikes': '车辆管理',
    '/users': '用户管理',
    '/abnormal': '异常管理',
    '/analysis': '数据分析',
    '/profile': '个人中心'
  }
  return titleMap[route.path] || '首页'
})

const toggleCollapse = () => {
  isCollapse.value = !isCollapse.value
}

const handleCommand = (command) => {
  switch (command) {
    case 'profile':
      router.push('/profile')
      break
    case 'recharge':
      rechargeDialogVisible.value = true
      break
    case 'logout':
      ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }).then(() => {
        userStore.logoutAction()
        router.push('/login')
        ElMessage.success('退出登录成功')
      }).catch(() => {})
      break
  }
}

const handleRecharge = async () => {
  if (!rechargeForm.value.amount || rechargeForm.value.amount < 10) {
    ElMessage.warning('充值金额不能少于10元')
    return
  }
  
  rechargeLoading.value = true
  try {
    const response = await recharge({ amount: rechargeForm.value.amount })
    if (response.data.code === 200) {
      ElMessage.success('充值成功')
      rechargeDialogVisible.value = false
      await userStore.fetchUserInfo()
    }
  } catch (error) {
    console.error('充值失败:', error)
  } finally {
    rechargeLoading.value = false
  }
}
</script>

<style scoped>
.main-container {
  height: 100vh;
}

.sidebar {
  background-color: #304156;
  transition: width 0.3s;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: bold;
  border-bottom: 1px solid #3a4a5b;
}

.header {
  background-color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 21, 41, 0.08);
}

.header-left {
  display: flex;
  align-items: center;
}

.collapse-btn {
  font-size: 20px;
  cursor: pointer;
  margin-right: 20px;
  transition: transform 0.3s;
}

.collapse-btn:hover {
  color: #409eff;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px;
}

.user-info:hover {
  color: #409eff;
}

.main {
  background-color: #f0f2f5;
  padding: 20px;
}

.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>
