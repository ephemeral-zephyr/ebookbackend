package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.entity.UserReadDuration;
import com.itheima.backend.service.StatisticsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/statistics")
@CrossOrigin
public class StatisticsController {

    @Autowired
    private StatisticsService service;

    /**
     * 获取周统计数据
     * GET /api/statistics/weekly
     */
    @GetMapping("/weekly")
    public Result<List<UserReadDuration>> getWeekly(@RequestAttribute("userId") Long userId) {
        List<UserReadDuration> data = service.getWeeklyStats(userId);
        return Result.success(data);
    }

    /**
     * 上报阅读心跳 (每分钟调用一次)
     * POST /api/statistics/tick
     */
    @PostMapping("/tick")
    public Result<Void> tick(@RequestBody Map<String, Object> params,
                             @RequestAttribute("userId") Long userId) {
        // 前端传 { "durationMinutes": 1 }
        Integer duration = (Integer) params.getOrDefault("durationMinutes", 1);
        service.recordTick(userId, duration);
        return Result.success();
    }
}