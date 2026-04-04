package com.example.learningcheckin.controller;

import com.example.learningcheckin.annotation.RateLimit;
import com.example.learningcheckin.common.Result;
import com.example.learningcheckin.dto.TrendPointDTO;
import com.example.learningcheckin.entity.PointsRecord;
import com.example.learningcheckin.service.IPointsService;
import com.example.learningcheckin.utils.SecurityUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 积分控制器 - 处理积分记录查询、积分趋势分析
 */
@RestController
@RequestMapping("/api/points")
@CrossOrigin
public class PointsController {

    @Autowired
    private IPointsService pointsService;

    /**
     * 获取积分记录
     */
    @GetMapping("/log")
    @RateLimit(key = "points:log", time = 10, count = 20, limitType = RateLimit.LimitType.USER)
    public Result<List<PointsRecord>> getPointsLog() {
        Long userId = SecurityUtils.getCurrentUserId();
        return Result.success(pointsService.getPointsLog(userId));
    }

    /**
     * 获取积分趋势（最近N天）
     */
    @GetMapping("/trend")
    @RateLimit(key = "points:trend", time = 10, count = 20, limitType = RateLimit.LimitType.USER)
    public Result<List<TrendPointDTO>> getPointsTrend(
            @RequestParam(defaultValue = "7") Integer days) {
        Long userId = SecurityUtils.getCurrentUserId();
        
        // 限制查询天数范围
        if (days < 1) {
            days = 7;
        } else if (days > 90) {
            days = 90; // 最多查询90天
        }
        
        return Result.success(pointsService.getPointsTrend(userId, days));
    }
}
