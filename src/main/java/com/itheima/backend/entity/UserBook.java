package com.itheima.backend.entity;

import jakarta.persistence.*;
import lombok.Data;

@Data
@Entity
@Table(name = "user_book")
public class UserBook {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Long userId;     // 谁传的
    private String title;    // 书名
    private String author;   // 作者

    // 这里存相对路径，例如 "books/abc.epub" 或 "covers/abc.jpg"
    private String coverPath;
    private String filePath;

    private Long addTime;    // 上传时间
}