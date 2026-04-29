package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("dispatch_records")
public class DispatchRecord {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long taskId;
    private String taskCode;
    private String operator;
    private String action;
    private Integer bikeCount;
    private Integer beforeSourceBikes;
    private Integer afterSourceBikes;
    private Integer beforeTargetBikes;
    private Integer afterTargetBikes;
    private String remarks;
    private LocalDateTime createdTime;
    private Integer deleted;
}