package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.dto.BookUploadDTO;
import com.itheima.backend.entity.User; // ✅ 1. 引入 User 实体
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

    // 路径配置保持不变
    private final String UPLOAD_DIR = "/www/wwwroot/uploads/";

    // 1. 上传图书接口
    @PostMapping("/upload")
    public Result<UserBook> upload(@ModelAttribute BookUploadDTO uploadDTO,
                                   @RequestAttribute("userId") Long userId) throws IOException {

        String bookUrl = FileUtil.uploadBookOrCover(uploadDTO.getFile(), "books");
        String coverUrl = FileUtil.uploadBookOrCover(uploadDTO.getCover(), "covers");

        UserBook book = new UserBook();

        // ✅ 2. 核心修改：使用 setUser 代替 setUserId
        User user = new User();
        user.setId(userId); // 只需要设置 ID
        book.setUser(user); // 关联用户对象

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
        // JPA 通常能智能识别 findByUserId，如果运行报错，请改名为 findByUser_IdOrderByAddTimeDesc
        return Result.success(bookRepository.findByUserIdOrderByAddTimeDesc(userId));
    }

    // 3. 删除图书
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        bookRepository.findById(id).ifPresent(book -> {
            // ✅ 3. 核心修改：通过 getUser().getId() 获取 ID 进行比对
            // 加了判空逻辑防止 NullPointerException
            if (book.getUser() != null && book.getUser().getId().equals(userId)) {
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

    // 4. 辅助删除方法 (保持不变)
    private void deleteFileOnDisk(String dbPath) {
        if (dbPath == null || dbPath.isEmpty()) return;

        try {
            String fileName = dbPath.replace("/uploads/", "");
            File file = new File(UPLOAD_DIR + fileName);

            if (file.exists() && file.isFile()) {
                boolean deleted = file.delete();
                if (deleted) {
                    System.out.println("✅ 文件已删除: " + file.getAbsolutePath());
                } else {
                    System.err.println("❌ 文件删除失败 (占用或权限): " + file.getAbsolutePath());
                }
            } else {
                System.out.println("⚠️ 文件不存在: " + file.getAbsolutePath());
            }
        } catch (Exception e) {
            System.err.println("❌ 删除逻辑出错: " + e.getMessage());
        }
    }
}