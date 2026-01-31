package com.itheima.backend.service;

import com.itheima.backend.entity.UserBookAnnotation;
import com.itheima.backend.repository.AnnotationRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AnnotationService {

    @Autowired
    private AnnotationRepository repository;

    // 获取列表
    public List<UserBookAnnotation> getList(Long userId, Long bookId) {
        return repository.findByUserIdAndBookId(userId, bookId);
    }

    // 保存或更新（JPA的save方法，如果ID存在则更新，不存在则插入）
    public void save(Long userId, UserBookAnnotation annotation) {
        annotation.setUserId(userId); // 强制绑定当前登录用户，防止越权
        repository.save(annotation);
    }

    // 删除
    public void delete(Long userId, String id) {
        // 先查询确认是该用户的笔记才删除（安全检查）
        repository.findById(id).ifPresent(note -> {
            if (note.getUserId().equals(userId)) {
                repository.deleteById(id);
            }
        });
    }
}