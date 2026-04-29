package com.example.bike.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.example.bike.entity.*;
import com.example.bike.mapper.*;
import com.example.bike.service.RentalService;
import com.example.bike.util.PricingCalculator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
public class RentalServiceImpl implements RentalService {

    private final OrderMapper orderMapper;
    private final BikeMapper bikeMapper;
    private final UserMapper userMapper;
    private final StationMapper stationMapper;
    private final PricingRuleMapper pricingRuleMapper;
    private final AbnormalRecordMapper abnormalRecordMapper;
    private final PricingCalculator pricingCalculator;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order rentBike(Long userId, String bikeCode, Long stationId) {
        Order activeOrder = orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getStatus, 0)
                .eq(Order::getDeleted, 0));
        if (activeOrder != null) {
            throw new RuntimeException("您有未完成的订单，请先还车");
        }

        Bike bike = bikeMapper.selectOne(new LambdaQueryWrapper<Bike>()
                .eq(Bike::getBikeCode, bikeCode)
                .eq(Bike::getDeleted, 0));
        if (bike == null) {
            throw new RuntimeException("车辆不存在");
        }

        if (bike.getStatus() != 0) {
            throw new RuntimeException("车辆不可用");
        }

        Station station = stationMapper.selectById(stationId);
        if (station == null) {
            throw new RuntimeException("站点不存在");
        }

        if (station.getStatus() != 1) {
            throw new RuntimeException("站点已关闭");
        }

        if (station.getAvailableBikes() == null || station.getAvailableBikes() <= 0) {
            throw new RuntimeException("该站点没有可用车辆");
        }

        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new RuntimeException("用户不存在");
        }

        if (user.getStatus() != 1) {
            throw new RuntimeException("用户账户异常");
        }

        Order order = new Order();
        order.setOrderNo("ORD" + IdUtil.getSnowflakeNextIdStr());
        order.setUserId(userId);
        order.setBikeId(bike.getId());
        order.setStartStationId(stationId);
        order.setStartTime(LocalDateTime.now());
        order.setStatus(0);
        order.setPayStatus(0);
        order.setTotalAmount(BigDecimal.ZERO);
        order.setDiscountAmount(BigDecimal.ZERO);
        order.setActualAmount(BigDecimal.ZERO);
        orderMapper.insert(order);

        bikeMapper.update(null, new LambdaUpdateWrapper<Bike>()
                .eq(Bike::getId, bike.getId())
                .set(Bike::getStatus, 1)
                .set(Bike::getCurrentStationId, null));

        stationMapper.update(null, new LambdaUpdateWrapper<Station>()
                .eq(Station::getId, stationId)
                .setSql("available_bikes = available_bikes - 1")
                .setSql("available_spots = available_spots + 1"));

        return orderMapper.selectById(order.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Order returnBike(Long orderId, Long stationId) {
        Order order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new RuntimeException("订单不存在");
        }

        if (order.getStatus() != 0) {
            throw new RuntimeException("订单状态异常");
        }

        Station station = stationMapper.selectById(stationId);
        if (station == null) {
            throw new RuntimeException("站点不存在");
        }

        if (station.getStatus() != 1) {
            throw new RuntimeException("站点已关闭");
        }

        if (station.getAvailableSpots() == null || station.getAvailableSpots() <= 0) {
            throw new RuntimeException("该站点没有空车位");
        }

        Bike bike = bikeMapper.selectById(order.getBikeId());
        if (bike == null) {
            throw new RuntimeException("车辆不存在");
        }

        LocalDateTime endTime = LocalDateTime.now();
        long minutes = pricingCalculator.calculateDuration(order.getStartTime(), endTime);

        User user = userMapper.selectById(order.getUserId());
        PricingRule rule = pricingRuleMapper.selectOne(new LambdaQueryWrapper<PricingRule>()
                .eq(PricingRule::getUserType, user.getUserType())
                .eq(PricingRule::getStatus, 1)
                .eq(PricingRule::getDeleted, 0)
                .orderByDesc(PricingRule::getCreatedTime)
                .last("LIMIT 1"));

        BigDecimal totalAmount = pricingCalculator.calculatePrice(rule, order.getStartTime(), endTime);

        order.setEndStationId(stationId);
        order.setEndTime(endTime);
        order.setDurationMinutes((int) minutes);
        order.setTotalAmount(totalAmount);
        order.setActualAmount(totalAmount);
        order.setStatus(1);
        orderMapper.updateById(order);

        if (totalAmount.compareTo(BigDecimal.ZERO) > 0) {
            if (user.getBalance().compareTo(totalAmount) >= 0) {
                user.setBalance(user.getBalance().subtract(totalAmount));
                order.setPayStatus(1);
                order.setPayTime(LocalDateTime.now());
                userMapper.updateById(user);
                orderMapper.updateById(order);
            }
        } else {
            order.setPayStatus(1);
            order.setPayTime(LocalDateTime.now());
            orderMapper.updateById(order);
        }

        bikeMapper.update(null, new LambdaUpdateWrapper<Bike>()
                .eq(Bike::getId, bike.getId())
                .set(Bike::getStatus, 0)
                .set(Bike::getCurrentStationId, stationId)
                .setSql("total_rides = total_rides + 1"));

        stationMapper.update(null, new LambdaUpdateWrapper<Station>()
                .eq(Station::getId, stationId)
                .setSql("available_bikes = available_bikes + 1")
                .setSql("available_spots = available_spots - 1"));

        return orderMapper.selectById(order.getId());
    }

    @Override
    public Order getActiveOrder(Long userId) {
        return orderMapper.selectOne(new LambdaQueryWrapper<Order>()
                .eq(Order::getUserId, userId)
                .eq(Order::getStatus, 0)
                .eq(Order::getDeleted, 0)
                .orderByDesc(Order::getCreatedTime)
                .last("LIMIT 1"));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean reportAbnormal(Long userId, Long orderId, Long bikeId, Integer abnormalType, String description, String imageUrls) {
        AbnormalRecord record = new AbnormalRecord();
        record.setOrderId(orderId);
        record.setUserId(userId);
        record.setBikeId(bikeId);
        record.setAbnormalType(abnormalType);
        record.setDescription(description);
        record.setImageUrls(imageUrls);
        record.setStatus(0);
        
        abnormalRecordMapper.insert(record);

        if (bikeId != null) {
            bikeMapper.update(null, new LambdaUpdateWrapper<Bike>()
                    .eq(Bike::getId, bikeId)
                    .set(Bike::getStatus, 3));
        }

        return true;
    }
}
