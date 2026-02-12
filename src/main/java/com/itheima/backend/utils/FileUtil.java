package com.itheima.backend.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class FileUtil {

    // ✅ 修改 1: 改为 public，让外部也能使用 (例如 Controller 的网络导入功能)
    public static final String BASE_PATH = "/www/wwwroot/uploads/";

    // ✅ 修改 2: 改为 public
    public static final String DOMAIN = "/uploads/";

    /**
     * 上传头像
     */
    public static String uploadAvatar(MultipartFile file, Long userId) throws IOException {
        if (file.isEmpty()) return null;

        String subPath = "avatars/";
        File dir = new File(BASE_PATH + subPath);
        if (!dir.exists()) dir.mkdirs();

        String ext = getExtension(file.getOriginalFilename());
        String newName = "avatar_" + userId + "_" + System.currentTimeMillis() + ext;

        file.transferTo(new File(dir, newName));
        return DOMAIN + subPath + newName;
    }

    /**
     * 上传书籍或封面
     */
    public static String uploadBookOrCover(MultipartFile file, String type) throws IOException {
        if (file.isEmpty()) return null;

        String datePath = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd")) + "/";
        String subPath = type + "/" + datePath;
        File dir = new File(BASE_PATH + subPath);
        if (!dir.exists()) dir.mkdirs();

        String ext = getExtension(file.getOriginalFilename());
        String newName = type + "_" + UUID.randomUUID().toString().replace("-", "") + ext;

        file.transferTo(new File(dir, newName));
        return DOMAIN + subPath + newName;
    }

    /**
     * 获取文件后缀
     */
    public static String getExtension(String filename) {
        if (filename != null && filename.contains(".")) {
            return filename.substring(filename.lastIndexOf("."));
        }
        return "";
    }

    /**
     * 通用图片上传
     */
    public static String uploadImage(MultipartFile file) throws IOException {
        if (file.isEmpty()) return null;

        String subPath = "avatars/";
        File dir = new File(BASE_PATH + subPath);
        if (!dir.exists()) dir.mkdirs();

        String originalFilename = file.getOriginalFilename();
        String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
        String newFileName = UUID.randomUUID().toString() + suffix;

        file.transferTo(new File(dir, newFileName));
        return DOMAIN + subPath + newFileName;
    }

    /**
     * ✅ 重构：通用的文件删除方法
     * @param webPath 数据库存的路径 (例如 /uploads/books/2026/02/03/abc.epub)
     */
    public static void deleteFile(String webPath) {
        if (webPath == null || webPath.isEmpty()) return;

        // 1. 如果是网络图片(http开头)且不是本站的，不删
        if (webPath.startsWith("http") && !webPath.contains(DOMAIN)) {
            return;
        }

        try {
            // 2. 将 Web 路径转换为物理路径
            // 逻辑：把 "/uploads/" 替换为 "/www/wwwroot/uploads/"
            // 如果路径里包含 DOMAIN，就替换掉；否则可能已经是文件名了
            String filePath;
            if (webPath.contains(DOMAIN)) {
                // 这里简单粗暴替换。如果 DOMAIN 是 /uploads/，则
                // /uploads/books/xxx -> /www/wwwroot/uploads/books/xxx
                // 注意：BASE_PATH 结尾有斜杠，DOMAIN 结尾也有斜杠，直接替换可能会少一个或多一个，需注意
                // BASE_PATH: .../uploads/
                // DOMAIN:    /uploads/
                // replace后: .../uploads/books/xxx  (看起来是对的)
                filePath = webPath.replace(DOMAIN, BASE_PATH);
            } else {
                // 容错：如果传进来的不是标准路径，尝试直接拼接到 BASE_PATH 下
                // 但这比较危险，还是只处理标准路径吧
                return;
            }

            File file = new File(filePath);
            if (file.exists() && file.isFile()) {
                boolean deleted = file.delete();
                System.out.println(deleted ? "✅ 文件已删除: " + filePath : "❌ 删除失败: " + filePath);
            } else {
                System.out.println("⚠️ 文件不存在，无需删除: " + filePath);
            }
        } catch (Exception e) {
            System.err.println("文件删除异常: " + e.getMessage());
        }
    }
}