package com.example.bike.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.bike.entity.DispatchTask;
import com.example.bike.entity.DispatchRecord;
import com.example.bike.common.Result;

import java.util.List;
import java.util.Map;

public interface DispatchService extends IService<DispatchTask> {
    Result<Map<String, Object>> getTasks(int page, int size, Integer status, Integer priority);
    Result<Map<String, Object>> getTaskDetail(Long id);
    Result<Map<String, Object>> getStationStatus();
    Result<Map<String, Object>> generateSuggestions();
    Result<Void> createTask(DispatchTask task);
    Result<Void> assignTask(Long id, String assignedPerson);
    Result<Void> startTask(Long id, String operator);
    Result<Void> completeTask(Long id, String operator, Integer bikeCount, 
                             Integer beforeSourceBikes, Integer afterSourceBikes,
                             Integer beforeTargetBikes, Integer afterTargetBikes, String remarks);
    Result<Void> cancelTask(Long id, String operator, String remarks);
    Result<Map<String, Object>> getTaskRecords(Long taskId);
    Result<Map<String, Object>> getDailyStats();
}