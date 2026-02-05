package com.itheima.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "user_read_setting")
public class UserReadSetting {

    // ✅ 修改点：
    // 1. 必须有 @Id
    // 2. 对于设置表，最好的方式是让 user_id 既是主键，又是外键
    // 3. 删掉 private User user; 避免重复映射报错
    @Id
    @Column(name = "user_id")
    private Long userId;

    private String theme;
    private String fontFamily;
    private Integer fontSize;
    private Double lineHeight;
    private Integer fontWeight;
    private String viewMode;
    private Double brightness;
    private String customBackgroundColor;
    private String customTextColor;
}