package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("orders")
public class Order implements Serializable {

    private static final long serialVersionUID = 1L;

    @TableId(type = IdType.AUTO)
    private Long id;

    private String orderNo;

    private Long userId;

    private Long bikeId;

    private Long startStationId;

    private Long endStationId;

    private LocalDateTime startTime;

    private LocalDateTime endTime;

    private Integer durationMinutes;

    private BigDecimal distanceKm;

    private BigDecimal totalAmount;

    private BigDecimal discountAmount;

    private BigDecimal actualAmount;

    private Integer payStatus;

    private LocalDateTime payTime;

    private Integer status;

    private String remark;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createdTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updatedTime;

    @TableLogic
    private Integer deleted;

    @TableField(exist = false)
    private String userName;

    @TableField(exist = false)
    private String userRealName;

    @TableField(exist = false)
    private String bikeCode;

    @TableField(exist = false)
    private String startStationName;

    @TableField(exist = false)
    private String endStationName;

    @TableField(exist = false)
    private String payStatusName;

    public String getPayStatusName() {
        if (payStatus == null) return "";
        switch (payStatus) {
            case 0:
                return "未支付";
            case 1:
                return "已支付";
            case 2:
                return "退款";
            default:
                return "未知";
        }
    }

    @TableField(exist = false)
    private String statusName;

    public String getStatusName() {
        if (status == null) return "";
        switch (status) {
            case 0:
                return "进行中";
            case 1:
                return "已完成";
            case 2:
                return "已取消";
            case 3:
                return "异常";
            default:
                return "未知";
        }
    }
}
