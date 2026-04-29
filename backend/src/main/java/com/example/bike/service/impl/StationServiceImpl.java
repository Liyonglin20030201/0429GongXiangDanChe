package com.example.bike.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.bike.entity.Station;
import com.example.bike.mapper.StationMapper;
import com.example.bike.service.StationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class StationServiceImpl extends ServiceImpl<StationMapper, Station> implements StationService {

    @Override
    public Page<Station> pageStations(Integer page, Integer size, String stationName, String stationCode, Integer status) {
        Page<Station> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        
        LambdaQueryWrapper<Station> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(stationName)) {
            wrapper.like(Station::getStationName, stationName);
        }
        if (StringUtils.hasText(stationCode)) {
            wrapper.like(Station::getStationCode, stationCode);
        }
        if (status != null) {
            wrapper.eq(Station::getStatus, status);
        }
        
        wrapper.orderByDesc(Station::getCreatedTime);
        
        return this.page(pageParam, wrapper);
    }

    @Override
    public List<Station> listAvailableStations() {
        return this.list(new LambdaQueryWrapper<Station>()
                .eq(Station::getStatus, 1)
                .eq(Station::getDeleted, 0)
                .orderByAsc(Station::getId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAvailableBikes(Long stationId, int delta) {
        Station station = this.getById(stationId);
        if (station == null) {
            return false;
        }
        
        int newAvailable = (station.getAvailableBikes() != null ? station.getAvailableBikes() : 0) + delta;
        if (newAvailable < 0) {
            newAvailable = 0;
        }
        
        return this.update(new LambdaUpdateWrapper<Station>()
                .eq(Station::getId, stationId)
                .set(Station::getAvailableBikes, newAvailable));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateAvailableSpots(Long stationId, int delta) {
        Station station = this.getById(stationId);
        if (station == null) {
            return false;
        }
        
        int newAvailable = (station.getAvailableSpots() != null ? station.getAvailableSpots() : 0) + delta;
        if (newAvailable < 0) {
            newAvailable = 0;
        }
        if (newAvailable > station.getTotalCapacity()) {
            newAvailable = station.getTotalCapacity();
        }
        
        return this.update(new LambdaUpdateWrapper<Station>()
                .eq(Station::getId, stationId)
                .set(Station::getAvailableSpots, newAvailable));
    }
}
