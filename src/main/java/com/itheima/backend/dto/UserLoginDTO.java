package com.itheima.backend.dto;

import lombok.Data;

@Data
public class UserLoginDTO {
    private String username;
    private String password;
    private String code; // 新增：图形验证码
}