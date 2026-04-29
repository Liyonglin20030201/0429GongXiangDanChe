package com.example.bike.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.example.bike.common.PageResult;
import com.example.bike.common.Result;
import com.example.bike.entity.Station;
import com.example.bike.service.StationService;
import com.example.bike.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/stations")
@RequiredArgsConstructor
public class StationController {

    private final StationService stationService;
    private final JwtUtil jwtUtil;

    @GetMapping
    public Result<PageResult<Station>> pageStations(
            @RequestParam(required = false, defaultValue = "1") Integer page,
            @RequestParam(required = false, defaultValue = "10") Integer size,
            @RequestParam(required = false) String stationName,
            @RequestParam(required = false) String stationCode,
            @RequestParam(required = false) Integer status) {
        
        Page<Station> stationPage = stationService.pageStations(page, size, stationName, stationCode, status);
        
        PageResult<Station> result = PageResult.of(
                stationPage.getTotal(),
                stationPage.getRecords(),
                stationPage.getCurrent(),
                stationPage.getSize()
        );
        
        return Result.success(result);
    }

    @GetMapping("/all")
    public Result<List<Station>> listAllStations() {
        List<Station> stations = stationService.list();
        return Result.success(stations);
    }

    @GetMapping("/available")
    public Result<List<Station>> listAvailableStations() {
        List<Station> stations = stationService.listAvailableStations();
        return Result.success(stations);
    }

    @GetMapping("/{id}")
    public Result<Station> getStationById(@PathVariable Long id) {
        Station station = stationService.getById(id);
        if (station == null) {
            return Result.error("站点不存在");
        }
        return Result.success(station);
    }

    @PostMapping
    public Result<Station> createStation(@RequestBody Station station) {
        stationService.save(station);
        return Result.success("创建成功", station);
    }

    @PutMapping("/{id}")
    public Result<Station> updateStation(@PathVariable Long id, @RequestBody Station station) {
        Station existingStation = stationService.getById(id);
        if (existingStation == null) {
            return Result.error("站点不存在");
        }
        
        station.setId(id);
        stationService.updateById(station);
        
        return Result.success("更新成功", stationService.getById(id));
    }

    @PutMapping("/{id}/status")
    public Result<String> updateStationStatus(@PathVariable Long id, @RequestBody Map<String, Integer> statusForm) {
        Integer status = statusForm.get("status");
        if (status == null) {
            return Result.error("状态不能为空");
        }
        
        Station station = stationService.getById(id);
        if (station == null) {
            return Result.error("站点不存在");
        }
        
        station.setStatus(status);
        stationService.updateById(station);
        
        return Result.success("状态更新成功");
    }

    @DeleteMapping("/{id}")
    public Result<String> deleteStation(@PathVariable Long id) {
        Station station = stationService.getById(id);
        if (station == null) {
            return Result.error("站点不存在");
        }
        
        stationService.removeById(id);
        return Result.success("删除成功");
    }
}
