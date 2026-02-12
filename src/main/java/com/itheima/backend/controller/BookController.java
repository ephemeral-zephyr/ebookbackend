package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.dto.BookUploadDTO;
import com.itheima.backend.entity.User;
import com.itheima.backend.entity.UserBook;
import com.itheima.backend.repository.UserBookRepository;
import com.itheima.backend.repository.AnnotationRepository;
import com.itheima.backend.repository.UserBookProgressRepository;
import com.itheima.backend.utils.FileUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.net.URL;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.UUID;

import io.documentnode.epub4j.domain.Book;
import io.documentnode.epub4j.domain.Resource;
import io.documentnode.epub4j.epub.EpubReader;
import java.io.FileInputStream;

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

    // 1. 上传图书接口
    @PostMapping("/upload")
    public Result<UserBook> upload(@ModelAttribute BookUploadDTO uploadDTO,
                                   @RequestAttribute("userId") Long userId) throws IOException {

        String bookUrl = FileUtil.uploadBookOrCover(uploadDTO.getFile(), "books");
        String coverUrl = FileUtil.uploadBookOrCover(uploadDTO.getCover(), "covers");

        UserBook book = new UserBook();
        User user = new User();
        user.setId(userId);
        book.setUser(user);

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
        // 确保你的 Repository 里有这个方法，或者使用 JPA 的命名规则
        return Result.success(bookRepository.findByUserIdOrderByAddTimeDesc(userId));
    }

    // 3. 删除图书
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id, @RequestAttribute("userId") Long userId) {
        bookRepository.findById(id).ifPresent(book -> {
            if (book.getUser() != null && book.getUser().getId().equals(userId)) {
                // ✅ 修改：直接调用 FileUtil 的通用删除方法
                FileUtil.deleteFile(book.getFilePath());
                FileUtil.deleteFile(book.getCoverPath());

                // 删除关联数据
                progressRepository.deleteByBookId(id);
                annotationRepository.deleteByBookId(id);

                // 删除数据库记录
                bookRepository.delete(book);
            }
        });
        return Result.success();
    }

    // ✅ 网络导入接口 (解析元数据版)
    @PostMapping("/import-url")
    public Result<UserBook> importFromUrl(@RequestBody Map<String, String> params,
                                          @RequestAttribute("userId") Long userId) {
        String urlStr = params.get("url");
        if (urlStr == null || urlStr.isEmpty()) {
            return Result.error("URL 不能为空");
        }

        try {
            System.out.println("正在从网络下载: " + urlStr);
            URL website = new URL(urlStr);

            // 1. 准备目录 (使用 FileUtil.BASE_PATH)
            String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "/";
            String bookSubPath = "books/" + datePath;
            String coverSubPath = "covers/" + datePath; // 封面目录

            File bookDir = new File(FileUtil.BASE_PATH + bookSubPath);
            if (!bookDir.exists()) bookDir.mkdirs();

            File coverDir = new File(FileUtil.BASE_PATH + coverSubPath); // 确保封面目录存在
            if (!coverDir.exists()) coverDir.mkdirs();

            // 2. 下载 EPUB 文件
            String fileName = "net_" + UUID.randomUUID() + ".epub";
            // 尝试从 URL 提取后缀
            String path = website.getPath();
            String originalExt = FileUtil.getExtension(path);
            if (!originalExt.isEmpty()) fileName = "net_" + UUID.randomUUID() + originalExt;

            File destFile = new File(bookDir, fileName);

            try (InputStream in = website.openStream()) {
                Files.copy(in, destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            }

            // ==========================================
            // ✅ 3. 核心修改：解析 EPUB 元数据
            // ==========================================
            String finalTitle = "未知标题";
            String finalAuthor = "网络来源";
            String finalCoverPath = ""; // 默认为空

            try (FileInputStream epubIn = new FileInputStream(destFile)) {
                EpubReader epubReader = new EpubReader();
                Book epub = epubReader.readEpub(epubIn);

                // 3.1 提取标题
                String metaTitle = epub.getTitle();
                if (metaTitle != null && !metaTitle.trim().isEmpty()) {
                    finalTitle = metaTitle;
                } else {
                    // 降级：从 URL 文件名提取
                    String rawTitle = urlStr.substring(urlStr.lastIndexOf('/') + 1);
                    if (rawTitle.contains("?")) rawTitle = rawTitle.substring(0, rawTitle.indexOf("?"));
                    finalTitle = java.net.URLDecoder.decode(rawTitle, "UTF-8");
                }

                // 3.2 提取作者
                if (!epub.getMetadata().getAuthors().isEmpty()) {
                    // 取第一个作者
                    finalAuthor = epub.getMetadata().getAuthors().get(0).toString();
                }

                // 3.3 提取并保存封面
                if (epub.getCoverImage() != null) {
                    Resource coverRes = epub.getCoverImage();
                    byte[] coverData = coverRes.getData();

                    // 生成封面文件名
                    String coverName = "cover_net_" + UUID.randomUUID() + ".jpg"; // 假设是 jpg，实际可能是 png
                    File coverDest = new File(coverDir, coverName);

                    // 写入封面文件
                    Files.write(coverDest.toPath(), coverData);

                    // 生成封面 URL (存入数据库)
                    finalCoverPath = FileUtil.DOMAIN + coverSubPath + coverName;
                    System.out.println("✅ 解析到封面并保存: " + finalCoverPath);
                }

            } catch (Exception e) {
                System.err.println("⚠️ EPUB 解析失败，将使用默认信息: " + e.getMessage());
                // 解析失败不应该阻断流程，继续入库，只是没有封面而已
            }

            // 4. 存入数据库
            UserBook book = new UserBook();
            User user = new User();
            user.setId(userId);
            book.setUser(user);

            book.setTitle(finalTitle);
            book.setAuthor(finalAuthor);

            String dbPath = FileUtil.DOMAIN + bookSubPath + fileName;
            book.setFilePath(dbPath);
            book.setCoverPath(finalCoverPath); // ✅ 现在有封面了
            book.setAddTime(System.currentTimeMillis());

            bookRepository.save(book);

            return Result.success(book);

        } catch (Exception e) {
            e.printStackTrace();
            return Result.error("导入失败: " + e.getMessage());
        }
    }
}