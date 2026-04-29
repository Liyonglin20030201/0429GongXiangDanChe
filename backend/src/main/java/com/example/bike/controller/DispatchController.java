package com.example.bike.controller;

import com.example.bike.common.Result;
import com.example.bike.entity.DispatchTask;
import com.example.bike.service.DispatchService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/dispatch")
@RequiredArgsConstructor
public class DispatchController {

    private final DispatchService dispatchService;

    @GetMapping("/tasks")
    public Result<Map<String, Object>> getTasks(
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size,
            @RequestParam(required = false) Integer status,
            @RequestParam(required = false) Integer priority) {
        return dispatchService.getTasks(page, size, status, priority);
    }

    @GetMapping("/tasks/{id}")
    public Result<Map<String, Object>> getTaskDetail(@PathVariable Long id) {
        return dispatchService.getTaskDetail(id);
    }

    @GetMapping("/station-status")
    public Result<Map<String, Object>> getStationStatus() {
        return dispatchService.getStationStatus();
    }

    @GetMapping("/suggestions")
    public Result<Map<String, Object>> generateSuggestions() {
        return dispatchService.generateSuggestions();
    }

    @PostMapping("/tasks")
    public Result<Void> createTask(@RequestBody DispatchTask task) {
        return dispatchService.createTask(task);
    }

    @PutMapping("/tasks/{id}/assign")
    public Result<Void> assignTask(@PathVariable Long id, @RequestParam String assignedPerson) {
        return dispatchService.assignTask(id, assignedPerson);
    }

    @PutMapping("/tasks/{id}/start")
    public Result<Void> startTask(@PathVariable Long id, @RequestParam String operator) {
        return dispatchService.startTask(id, operator);
    }

    @PutMapping("/tasks/{id}/complete")
    public Result<Void> completeTask(@PathVariable Long id, 
                                   @RequestParam String operator,
                                   @RequestParam Integer bikeCount,
                                   @RequestParam Integer beforeSourceBikes,
                                   @RequestParam Integer afterSourceBikes,
                                   @RequestParam Integer beforeTargetBikes,
                                   @RequestParam Integer afterTargetBikes,
                                   @RequestParam String remarks) {
        return dispatchService.completeTask(id, operator, bikeCount, beforeSourceBikes, 
                                         afterSourceBikes, beforeTargetBikes, afterTargetBikes, remarks);
    }

    @PutMapping("/tasks/{id}/cancel")
    public Result<Void> cancelTask(@PathVariable Long id, 
                                 @RequestParam String operator,
                                 @RequestParam String remarks) {
        return dispatchService.cancelTask(id, operator, remarks);
    }

    @GetMapping("/tasks/{id}/records")
    public Result<Map<String, Object>> getTaskRecords(@PathVariable Long id) {
        return dispatchService.getTaskRecords(id);
    }

    @GetMapping("/stats/daily")
    public Result<Map<String, Object>> getDailyStats() {
        return dispatchService.getDailyStats();
    }
}