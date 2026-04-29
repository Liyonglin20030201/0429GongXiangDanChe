package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@TableName("dispatch_tasks")
public class DispatchTask {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String taskCode;
    private Integer taskType;
    private Long sourceStationId;
    private String sourceStationName;
    private Long targetStationId;
    private String targetStationName;
    private Integer bikeCount;
    private Integer priority;
    private Integer status;
    private String assignedPerson;
    private LocalDateTime startTime;
    private LocalDateTime endTime;
    private String description;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer deleted;
}