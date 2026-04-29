package com.example.bike.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.example.bike.entity.PointRule;
import com.example.bike.common.Result;

import java.util.Map;

public interface PointRuleService extends IService<PointRule> {
    Result<Map<String, Object>> getPointRules();
    Result<PointRule> getCurrentRule();
    Result<Void> updateRule(PointRule rule);
    Result<Void> enableRule(Long id);
}