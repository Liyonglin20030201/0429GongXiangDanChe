package com.example.bike.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.bike.common.Result;
import com.example.bike.entity.Coupon;
import com.example.bike.entity.PointRecords;
import com.example.bike.entity.UserCoupon;
import com.example.bike.entity.UserPoints;
import com.example.bike.mapper.CouponMapper;
import com.example.bike.mapper.PointRecordsMapper;
import com.example.bike.mapper.UserCouponMapper;
import com.example.bike.mapper.UserPointsMapper;
import com.example.bike.service.PointsService;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PointsServiceImpl extends ServiceImpl<UserPointsMapper, UserPoints> implements PointsService {

    private final PointRecordsMapper pointRecordsMapper;
    private final CouponMapper couponMapper;
    private final UserCouponMapper userCouponMapper;

    @Override
    public Result<Map<String, Object>> getPointsInfo(Long userId) {
        UserPoints userPoints = getUserPoints(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("totalPoints", userPoints.getTotalPoints());
        data.put("availablePoints", userPoints.getAvailablePoints());
        
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> getPointRecords(Long userId, int page, int size) {
        List<PointRecords> records = pointRecordsMapper.selectByUserId(userId, (page - 1) * size, size);
        int total = pointRecordsMapper.countByUserId(userId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        data.put("total", total);
        data.put("current", page);
        data.put("size", size);
        
        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> addPoints(Long userId, Integer points, String description, Long relatedId) {
        UserPoints userPoints = getUserPoints(userId);
        
        int newTotalPoints = userPoints.getTotalPoints() + points;
        int newAvailablePoints = userPoints.getAvailablePoints() + points;
        
        baseMapper.updatePoints(userId, newTotalPoints, newAvailablePoints);
        
        PointRecords record = new PointRecords();
        record.setUserId(userId);
        record.setUserName(userPoints.getUserName());
        record.setChangeType(1);
        record.setPoints(points);
        record.setBalance(newAvailablePoints);
        record.setRelatedId(relatedId);
        record.setDescription(description);
        record.setDeleted(0);
        pointRecordsMapper.insert(record);
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> usePoints(Long userId, Integer points, String description, Long relatedId) {
        UserPoints userPoints = getUserPoints(userId);
        
        if (userPoints.getAvailablePoints() < points) {
            return Result.error("积分不足");
        }
        
        int newTotalPoints = userPoints.getTotalPoints();
        int newAvailablePoints = userPoints.getAvailablePoints() - points;
        
        baseMapper.updatePoints(userId, newTotalPoints, newAvailablePoints);
        
        PointRecords record = new PointRecords();
        record.setUserId(userId);
        record.setUserName(userPoints.getUserName());
        record.setChangeType(2);
        record.setPoints(-points);
        record.setBalance(newAvailablePoints);
        record.setRelatedId(relatedId);
        record.setDescription(description);
        record.setDeleted(0);
        pointRecordsMapper.insert(record);
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> exchangeCoupon(Long userId, Long couponId) {
        UserPoints userPoints = getUserPoints(userId);
        
        Coupon coupon = couponMapper.selectById(couponId);
        if (coupon == null || coupon.getStatus() != 1) {
            return Result.error("优惠券不存在或已禁用");
        }
        
        if (LocalDateTime.now().isBefore(coupon.getValidFrom()) || LocalDateTime.now().isAfter(coupon.getValidTo())) {
            return Result.error("优惠券不在有效期内");
        }
        
        if (coupon.getStock() <= 0) {
            return Result.error("优惠券库存不足");
        }
        
        int requiredPoints = 100; // 假设兑换优惠券需要100积分
        if (userPoints.getAvailablePoints() < requiredPoints) {
            return Result.error("积分不足，兑换此优惠券需要" + requiredPoints + "积分");
        }
        
        UserCoupon existingCoupon = userCouponMapper.selectByUserIdAndCouponId(userId, couponId);
        if (existingCoupon != null && existingCoupon.getStatus() == 1) {
            return Result.error("您已拥有该优惠券");
        }
        
        baseMapper.updatePoints(userId, userPoints.getTotalPoints(), userPoints.getAvailablePoints() - requiredPoints);
        
        PointRecords record = new PointRecords();
        record.setUserId(userId);
        record.setUserName(userPoints.getUserName());
        record.setChangeType(2);
        record.setPoints(-requiredPoints);
        record.setBalance(userPoints.getAvailablePoints() - requiredPoints);
        record.setRelatedId(couponId);
        record.setDescription("兑换优惠券：" + coupon.getCouponName());
        record.setDeleted(0);
        pointRecordsMapper.insert(record);
        
        UserCoupon userCoupon = new UserCoupon();
        userCoupon.setUserId(userId);
        userCoupon.setUserName(userPoints.getUserName());
        userCoupon.setCouponId(couponId);
        userCoupon.setCouponCode(coupon.getCouponCode());
        userCoupon.setCouponName(coupon.getCouponName());
        userCoupon.setCouponType(coupon.getCouponType());
        userCoupon.setValue(coupon.getValue());
        userCoupon.setMinAmount(coupon.getMinAmount());
        userCoupon.setValidFrom(coupon.getValidFrom());
        userCoupon.setValidTo(coupon.getValidTo());
        userCoupon.setStatus(1);
        userCoupon.setDeleted(0);
        userCouponMapper.insert(userCoupon);
        
        coupon.setStock(coupon.getStock() - 1);
        couponMapper.updateById(coupon);
        
        return Result.success();
    }

    @Override
    public UserPoints getUserPoints(Long userId) {
        UserPoints userPoints = baseMapper.selectByUserId(userId);
        if (userPoints == null) {
            userPoints = new UserPoints();
            userPoints.setUserId(userId);
            userPoints.setUserName("用户" + userId);
            userPoints.setTotalPoints(0);
            userPoints.setAvailablePoints(0);
            userPoints.setDeleted(0);
            baseMapper.insert(userPoints);
        }
        return userPoints;
    }
}