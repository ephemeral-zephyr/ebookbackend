package com.itheima.backend.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class UserRegisterDTO {
    private String username;
    private String password;
    private String email;
    private String code; // 邮箱验证码
    private MultipartFile avatar; // 头像文件
}