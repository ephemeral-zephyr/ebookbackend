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
    public Result<Void> save(@RequestBody ReaderProgressDTO dto,
                             @RequestAttribute("userId") Long userId) { // 注入 userId
        readerService.saveProgress(userId, dto);
        return Result.success();
    }
    //获取进度
    @GetMapping("/progress")
    public Result<UserBookProgress> get(@RequestParam Long bookId,
                                        @RequestAttribute("userId") Long userId) { // 注入 userId
        UserBookProgress progress = readerService.getProgress(userId, bookId);
        return Result.success(progress);
    }
}