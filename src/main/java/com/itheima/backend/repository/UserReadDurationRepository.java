package com.itheima.backend.repository;

import com.itheima.backend.entity.UserReadDuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface UserReadDurationRepository extends JpaRepository<UserReadDuration, Long> {

    // 1. 打点专用：查询某人某天某本书的记录
    UserReadDuration findByUser_IdAndReadDateAndBookId(Long userId, LocalDate readDate, Long bookId);

    // 2. 概览：计算累计阅读总时长 (分钟)
    @Query("SELECT SUM(u.durationMinutes) FROM UserReadDuration u WHERE u.user.id = :userId")
    Integer sumTotalDurationByUserId(@Param("userId") Long userId);

    // 3. 概览：获取用户所有打卡过的日期 (用于计算连续阅读天数)
    @Query("SELECT DISTINCT u.readDate FROM UserReadDuration u WHERE u.user.id = :userId ORDER BY u.readDate DESC")
    List<LocalDate> findDistinctReadDatesByUserId(@Param("userId") Long userId);

    // 4. 周统计：按天分组求和 (因为现在一天可能有多本书的记录，所以需要 SUM 聚合)
    @Query("SELECT u.readDate AS readDate, SUM(u.durationMinutes) AS durationMinutes " +
            "FROM UserReadDuration u WHERE u.user.id = :userId AND u.readDate >= :startDate " +
            "GROUP BY u.readDate ORDER BY u.readDate ASC")
    List<Object[]> findDailyTotalDurationAfterDate(@Param("userId") Long userId, @Param("startDate") LocalDate startDate);

    // 5. 分布图：按书本分组求和
    // ✅ 修复：改为 LEFT JOIN。即使 UserBook 中找不到书了，时长记录依然会返回，只是 title 会是 null
    @Query("SELECT b.title AS name, SUM(u.durationMinutes) AS value " +
            "FROM UserReadDuration u LEFT JOIN UserBook b ON u.bookId = b.id " +
            "WHERE u.user.id = :userId GROUP BY u.bookId, b.title")
    List<Object[]> findDurationGroupedByBook(@Param("userId") Long userId);
}