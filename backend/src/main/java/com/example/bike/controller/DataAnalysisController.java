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

import javax.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.io.OutputStream;
import java.math.BigDecimal;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@RestController
@RequestMapping("/api/analysis")
@RequiredArgsConstructor
public class DataAnalysisController {

    private final OrderMapper orderMapper;
    private final BikeMapper bikeMapper;
    private final UserMapper userMapper;
    private final StationMapper stationMapper;

    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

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
            BigDecimal totalRevenue = BigDecimal.ZERO;
            for (Order order : orders) {
                if (order.getDurationMinutes() != null) {
                    totalMinutes += order.getDurationMinutes();
                }
                if (order.getActualAmount() != null) {
                    totalRevenue = totalRevenue.add(order.getActualAmount());
                }
            }
            
            Map<String, Object> stat = new HashMap<>();
            stat.put("date", date.toString());
            stat.put("orderCount", orderCount);
            stat.put("totalMinutes", totalMinutes);
            stat.put("totalRevenue", totalRevenue);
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
            peak.put("hourNum", hour);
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
            status.put("locationDetail", station.getLocationDetail());
            status.put("status", station.getStatus());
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

    @GetMapping("/heat-prediction")
    public Result<Map<String, Object>> getHeatPrediction() {
        Map<String, Object> result = new HashMap<>();
        
        List<Map<String, Object>> historicalData = new ArrayList<>();
        List<Map<String, Object>> predictedData = new ArrayList<>();
        
        LocalDate today = LocalDate.now();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            Map<String, Object> dayData = predictDayHeat(date);
            historicalData.add(dayData);
        }
        
        for (int i = 1; i <= 7; i++) {
            LocalDate date = today.plusDays(i);
            Map<String, Object> dayData = predictDayHeat(date);
            predictedData.add(dayData);
        }
        
        List<Map<String, Object>> hourPredictions = new ArrayList<>();
        for (int hour = 6; hour <= 22; hour++) {
            Map<String, Object> hourData = predictHourHeat(hour);
            hourPredictions.add(hourData);
        }
        
        Map<String, Object> stationHeat = predictStationHeat();
        
        result.put("historicalData", historicalData);
        result.put("predictedData", predictedData);
        result.put("hourPredictions", hourPredictions);
        result.put("stationHeat", stationHeat);
        
        return Result.success(result);
    }

    private Map<String, Object> predictDayHeat(LocalDate date) {
        Map<String, Object> data = new HashMap<>();
        data.put("date", date.toString());
        
        int dayOfWeek = date.getDayOfWeek().getValue();
        int weekFactor = (dayOfWeek >= 1 && dayOfWeek <= 5) ? 100 : 60;
        
        Long avgOrders = calculateAverageOrders(dayOfWeek);
        Long predictedOrders = Math.round(avgOrders * weekFactor / 100.0);
        
        data.put("predictedOrders", predictedOrders);
        data.put("weekFactor", weekFactor);
        data.put("dayOfWeek", dayOfWeek);
        
        return data;
    }

    private Map<String, Object> predictHourHeat(int hour) {
        Map<String, Object> data = new HashMap<>();
        data.put("hour", hour + ":00");
        data.put("hourNum", hour);
        
        int heatLevel = calculateHeatLevel(hour);
        data.put("heatLevel", heatLevel);
        
        String heatDescription;
        switch (heatLevel) {
            case 1:
                heatDescription = "低峰";
                break;
            case 2:
                heatDescription = "平峰";
                break;
            case 3:
                heatDescription = "小高峰";
                break;
            case 4:
                heatDescription = "高峰";
                break;
            default:
                heatDescription = "平峰";
        }
        data.put("heatDescription", heatDescription);
        
        return data;
    }

    private int calculateHeatLevel(int hour) {
        if (hour >= 7 && hour <= 8) {
            return 4;
        } else if (hour >= 11 && hour <= 12) {
            return 3;
        } else if (hour >= 13 && hour <= 14) {
            return 2;
        } else if (hour >= 17 && hour <= 19) {
            return 4;
        } else if (hour >= 20 && hour <= 21) {
            return 2;
        } else {
            return 1;
        }
    }

    private Long calculateAverageOrders(int dayOfWeek) {
        long baseOrders = 50;
        if (dayOfWeek >= 1 && dayOfWeek <= 5) {
            baseOrders = 80;
        }
        return baseOrders;
    }

    private Map<String, Object> predictStationHeat() {
        Map<String, Object> result = new HashMap<>();
        
        List<Map<String, Object>> hotStations = new ArrayList<>();
        List<Map<String, Object>> coldStations = new ArrayList<>();
        
        List<Station> stations = stationMapper.selectList(new LambdaQueryWrapper<Station>()
                .eq(Station::getStatus, 1)
                .eq(Station::getDeleted, 0));
        
        for (Station station : stations) {
            Map<String, Object> stationData = new HashMap<>();
            stationData.put("stationId", station.getId());
            stationData.put("stationName", station.getStationName());
            stationData.put("stationCode", station.getStationCode());
            stationData.put("availableBikes", station.getAvailableBikes());
            stationData.put("availableSpots", station.getAvailableSpots());
            stationData.put("longitude", station.getLongitude());
            stationData.put("latitude", station.getLatitude());
            
            if (station.getStationName().contains("图书馆") || 
                station.getStationName().contains("教学楼") ||
                station.getStationName().contains("食堂")) {
                stationData.put("heatLevel", 4);
                stationData.put("heatDescription", "热门站点");
                stationData.put("predictedDemand", "高");
                hotStations.add(stationData);
            } else {
                stationData.put("heatLevel", 2);
                stationData.put("heatDescription", "普通站点");
                stationData.put("predictedDemand", "中");
                coldStations.add(stationData);
            }
        }
        
        result.put("hotStations", hotStations);
        result.put("coldStations", coldStations);
        
        return result;
    }

    @GetMapping("/export/orders")
    public void exportOrders(
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            HttpServletResponse response) throws IOException {
        
        LocalDateTime startTime = null;
        LocalDateTime endTime = null;
        
        if (startDate != null && !startDate.isEmpty()) {
            startTime = LocalDateTime.of(LocalDate.parse(startDate), LocalTime.MIN);
        }
        if (endDate != null && !endDate.isEmpty()) {
            endTime = LocalDateTime.of(LocalDate.parse(endDate), LocalTime.MAX);
        }
        
        List<Order> orders;
        if (startTime != null && endTime != null) {
            orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                    .between(Order::getCreatedTime, startTime, endTime)
                    .eq(Order::getDeleted, 0)
                    .orderByDesc(Order::getCreatedTime));
        } else {
            orders = orderMapper.selectList(new LambdaQueryWrapper<Order>()
                    .eq(Order::getDeleted, 0)
                    .orderByDesc(Order::getCreatedTime)
                    .last("LIMIT 1000"));
        }
        
        List<String[]> data = new ArrayList<>();
        data.add(new String[]{"订单编号", "用户名", "车辆编号", "借车站点", "还车站点", 
                "借车时间", "还车时间", "骑行时长(分钟)", "订单金额", "实付金额", "支付状态", "订单状态"});
        
        for (Order order : orders) {
            data.add(new String[]{
                    order.getOrderNo() != null ? order.getOrderNo() : "",
                    order.getUserName() != null ? order.getUserName() : "",
                    order.getBikeCode() != null ? order.getBikeCode() : "",
                    order.getStartStationName() != null ? order.getStartStationName() : "",
                    order.getEndStationName() != null ? order.getEndStationName() : "",
                    order.getStartTime() != null ? order.getStartTime().format(DATETIME_FORMATTER) : "",
                    order.getEndTime() != null ? order.getEndTime().format(DATETIME_FORMATTER) : "",
                    order.getDurationMinutes() != null ? order.getDurationMinutes().toString() : "",
                    order.getTotalAmount() != null ? order.getTotalAmount().toString() : "",
                    order.getActualAmount() != null ? order.getActualAmount().toString() : "",
                    getPayStatusName(order.getPayStatus()),
                    getOrderStatusName(order.getStatus())
            });
        }
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("订单统计数据_" + LocalDate.now().format(DATE_FORMATTER), StandardCharsets.UTF_8.toString())
                .replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        try (OutputStream out = response.getOutputStream()) {
            out.write(generateSimpleExcel(data));
            out.flush();
        }
    }

    @GetMapping("/export/stations")
    public void exportStations(HttpServletResponse response) throws IOException {
        List<Station> stations = stationMapper.selectList(new LambdaQueryWrapper<Station>()
                .eq(Station::getDeleted, 0)
                .orderByAsc(Station::getId));
        
        List<String[]> data = new ArrayList<>();
        data.add(new String[]{"站点编号", "站点名称", "详细位置", "经度", "纬度", 
                "总容量", "可用车辆", "空车位", "状态"});
        
        for (Station station : stations) {
            data.add(new String[]{
                    station.getStationCode() != null ? station.getStationCode() : "",
                    station.getStationName() != null ? station.getStationName() : "",
                    station.getLocationDetail() != null ? station.getLocationDetail() : "",
                    station.getLongitude() != null ? station.getLongitude().toString() : "",
                    station.getLatitude() != null ? station.getLatitude().toString() : "",
                    station.getTotalCapacity() != null ? station.getTotalCapacity().toString() : "",
                    station.getAvailableBikes() != null ? station.getAvailableBikes().toString() : "",
                    station.getAvailableSpots() != null ? station.getAvailableSpots().toString() : "",
                    station.getStatus() != null && station.getStatus() == 1 ? "开放" : "关闭"
            });
        }
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("站点统计数据_" + LocalDate.now().format(DATE_FORMATTER), StandardCharsets.UTF_8.toString())
                .replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        try (OutputStream out = response.getOutputStream()) {
            out.write(generateSimpleExcel(data));
            out.flush();
        }
    }

    @GetMapping("/export/bikes")
    public void exportBikes(HttpServletResponse response) throws IOException {
        List<Bike> bikes = bikeMapper.selectList(new LambdaQueryWrapper<Bike>()
                .eq(Bike::getDeleted, 0)
                .orderByAsc(Bike::getId));
        
        List<String[]> data = new ArrayList<>();
        data.add(new String[]{"车辆编号", "车辆类型", "品牌", "型号", "状态", 
                "当前站点", "总骑行次数", "总里程(km)"});
        
        for (Bike bike : bikes) {
            data.add(new String[]{
                    bike.getBikeCode() != null ? bike.getBikeCode() : "",
                    bike.getBikeType() != null ? bike.getBikeType() : "",
                    bike.getBrand() != null ? bike.getBrand() : "",
                    bike.getModel() != null ? bike.getModel() : "",
                    getBikeStatusName(bike.getStatus()),
                    bike.getCurrentStationName() != null ? bike.getCurrentStationName() : "",
                    bike.getTotalRides() != null ? bike.getTotalRides().toString() : "",
                    bike.getTotalDistance() != null ? bike.getTotalDistance().toString() : ""
            });
        }
        
        response.setContentType("application/vnd.openxmlformats-officedocument.spreadsheetml.sheet");
        response.setCharacterEncoding("utf-8");
        String fileName = URLEncoder.encode("车辆统计数据_" + LocalDate.now().format(DATE_FORMATTER), StandardCharsets.UTF_8.toString())
                .replaceAll("\\+", "%20");
        response.setHeader("Content-disposition", "attachment;filename*=utf-8''" + fileName + ".xlsx");
        
        try (OutputStream out = response.getOutputStream()) {
            out.write(generateSimpleExcel(data));
            out.flush();
        }
    }

    private byte[] generateSimpleExcel(List<String[]> data) {
        StringBuilder csvContent = new StringBuilder();
        for (String[] row : data) {
            csvContent.append(String.join(",", row)).append("\n");
        }
        return csvContent.toString().getBytes(StandardCharsets.UTF_8);
    }

    private String getPayStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "未支付";
            case 1: return "已支付";
            case 2: return "退款";
            default: return "未知";
        }
    }

    private String getOrderStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "进行中";
            case 1: return "已完成";
            case 2: return "已取消";
            case 3: return "异常";
            default: return "未知";
        }
    }

    private String getBikeStatusName(Integer status) {
        if (status == null) return "未知";
        switch (status) {
            case 0: return "可用";
            case 1: return "借出";
            case 2: return "维护中";
            case 3: return "故障";
            default: return "未知";
        }
    }
}
