package com.example.bike.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bike.common.Result;
import com.example.bike.entity.Coupon;
import com.example.bike.entity.UserCoupon;
import com.example.bike.mapper.CouponMapper;
import com.example.bike.mapper.UserCouponMapper;
import com.example.bike.service.CouponService;
import com.example.bike.utils.UserUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class CouponServiceImpl implements CouponService {

    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    @Override
    public Result<Map<String, Object>> getCoupons(int page, int size) {
        Page<Coupon> couponPage = new Page<>(page, size);
        IPage<Coupon> result = couponMapper.selectPage(couponPage, 
            new LambdaQueryWrapper<Coupon>()
                .eq(Coupon::getDeleted, 0)
                .orderByDesc(Coupon::getCreatedTime)
        );
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> getUserCoupons(Integer status) {
        Long userId = UserUtil.getUserId();
        List<UserCoupon> coupons = userCouponMapper.selectByUserId(userId, status);
        
        Map<String, Object> data = new HashMap<>();
        data.put("coupons", coupons);
        
        return Result.success(data);
    }

    @Override
    public Result<Void> createCoupon(Coupon coupon) {
        coupon.setStatus(1);
        coupon.setDeleted(0);
        couponMapper.insert(coupon);
        return Result.success();
    }

    @Override
    public Result<Void> updateCoupon(Coupon coupon) {
        couponMapper.updateById(coupon);
        return Result.success();
    }

    @Override
    public Result<Void> deleteCoupon(Long id) {
        Coupon coupon = couponMapper.selectById(id);
        if (coupon != null) {
            coupon.setDeleted(1);
            couponMapper.updateById(coupon);
        }
        return Result.success();
    }

    @Override
    public Result<Void> useCoupon(Long userCouponId, String orderNo) {
        Long userId = UserUtil.getUserId();
        UserCoupon userCoupon = userCouponMapper.selectById(userCouponId);
        
        if (userCoupon == null || !userCoupon.getUserId().equals(userId)) {
            return Result.error("优惠券不存在");
        }
        
        if (userCoupon.getStatus() != 1) {
            return Result.error("优惠券已使用或已过期");
        }
        
        if (LocalDateTime.now().isAfter(userCoupon.getValidTo())) {
            userCoupon.setStatus(3);
            userCouponMapper.updateById(userCoupon);
            return Result.error("优惠券已过期");
        }
        
        userCoupon.setStatus(2);
        userCoupon.setUsedOrderNo(orderNo);
        userCouponMapper.updateById(userCoupon);
        
        return Result.success();
    }
}