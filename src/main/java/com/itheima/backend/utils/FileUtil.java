package com.itheima.backend.utils;

import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

public class FileUtil {

    // ==========================================
    // 🚀 路径配置区 (本地开发 vs 服务器部署)
    // ==========================================

    // 🔴 [本地开发环境] 动态获取当前项目的根目录 (兼容 Windows 防止找不到路径)
    public static final String BASE_PATH = System.getProperty("user.dir") + "/uploads/";

    // 🟢 [线上服务器环境] 部署到 Linux 服务器时，请注释掉上面的动态路径，并解开这行的注释
    // public static final String BASE_PATH = "/www/wwwroot/uploads/";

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

        // 强制使用绝对路径转换，防止 Tomcat 将其拼接到临时目录下
        File destFile = new File(dir.getAbsolutePath(), newName);
        file.transferTo(destFile);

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

        // 强制使用绝对路径
        File destFile = new File(dir.getAbsolutePath(), newName);
        file.transferTo(destFile);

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

        // 强制使用绝对路径
        File destFile = new File(dir.getAbsolutePath(), newFileName);
        file.transferTo(destFile);

        return DOMAIN + subPath + newFileName;
    }

    /**
     * 通用的文件删除方法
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
            String filePath;
            if (webPath.contains(DOMAIN)) {
                // 动态替换：不管当前 BASE_PATH 是本地还是服务器，都能正确映射
                filePath = webPath.replace(DOMAIN, BASE_PATH);
            } else {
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