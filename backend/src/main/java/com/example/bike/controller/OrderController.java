package com.example.bike.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bike.common.PageResult;
import com.example.bike.common.Result;
import com.example.bike.entity.*;
import com.example.bike.mapper.*;
import com.example.bike.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderMapper orderMapper;
    private final UserMapper userMapper;
    private final BikeMapper bikeMapper;
    private final StationMapper stationMapper;
    private final JwtUtil jwtUtil;

    @GetMapping
    public Result<PageResult<Order>> pageOrders(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false) String orderNo,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer payStatus) {
        
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        Page<Order> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        
        if (!jwtUtil.isAdminToken(token)) {
            Long userId = jwtUtil.getUserIdFromToken(token);
            wrapper.eq(Order::getUserId, userId);
        }
        
        if (orderNo != null) {
            wrapper.like(Order::getOrderNo, orderNo);
        }
        if (status != null) {
            wrapper.eq(Order::getStatus, status);
        }
        if (payStatus != null) {
            wrapper.eq(Order::getPayStatus, payStatus);
        }
        
        wrapper.orderByDesc(Order::getCreatedTime);
        
        Page<Order> orderPage = orderMapper.selectPage(pageParam, wrapper);
        
        for (Order order : orderPage.getRecords()) {
            enrichOrder(order);
        }
        
        PageResult<Order> result = PageResult.of(
                orderPage.getTotal(),
                orderPage.getRecords(),
                orderPage.getCurrent(),
                orderPage.getSize()
        );
        
        return Result.success(result);
    }

    @GetMapping("/user/my")
    public Result<PageResult<Order>> getMyOrders(
            HttpServletRequest request,
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size) {
        
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        Long userId = jwtUtil.getUserIdFromToken(token);
        
        Page<Order> pageParam = new Page<>(page, size);
        
        LambdaQueryWrapper<Order> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Order::getUserId, userId)
                .orderByDesc(Order::getCreatedTime);
        
        Page<Order> orderPage = orderMapper.selectPage(pageParam, wrapper);
        
        for (Order order : orderPage.getRecords()) {
            enrichOrder(order);
        }
        
        PageResult<Order> result = PageResult.of(
                orderPage.getTotal(),
                orderPage.getRecords(),
                orderPage.getCurrent(),
                orderPage.getSize()
        );
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Order> getOrderById(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        enrichOrder(order);
        return Result.success(order);
    }

    @PutMapping("/{id}/pay")
    public Result<String> payOrder(@PathVariable Long id) {
        Order order = orderMapper.selectById(id);
        if (order == null) {
            return Result.error("订单不存在");
        }
        
        if (order.getPayStatus() == 1) {
            return Result.error("订单已支付");
        }
        
        User user = userMapper.selectById(order.getUserId());
        if (user == null) {
            return Result.error("用户不存在");
        }
        
        if (user.getBalance().compareTo(order.getActualAmount()) < 0) {
            return Result.error("余额不足");
        }
        
        user.setBalance(user.getBalance().subtract(order.getActualAmount()));
        userMapper.updateById(user);
        
        order.setPayStatus(1);
        order.setPayTime(java.time.LocalDateTime.now());
        orderMapper.updateById(order);
        
        return Result.success("支付成功");
    }

    private void enrichOrder(Order order) {
        if (order.getUserId() != null) {
            User user = userMapper.selectById(order.getUserId());
            if (user != null) {
                order.setUserName(user.getUsername());
                order.setUserRealName(user.getRealName());
            }
        }
        
        if (order.getBikeId() != null) {
            Bike bike = bikeMapper.selectById(order.getBikeId());
            if (bike != null) {
                order.setBikeCode(bike.getBikeCode());
            }
        }
        
        if (order.getStartStationId() != null) {
            Station station = stationMapper.selectById(order.getStartStationId());
            if (station != null) {
                order.setStartStationName(station.getStationName());
            }
        }
        
        if (order.getEndStationId() != null) {
            Station station = stationMapper.selectById(order.getEndStationId());
            if (station != null) {
                order.setEndStationName(station.getStationName());
            }
        }
    }
}
