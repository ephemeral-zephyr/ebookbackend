package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.entity.UserBook;
import com.itheima.backend.repository.UserBookRepository;
// ... 之前的 import ...
import com.itheima.backend.repository.AnnotationRepository;       // 1. 引入
import com.itheima.backend.repository.UserBookProgressRepository; // 2. 引入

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

    // 【新增注入】
    @Autowired
    private AnnotationRepository annotationRepository;

    @Autowired
    private UserBookProgressRepository progressRepository;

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

    // 3. 删除图书 (完善版：同时删除文件和数据库记录)
    // 3. 删除图书 (终极完整版)
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        bookRepository.findById(id).ifPresent(book -> {
            // 安全检查
            if (book.getUserId().equals(userId)) {

                // A. 删除物理文件
                deleteFileOnDisk(book.getFilePath());
                deleteFileOnDisk(book.getCoverPath());

                // B. 【新增】删除关联的进度数据
                progressRepository.deleteByBookId(id);

                // C. 【新增】删除关联的标注数据
                annotationRepository.deleteByBookId(id);

                // D. 删除书籍本体记录
                bookRepository.delete(book);
            }
        });
        return Result.success();
    }

    // 【新增辅助方法】删除物理文件
    private void deleteFileOnDisk(String dbPath) {
        if (dbPath == null || dbPath.isEmpty()) return;

        try {
            // 数据库存的是 "/uploads/xxx.epub"，我们需要把它转成 "D:/project/uploads/xxx.epub"
            // 1. 去掉 URL 前缀 "/uploads/"
            String fileName = dbPath.replace("/uploads/", "");

            // 2. 拼接完整的磁盘路径 (UPLOAD_DIR 在类开头已经定义了)
            File file = new File(UPLOAD_DIR + fileName);

            // 3. 执行删除
            if (file.exists() && file.isFile()) {
                boolean deleted = file.delete();
                if (deleted) {
                    System.out.println("文件已删除: " + file.getAbsolutePath());
                }
            }
        } catch (Exception e) {
            System.err.println("文件删除失败: " + e.getMessage());
            // 文件删不掉不应该阻断数据库删除，所以只打印日志，不抛异常
        }
    }

}