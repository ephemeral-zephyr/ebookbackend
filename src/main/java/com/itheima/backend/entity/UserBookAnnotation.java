package com.itheima.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "user_book_annotation")
public class UserBookAnnotation {
    @Id
    private String id; // 直接使用前端生成的 UUID 字符串

    // 写法 1：关联对象
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore
    private User user;
    private Long bookId;

    private String cfi;          // 高亮位置
    private String text;         // 高亮选中的文字
    private String color;        // 颜色
    private String comment;      // 笔记内容
    private String chapterTitle; // 章节标题
    private Long createdAt;      // 创建时间
}