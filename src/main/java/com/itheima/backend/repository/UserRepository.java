package com.itheima.backend.repository;

import com.itheima.backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {
    Optional<User> findByUsername(String username);
    // 👇 新增这一行：检查邮箱是否存在
    boolean existsByEmail(String email);
    User findByEmail(String email);
}