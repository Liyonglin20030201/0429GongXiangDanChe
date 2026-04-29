package com.example.bike.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.bike.entity.Notification;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
    List<Notification> selectByUserIdAndType(@Param("userId") Long userId, @Param("notificationType") Integer notificationType);
    int updateReadStatus(@Param("id") Long id, @Param("isRead") Integer isRead);
    int updateReadStatusByUserId(@Param("userId") Long userId, @Param("isRead") Integer isRead);
    int countUnreadByUserId(@Param("userId") Long userId);
}