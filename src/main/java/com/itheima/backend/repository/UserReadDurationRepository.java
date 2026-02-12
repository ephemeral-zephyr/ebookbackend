package com.itheima.backend.repository;

import com.itheima.backend.entity.UserReadDuration;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface UserReadDurationRepository extends JpaRepository<UserReadDuration, Long> {

    // ✅ 核心查询：查找指定用户(user.id)、且日期在(date)之后的记录
    // 注意：因为实体类里是 User user，所以这里用 User_Id (下划线表示嵌套属性)
    List<UserReadDuration> findByUser_IdAndReadDateAfter(Long userId, LocalDate date);

    // 查找单条记录 (用于打点更新)
    UserReadDuration findByUser_IdAndReadDate(Long userId, LocalDate readDate);
}