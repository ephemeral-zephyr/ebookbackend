package com.itheima.backend.controller;

import com.itheima.backend.common.Result;
import com.itheima.backend.entity.User;
import com.itheima.backend.service.UserService;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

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

    @PostMapping("/register")
    public Result<Void> register(@RequestBody UserLoginDTO dto) {
        try {
            userService.register(dto.getUsername(), dto.getPassword());
            return Result.success();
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

            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}