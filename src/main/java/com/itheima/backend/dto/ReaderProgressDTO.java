package com.itheima.backend.dto;

import lombok.Data;

@Data
public class ReaderProgressDTO {
    private Long bookId;
    private String cfi;
    private Integer percentage;
}

