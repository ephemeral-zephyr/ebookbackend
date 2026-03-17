package com.itheima.backend.repository;

import com.itheima.backend.entity.UserBookProgress;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional; // 1. 引入事务

import java.util.Optional;

public interface UserBookProgressRepository
        extends JpaRepository<UserBookProgress, Long> {

    Optional<UserBookProgress> findByUserIdAndBookId(Long userId, Long bookId);
    @Transactional
    void deleteByBookId(Long bookId);

    long countByUser_IdAndPercentageGreaterThanEqual(Long userId, Double percentage);
}
