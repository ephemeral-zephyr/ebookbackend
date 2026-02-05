package com.itheima.backend.repository;

import com.itheima.backend.entity.UserReadDuration;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.List;

public interface UserReadDurationRepository extends JpaRepository<UserReadDuration, Long> {

    // 查找某用户某天的记录
    UserReadDuration findByUserIdAndReadDate(Long userId, LocalDate readDate);

    // 查找某用户在指定日期之后的记录（用于绘图）
    List<UserReadDuration> findByUserIdAndReadDateAfter(Long userId, LocalDate date);
}