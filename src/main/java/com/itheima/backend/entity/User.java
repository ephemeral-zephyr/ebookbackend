package com.itheima.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "user")
@Data
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(nullable = false)
    private String password; // 实际项目中应该加密存储 (如 BCrypt)

    private String email;

    private String avatar;

    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    // ✅✅✅ 新增以下代码：建立级联关系

    // 1. 关联书架 (UserBook)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_id") // 指向 UserBook 表里的 user_id 列
    @JsonIgnore  // ✅✅✅ 必须加上这个！防止死循环
    private List<UserBook> books;

    // 2. 关联阅读进度 (UserBookProgress)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<UserBookProgress> progresses;

    // 3. 关联笔记/高亮 (UserBookAnnotation) - 注意看你的实体类名是否叫这个
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<UserBookAnnotation> annotations;

    // 4. 关联阅读设置 (UserReadSetting)
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<UserReadSetting> settings;

    // 5. 关联统计数据 (UserReadDuration) - 就是刚才加的那个统计
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true)
    @JoinColumn(name = "user_id")
    private List<UserReadDuration> durations;

}