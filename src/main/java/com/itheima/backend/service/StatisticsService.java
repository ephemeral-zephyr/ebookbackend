package com.itheima.backend.service;

import com.itheima.backend.entity.User;
import com.itheima.backend.entity.UserReadDuration;
import com.itheima.backend.repository.UserReadDurationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class StatisticsService {

    @Autowired
    private UserReadDurationRepository repository;

    /**
     * 获取最近 7 天的阅读数据
     */
    public List<UserReadDuration> getWeeklyStats(Long userId) {
        // 计算 7 天前的日期
        LocalDate oneWeekAgo = LocalDate.now().minusDays(7);
        // 调用 Repository 查询
        return repository.findByUser_IdAndReadDateAfter(userId, oneWeekAgo);
    }

    /**
     * 上报阅读时长 (打点)
     */
    public void recordTick(Long userId, Integer durationMinutes) {
        LocalDate today = LocalDate.now();

        // 1. 查库：今天有没有记录？
        UserReadDuration record = repository.findByUser_IdAndReadDate(userId, today);

        if (record == null) {
            // 2. 如果没有，新建一条
            record = new UserReadDuration();

            // ✅ 注意这里用 setUser 而不是 setUserId
            User user = new User();
            user.setId(userId);
            record.setUser(user);

            record.setReadDate(today);
            record.setDurationMinutes(durationMinutes);
        } else {
            // 3. 如果有，累加时长
            record.setDurationMinutes(record.getDurationMinutes() + durationMinutes);
        }

        // 4. 保存
        repository.save(record);
    }
}