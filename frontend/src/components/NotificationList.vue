<template>
  <div class="notification-list">
    <el-empty v-if="notifications.length === 0" description="暂无通知" />
    <el-timeline v-else>
      <el-timeline-item
        v-for="notification in notifications"
        :key="notification.id"
        :timestamp="formatTime(notification.createdTime)"
        :type="getTypeColor(notification.notificationType)"
        :icon="getTypeIcon(notification.notificationType)"
      >
        <el-card :class="['notification-item', { 'unread': notification.isRead === 0 }]">
          <div class="notification-header">
            <h4 class="notification-title">{{ notification.title }}</h4>
            <div class="notification-actions">
              <el-tag v-if="notification.isRead === 0" type="danger" size="small">未读</el-tag>
              <el-button type="text" @click="handleMarkAsRead(notification.id)">
                <el-icon><Check /></el-icon>
                {{ notification.isRead === 0 ? '标记已读' : '已读' }}
              </el-button>
              <el-button type="text" @click="handleDelete(notification.id)">
                <el-icon><Delete /></el-icon>
                删除
              </el-button>
            </div>
          </div>
          <div class="notification-content">
            {{ notification.content }}
          </div>
          <div class="notification-meta">
            <span class="notification-type">{{ getTypeName(notification.notificationType) }}</span>
            <span class="notification-time">{{ formatTime(notification.createdTime) }}</span>
          </div>
        </el-card>
      </el-timeline-item>
    </el-timeline>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { ElMessage } from 'element-plus'
import { markAsRead, deleteNotification } from '@/api/notification'

const props = defineProps({
  notifications: {
    type: Array,
    default: () => []
  }
})

const emit = defineEmits(['refresh'])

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

const getTypeColor = (type) => {
  switch (type) {
    case 1:
    case 2:
      return 'success'
    case 3:
      return 'warning'
    case 4:
      return 'danger'
    case 5:
      return 'info'
    default:
      return 'primary'
  }
}

const getTypeIcon = (type) => {
  switch (type) {
    case 1:
    case 2:
      return 'Bicycle'
    case 3:
      return 'Warning'
    case 4:
      return 'WarningFilled'
    case 5:
      return 'Location'
    default:
      return 'Message'
  }
}

const getTypeName = (type) => {
  switch (type) {
    case 1:
      return '借车成功'
    case 2:
      return '还车成功'
    case 3:
      return '余额预警'
    case 4:
      return '异常处理'
    case 5:
      return '站点通知'
    default:
      return '系统通知'
  }
}

const handleMarkAsRead = async (id) => {
  try {
    const response = await markAsRead(id)
    if (response.data.code === 200) {
      ElMessage.success('标记成功')
      emit('refresh')
    }
  } catch (error) {
    console.error('标记失败:', error)
  }
}

const handleDelete = async (id) => {
  try {
    const response = await deleteNotification(id)
    if (response.data.code === 200) {
      ElMessage.success('删除成功')
      emit('refresh')
    }
  } catch (error) {
    console.error('删除失败:', error)
  }
}
</script>

<style scoped>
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
