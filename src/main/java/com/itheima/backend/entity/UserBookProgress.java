package com.itheima.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Entity
@Table(name = "user_book_progress")
@Data
public class UserBookProgress {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;
    private Long bookId;

    @Column(length = 1000) // CFI 字符串可能会很长，给大一点
    private String cfi;

    private Double percentage; // 改为 Double

    private Long updatedAt; // 新增：时间戳 (毫秒)
}