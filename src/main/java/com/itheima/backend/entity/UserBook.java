package com.itheima.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "user_book")
public class UserBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // 写法 1：关联对象
    @ManyToOne
    @JoinColumn(name = "user_id")
    @JsonIgnore // ✅ 告诉它：序列化 User 时，不要带上 User 里的 books
    private User user;
    private String title;    // 书名
    private String author;   // 作者

    // 这里存相对路径，例如 "books/abc.epub" 或 "covers/abc.jpg"
    private String coverPath;
    private String filePath;

    private Long addTime;    // 上传时间
}