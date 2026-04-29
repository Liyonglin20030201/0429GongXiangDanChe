package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Data
@TableName("bikes")
public class Bike implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String bikeCode;

    private String bikeType;

    private String brand;

    private String model;

    private Integer status;

    private Long currentStationId;

    private LocalDateTime lastCheckTime;

    private LocalDate nextMaintenanceDate;

    private Integer totalRides;

    private BigDecimal totalDistance;

    private LocalDate purchaseDate;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String currentStationName;

    @TableField(exist = false)
    private String statusName;

    public String getStatusName() {
        if (status == null) return "";
        switch (status) {
            case 0:
                return "可用";
            case 1:
                return "借出";
            case 2:
                return "维护中";
            case 3:
                return "故障";
            default:
                return "未知";
        }
    }
}
