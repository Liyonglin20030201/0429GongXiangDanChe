package com.example.bike.controller;

import com.example.bike.common.Result;
import com.example.bike.entity.Coupon;
import com.example.bike.service.CouponService;
import com.example.bike.service.PointsService;
import com.example.bike.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

import java.util.Map;

@RestController
@RequestMapping("/api/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsService pointsService;
    private final CouponService couponService;
    private final JwtUtil jwtUtil;

    @GetMapping("/info")
    public Result<Map<String, Object>> getPointsInfo(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = jwtUtil.getUserIdFromToken(token);
        return pointsService.getPointsInfo(userId);
    }

    @GetMapping("/records")
    public Result<Map<String, Object>> getPointRecords(
            HttpServletRequest request,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = jwtUtil.getUserIdFromToken(token);
        return pointsService.getPointRecords(userId, page, size);
    }

    @PostMapping("/exchange/{couponId}")
    public Result<Void> exchangeCoupon(HttpServletRequest request, @PathVariable Long couponId) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = jwtUtil.getUserIdFromToken(token);
        return pointsService.exchangeCoupon(userId, couponId);
    }

    @GetMapping("/coupons")
    public Result<Map<String, Object>> getCoupons(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        return couponService.getCoupons(page, size);
    }

    @GetMapping("/user-coupons")
    public Result<Map<String, Object>> getUserCoupons(
            HttpServletRequest request,
            @RequestParam(required = false) Integer status) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = jwtUtil.getUserIdFromToken(token);
        return couponService.getUserCoupons(userId, status);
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
    public Result<Void> useCoupon(HttpServletRequest request, @PathVariable Long userCouponId, @RequestParam String orderNo) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        Long userId = jwtUtil.getUserIdFromToken(token);
        return couponService.useCoupon(userId, userCouponId, orderNo);
    }
}