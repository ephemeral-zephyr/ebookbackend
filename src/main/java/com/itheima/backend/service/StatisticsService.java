package com.itheima.backend.service;

import com.itheima.backend.entity.User;
import com.itheima.backend.entity.UserReadDuration;
import com.itheima.backend.repository.UserReadDurationRepository;
import com.itheima.backend.repository.UserBookProgressRepository; // 🌟 引入进度仓库
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class StatisticsService {

    @Autowired
    private UserReadDurationRepository repository;

    @Autowired
    private UserBookProgressRepository progressRepository; // 🌟 注入进来

    /**
     * 1. 上报阅读时长 (打点) - ✅ 支持 bookId
     */
    public void recordTick(Long userId, Long bookId, Integer durationMinutes) {
        LocalDate today = LocalDate.now();
        // 查找今天该本书的记录
        UserReadDuration record = repository.findByUser_IdAndReadDateAndBookId(userId, today, bookId);

        if (record == null) {
            record = new UserReadDuration();
            User user = new User();
            user.setId(userId);
            record.setUser(user);
            record.setBookId(bookId);
            record.setReadDate(today);
            record.setDurationMinutes(durationMinutes);
        } else {
            record.setDurationMinutes(record.getDurationMinutes() + durationMinutes);
        }
        repository.save(record);
    }

    /**
     * 获取数据看板概览
     */
    public Map<String, Object> getUserOverviewStats(Long userId) {
        Map<String, Object> result = new HashMap<>();

        // 1. 累计阅读时长
        Integer totalMinutes = repository.sumTotalDurationByUserId(userId);
        double totalHours = totalMinutes == null ? 0 : Math.round((totalMinutes / 60.0) * 10) / 10.0;
        result.put("totalHours", totalHours);

        // 2. 🌟 连续阅读天数（这里的逻辑之前已经写好，会自动调用底部的 calculateContinuousDays 方法）
        List<LocalDate> readDates = repository.findDistinctReadDatesByUserId(userId);
        int continuousDays = calculateContinuousDays(readDates);
        result.put("continuousDays", continuousDays);

        // 3. 🌟 完读书籍逻辑 (替换掉原来的写死 0)
        // 假设进度达到 100.0 就算读完
        long finishedBooks = progressRepository.countByUser_IdAndPercentageGreaterThanEqual(userId, 1.0);
        result.put("finishedBooks", finishedBooks);

        return result;
    }

    /**
     * 3. 获取书籍分布 (用于环形图)
     */
    public List<Map<String, Object>> getBookDurationDistribution(Long userId) {
        List<Object[]> rows = repository.findDurationGroupedByBook(userId);

        // ✅ 修复：使用 Map 来合并数据
        // 因为可能有好几本不同的书被删除了，我们要把它们的时长统一加到 "已删除书籍" 这个分类里
        Map<String, Long> mergedMap = new HashMap<>();

        for (Object[] row : rows) {
            // 如果 row[0] 是 null，说明书被删了，给个默认名字
            String name = row[0] != null ? row[0].toString() : "已删除书籍";

            // 安全的类型转换 (防止 Integer/Long 转换报错)
            Long value = ((Number) row[1]).longValue();

            // 累加时长
            mergedMap.put(name, mergedMap.getOrDefault(name, 0L) + value);
        }

        // 重新组装成前端 ECharts 需要的 List<Map> 格式
        List<Map<String, Object>> distribution = new ArrayList<>();
        for (Map.Entry<String, Long> entry : mergedMap.entrySet()) {
            Map<String, Object> map = new HashMap<>();
            map.put("name", entry.getKey());
            map.put("value", entry.getValue());
            distribution.add(map);
        }

        return distribution;
    }

    /**
     * 4. 修复：获取最近 7 天的阅读数据 (解决多本书导致数据重复的问题)
     */
    public List<Map<String, Object>> getWeeklyStats(Long userId) {
        LocalDate oneWeekAgo = LocalDate.now().minusDays(6); // 包含今天共7天
        List<Object[]> rows = repository.findDailyTotalDurationAfterDate(userId, oneWeekAgo);

        List<Map<String, Object>> weeklyData = new ArrayList<>();
        for (Object[] row : rows) {
            Map<String, Object> map = new HashMap<>();
            map.put("readDate", row[0]);
            map.put("durationMinutes", row[1]);
            weeklyData.add(map);
        }
        return weeklyData;
    }

    // 辅助方法：计算连续天数
    private int calculateContinuousDays(List<LocalDate> dates) {
        if (dates == null || dates.isEmpty()) return 0;

        LocalDate today = LocalDate.now();
        LocalDate yesterday = today.minusDays(1);

        // 如果最近一次打卡既不是今天也不是昨天，说明断签了
        if (!dates.get(0).equals(today) && !dates.get(0).equals(yesterday)) {
            return 0;
        }

        int count = 1;
        for (int i = 0; i < dates.size() - 1; i++) {
            // 如果前一个日期比后一个日期刚好大 1 天
            if (dates.get(i).minusDays(1).equals(dates.get(i + 1))) {
                count++;
            } else {
                break;
            }
        }
        return count;
    }
}