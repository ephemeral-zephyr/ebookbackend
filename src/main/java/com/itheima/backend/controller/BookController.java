package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.dto.BookUploadDTO;
import com.itheima.backend.entity.UserBook;
import com.itheima.backend.repository.UserBookRepository;
// ... 之前的 import ...
import com.itheima.backend.repository.AnnotationRepository;       // 1. 引入
import com.itheima.backend.repository.UserBookProgressRepository; // 2. 引入

import com.itheima.backend.utils.FileUtil;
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
    // 👇 变化点：原本 4 行参数变成了一个 DTO，userId 单独保留
    public Result<UserBook> upload(@ModelAttribute BookUploadDTO uploadDTO,
                                   @RequestAttribute("userId") Long userId) throws IOException {

        // 1. 上传电子书
        // 使用 dto.getFile() 获取文件
        String bookUrl = FileUtil.uploadBookOrCover(uploadDTO.getFile(), "books");

        // 2. 上传封面
        // 使用 dto.getCover() 获取文件
        String coverUrl = FileUtil.uploadBookOrCover(uploadDTO.getCover(), "covers");

        // 3. 存数据库
        UserBook book = new UserBook();
        book.setUserId(userId);

        // 从 DTO 取数据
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