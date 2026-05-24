package com.shopapp.repository;

import com.shopapp.entity.Order;
import com.shopapp.entity.Order.OrderStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository để thao tác với bảng orders
 */
@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {

    /**
     * Tìm đơn hàng theo trạng thái
     */
    List<Order> findByStatus(OrderStatus status);

    Page<Order> findByStatus(OrderStatus status, Pageable pageable);

    /**
     * Tìm đơn hàng theo tên khách hàng
     */
    List<Order> findByCustomerNameContainingIgnoreCase(String customerName);

    /**
     * Lấy tất cả đơn hàng, sắp xếp mới nhất lên đầu
     */
    List<Order> findAllByOrderByCreatedAtDesc();

    Page<Order> findAllByOrderByCreatedAtDesc(Pageable pageable);

    /**
     * Đếm số đơn hàng theo trạng thái
     */
    Long countByStatus(OrderStatus status);
}
