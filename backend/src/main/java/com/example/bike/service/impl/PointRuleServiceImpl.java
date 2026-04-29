package com.example.bike.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.example.bike.common.Result;
import com.example.bike.entity.PointRule;
import com.example.bike.mapper.PointRuleMapper;
import com.example.bike.service.PointRuleService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class PointRuleServiceImpl extends ServiceImpl<PointRuleMapper, PointRule> implements PointRuleService {

    private final PointRuleMapper pointRuleMapper;

    @Override
    public Result<Map<String, Object>> getPointRules() {
        Page<PointRule> page = new Page<>(1, 10);
        IPage<PointRule> result = pointRuleMapper.selectPage(page, 
            new LambdaQueryWrapper<PointRule>()
                .eq(PointRule::getDeleted, 0)
                .orderByDesc(PointRule::getStatus)
                .orderByDesc(PointRule::getUpdatedTime)
        );
        
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        
        return Result.success(data);
    }

    @Override
    public Result<PointRule> getCurrentRule() {
        PointRule rule = pointRuleMapper.selectOne(
            new LambdaQueryWrapper<PointRule>()
                .eq(PointRule::getStatus, 1)
                .eq(PointRule::getDeleted, 0)
                .orderByDesc(PointRule::getId)
                .last("LIMIT 1")
        );
        
        if (rule == null) {
            // 如果没有启用的规则，返回默认规则
            rule = new PointRule();
            rule.setRidePoints(5);
            rule.setCouponExchangePoints(100);
            rule.setPointsToAmount(java.math.BigDecimal.valueOf(0.1));
            rule.setMaxDeductionPercent(30);
        }
        
        return Result.success(rule);
    }

    @Override
    @Transactional
    public Result<Void> updateRule(PointRule rule) {
        if (rule.getId() != null) {
            // 禁用其他规则
            pointRuleMapper.update(null, 
                new LambdaUpdateWrapper<PointRule>()
                    .ne(PointRule::getId, rule.getId())
                    .set(PointRule::getStatus, 0)
            );
            
            // 更新当前规则
            pointRuleMapper.updateById(rule);
        } else {
            // 禁用所有规则
            pointRuleMapper.update(null, 
                new LambdaUpdateWrapper<PointRule>()
                    .set(PointRule::getStatus, 0)
            );
            
            // 创建新规则
            rule.setStatus(1);
            rule.setDeleted(0);
            pointRuleMapper.insert(rule);
        }
        
        return Result.success();
    }

    @Override
    @Transactional
    public Result<Void> enableRule(Long id) {
        // 禁用所有规则
        pointRuleMapper.update(null, 
            new LambdaUpdateWrapper<PointRule>()
                .set(PointRule::getStatus, 0)
        );
        
        // 启用指定规则
        PointRule rule = pointRuleMapper.selectById(id);
        if (rule != null) {
            rule.setStatus(1);
            pointRuleMapper.updateById(rule);
        }
        
        return Result.success();
    }
}