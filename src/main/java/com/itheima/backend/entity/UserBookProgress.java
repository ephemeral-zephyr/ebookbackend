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
    private String cfi;
    private Integer percentage;
}


