package com.example.bike.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.bike.entity.Bike;

import java.util.List;

public interface BikeService extends IService<Bike> {

    Page<Bike> pageBikes(Integer page, Integer size, String bikeCode, Integer status, Long stationId);

    List<Bike> getAvailableBikesByStation(Long stationId);

    Bike getByCode(String bikeCode);

    boolean updateStatus(Long bikeId, Integer status);

    boolean assignToStation(Long bikeId, Long stationId);

    boolean removeFromStation(Long bikeId);
}
