package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@TableName("point_rules")
public class PointRule {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String ruleName;
    private Integer ridePoints;
    private Integer couponExchangePoints;
    private BigDecimal pointsToAmount;
    private Integer maxDeductionPercent;
    private Integer status;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer deleted;
}