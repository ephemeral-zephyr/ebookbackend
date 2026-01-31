package com.itheima.backend.entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.Data;

@Data
@Entity
@Table(name = "user_book_annotation")
public class UserBookAnnotation {
    @Id
    private String id; // 直接使用前端生成的 UUID 字符串

    private Long userId;
    private Long bookId;

    private String cfi;          // 高亮位置
    private String text;         // 高亮选中的文字
    private String color;        // 颜色
    private String comment;      // 笔记内容
    private String chapterTitle; // 章节标题
    private Long createdAt;      // 创建时间
}