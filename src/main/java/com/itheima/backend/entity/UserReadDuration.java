package com.itheima.backend.entity;

import jakarta.persistence.*;
import lombok.Data;
import java.time.LocalDate;

@Entity
@Data
@Table(name = "user_read_duration", uniqueConstraints = {
        @UniqueConstraint(columnNames = {"user_id", "read_date"})
})
public class UserReadDuration {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // ✅ 修改：只保留 @ManyToOne 和 @JoinColumn
    @ManyToOne(fetch = FetchType.LAZY) // 建议加上 LAZY 懒加载，性能更好
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "read_date", nullable = false)
    private LocalDate readDate;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;
}