package com.example.bike.controller;

import com.example.bike.common.Result;
import com.example.bike.entity.Order;
import com.example.bike.service.RentalService;
import com.example.bike.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

@RestController
@RequestMapping("/api/rental")
@RequiredArgsConstructor
public class RentalController {

    private final RentalService rentalService;
    private final JwtUtil jwtUtil;

    @PostMapping("/rent")
    public Result<Order> rentBike(HttpServletRequest request, @RequestBody Map<String, Object> rentForm) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || !jwtUtil.validateToken(token)) {
            return Result.unauthorized();
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        String bikeCode = (String) rentForm.get("bikeCode");
        Long stationId = rentForm.get("stationId") != null ? 
                Long.valueOf(rentForm.get("stationId").toString()) : null;
        
        if (bikeCode == null) {
            return Result.error("车辆编码不能为空");
        }
        
        try {
            Order order = rentalService.rentBike(userId, bikeCode, stationId);
            return Result.success("借车成功", order);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/return")
    public Result<Order> returnBike(HttpServletRequest request, @RequestBody Map<String, Object> returnForm) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || !jwtUtil.validateToken(token)) {
            return Result.unauthorized();
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        Long orderId = returnForm.get("orderId") != null ? 
                Long.valueOf(returnForm.get("orderId").toString()) : null;
        Long stationId = returnForm.get("stationId") != null ? 
                Long.valueOf(returnForm.get("stationId").toString()) : null;
        Integer pointsToDeduct = returnForm.get("pointsToDeduct") != null ? 
                Integer.valueOf(returnForm.get("pointsToDeduct").toString()) : null;
        
        if (orderId == null) {
            Order activeOrder = rentalService.getActiveOrder(userId);
            if (activeOrder != null) {
                orderId = activeOrder.getId();
            } else {
                return Result.error("没有进行中的订单");
            }
        }
        
        if (stationId == null) {
            return Result.error("还车站点不能为空");
        }
        
        try {
            Order order = rentalService.returnBike(orderId, stationId, pointsToDeduct);
            return Result.success("还车成功", order);
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }

    @GetMapping("/active")
    public Result<Order> getActiveOrder(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || !jwtUtil.validateToken(token)) {
            return Result.unauthorized();
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        Order order = rentalService.getActiveOrder(userId);
        
        return Result.success(order);
    }

    @PostMapping("/abnormal")
    public Result<String> reportAbnormal(HttpServletRequest request, @RequestBody Map<String, Object> abnormalForm) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || !jwtUtil.validateToken(token)) {
            return Result.unauthorized();
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        Long orderId = abnormalForm.get("orderId") != null ? 
                Long.valueOf(abnormalForm.get("orderId").toString()) : null;
        Long bikeId = abnormalForm.get("bikeId") != null ? 
                Long.valueOf(abnormalForm.get("bikeId").toString()) : null;
        Integer abnormalType = abnormalForm.get("abnormalType") != null ? 
                Integer.valueOf(abnormalForm.get("abnormalType").toString()) : null;
        String description = (String) abnormalForm.get("description");
        String imageUrls = (String) abnormalForm.get("imageUrls");
        
        if (abnormalType == null || description == null) {
            return Result.error("异常类型和描述不能为空");
        }
        
        try {
            rentalService.reportAbnormal(userId, orderId, bikeId, abnormalType, description, imageUrls);
            return Result.success("异常上报成功");
        } catch (RuntimeException e) {
            return Result.error(e.getMessage());
        }
    }
}
