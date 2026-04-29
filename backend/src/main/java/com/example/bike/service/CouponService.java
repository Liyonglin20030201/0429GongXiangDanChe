package com.example.bike.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.bike.entity.Coupon;
import com.example.bike.entity.UserCoupon;
import com.example.bike.common.Result;

import java.util.List;
import java.util.Map;

public interface CouponService extends IService<Coupon> {
    Result<Map<String, Object>> getCoupons(int page, int size);
    Result<Map<String, Object>> getUserCoupons(Long userId, Integer status);
    Result<Void> createCoupon(Coupon coupon);
    Result<Void> updateCoupon(Coupon coupon);
    Result<Void> deleteCoupon(Long id);
    Result<Void> useCoupon(Long userId, Long userCouponId, String orderNo);
}