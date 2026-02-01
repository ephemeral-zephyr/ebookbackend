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


    private final String UPLOAD_DIR = System.getProperty("user.dir") + "/uploads/";

    // 1. 上传图书接口
    // 1. 上传图书接口 (修改版：支持 books 和 covers 子目录)
    @PostMapping("/upload")
    public Result<UserBook> upload(@RequestParam("file") MultipartFile file,
                                   @RequestParam("cover") MultipartFile cover,
                                   @RequestParam("title") String title,
                                   @RequestParam("author") String author,
                                   @RequestAttribute("userId") Long userId) throws IOException {

        // --- 核心修改开始 ---

        // 1. 定义子目录
        String booksSubDir = "books/";
        String coversSubDir = "covers/";

        // 2. 确保 uploads/books/ 目录存在
        File booksDir = new File(UPLOAD_DIR + booksSubDir);
        if (!booksDir.exists()) booksDir.mkdirs();

        // 3. 确保 uploads/covers/ 目录存在
        File coversDir = new File(UPLOAD_DIR + coversSubDir);
        if (!coversDir.exists()) coversDir.mkdirs();

        // A. 保存图书文件 -> 存入 uploads/books/
        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String bookFileName = UUID.randomUUID() + suffix;
        // 注意路径拼接：UPLOAD_DIR + booksSubDir + 文件名
        file.transferTo(new File(UPLOAD_DIR + booksSubDir + bookFileName));

        // B. 保存封面图片 -> 存入 uploads/covers/
        String coverFileName = UUID.randomUUID() + ".jpg";
        // 注意路径拼接：UPLOAD_DIR + coversSubDir + 文件名
        cover.transferTo(new File(UPLOAD_DIR + coversSubDir + coverFileName));

        // C. 存数据库 (注意路径中也要加上子目录)
        UserBook book = new UserBook();
        book.setUserId(userId);
        book.setTitle(title);
        book.setAuthor(author);

        // 数据库存的路径变为： /uploads/books/xxx.epub
        book.setFilePath("/uploads/" + booksSubDir + bookFileName);

        // 数据库存的路径变为： /uploads/covers/xxx.jpg
        book.setCoverPath("/uploads/" + coversSubDir + coverFileName);

        book.setAddTime(System.currentTimeMillis());

        // --- 核心修改结束 ---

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