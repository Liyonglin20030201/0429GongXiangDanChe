package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("point_records")
public class PointRecords {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String userName;
    private Integer changeType;
    private Integer points;
    private Integer balance;
    private Long relatedId;
    private String description;
    private LocalDateTime createdTime;
    private Integer deleted;
}