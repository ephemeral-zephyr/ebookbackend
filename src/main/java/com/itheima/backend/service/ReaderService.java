package com.itheima.backend.service;

import com.itheima.backend.dto.ReaderProgressDTO;
import com.itheima.backend.entity.UserBookProgress;
import com.itheima.backend.repository.UserBookProgressRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class ReaderService {

    @Autowired
    private UserBookProgressRepository repository;

    public void saveProgress(Long userId, ReaderProgressDTO dto) {
        UserBookProgress progress =
                repository.findByUserIdAndBookId(userId, dto.getBookId())
                        .orElse(new UserBookProgress());

        progress.setUserId(userId);
        progress.setBookId(dto.getBookId());
        progress.setCfi(dto.getCfi());
        // 兜底处理 percentage
        if (dto.getPercentage() != null) {
            progress.setPercentage(dto.getPercentage());
        } else {
            progress.setPercentage(0);
        }

        repository.save(progress);
    }

    public UserBookProgress getProgress(Long userId, Long bookId) {
        return repository.findByUserIdAndBookId(userId, bookId).orElse(null);
    }
}

