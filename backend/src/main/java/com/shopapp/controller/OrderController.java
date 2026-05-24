package com.shopapp.controller;

import com.shopapp.dto.OrderDTO;
import com.shopapp.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * REST Controller xử lý các request liên quan đến Order
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    /**
     * GET /api/orders
     * Lấy tất cả đơn hàng (Admin)
     */
    @GetMapping
    public ResponseEntity<Page<OrderDTO.Response>> getAllOrders(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = buildPageable(page, size);
        return ResponseEntity.ok(orderService.getAllOrders(pageable));
    }

    /**
     * GET /api/orders/{id}
     * Lấy chi tiết 1 đơn hàng
     */
    @GetMapping("/{id}")
    public ResponseEntity<OrderDTO.Response> getOrderById(@PathVariable Long id) {
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    /**
     * GET /api/orders/status/{status}
     * Lọc đơn hàng theo trạng thái
     * VD: GET /api/orders/status/PENDING
     */
    @GetMapping("/status/{status}")
    public ResponseEntity<Page<OrderDTO.Response>> getOrdersByStatus(
            @PathVariable String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = buildPageable(page, size);
        return ResponseEntity.ok(orderService.getOrdersByStatus(status, pageable));
    }

    /**
     * POST /api/orders
     * Tạo đơn hàng mới (User)
     */
    @PostMapping
    public ResponseEntity<OrderDTO.Response> createOrder(
            @Valid @RequestBody OrderDTO.CreateRequest request) {
        OrderDTO.Response created = orderService.createOrder(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PATCH /api/orders/{id}/status
     * Cập nhật trạng thái đơn hàng (Admin)
     *
     * Dùng PATCH thay vì PUT vì chỉ update 1 field (status)
     */
    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderDTO.Response> updateOrderStatus(
            @PathVariable Long id,
            @Valid @RequestBody OrderDTO.UpdateStatusRequest request) {
        OrderDTO.Response updated = orderService.updateOrderStatus(id, request.getStatus());
        return ResponseEntity.ok(updated);
    }

    private Pageable buildPageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
