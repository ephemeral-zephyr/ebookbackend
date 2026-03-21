package com.itheima.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import com.fasterxml.jackson.annotation.JsonIgnore; // ✅ 注意要导入这个包

@Entity
@Table(name = "user_book_progress")
@Data
public class UserBookProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 写法 1：关联对象
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore // ✅ 加上这个注解，打破 JSON 序列化死循环
    private User user;

    private Long bookId;

    @Column(length = 1000) // CFI 字符串可能会很长，给大一点
    private String cfi;

    private Double percentage; // 改为 Double

    private Long updatedAt; // 新增：时间戳 (毫秒)
}