package com.itheima.backend.service;

import com.itheima.backend.dto.ReaderProgressDTO;
import com.itheima.backend.entity.User; // ✅ 1. 引入 User 实体
import com.itheima.backend.entity.UserBookProgress;
import com.itheima.backend.repository.UserBookProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReaderService {

    @Autowired
    private UserBookProgressRepository repository;

    public void saveProgress(Long userId, ReaderProgressDTO dto) {
        // 1. 查询数据库里有没有这条记录
        // JPA 通常能自动识别 findByUserId 对应 User.id
        UserBookProgress progress = repository.findByUserIdAndBookId(userId, dto.getBookId())
                .orElse(new UserBookProgress());

        // 2. 如果是新记录，或者前端传来的时间比数据库的时间新，才更新
        if (progress.getId() == null || dto.getUpdatedAt() >= progress.getUpdatedAt()) {

            // ✅ 2. 核心修改：使用 setUser 代替 setUserId
            // 只要创建一个只有 ID 的 User 对象即可
            if (progress.getUser() == null) {
                User user = new User();
                user.setId(userId);
                progress.setUser(user);
            }

            progress.setBookId(dto.getBookId());
            progress.setCfi(dto.getCfi());
            progress.setPercentage(dto.getPercentage() != null ? dto.getPercentage() : 0.0);
            progress.setUpdatedAt(dto.getUpdatedAt() != null ? dto.getUpdatedAt() : System.currentTimeMillis());

            repository.save(progress);
        }
    }

    public UserBookProgress getProgress(Long userId, Long bookId) {
        return repository.findByUserIdAndBookId(userId, bookId).orElse(null);
    }
}