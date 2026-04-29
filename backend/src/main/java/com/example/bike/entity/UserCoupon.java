package com.example.bike.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;
import java.math.BigDecimal;

@Data
@TableName("user_coupons")
public class UserCoupon {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private String userName;
    private Long couponId;
    private String couponCode;
    private String couponName;
    private Integer couponType;
    private BigDecimal value;
    private BigDecimal minAmount;
    private LocalDateTime validFrom;
    private LocalDateTime validTo;
    private Integer status;
    private String usedOrderNo;
    private LocalDateTime createdTime;
    private LocalDateTime updatedTime;
    private Integer deleted;
}