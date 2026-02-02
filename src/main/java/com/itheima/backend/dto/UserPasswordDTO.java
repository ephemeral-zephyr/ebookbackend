package com.itheima.backend.dto;

import lombok.Data;

@Data
public class UserPasswordDTO {
    private String old_pwd; // 旧密码
    private String new_pwd; // 新密码
    private String re_pwd;  // 确认新密码
}