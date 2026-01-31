package com.itheima.backend.repository;

import com.itheima.backend.entity.UserBook;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface UserBookRepository extends JpaRepository<UserBook, Long> {
    // 查某个用户的所有书，按时间倒序
    List<UserBook> findByUserIdOrderByAddTimeDesc(Long userId);
}