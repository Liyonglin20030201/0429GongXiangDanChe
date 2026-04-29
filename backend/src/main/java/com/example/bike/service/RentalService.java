package com.example.bike.service;

import com.example.bike.entity.Order;

public interface RentalService {

    Order rentBike(Long userId, String bikeCode, Long stationId);

    Order returnBike(Long orderId, Long stationId, Integer pointsToDeduct);

    Order getActiveOrder(Long userId);

    boolean reportAbnormal(Long userId, Long orderId, Long bikeId, Integer abnormalType, String description, String imageUrls);
}
