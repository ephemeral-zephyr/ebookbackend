package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.entity.UserBook;
import com.itheima.backend.repository.UserBookRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/books")
@CrossOrigin
public class BookController {

    @Autowired
    private UserBookRepository bookRepository;

    // 定义文件存储根目录
    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    // 1. 上传图书接口
    @PostMapping("/upload")
    public Result<UserBook> upload(@RequestParam("file") MultipartFile file,
                                   @RequestParam("cover") MultipartFile cover,
                                   @RequestParam("title") String title,
                                   @RequestParam("author") String author,
                                   @RequestAttribute("userId") Long userId) throws IOException {

        // 确保目录存在
        File dir = new File(UPLOAD_DIR);
        if (!dir.exists()) dir.mkdirs();

        // A. 保存图书文件 (.epub)
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String bookFileName = UUID.randomUUID() + suffix; // 随机文件名防止冲突
        file.transferTo(new File(UPLOAD_DIR + bookFileName));

        // B. 保存封面图片 (前端会把封面转成 blob 发过来)
        String coverFileName = UUID.randomUUID() + ".jpg"; // 假设都是 jpg
        cover.transferTo(new File(UPLOAD_DIR + coverFileName));

        // C. 存数据库
        UserBook book = new UserBook();
        book.setUserId(userId);
        book.setTitle(title);
        book.setAuthor(author);
        book.setFilePath("/uploads/" + bookFileName); // 存 URL 路径
        book.setCoverPath("/uploads/" + coverFileName);
        book.setAddTime(System.currentTimeMillis());

        bookRepository.save(book);

        return Result.success(book);
    }

    // 2. 获取书架列表
    @GetMapping("/list")
    public Result<List<UserBook>> list(@RequestAttribute("userId") Long userId) {
        return Result.success(bookRepository.findByUserIdOrderByAddTimeDesc(userId));
    }

    // 3. 删除图书 (可选)
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        bookRepository.findById(id).ifPresent(book -> {
            if (book.getUserId().equals(userId)) {
                // 这里可以顺便把磁盘文件也删了，为简单起见先只删数据库记录
                bookRepository.delete(book);
            }
        });
        return Result.success();
    }
}