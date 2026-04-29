package com.example.bike.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.bike.common.Result;
import com.example.bike.entity.DispatchRecord;
import com.example.bike.entity.DispatchTask;
import com.example.bike.entity.Station;
import com.example.bike.mapper.DispatchRecordMapper;
import com.example.bike.mapper.DispatchTaskMapper;
import com.example.bike.mapper.StationMapper;
import com.example.bike.service.DispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class DispatchServiceImpl extends ServiceImpl<DispatchTaskMapper, DispatchTask> implements DispatchService {

    private final DispatchTaskMapper dispatchTaskMapper;
    private final DispatchRecordMapper dispatchRecordMapper;
    private final StationMapper stationMapper;

    @Override
    public Result<Map<String, Object>> getTasks(int page, int size, Integer status, Integer priority) {
        Page<DispatchTask> taskPage = new Page<>(page, size);
        LambdaQueryWrapper<DispatchTask> queryWrapper = new LambdaQueryWrapper<DispatchTask>()
                .eq(DispatchTask::getDeleted, 0);
        
        if (status != null) {
            queryWrapper.eq(DispatchTask::getStatus, status);
        }
        if (priority != null) {
            queryWrapper.eq(DispatchTask::getPriority, priority);
        }
        
        IPage<DispatchTask> result = dispatchTaskMapper.selectPage(taskPage, queryWrapper.orderByDesc(DispatchTask::getCreatedTime));
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> getTaskDetail(Long id) {
        DispatchTask task = dispatchTaskMapper.selectById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        
        List<DispatchRecord> records = dispatchRecordMapper.selectByTaskId(id);
        
        Map<String, Object> data = new HashMap<>();
        data.put("task", task);
        data.put("records", records);
        
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> getStationStatus() {
        List<Station> stations = stationMapper.selectList(new LambdaQueryWrapper<Station>()
                .eq(Station::getStatus, 1)
                .eq(Station::getDeleted, 0));
        
        List<Map<String, Object>> stationStatusList = stations.stream().map(station -> {
            Map<String, Object> status = new HashMap<>();
            status.put("stationId", station.getId());
            status.put("stationName", station.getStationName());
            status.put("stationCode", station.getStationCode());
            status.put("totalCapacity", station.getTotalCapacity());
            status.put("availableBikes", station.getAvailableBikes());
            status.put("availableSpots", station.getAvailableSpots());
            status.put("bikeRate", station.getTotalCapacity() > 0 ? 
                    (double) station.getAvailableBikes() / station.getTotalCapacity() : 0);
            status.put("spotRate", station.getTotalCapacity() > 0 ? 
                    (double) station.getAvailableSpots() / station.getTotalCapacity() : 0);
            return status;
        }).collect(Collectors.toList());
        
        Map<String, Object> data = new HashMap<>();
        data.put("stations", stationStatusList);
        
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> generateSuggestions() {
        List<Station> stations = stationMapper.selectList(new LambdaQueryWrapper<Station>()
                .eq(Station::getStatus, 1)
                .eq(Station::getDeleted, 0));
        
        List<Station> oversupplyStations = stations.stream()
                .filter(s -> s.getAvailableBikes() > s.getTotalCapacity() * 0.8)
                .collect(Collectors.toList());
        
        List<Station> undersupplyStations = stations.stream()
                .filter(s -> s.getAvailableBikes() < s.getTotalCapacity() * 0.2)
                .collect(Collectors.toList());
        
        List<Map<String, Object>> suggestions = new ArrayList<>();
        
        for (Station oversupply : oversupplyStations) {
            for (Station undersupply : undersupplyStations) {
                if (!oversupply.getId().equals(undersupply.getId())) {
                    Map<String, Object> suggestion = new HashMap<>();
                    suggestion.put("sourceStationId", oversupply.getId());
                    suggestion.put("sourceStationName", oversupply.getStationName());
                    suggestion.put("sourceBikeCount", oversupply.getAvailableBikes());
                    suggestion.put("targetStationId", undersupply.getId());
                    suggestion.put("targetStationName", undersupply.getStationName());
                    suggestion.put("targetBikeCount", undersupply.getAvailableBikes());
                    suggestion.put("suggestedCount", Math.min(
                            oversupply.getAvailableBikes() - oversupply.getTotalCapacity() / 2,
                            undersupply.getTotalCapacity() - undersupply.getAvailableBikes()
                    ));
                    suggestions.add(suggestion);
                }
            }
        }
        
        Map<String, Object> data = new HashMap<>();
        data.put("suggestions", suggestions);
        data.put("oversupplyCount", oversupplyStations.size());
        data.put("undersupplyCount", undersupplyStations.size());
        
        return Result.success(data);
    }

    @Override
    @Transactional
    public Result<Void> createTask(DispatchTask task) {
        task.setTaskCode("TASK" + System.currentTimeMillis());
        task.setStatus(0);
        task.setDeleted(0);
        dispatchTaskMapper.insert(task);
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> assignTask(Long id, String assignedPerson) {
        DispatchTask task = dispatchTaskMapper.selectById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        
        task.setAssignedPerson(assignedPerson);
        dispatchTaskMapper.updateById(task);
        
        DispatchRecord record = new DispatchRecord();
        record.setTaskId(id);
        record.setTaskCode(task.getTaskCode());
        record.setOperator(assignedPerson);
        record.setAction("分配任务");
        record.setRemarks("任务分配给" + assignedPerson);
        record.setDeleted(0);
        dispatchRecordMapper.insert(record);
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> startTask(Long id, String operator) {
        DispatchTask task = dispatchTaskMapper.selectById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        
        if (task.getStatus() != 0) {
            return Result.error("任务状态不正确");
        }
        
        task.setStatus(1);
        task.setStartTime(LocalDateTime.now());
        dispatchTaskMapper.updateById(task);
        
        DispatchRecord record = new DispatchRecord();
        record.setTaskId(id);
        record.setTaskCode(task.getTaskCode());
        record.setOperator(operator);
        record.setAction("开始执行");
        record.setRemarks(operator + "开始执行任务");
        record.setDeleted(0);
        dispatchRecordMapper.insert(record);
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> completeTask(Long id, String operator, Integer bikeCount, 
                                   Integer beforeSourceBikes, Integer afterSourceBikes,
                                   Integer beforeTargetBikes, Integer afterTargetBikes, String remarks) {
        DispatchTask task = dispatchTaskMapper.selectById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        
        if (task.getStatus() != 1) {
            return Result.error("任务状态不正确");
        }
        
        task.setStatus(2);
        task.setEndTime(LocalDateTime.now());
        dispatchTaskMapper.updateById(task);
        
        DispatchRecord record = new DispatchRecord();
        record.setTaskId(id);
        record.setTaskCode(task.getTaskCode());
        record.setOperator(operator);
        record.setAction("完成任务");
        record.setBikeCount(bikeCount);
        record.setBeforeSourceBikes(beforeSourceBikes);
        record.setAfterSourceBikes(afterSourceBikes);
        record.setBeforeTargetBikes(beforeTargetBikes);
        record.setAfterTargetBikes(afterTargetBikes);
        record.setRemarks(remarks);
        record.setDeleted(0);
        dispatchRecordMapper.insert(record);
        
        if (task.getSourceStationId() != null) {
            Station sourceStation = stationMapper.selectById(task.getSourceStationId());
            if (sourceStation != null) {
                sourceStation.setAvailableBikes(afterSourceBikes);
                sourceStation.setAvailableSpots(sourceStation.getTotalCapacity() - afterSourceBikes);
                stationMapper.updateById(sourceStation);
            }
        }
        
        if (task.getTargetStationId() != null) {
            Station targetStation = stationMapper.selectById(task.getTargetStationId());
            if (targetStation != null) {
                targetStation.setAvailableBikes(afterTargetBikes);
                targetStation.setAvailableSpots(targetStation.getTotalCapacity() - afterTargetBikes);
                stationMapper.updateById(targetStation);
            }
        }
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> cancelTask(Long id, String operator, String remarks) {
        DispatchTask task = dispatchTaskMapper.selectById(id);
        if (task == null) {
            return Result.error("任务不存在");
        }
        
        if (task.getStatus() == 2) {
            return Result.error("任务已完成，无法取消");
        }
        
        task.setStatus(3);
        dispatchTaskMapper.updateById(task);
        
        DispatchRecord record = new DispatchRecord();
        record.setTaskId(id);
        record.setTaskCode(task.getTaskCode());
        record.setOperator(operator);
        record.setAction("取消任务");
        record.setRemarks(remarks);
        record.setDeleted(0);
        dispatchRecordMapper.insert(record);
        
        return Result.success();
    }

    @Override
    public Result<Map<String, Object>> getTaskRecords(Long taskId) {
        List<DispatchRecord> records = dispatchRecordMapper.selectByTaskId(taskId);
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", records);
        
        return Result.success(data);
    }

    @Override
    public Result<Map<String, Object>> getDailyStats() {
        Map<String, Object> data = new HashMap<>();
        
        // 今日统计
        LocalDate today = LocalDate.now();
        LocalDateTime startOfDay = LocalDateTime.of(today, LocalTime.MIN);
        LocalDateTime endOfDay = LocalDateTime.of(today, LocalTime.MAX);
        
        List<DispatchTask> allTasks = dispatchTaskMapper.selectList(new LambdaQueryWrapper<DispatchTask>()
                .eq(DispatchTask::getDeleted, 0)
                .between(DispatchTask::getCreatedTime, startOfDay, endOfDay));
        
        List<DispatchTask> completedTasks = dispatchTaskMapper.selectList(new LambdaQueryWrapper<DispatchTask>()
                .eq(DispatchTask::getStatus, 2)
                .eq(DispatchTask::getDeleted, 0)
                .between(DispatchTask::getEndTime, startOfDay, endOfDay));
        
        int totalTasks = allTasks.size();
        int completedCount = completedTasks.size();
        double completionRate = totalTasks > 0 ? (double) completedCount / totalTasks * 100 : 0;
        
        int totalBikesDispatched = completedTasks.stream()
                .mapToInt(DispatchTask::getBikeCount)
                .sum();
        
        data.put("totalTasks", totalTasks);
        data.put("completedTasks", completedCount);
        data.put("completionRate", completionRate);
        data.put("totalBikesDispatched", totalBikesDispatched);
        
        // 近7天趋势数据
        List<Map<String, Object>> weeklyTrend = new ArrayList<>();
        for (int i = 6; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            LocalDateTime dayStart = LocalDateTime.of(date, LocalTime.MIN);
            LocalDateTime dayEnd = LocalDateTime.of(date, LocalTime.MAX);
            
            List<DispatchTask> dayAllTasks = dispatchTaskMapper.selectList(new LambdaQueryWrapper<DispatchTask>()
                    .eq(DispatchTask::getDeleted, 0)
                    .between(DispatchTask::getCreatedTime, dayStart, dayEnd));
            
            List<DispatchTask> dayCompletedTasks = dispatchTaskMapper.selectList(new LambdaQueryWrapper<DispatchTask>()
                    .eq(DispatchTask::getStatus, 2)
                    .eq(DispatchTask::getDeleted, 0)
                    .between(DispatchTask::getEndTime, dayStart, dayEnd));
            
            int dayTotalTasks = dayAllTasks.size();
            int dayCompletedCount = dayCompletedTasks.size();
            double dayCompletionRate = dayTotalTasks > 0 ? (double) dayCompletedCount / dayTotalTasks * 100 : 0;
            
            Map<String, Object> dayData = new HashMap<>();
            dayData.put("date", date.toString());
            dayData.put("totalTasks", dayTotalTasks);
            dayData.put("completedTasks", dayCompletedCount);
            dayData.put("completionRate", dayCompletionRate);
            weeklyTrend.add(dayData);
        }
        
        data.put("weeklyTrend", weeklyTrend);
        
        return Result.success(data);
    }
}