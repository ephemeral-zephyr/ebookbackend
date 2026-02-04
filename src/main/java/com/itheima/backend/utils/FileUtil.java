package com.itheima.backend.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class FileUtil {

    // 基础上传路径 (从当前项目根目录开始)
    //private static final String BASE_PATH = System.getProperty("user.dir") + "/uploads/";
//本地用这两个
    // 域名 (用于拼接返回给前端的 URL)
    //private static final String DOMAIN = "http://localhost:8080/uploads/";

    // 确保最后有斜杠 /
    private static final String BASE_PATH = "/www/wwwroot/uploads/";

    // ✅ 修改 2: 使用相对路径 (不要写死 http://localhost)
    // 这样前端会自动拼接到当前域名，无论你怎么换 IP 都不怕
    private static final String DOMAIN = "/uploads/";

    /**
     * 上传头像 (命名规范: avatar_{userId}_{timestamp}.ext)
     */
    public static String uploadAvatar(MultipartFile file, Long userId) throws IOException {
        if (file.isEmpty()) return null;

        // 1. 目录: uploads/avatars/
        String subPath = "avatars/";
        File dir = new File(BASE_PATH + subPath);
        if (!dir.exists()) dir.mkdirs();

        // 2. 命名: avatar_1_1700000000.jpg
        String ext = getExtension(file.getOriginalFilename());
        String newName = "avatar_" + userId + "_" + System.currentTimeMillis() + ext;

        // 3. 保存
        file.transferTo(new File(dir, newName));

        // 4. 返回 URL
        return DOMAIN + subPath + newName;
    }

    /**
     * 上传书籍或封面 (命名规范: book_{uuid}.epub 或 cover_{uuid}.jpg)
     * 自动按日期分目录: uploads/books/2026/02/03/
     */
    public static String uploadBookOrCover(MultipartFile file, String type) throws IOException {
        System.out.println("【调试】当前上传路径是: " + BASE_PATH);
        if (file.isEmpty()) return null;

        // 1. 生成日期目录: 2026/02/03/
        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "/";

        // 2. 拼接完整目录: uploads/books/2026/02/03/
        // type 传入 "books" 或 "covers"
        String subPath = type + "/" + datePath;
        File dir = new File(BASE_PATH + subPath);
        if (!dir.exists()) dir.mkdirs();

        // 3. 命名: type_uuid.ext (防止文件名中文乱码或冲突)
        String ext = getExtension(file.getOriginalFilename());
        String newName = type + "_" + UUID.randomUUID().toString().replace("-", "") + ext;

        // 4. 保存
        file.transferTo(new File(dir, newName));

        // 5. 返回 URL
        return DOMAIN + subPath + newName;
    }

    /**
     * 获取文件后缀 (包含点，例如 .jpg)
     */
    private static String getExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf("."));
        }
        return "";
    }
}