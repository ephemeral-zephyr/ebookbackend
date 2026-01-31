package com.itheima.backend.repository;

import com.itheima.backend.entity.UserBookAnnotation;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface AnnotationRepository extends JpaRepository<UserBookAnnotation, String> {
    // 查询某个用户在某本书下的所有标注
    List<UserBookAnnotation> findByUserIdAndBookId(Long userId, Long bookId);
}