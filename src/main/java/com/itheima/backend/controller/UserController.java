package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.dto.UserInfoDTO;
import com.itheima.backend.dto.UserLoginDTO;
import com.itheima.backend.dto.UserRegisterDTO;
import com.itheima.backend.entity.User;
import com.itheima.backend.service.UserService;
import com.itheima.backend.utils.BaseContext;
import com.itheima.backend.dto.UserUpdateDTO; // 👈 别忘了导包
import com.itheima.backend.dto.UserPasswordDTO;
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

    // 👇 【新增】获取当前登录用户信息
    // 对应前端请求: GET /api/user/info
    @GetMapping("/info")
    public Result<UserInfoDTO> getUserInfo() {
        // 1. 从 BaseContext 获取当前登录用户 ID
        Long currentUserId = BaseContext.getCurrentId();

        // 👇 加这行日志，看看后端到底拿到了什么 ID
        System.out.println("当前请求的用户ID: " + currentUserId);

        // 2. 查询 Service
        UserInfoDTO userInfo = userService.getUserInfo(currentUserId);

        // 3. 返回
        return Result.success(userInfo);
    }

    /**
     * 上传头像接口
     * POST /user/avatar
     */
    @PostMapping("/avatar")
    public Result<String> uploadAvatar(@RequestParam("avatar") MultipartFile file) throws IOException {
        // 1. 校验文件
        if (file.isEmpty()) {
            return Result.error("上传文件不能为空");
        }

        // 2. 获取原始文件名和后缀 (例如 .jpg)
        String originalFilename = file.getOriginalFilename();
        String ext = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            ext = originalFilename.substring(originalFilename.lastIndexOf("."));
        }

        // 3. 生成唯一文件名 (防止重名覆盖)
        String fileName = UUID.randomUUID().toString() + ext;

        // 4. 准备保存目录 (项目根目录下的 uploads 文件夹)
        String projectPath = System.getProperty("user.dir");
        File dir = new File(projectPath + "/uploads/avatars");
        if (!dir.exists()) {
            dir.mkdirs(); // 如果目录不存在，自动创建
        }

        // 5. 保存文件到硬盘
        file.transferTo(new File(dir, fileName));

        // 6. 生成可访问的 URL
        // 假设你的后端运行在 localhost:8080，这个 URL 给前端用来显示图片
        // 注意：这需要在 WebConfig 里配置 addResourceHandlers 才能访问 (你之前已经配过了)
        String avatarUrl = "http://localhost:8080/uploads/avatars/" + fileName;

        // 7. 更新数据库里的头像字段
        Long currentUserId = BaseContext.getCurrentId();
        userService.updateAvatar(currentUserId, avatarUrl);

        // 8. 返回 URL 给前端 (前端拿到后可以立即更新页面显示)
        return Result.success(avatarUrl);
    }

    /**
     * 修改个人信息
     * PUT /api/user/update
     */
    @PutMapping("/update")
    public Result<String> updateUserInfo(@RequestBody UserUpdateDTO updateDTO) {
        // 1. 获取当前登录用户 ID
        Long userId = BaseContext.getCurrentId();

        // 2. 调用 Service 更新
        userService.updateUserInfo(userId, updateDTO.getUsername(), updateDTO.getEmail());

        return Result.success("修改成功");
    }

    /**
     * 修改密码
     * PATCH /api/user/updatePwd
     */
    @PatchMapping("/updatePwd")
    public Result<String> updatePassword(@RequestBody UserPasswordDTO pwdDTO) {
        // 1. 获取当前用户 ID
        Long userId = BaseContext.getCurrentId();

        // 2. 校验参数非空
        if (pwdDTO.getOld_pwd() == null || pwdDTO.getNew_pwd() == null || pwdDTO.getRe_pwd() == null) {
            return Result.error("缺少必要的参数");
        }

        // 3. 调用 Service
        userService.updatePassword(userId, pwdDTO.getOld_pwd(), pwdDTO.getNew_pwd(), pwdDTO.getRe_pwd());

        return Result.success("密码修改成功");
    }
}