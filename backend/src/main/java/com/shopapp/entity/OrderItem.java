package com.shopapp.entity;

import jakarta.persistence.*;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * Entity đại diện cho từng dòng sản phẩm trong đơn hàng
 * Bảng "order_items" trong database
 */
@Entity
@Table(name = "order_items")
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Quan hệ nhiều OrderItem thuộc về 1 Order
    // @ManyToOne: nhiều dòng item -> 1 đơn hàng
    // @JoinColumn: tên cột khóa ngoại trong bảng order_items
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "order_id", nullable = false)
    private Order order;

    // Quan hệ nhiều OrderItem có thể dùng cùng 1 Product
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantity;

    // Giá tại thời điểm đặt hàng (không thay đổi dù product.price thay đổi)
    @Column(name = "unit_price", nullable = false, precision = 15, scale = 2)
    private BigDecimal unitPrice;

    @Column(name = "sub_total", nullable = false, precision = 15, scale = 2)
    private BigDecimal subTotal; // = quantity * unitPrice
}
