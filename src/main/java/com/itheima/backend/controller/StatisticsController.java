package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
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
     * 获取周统计数据 (柱状图)
     */
    @GetMapping("/weekly")
    public Result<List<Map<String, Object>>> getWeekly(@RequestAttribute("userId") Long userId) {
        List<Map<String, Object>> data = service.getWeeklyStats(userId);
        return Result.success(data);
    }

    /**
     * 获取数据看板概览 (KPI卡片)
     */
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview(@RequestAttribute("userId") Long userId) {
        Map<String, Object> overview = service.getUserOverviewStats(userId);
        return Result.success(overview);
    }

    /**
     * 获取阅读书籍分布 (环形图)
     */
    @GetMapping("/distribution")
    public Result<List<Map<String, Object>>> getDistribution(@RequestAttribute("userId") Long userId) {
        List<Map<String, Object>> distribution = service.getBookDurationDistribution(userId);
        return Result.success(distribution);
    }

    /**
     * 上报阅读心跳 (每分钟调用一次)
     */
    @PostMapping("/tick")
    public Result<Void> tick(@RequestBody Map<String, Object> params,
                             @RequestAttribute("userId") Long userId) {
        Integer duration = (Integer) params.getOrDefault("durationMinutes", 1);

        // 尝试获取前端传来的 bookId，如果没有传则默认为 0（表示未知书籍）
        Long bookId = 0L;
        if (params.containsKey("bookId")) {
            bookId = Long.valueOf(params.get("bookId").toString());
        }

        service.recordTick(userId, bookId, duration);
        return Result.success();
    }
}