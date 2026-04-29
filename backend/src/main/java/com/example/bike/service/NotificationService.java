package com.example.bike.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.bike.entity.Notification;
import com.example.bike.common.Result;

import java.util.List;
import java.util.Map;

public interface NotificationService extends IService<Notification> {
    Result<Map<String, Object>> getNotifications(int page, int size, Integer notificationType);
    Result<Map<String, Object>> getUnreadCount();
    Result<Void> markAsRead(Long id);
    Result<Void> markAllAsRead();
    Result<Void> deleteNotification(Long id);
    void createNotification(Long userId, String userName, Integer notificationType, String title, String content, Long relatedId);
}