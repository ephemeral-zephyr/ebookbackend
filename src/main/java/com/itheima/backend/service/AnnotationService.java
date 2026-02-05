package com.itheima.backend.service;

import com.itheima.backend.entity.User;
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
        // Repository 层的这个方法也需要注意，JPA 会自动根据 user.id 进行查询
        // 如果 repository 里的方法名还是 findByUserIdAndBookId，那是没问题的
        return repository.findByUserIdAndBookId(userId, bookId);
    }

    // 保存或更新
    public void save(Long userId, UserBookAnnotation annotation) {
        // ✅ 修复 1：使用 setUser 代替 setUserId
        // 创建一个只有 ID 的 User 代理对象，避免查询数据库，性能最高
        User user = new User();
        user.setId(userId);

        annotation.setUser(user); // 强制绑定当前登录用户

        repository.save(annotation);
    }

    // 删除
    public void delete(Long userId, String id) {
        // 先查询确认是该用户的笔记才删除（安全检查）
        repository.findById(id).ifPresent(note -> {
            // ✅ 修复 2：使用 getUser().getId() 代替 getUserId()
            // 注意增加空指针校验，防止脏数据导致报错
            if (note.getUser() != null && note.getUser().getId().equals(userId)) {
                repository.deleteById(id);
            }
        });
    }
}