package com.example.bike.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.bike.entity.Bike;
import com.example.bike.mapper.BikeMapper;
import com.example.bike.service.BikeService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import java.util.List;

@Service
public class BikeServiceImpl extends ServiceImpl<BikeMapper, Bike> implements BikeService {

    @Override
    public Page<Bike> pageBikes(Integer page, Integer size, String bikeCode, Integer status, Long stationId) {
        Page<Bike> pageParam = new Page<>(page != null ? page : 1, size != null ? size : 10);
        
        LambdaQueryWrapper<Bike> wrapper = new LambdaQueryWrapper<>();
        
        if (StringUtils.hasText(bikeCode)) {
            wrapper.like(Bike::getBikeCode, bikeCode);
        }
        if (status != null) {
            wrapper.eq(Bike::getStatus, status);
        }
        if (stationId != null) {
            wrapper.eq(Bike::getCurrentStationId, stationId);
        }
        
        wrapper.orderByDesc(Bike::getCreatedTime);
        
        return this.page(pageParam, wrapper);
    }

    @Override
    public List<Bike> getAvailableBikesByStation(Long stationId) {
        return this.list(new LambdaQueryWrapper<Bike>()
                .eq(Bike::getCurrentStationId, stationId)
                .eq(Bike::getStatus, 0)
                .eq(Bike::getDeleted, 0)
                .orderByAsc(Bike::getId));
    }

    @Override
    public Bike getByCode(String bikeCode) {
        return this.getOne(new LambdaQueryWrapper<Bike>()
                .eq(Bike::getBikeCode, bikeCode)
                .eq(Bike::getDeleted, 0));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean updateStatus(Long bikeId, Integer status) {
        return this.update(new LambdaUpdateWrapper<Bike>()
                .eq(Bike::getId, bikeId)
                .set(Bike::getStatus, status));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean assignToStation(Long bikeId, Long stationId) {
        return this.update(new LambdaUpdateWrapper<Bike>()
                .eq(Bike::getId, bikeId)
                .set(Bike::getCurrentStationId, stationId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public boolean removeFromStation(Long bikeId) {
        return this.update(new LambdaUpdateWrapper<Bike>()
                .eq(Bike::getId, bikeId)
                .set(Bike::getCurrentStationId, null));
    }
}
