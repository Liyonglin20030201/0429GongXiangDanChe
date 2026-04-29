package com.example.bike.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.bike.common.Result;
import com.example.bike.entity.Notification;
import com.example.bike.mapper.NotificationMapper;
import com.example.bike.service.NotificationService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class NotificationServiceImpl extends ServiceImpl<NotificationMapper, Notification> implements NotificationService {

    @Override
    public Result<Map<String, Object>> getNotifications(Long userId, int page, int size, Integer notificationType) {
        Page<Notification> notificationPage = new Page<>(page, size);
        
        LambdaQueryWrapper<Notification> queryWrapper = new LambdaQueryWrapper<Notification>()
                .eq(Notification::getUserId, userId)
                .eq(Notification::getDeleted, 0);
        
        if (notificationType != null) {
            queryWrapper.eq(Notification::getNotificationType, notificationType);
        }
        
        IPage<Notification> result = baseMapper.selectPage(notificationPage, queryWrapper.orderByDesc(Notification::getCreatedTime));
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> getUnreadCount(Long userId) {
        int unreadCount = baseMapper.countUnreadByUserId(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("unreadCount", unreadCount);
        
        return Result.success(data);
    }

    @Override
    public Result<Void> markAsRead(Long userId, Long id) {
        Notification notification = baseMapper.selectById(id);
        if (notification == null || !notification.getUserId().equals(userId)) {
            return Result.error("通知不存在");
        }
        
        notification.setIsRead(1);
        notification.setReadTime(LocalDateTime.now());
        baseMapper.updateById(notification);
        
        return Result.success();
    }

    @Override
    public Result<Void> markAllAsRead(Long userId) {
        baseMapper.updateReadStatusByUserId(userId, 1);
        return Result.success();
    }

    @Override
    public Result<Void> deleteNotification(Long userId, Long id) {
        Notification notification = baseMapper.selectById(id);
        if (notification == null || !notification.getUserId().equals(userId)) {
            return Result.error("通知不存在");
        }
        
        notification.setDeleted(1);
        baseMapper.updateById(notification);
        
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
        baseMapper.insert(notification);
    }
}