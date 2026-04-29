package com.example.bike.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bike.common.Result;
import com.example.bike.entity.Notification;
import com.example.bike.mapper.NotificationMapper;
import com.example.bike.service.NotificationService;
import com.example.bike.utils.UserUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl implements NotificationService {

    private final NotificationMapper notificationMapper;

    @Override
    public Result<Map<String, Object>> getNotifications(int page, int size, Integer notificationType) {
        Long userId = UserUtil.getUserId();
        Page<Notification> notificationPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getDeleted, 0);
        
        if (notificationType != null) {
            queryWrapper.eq(Notification::getNotificationType, notificationType);
        }
        
        IPage<Notification> result = notificationMapper.selectPage(notificationPage, queryWrapper.orderByDesc(Notification::getCreatedTime));
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> getUnreadCount() {
        Long userId = UserUtil.getUserId();
        int unreadCount = notificationMapper.countUnreadByUserId(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("unreadCount", unreadCount);
        
        return Result.success(data);
    }

    @Override
    public Result<Void> markAsRead(Long id) {
        Long userId = UserUtil.getUserId();
        
        Notification notification = notificationMapper.selectById(id);
        if (notification == null || !notification.getUserId().equals(userId)) {
            return Result.error("通知不存在");
        }
        
        notification.setIsRead(1);
        notification.setReadTime(LocalDateTime.now());
        notificationMapper.updateById(notification);
        
        return Result.success();
    }

    @Override
    public Result<Void> markAllAsRead() {
        Long userId = UserUtil.getUserId();
        notificationMapper.updateReadStatusByUserId(userId, 1);
        return Result.success();
    }

    @Override
    public Result<Void> deleteNotification(Long id) {
        Long userId = UserUtil.getUserId();
        
        Notification notification = notificationMapper.selectById(id);
        if (notification == null || !notification.getUserId().equals(userId)) {
            return Result.error("通知不存在");
        }
        
        notification.setDeleted(1);
        notificationMapper.updateById(notification);
        
        return Result.success();
    }

    @Override
    public void createNotification(Long userId, String userName, Integer notificationType, String title, String content, Long relatedId) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setUserName(userName);
        notification.setNotificationType(notificationType);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setRelatedId(relatedId);
        notification.setIsRead(0);
        notification.setDeleted(0);
        notificationMapper.insert(notification);
    }
}