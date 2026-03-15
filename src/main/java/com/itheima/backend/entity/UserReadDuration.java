package com.itheima.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "user_read_duration", uniqueConstraints = {
        // ✅ 核心修改：加上 book_id，允许一天读多本书
        @UniqueConstraint(columnNames = {"user_id", "read_date", "book_id"})
})
public class UserReadDuration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "read_date", nullable = false)
    private LocalDate readDate;

    // ✅ 新增：记录是哪本书的时长
    @Column(name = "book_id", nullable = false)
    private Long bookId;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;
}