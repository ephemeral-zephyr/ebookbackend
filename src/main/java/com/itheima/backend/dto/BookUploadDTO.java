package com.itheima.backend.dto;

import lombok.Data;
import org.springframework.web.multipart.MultipartFile;

@Data
public class BookUploadDTO {
    // 对应前端 formData.append('file', ...)
    private MultipartFile file;

    // 对应前端 formData.append('cover', ...)
    private MultipartFile cover;

    // 对应前端 formData.append('title', ...)
    private String title;

    // 对应前端 formData.append('author', ...)
    private String author;
}