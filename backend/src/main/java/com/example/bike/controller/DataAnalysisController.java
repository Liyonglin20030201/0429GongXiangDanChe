package com.example.bike.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.bike.common.Result;
import com.example.bike.entity.Bike;
import com.example.bike.entity.Order;
import com.example.bike.entity.Station;
import com.example.bike.entity.User;
import com.example.bike.mapper.*;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class DataAnalysisController {

    private final OrderMapper orderMapper;
    private final BikeMapper bikeMapper;
    private final UserMapper userMapper;
    private final StationMapper stationMapper;

    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> overview = new HashMap<>();
        
        Long totalUsers = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getDeleted, 0));
        overview.put("totalUsers", totalUsers);
        
        Long totalBikes = bikeMapper.selectCount(new LambdaQueryWrapper<Bike>()
                .eq(Bike::getDeleted, 0));
        overview.put("totalBikes", totalBikes);
        
        Long availableBikes = bikeMapper.selectCount(new LambdaQueryWrapper<Bike>()
                .eq(Bike::getStatus, 0)
                .eq(Bike::getDeleted, 0));
        overview.put("availableBikes", availableBikes);
        
        Long activeOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 0)
                .eq(Order::getDeleted, 0));
        overview.put("activeOrders", activeOrders);
        
        Long totalStations = stationMapper.selectCount(new LambdaQueryWrapper<Station>()
                .eq(Station::getDeleted, 0));
        overview.put("totalStations", totalStations);
        
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = LocalDateTime.of(today, LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(today, LocalTime.MAX);
        
        Long todayOrders = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                .between(Order::getCreatedTime, startOfDay, endOfDay)
                .eq(Order::getDeleted, 0));
        overview.put("todayOrders", todayOrders);
        
        List<Order> todayCompletedOrders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                .eq(Order::getStatus, 1)
                .between(Order::getEndTime, startOfDay, endOfDay)
                .eq(Order::getDeleted, 0));
        
        BigDecimal todayRevenue = BigDecimal.ZERO;
        for (Order order : todayCompletedOrders) {
            if (order.getActualAmount() != null) {
                todayRevenue = todayRevenue.add(order.getActualAmount());
            }
        }
        overview.put("todayRevenue", todayRevenue);
        
        return Result.success(overview);
    }

    @GetMapping("/riding-stats")
    public Result<List<Map<String, Object>>> getRidingStats(@RequestParam(defaultValue = "7") Integer days) {
        List<Map<String, Object>> stats = new ArrayList<>();
        
        for (int i = days - 1; i >= 0; i--) {
            LocalDate date = LocalDate.now().minusDays(i);
            LocalDateTime startOfDay = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime endOfDay = LocalDateTime.of(date, LocalTime.MAX);
            
            Long orderCount = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .eq(Order::getStatus, 1)
                    .between(Order::getCreatedTime, startOfDay, endOfDay)
                    .eq(Order::getDeleted, 0));
            
            List<Order> orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                    .eq(Order::getStatus, 1)
                    .between(Order::getCreatedTime, startOfDay, endOfDay)
                    .eq(Order::getDeleted, 0));
            
            long totalMinutes = 0;
            for (Order order : orders) {
                if (order.getDurationMinutes() != null) {
                    totalMinutes += order.getDurationMinutes();
                }
            }
            
            Map<String, Object> stat = new HashMap<>();
            stat.put("date", date.toString());
            stat.put("orderCount", orderCount);
            stat.put("totalMinutes", totalMinutes);
            stats.add(stat);
        }
        
        return Result.success(stats);
    }

    @GetMapping("/peak-hours")
    public Result<List<Map<String, Object>>> getPeakHours() {
        List<Map<String, Object>> peaks = new ArrayList<>();
        
        for (int hour = 6; hour <= 22; hour++) {
            LocalDate today = LocalDate.now();
            LocalDateTime start = LocalDateTime.of(today.minusDays(7), LocalTime.of(hour, 0));
            LocalDateTime end = LocalDateTime.of(today, LocalTime.of(hour + 1, 0));
            
            Long count = orderMapper.selectCount(new LambdaQueryWrapper<Order>()
                    .between(Order::getCreatedTime, start, end)
                    .eq(Order::getDeleted, 0));
            
            Map<String, Object> peak = new HashMap<>();
            peak.put("hour", hour + ":00");
            peak.put("count", count);
            peaks.add(peak);
        }
        
        return Result.success(peaks);
    }

    @GetMapping("/bike-usage")
    public Result<List<Map<String, Object>>> getBikeUsage(@RequestParam(defaultValue = "10") Integer limit) {
        List<Bike> bikes = bikeMapper.selectList(new LambdaQueryWrapper<Bike>()
                .eq(Bike::getDeleted, 0)
                .orderByDesc(Bike::getTotalRides)
                .last("LIMIT " + limit));
        
        List<Map<String, Object>> usageList = new ArrayList<>();
        for (Bike bike : bikes) {
            Map<String, Object> usage = new HashMap<>();
            usage.put("bikeCode", bike.getBikeCode());
            usage.put("totalRides", bike.getTotalRides());
            usage.put("totalDistance", bike.getTotalDistance());
            usageList.add(usage);
        }
        
        return Result.success(usageList);
    }

    @GetMapping("/station-status")
    public Result<List<Map<String, Object>>> getStationStatus() {
        List<Station> stations = stationMapper.selectList(new LambdaQueryWrapper<Station>()
                .eq(Station::getStatus, 1)
                .eq(Station::getDeleted, 0));
        
        List<Map<String, Object>> statusList = new ArrayList<>();
        for (Station station : stations) {
            Map<String, Object> status = new HashMap<>();
            status.put("stationName", station.getStationName());
            status.put("stationCode", station.getStationCode());
            status.put("totalCapacity", station.getTotalCapacity());
            status.put("availableBikes", station.getAvailableBikes());
            status.put("availableSpots", station.getAvailableSpots());
            status.put("longitude", station.getLongitude());
            status.put("latitude", station.getLatitude());
            statusList.add(status);
        }
        
        return Result.success(statusList);
    }

    @GetMapping("/user-stats")
    public Result<Map<String, Object>> getUserStats() {
        Map<String, Object> stats = new HashMap<>();
        
        Long studentCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUserType, 1)
                .eq(User::getDeleted, 0));
        
        Long teacherCount = userMapper.selectCount(new LambdaQueryWrapper<User>()
                .eq(User::getUserType, 2)
                .eq(User::getDeleted, 0));
        
        stats.put("studentCount", studentCount);
        stats.put("teacherCount", teacherCount);
        
        return Result.success(stats);
    }
}
