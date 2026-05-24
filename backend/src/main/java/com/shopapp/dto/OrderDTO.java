package com.shopapp.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * DTO cho Order và OrderItem
 */
public class OrderDTO {

    /**
     * Request khi tạo đơn hàng mới
     */
    @Data
    public static class CreateRequest {

        @NotBlank(message = "Tên khách hàng không được để trống")
        @Size(max = 200, message = "Tên tối đa 200 ký tự")
        private String customerName;

        @Size(max = 20, message = "Số điện thoại tối đa 20 ký tự")
        private String customerPhone;

        private String customerAddress;

        private String note;

        @NotEmpty(message = "Đơn hàng phải có ít nhất 1 sản phẩm")
        @Valid
        private List<OrderItemRequest> items;
    }

    /**
     * Request cho từng dòng sản phẩm trong đơn
     */
    @Data
    public static class OrderItemRequest {

        @NotNull(message = "Product ID không được để trống")
        private Long productId;

        @NotNull(message = "Số lượng không được để trống")
        @Min(value = 1, message = "Số lượng phải ít nhất là 1")
        private Integer quantity;
    }

    /**
     * Response trả về thông tin đơn hàng
     */
    @Data
    public static class Response {
        private Long id;
        private String customerName;
        private String customerPhone;
        private String customerAddress;
        private String status;
        private String statusLabel; // Nhãn tiếng Việt
        private BigDecimal totalAmount;
        private String note;
        private List<OrderItemResponse> items;
        private String createdAt;
        private String updatedAt;
    }

    /**
     * Response cho từng dòng item trong đơn
     */
    @Data
    public static class OrderItemResponse {
        private Long id;
        private Long productId;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal subTotal;
    }

    /**
     * Request cập nhật trạng thái đơn hàng (Admin)
     */
    @Data
    public static class UpdateStatusRequest {
        @NotBlank(message = "Trạng thái không được để trống")
        private String status;
    }
}
