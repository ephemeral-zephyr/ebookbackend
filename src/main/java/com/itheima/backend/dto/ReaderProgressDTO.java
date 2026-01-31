package com.itheima.backend.dto;

import lombok.Data;

@Data
public class ReaderProgressDTO {
    private Long bookId;
    private String cfi;
    private Double percentage; // 改为 Double
    private Long updatedAt;    // 新增
}