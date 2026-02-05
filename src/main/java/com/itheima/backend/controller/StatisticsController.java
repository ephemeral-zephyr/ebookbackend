package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.entity.User;
import com.itheima.backend.entity.UserReadDuration;
import com.itheima.backend.repository.UserReadDurationRepository;
import com.itheima.backend.utils.BaseContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/statistics")
public class StatisticsController {

    @Autowired
    private UserReadDurationRepository durationRepository;

    // 1. 心跳接口：记录阅读时长 (每分钟调用一次)
    @PostMapping("/tick")
    public Result recordReadingTime() {
        Long userId = BaseContext.getCurrentId();
        LocalDate today = LocalDate.now();

        UserReadDuration record = durationRepository.findByUserIdAndReadDate(userId, today);
        if (record == null) {
            record = new UserReadDuration();
            // 创建一个只有 ID 的 User 对象
            User user = new User();
            user.setId(userId);

// 塞给实体类
            record.setUser(user);
            record.setReadDate(today);
            record.setDurationMinutes(1);
        } else {
            record.setDurationMinutes(record.getDurationMinutes() + 1);
        }
        durationRepository.save(record);
        return Result.success();
    }

    // 2. 获取统计数据 (最近7天)
    @GetMapping("/weekly")
    public Result<Map<String, Object>> getWeeklyStats() {
        Long userId = BaseContext.getCurrentId();
        LocalDate sevenDaysAgo = LocalDate.now().minusDays(7);

        // 获取数据库里的数据
        List<UserReadDuration> records = durationRepository.findByUserIdAndReadDateAfter(userId, sevenDaysAgo);

        // 构造前端 ECharts 需要的两个数组：X轴(日期) 和 Y轴(时长)
        // 这里做一个简单的处理，如果某天没读，就需要在前端或者后端补0，为了演示简单，我们直接返回存在的记录
        // 更完善的做法是遍历最近7天，如果没有记录则补0

        List<String> dates = records.stream()
                .map(r -> r.getReadDate().toString())
                .collect(Collectors.toList());

        List<Integer> minutes = records.stream()
                .map(com.itheima.backend.entity.UserReadDuration::getDurationMinutes)
                .collect(Collectors.toList());

        Map<String, Object> data = new HashMap<>();
        data.put("dates", dates);
        data.put("minutes", minutes);

        return Result.success(data);
    }
}