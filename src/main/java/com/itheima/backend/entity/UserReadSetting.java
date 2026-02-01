package com.itheima.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "user_read_setting")
public class UserReadSetting {
    @Id
    private Long userId; // 直接用 userId 做主键，保证一个用户只有一条设置

    private String theme;       // light, dark, sepia
    private String fontFamily;  // 字体
    private Integer fontSize;   // 字号
    private Double lineHeight;  // 行高
    private Integer fontWeight; // 粗细
    private String viewMode;    // single, double (单页/双页)
    private Double brightness;
    private String customBackgroundColor;
    private String customTextColor;
}