package com.itheima.backend.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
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
    // ✅ 核心修复：加上 @JsonIgnore
    // 意思是：转 JSON 的时候，忽略这个字段，不要把 user 数据塞进去，防止死循环
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY) // 建议加上 LAZY 懒加载，性能更好
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Column(name = "read_date", nullable = false)
    private LocalDate readDate;

    @Column(name = "duration_minutes", nullable = false)
    private Integer durationMinutes;
}