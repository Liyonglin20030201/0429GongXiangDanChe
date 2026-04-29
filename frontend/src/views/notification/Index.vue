<template>
  <div class="notification-container">
    <el-row :gutter="20">
      <el-col :span="24">
        <el-card shadow="hover">
          <template #header>
            <div class="card-header">
              <span>消息中心</span>
              <div class="header-actions">
                <el-button type="primary" link @click="handleMarkAllAsRead" :disabled="unreadCount === 0">
                  <el-icon><Check /></el-icon>
                  全部标记已读
                </el-button>
                <el-button type="danger" link @click="handleDeleteAll">
                  <el-icon><Delete /></el-icon>
                  清空已读
                </el-button>
              </div>
            </div>
          </template>
          
          <div class="notification-header">
            <div class="unread-badge" v-if="unreadCount > 0">
              <el-badge :value="unreadCount" type="danger" />
              <span>您有 {{ unreadCount }} 条未读消息</span>
            </div>
            <el-radio-group v-model="filterType" size="small" @change="loadNotifications">
              <el-radio-button label="all">全部消息</el-radio-button>
              <el-radio-button label="unread">未读消息</el-radio-button>
              <el-radio-button label="read">已读消息</el-radio-button>
            </el-radio-group>
          </div>
          
          <el-tabs v-model="activeTab" @tab-change="handleTabChange">
            <el-tab-pane label="全部" name="all">
              <notification-list :notifications="filteredNotifications" @refresh="loadNotifications" />
            </el-tab-pane>
            <el-tab-pane label="借还车通知" name="1">
              <notification-list :notifications="filteredNotificationsByType(1)" @refresh="loadNotifications" />
            </el-tab-pane>
            <el-tab-pane label="余额预警" name="3">
              <notification-list :notifications="filteredNotificationsByType(3)" @refresh="loadNotifications" />
            </el-tab-pane>
            <el-tab-pane label="异常处理" name="4">
              <notification-list :notifications="filteredNotificationsByType(4)" @refresh="loadNotifications" />
            </el-tab-pane>
            <el-tab-pane label="站点通知" name="5">
              <notification-list :notifications="filteredNotificationsByType(5)" @refresh="loadNotifications" />
            </el-tab-pane>
          </el-tabs>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getNotifications, getUnreadCount, markAllAsRead, deleteNotification } from '@/api/notification'
import NotificationList from '@/components/NotificationList.vue'

const unreadCount = ref(0)
const activeTab = ref('all')
const filterType = ref('all')
const notifications = ref([])
const loading = ref(false)

const pagination = reactive({
  current: 1,
  size: 20,
  total: 0
})

const filteredNotifications = computed(() => {
  if (filterType.value === 'all') {
    return notifications.value
  } else if (filterType.value === 'unread') {
    return notifications.value.filter(item => item.isRead === 0)
  } else {
    return notifications.value.filter(item => item.isRead === 1)
  }
})

const filteredNotificationsByType = (type) => {
  const baseFiltered = filteredNotifications.value
  return baseFiltered.filter(item => item.notificationType === type)
}

const loadNotifications = async () => {
  loading.value = true
  try {
    const response = await getNotifications({
      page: pagination.current,
      size: pagination.size
    })
    if (response.data.code === 200) {
      const data = response.data.data
      notifications.value = data.records
      pagination.total = data.total
      loadUnreadCount()
    }
  } catch (error) {
    console.error('加载通知失败:', error)
  } finally {
    loading.value = false
  }
}

const loadUnreadCount = async () => {
  try {
    const response = await getUnreadCount()
    if (response.data.code === 200) {
      unreadCount.value = response.data.data.unreadCount
    }
  } catch (error) {
    console.error('加载未读数量失败:', error)
  }
}

const handleMarkAllAsRead = async () => {
  try {
    await ElMessageBox.confirm('确认要标记所有通知为已读吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  try {
    const response = await markAllAsRead()
    if (response.data.code === 200) {
      ElMessage.success('标记成功')
      loadNotifications()
    }
  } catch (error) {
    console.error('标记失败:', error)
  }
}

const handleDeleteAll = async () => {
  try {
    await ElMessageBox.confirm('确认要清空所有已读通知吗？', '提示', {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning'
    })
  } catch {
    return
  }
  
  const readNotifications = notifications.value.filter(item => item.isRead === 1)
  for (const notification of readNotifications) {
    try {
      await deleteNotification(notification.id)
    } catch (error) {
      console.error('删除失败:', error)
    }
  }
  
  ElMessage.success('清空成功')
  loadNotifications()
}

const handleTabChange = (tab) => {
  activeTab.value = tab
}

onMounted(() => {
  loadNotifications()
  loadUnreadCount()
})
</script>

<style scoped>
.notification-container {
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

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 15px;
  border-bottom: 1px solid #e4e7ed;
}

.unread-badge {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 500;
  color: #f56c6c;
}

.notification-list {
  min-height: 400px;
}

.notification-item {
  margin-bottom: 15px;
  transition: all 0.3s;
}

.notification-item.unread {
  border-left: 4px solid #f56c6c;
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.notification-item:hover {
  box-shadow: 0 4px 16px 0 rgba(0, 0, 0, 0.15);
}

.notification-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  margin-bottom: 10px;
  border-bottom: none;
  padding-bottom: 0;
}

.notification-title {
  margin: 0;
  font-size: 16px;
  font-weight: 500;
  color: #303133;
}

.notification-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.notification-content {
  margin-bottom: 10px;
  line-height: 1.5;
  color: #606266;
  word-break: break-all;
}

.notification-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: #909399;
  margin-top: 10px;
  padding-top: 10px;
  border-top: 1px solid #f0f0f0;
}

.notification-type {
  padding: 2px 8px;
  background: #ecf5ff;
  border-radius: 10px;
  color: #409eff;
}
</style>
