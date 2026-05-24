package com.shopapp.service;

import com.shopapp.dto.OrderDTO;
import com.shopapp.entity.Order;
import com.shopapp.entity.Order.OrderStatus;
import com.shopapp.entity.OrderItem;
import com.shopapp.entity.Product;
import com.shopapp.exception.BusinessException;
import com.shopapp.exception.ResourceNotFoundException;
import com.shopapp.repository.OrderRepository;
import com.shopapp.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

/**
 * Service chứa business logic cho Order
 */
@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    // Map trạng thái sang tiếng Việt
    private static final Map<OrderStatus, String> STATUS_LABELS = Map.of(
            OrderStatus.PENDING, "Chờ xác nhận",
            OrderStatus.CONFIRMED, "Đã xác nhận",
            OrderStatus.SHIPPED, "Đang giao hàng",
            OrderStatus.DELIVERED, "Đã giao hàng",
            OrderStatus.CANCELLED, "Đã hủy");

    /**
     * Lấy tất cả đơn hàng (Admin)
     */
    @Transactional(readOnly = true)
    public Page<OrderDTO.Response> getAllOrders(Pageable pageable) {
        return orderRepository.findAllByOrderByCreatedAtDesc(pageable)
                .map(this::toResponse);
    }

    /**
     * Lấy chi tiết 1 đơn hàng
     */
    @Transactional(readOnly = true)
    public OrderDTO.Response getOrderById(Long id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng với ID: " + id));
        return toResponse(order);
    }

    /**
     * Tạo đơn hàng mới (User)
     *
     * Logic:
     * 1. Kiểm tra từng sản phẩm có tồn tại và đủ hàng không
     * 2. Tính tổng tiền
     * 3. Lưu đơn hàng và các dòng item
     * 4. Trừ tồn kho
     */
    @Transactional
    public OrderDTO.Response createOrder(OrderDTO.CreateRequest request) {
        Order order = new Order();
        order.setCustomerName(request.getCustomerName());
        order.setCustomerPhone(request.getCustomerPhone());
        order.setCustomerAddress(request.getCustomerAddress());
        order.setNote(request.getNote());
        order.setStatus(OrderStatus.PENDING);

        BigDecimal totalAmount = BigDecimal.ZERO;

        // Xử lý từng dòng sản phẩm
        for (OrderDTO.OrderItemRequest itemRequest : request.getItems()) {
            // Tìm sản phẩm
            Product product = productRepository.findById(itemRequest.getProductId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Không tìm thấy sản phẩm ID: " + itemRequest.getProductId()));

            // Kiểm tra tồn kho
            if (product.getStock() < itemRequest.getQuantity()) {
                throw new BusinessException(
                        "Sản phẩm '" + product.getName() + "' không đủ hàng. " +
                                "Còn lại: " + product.getStock());
            }

            // Tạo dòng item
            OrderItem item = new OrderItem();
            item.setOrder(order);
            item.setProduct(product);
            item.setQuantity(itemRequest.getQuantity());
            item.setUnitPrice(product.getPrice());
            item.setSubTotal(product.getPrice().multiply(BigDecimal.valueOf(itemRequest.getQuantity())));

            order.getItems().add(item);
            totalAmount = totalAmount.add(item.getSubTotal());

            // Trừ tồn kho
            product.setStock(product.getStock() - itemRequest.getQuantity());
            productRepository.save(product);
        }

        order.setTotalAmount(totalAmount);
        Order saved = orderRepository.save(order);
        return toResponse(saved);
    }

    /**
     * Cập nhật trạng thái đơn hàng (Admin)
     */
    @Transactional
    public OrderDTO.Response updateOrderStatus(Long id, String statusStr) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy đơn hàng ID: " + id));

        // Nếu hủy đơn, hoàn lại tồn kho
        OrderStatus newStatus;
        try {
            newStatus = OrderStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Trạng thái không hợp lệ: " + statusStr);
        }

        if (newStatus == OrderStatus.CANCELLED && order.getStatus() != OrderStatus.CANCELLED) {
            for (OrderItem item : order.getItems()) {
                Product product = item.getProduct();
                product.setStock(product.getStock() + item.getQuantity());
                productRepository.save(product);
            }
        }

        order.setStatus(newStatus);
        Order updated = orderRepository.save(order);
        return toResponse(updated);
    }

    /**
     * Tìm đơn theo trạng thái
     */
    @Transactional(readOnly = true)
    public Page<OrderDTO.Response> getOrdersByStatus(String statusStr, Pageable pageable) {
        final OrderStatus status;
        try {
            status = OrderStatus.valueOf(statusStr.toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new BusinessException("Trạng thái không hợp lệ: " + statusStr);
        }
        return orderRepository.findByStatus(status, pageable)
                .map(this::toResponse);
    }

    // =============================================
    // PRIVATE HELPER METHODS
    // =============================================

    private OrderDTO.Response toResponse(Order order) {
        OrderDTO.Response response = new OrderDTO.Response();
        response.setId(order.getId());
        response.setCustomerName(order.getCustomerName());
        response.setCustomerPhone(order.getCustomerPhone());
        response.setCustomerAddress(order.getCustomerAddress());
        response.setStatus(order.getStatus().name());
        response.setStatusLabel(STATUS_LABELS.getOrDefault(order.getStatus(), order.getStatus().name()));
        response.setTotalAmount(order.getTotalAmount());
        response.setNote(order.getNote());

        if (order.getCreatedAt() != null) {
            response.setCreatedAt(order.getCreatedAt().format(FORMATTER));
        }
        if (order.getUpdatedAt() != null) {
            response.setUpdatedAt(order.getUpdatedAt().format(FORMATTER));
        }

        // Map từng OrderItem
        List<OrderDTO.OrderItemResponse> itemResponses = order.getItems().stream()
                .map(item -> {
                    OrderDTO.OrderItemResponse itemRes = new OrderDTO.OrderItemResponse();
                    itemRes.setId(item.getId());
                    itemRes.setProductId(item.getProduct().getId());
                    itemRes.setProductName(item.getProduct().getName());
                    itemRes.setQuantity(item.getQuantity());
                    itemRes.setUnitPrice(item.getUnitPrice());
                    itemRes.setSubTotal(item.getSubTotal());
                    return itemRes;
                })
                .collect(java.util.stream.Collectors.toList());

        response.setItems(itemResponses);
        return response;
    }
}
