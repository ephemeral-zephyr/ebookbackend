package com.itheima.backend.repository;

import com.itheima.backend.entity.UserBookProgress;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface UserBookProgressRepository
        extends JpaRepository<UserBookProgress, Long> {

    Optional<UserBookProgress> findByUserIdAndBookId(Long userId, Long bookId);
}
