package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.dto.UserLoginDTO;
import com.itheima.backend.dto.UserRegisterDTO;
import com.itheima.backend.entity.User;
import com.itheima.backend.service.UserService;
import jakarta.servlet.http.HttpSession;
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
//    @Data
//    public static class UserLoginDTO {
//        private String username;
//        private String password;
//    }

    // 🔴 注册接口大改：支持文件上传
    @PostMapping("/register")
    public Result<Void> register(UserRegisterDTO registerDTO, HttpSession session) {


        // 1. 校验邮箱验证码
        String sessionCode = (String) session.getAttribute("REGISTER_CODE");
        String sessionEmail = (String) session.getAttribute("REGISTER_EMAIL");
        Long sessionTime = (Long) session.getAttribute("REGISTER_TIME"); // 获取发送时间

        if (sessionCode == null || !sessionCode.equals(registerDTO.getCode())) {
            return Result.error("验证码错误或已失效");
        }
        if (!registerDTO.getEmail().equals(sessionEmail)) {
            return Result.error("接收验证码的邮箱与当前填写不一致");
        }

        // 3. 核心修改：检查有效期 (5分钟 = 300000 毫秒)
        if (sessionTime == null || (System.currentTimeMillis() - sessionTime > 5 * 60 * 1000)) {
            // 清除过期的验证码
            session.removeAttribute("REGISTER_CODE");
            session.removeAttribute("REGISTER_EMAIL");
            session.removeAttribute("REGISTER_TIME");
            return Result.error("验证码已过期，请重新获取");
        }

        // 验证通过，清除 Session
        session.removeAttribute("REGISTER_CODE");
        session.removeAttribute("REGISTER_EMAIL");
        session.removeAttribute("REGISTER_TIME"); // 别忘了清除时间戳

        try {
            String avatarPath = null;
            MultipartFile avatarFile = registerDTO.getAvatar();

            // 2. 处理头像上传
            if (avatarFile != null && !avatarFile.isEmpty()) {
                String uploadSubDir = "avatars";
                String uploadDir = System.getProperty("user.dir") + "/uploads/" + uploadSubDir + "/";
                File dir = new File(uploadDir);
                if (!dir.exists()) {
                    dir.mkdirs();
                }

                String originalFilename = avatarFile.getOriginalFilename();
                String suffix = originalFilename.substring(originalFilename.lastIndexOf("."));
                String newFileName = UUID.randomUUID().toString() + suffix;

                avatarFile.transferTo(new File(uploadDir + newFileName));

                // 假设后端端口是 8080
                avatarPath = "http://localhost:8080/uploads/" + uploadSubDir + "/" + newFileName;
            }

            // 3. 调用 Service
            userService.register(
                    registerDTO.getUsername(),
                    registerDTO.getPassword(),
                    registerDTO.getEmail(),
                    avatarPath
            );

            return Result.success();

        } catch (IOException e) {
            return Result.error("头像上传失败: " + e.getMessage());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@RequestBody UserLoginDTO loginDTO, HttpSession session) {
        // 1. 校验图形验证码
        String sessionCode = (String) session.getAttribute("LOGIN_CAPTCHA");
        // session.removeAttribute("LOGIN_CAPTCHA"); // 建议校验完成后删除，防止重放

        if (loginDTO.getCode() == null || sessionCode == null || !sessionCode.equalsIgnoreCase(loginDTO.getCode())) {
            return Result.error("图形验证码错误");
        }

        try {
            // 2. 调用 Service 登录
            String token = userService.login(loginDTO.getUsername(), loginDTO.getPassword());

            // 3. 获取用户信息返回
            User user = userService.findByUsername(loginDTO.getUsername());

            Map<String, Object> data = new HashMap<>();
            data.put("token", token);
            data.put("username", user.getUsername());
            data.put("id", user.getId());
            data.put("avatar", user.getAvatar());
            return Result.success(data);

        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}