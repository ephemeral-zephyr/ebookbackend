package com.itheima.backend.repository;

import com.itheima.backend.entity.UserBookAnnotation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.transaction.annotation.Transactional; // 1. 引入事务
import java.util.List;

public interface AnnotationRepository extends JpaRepository<UserBookAnnotation, String> {
    // 查询某个用户在某本书下的所有标注
    List<UserBookAnnotation> findByUserIdAndBookId(Long userId, Long bookId);
    // 【新增】根据 bookId 删除所有关联的标注
    @Transactional
    void deleteByBookId(Long bookId);
}