package com.example.bike.controller;

import com.example.bike.common.Result;
import com.example.bike.entity.Coupon;
import com.example.bike.service.CouponService;
import com.example.bike.service.PointsService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsService pointsService;
    private final CouponService couponService;

    @GetMapping("/info")
    public Result<Map<String, Object>> getPointsInfo() {
        return pointsService.getPointsInfo();
    }

    @GetMapping("/records")
    public Result<Map<String, Object>> getPointRecords(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return pointsService.getPointRecords(page, size);
    }

    @PostMapping("/exchange/{couponId}")
    public Result<Void> exchangeCoupon(@PathVariable Long couponId) {
        return pointsService.exchangeCoupon(couponId);
    }

    @GetMapping("/coupons")
    public Result<Map<String, Object>> getCoupons(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return couponService.getCoupons(page, size);
    }

    @GetMapping("/user-coupons")
    public Result<Map<String, Object>> getUserCoupons(
            @RequestParam(required = false) Integer status) {
        return couponService.getUserCoupons(status);
    }

    @PostMapping("/coupons")
    public Result<Void> createCoupon(@RequestBody Coupon coupon) {
        return couponService.createCoupon(coupon);
    }

    @PutMapping("/coupons")
    public Result<Void> updateCoupon(@RequestBody Coupon coupon) {
        return couponService.updateCoupon(coupon);
    }

    @DeleteMapping("/coupons/{id}")
    public Result<Void> deleteCoupon(@PathVariable Long id) {
        return couponService.deleteCoupon(id);
    }

    @PostMapping("/use-coupon/{userCouponId}")
    public Result<Void> useCoupon(@PathVariable Long userCouponId, @RequestParam String orderNo) {
        return couponService.useCoupon(userCouponId, orderNo);
    }
}