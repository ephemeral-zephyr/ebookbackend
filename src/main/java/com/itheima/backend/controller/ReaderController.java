package com.itheima.backend.controller;

import com.itheima.backend.dto.ReaderProgressDTO;
import com.itheima.backend.entity.UserBookProgress;
import com.itheima.backend.service.ReaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reader")
@CrossOrigin
public class ReaderController {

    @Autowired
    private ReaderService readerService;

    // 保存进度
    @PostMapping("/progress")
    public void save(@RequestBody ReaderProgressDTO dto) {
        readerService.saveProgress(1L, dto);
    }

    // 获取进度
    @GetMapping("/progress")
    public UserBookProgress get(@RequestParam Long bookId) {
        return readerService.getProgress(1L, bookId);
    }
}

