package com.example.bike.controller;

import com.example.bike.common.Result;
import com.example.bike.entity.PointRule;
import com.example.bike.service.PointRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/point-rules")
@RequiredArgsConstructor
public class PointRuleController {

    private final PointRuleService pointRuleService;

    @GetMapping("/list")
    public Result<Map<String, Object>> getPointRules() {
        return pointRuleService.getPointRules();
    }

    @GetMapping("/current")
    public Result<PointRule> getCurrentRule() {
        return pointRuleService.getCurrentRule();
    }

    @PostMapping
    public Result<Void> updateRule(@RequestBody PointRule rule) {
        return pointRuleService.updateRule(rule);
    }

    @PutMapping("/enable/{id}")
    public Result<Void> enableRule(@PathVariable Long id) {
        return pointRuleService.enableRule(id);
    }
}