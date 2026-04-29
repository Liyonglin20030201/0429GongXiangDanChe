package com.example.bike.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.bike.entity.UserPoints;
import com.example.bike.entity.PointRecords;
import com.example.bike.common.Result;

import java.util.List;
import java.util.Map;

public interface PointsService extends IService<UserPoints> {
    Result<Map<String, Object>> getPointsInfo(Long userId);
    Result<Map<String, Object>> getPointRecords(Long userId, int page, int size);
    Result<Void> addPoints(Long userId, Integer points, String description, Long relatedId);
    Result<Void> usePoints(Long userId, Integer points, String description, Long relatedId);
    Result<Void> exchangeCoupon(Long userId, Long couponId);
    UserPoints getUserPoints(Long userId);
}