package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.dto.ReaderProgressDTO;
import com.itheima.backend.entity.UserBookProgress;
import com.itheima.backend.service.ReaderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reader")
@CrossOrigin // 允许跨域，方便前端调试
public class ReaderController {

    @Autowired
    private ReaderService readerService;

    // 保存进度
    @PostMapping("/progress")
    public Result<Void> save(@RequestBody ReaderProgressDTO dto) {
        // 暂时写死 userId = 1，后面做完登录后换成动态获取
        readerService.saveProgress(1L, dto);
        return Result.success();
    }

    // 获取进度
    @GetMapping("/progress")
    public Result<UserBookProgress> get(@RequestParam Long bookId) {
        UserBookProgress progress = readerService.getProgress(1L, bookId);
        return Result.success(progress);
    }
}