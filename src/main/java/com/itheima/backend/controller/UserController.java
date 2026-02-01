package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.entity.User;
import com.itheima.backend.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile; // 引入文件上传类

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    // 登录 DTO
    @Data
    public static class UserLoginDTO {
        private String username;
        private String password;
    }

    // 🔴 注册接口大改：支持文件上传
    @PostMapping("/register")
    public Result<Void> register(
            @RequestParam("username") String username,
            @RequestParam("password") String password,
            @RequestParam("email") String email,
            @RequestParam(value = "avatar", required = false) MultipartFile avatar // 允许不传头像
    ) {
        try {
            String avatarPath = null;

            // 1. 如果用户上传了头像，处理文件保存
            if (avatar != null && !avatar.isEmpty()) {
                // 定义上传目录 (建议放在项目根目录下的 uploads 文件夹)
                String uploadSubDir = "avatars"; // 定义子目录名称
                String uploadDir = System.getProperty("user.dir") + "/uploads/" + uploadSubDir + "/";
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs(); // 如果目录不存在，创建它
                }

                // 生成唯一文件名，防止重名覆盖
                String originalFilename = avatar.getOriginalFilename();
                String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
                String newFileName = UUID.randomUUID().toString() + suffix;

                // 保存文件到硬盘
                avatar.transferTo(new File(uploadDir + newFileName));

                // 生成访问 URL (对应 WebConfig 配置的静态资源映射)
                // 假设你的后端端口是 8080
                avatarPath = "http://localhost:8080/uploads/" + newFileName;
            }

            // 2. 调用 Service 注册
            userService.register(username, password, email, avatarPath);
            return Result.success();

        } catch (IOException e) {
            return Result.error("头像上传失败: " + e.getMessage());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody UserLoginDTO dto) {
        try {
            String token = userService.login(dto.getUsername(), dto.getPassword());
            User user = userService.findByUsername(dto.getUsername());

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("username", user.getUsername());
            data.put("id", user.getId()); // 3. 【新增】放入 ID
            data.put("avatar", user.getAvatar()); // 👈 把头像也返回给前端
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}