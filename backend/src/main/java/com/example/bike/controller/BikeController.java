package com.example.bike.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bike.common.PageResult;
import com.example.bike.common.Result;
import com.example.bike.entity.Bike;
import com.example.bike.entity.Station;
import com.example.bike.service.BikeService;
import com.example.bike.service.StationService;
import com.example.bike.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/bikes")
@RequiredArgsConstructor
public class BikeController {

    private final BikeService bikeService;
    private final StationService stationService;
    private final JwtUtil jwtUtil;

    @GetMapping
    public Result<PageResult<Bike>> pageBikes(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false) String bikeCode,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Long stationId) {
        
        Page<Bike> bikePage = bikeService.pageBikes(page, size, bikeCode, status, stationId);
        
        for (Bike bike : bikePage.getRecords()) {
            if (bike.getCurrentStationId() != null) {
                Station station = stationService.getById(bike.getCurrentStationId());
                if (station != null) {
                    bike.setCurrentStationName(station.getStationName());
                }
            }
        }
        
        PageResult<Bike> result = PageResult.of(
                bikePage.getTotal(),
                bikePage.getRecords(),
                bikePage.getCurrent(),
                bikePage.getSize()
        );
        
        return Result.success(result);
    }

    @GetMapping("/{id}")
    public Result<Bike> getBikeById(@PathVariable Long id) {
        Bike bike = bikeService.getById(id);
        if (bike == null) {
            return Result.error("车辆不存在");
        }
        
        if (bike.getCurrentStationId() != null) {
            Station station = stationService.getById(bike.getCurrentStationId());
            if (station != null) {
                bike.setCurrentStationName(station.getStationName());
            }
        }
        
        return Result.success(bike);
    }

    @GetMapping("/code/{bikeCode}")
    public Result<Bike> getBikeByCode(@PathVariable String bikeCode) {
        Bike bike = bikeService.getByCode(bikeCode);
        if (bike == null) {
            return Result.error("车辆不存在");
        }
        
        if (bike.getCurrentStationId() != null) {
            Station station = stationService.getById(bike.getCurrentStationId());
            if (station != null) {
                bike.setCurrentStationName(station.getStationName());
            }
        }
        
        return Result.success(bike);
    }

    @GetMapping("/station/{stationId}/available")
    public Result<List<Bike>> getAvailableBikesByStation(@PathVariable Long stationId) {
        List<Bike> bikes = bikeService.getAvailableBikesByStation(stationId);
        return Result.success(bikes);
    }

    @PostMapping
    public Result<Bike> createBike(@RequestBody Bike bike) {
        if (bikeService.getByCode(bike.getBikeCode()) != null) {
            return Result.error("车辆编号已存在");
        }
        
        bike.setStatus(0);
        bikeService.save(bike);
        
        return Result.success("创建成功", bike);
    }

    @PutMapping("/{id}")
    public Result<Bike> updateBike(@PathVariable Long id, @RequestBody Bike bike) {
        Bike existingBike = bikeService.getById(id);
        if (existingBike == null) {
            return Result.error("车辆不存在");
        }
        
        bike.setId(id);
        bikeService.updateById(bike);
        
        return Result.success("更新成功", bikeService.getById(id));
    }

    @PutMapping("/{id}/status")
    public Result<String> updateBikeStatus(@PathVariable Long id, @RequestBody Map<String, Integer> statusForm) {
        Integer status = statusForm.get("status");
        if (status == null) {
            return Result.error("状态不能为空");
        }
        
        boolean success = bikeService.updateStatus(id, status);
        if (success) {
            return Result.success("状态更新成功");
        }
        return Result.error("状态更新失败");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteBike(@PathVariable Long id) {
        Bike bike = bikeService.getById(id);
        if (bike == null) {
            return Result.error("车辆不存在");
        }
        
        bikeService.removeById(id);
        return Result.success("删除成功");
    }

    private boolean isAdmin(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        
        if (token == null || !jwtUtil.validateToken(token)) {
            return false;
        }
        
        return jwtUtil.isAdminToken(token);
    }
}
