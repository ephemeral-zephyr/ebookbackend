package com.itheima.backend.dto;

import lombok.Data;

@Data
public class UserResetPwdDTO {
    private String email;
    private String code;
    private String newPassword;
}