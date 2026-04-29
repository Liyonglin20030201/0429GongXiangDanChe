package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("notifications")
public class Notification {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String userName;
    private Integer notificationType;
    private String title;
    private String content;
    private Long relatedId;
    private Integer isRead;
    private LocalDateTime readTime;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer deleted;
}