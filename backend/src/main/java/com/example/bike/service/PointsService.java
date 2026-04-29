package com.example.bike.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.bike.entity.UserPoints;
import com.example.bike.entity.PointRecords;
import com.example.bike.common.Result;

import java.util.List;
import java.util.Map;

public interface PointsService extends IService<UserPoints> {
    Result<Map<String, Object>> getPointsInfo();
    Result<Map<String, Object>> getPointRecords(int page, int size);
    Result<Void> addPoints(Integer points, String description, Long relatedId);
    Result<Void> usePoints(Integer points, String description, Long relatedId);
    Result<Void> exchangeCoupon(Long couponId);
    UserPoints getUserPoints(Long userId);
}