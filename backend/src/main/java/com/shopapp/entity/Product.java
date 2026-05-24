package com.shopapp.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho bảng "products" trong database
 *
 * @Entity : Đánh dấu class này là một JPA Entity (ánh xạ với table)
 * @Table : Chỉ định tên table trong database
 * @Data : Lombok tự tạo getter, setter, toString, equals, hashCode
 * @NoArgsConstructor / @AllArgsConstructor : Lombok tạo constructor
 */
@Entity
@Table(name = "products")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // Auto increment
    private Long id;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal price;

    @Column(nullable = false)
    private Integer stock; // Số lượng tồn kho

    @Column(nullable = false)
    private boolean deleted = false;

    @Column(length = 100)
    private String category;

    @Column(name = "image_url", length = 500)
    private String imageUrl;

    // Tự động set thời gian tạo khi insert
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // Tự động update thời gian sửa khi update
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        deleted = false;
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
