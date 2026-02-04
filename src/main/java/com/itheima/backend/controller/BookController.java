package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.dto.BookUploadDTO;
import com.itheima.backend.entity.UserBook;
import com.itheima.backend.repository.UserBookRepository;
import com.itheima.backend.repository.AnnotationRepository;
import com.itheima.backend.repository.UserBookProgressRepository;
import com.itheima.backend.utils.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin
public class BookController {

    @Autowired
    private UserBookRepository bookRepository;

    @Autowired
    private AnnotationRepository annotationRepository;

    @Autowired
    private UserBookProgressRepository progressRepository;

    // ✅ 核心修复：定义绝对路径 (必须和 FileUtil/WebConfig 一模一样！)
    // 注意：最后必须带斜杠 /
    private final String UPLOAD_DIR = "/www/wwwroot/uploads/";

    // 1. 上传图书接口
    @PostMapping("/upload")
    public Result<UserBook> upload(@ModelAttribute BookUploadDTO uploadDTO,
                                   @RequestAttribute("userId") Long userId) throws IOException {

        // 这里的逻辑是对的，因为它调用的是 FileUtil。
        // 只要你的 FileUtil 改对了 (改成 /www/wwwroot/uploads/)，这里就没问题。
        String bookUrl = FileUtil.uploadBookOrCover(uploadDTO.getFile(), "books");
        String coverUrl = FileUtil.uploadBookOrCover(uploadDTO.getCover(), "covers");

        UserBook book = new UserBook();
        book.setUserId(userId);
        book.setTitle(uploadDTO.getTitle());
        book.setAuthor(uploadDTO.getAuthor());
        book.setFilePath(bookUrl);
        book.setCoverPath(coverUrl);
        book.setAddTime(System.currentTimeMillis());

        bookRepository.save(book);

        return Result.success(book);
    }

    // 2. 获取书架列表
    @GetMapping("/list")
    public Result<List<UserBook>> list(@RequestAttribute("userId") Long userId) {
        return Result.success(bookRepository.findByUserIdOrderByAddTimeDesc(userId));
    }

    // 3. 删除图书
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        bookRepository.findById(id).ifPresent(book -> {
            if (book.getUserId().equals(userId)) {
                // 删除文件
                deleteFileOnDisk(book.getFilePath());
                deleteFileOnDisk(book.getCoverPath());

                // 删除关联数据
                progressRepository.deleteByBookId(id);
                annotationRepository.deleteByBookId(id);

                // 删除数据库记录
                bookRepository.delete(book);
            }
        });
        return Result.success();
    }

    // 4. 辅助删除方法
    private void deleteFileOnDisk(String dbPath) {
        if (dbPath == null || dbPath.isEmpty()) return;

        try {
            // dbPath 例子: /uploads/books/xxxx.epub
            // 1. 去掉 URL 前缀 "/uploads/" -> 变成 "books/xxxx.epub"
            // 注意：这里要替换的是 FileUtil.DOMAIN 里的那个路径
            String fileName = dbPath.replace("/uploads/", "");

            // 2. 拼接完整的磁盘路径
            // 结果: /www/wwwroot/uploads/ + books/xxxx.epub
            File file = new File(UPLOAD_DIR + fileName);

            // 3. 执行删除
            if (file.exists() && file.isFile()) {
                boolean deleted = file.delete();
                if (deleted) {
                    System.out.println("✅ 文件已删除: " + file.getAbsolutePath());
                } else {
                    System.err.println("❌ 文件删除失败 (占用或权限): " + file.getAbsolutePath());
                }
            } else {
                System.out.println("⚠️ 文件不存在 (可能已被删): " + file.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("❌ 删除逻辑出错: " + e.getMessage());
        }
    }
}