package com.example.bike.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.IService;
import com.example.bike.entity.Station;

import java.util.List;

public interface StationService extends IService<Station> {

    Page<Station> pageStations(Integer page, Integer size, String stationName, String stationCode, Integer status);

    List<Station> listAvailableStations();

    boolean updateAvailableBikes(Long stationId, int delta);

    boolean updateAvailableSpots(Long stationId, int delta);
}
