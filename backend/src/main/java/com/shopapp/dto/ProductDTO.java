package com.shopapp.dto;

import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;

/**
 * DTO (Data Transfer Object) cho Product
 *
 * DTO được dùng để nhận dữ liệu từ request và trả về response
 * Không nên dùng Entity trực tiếp để tránh lộ thông tin không cần thiết
 */
public class ProductDTO {

    /**
     * Request DTO: dữ liệu client gửi lên khi tạo/sửa sản phẩm
     */
    @Data
    public static class Request {

        @NotBlank(message = "Tên sản phẩm không được để trống")
        @Size(max = 200, message = "Tên sản phẩm tối đa 200 ký tự")
        private String name;

        private String description;

        @NotNull(message = "Giá sản phẩm không được để trống")
        @DecimalMin(value = "0.0", inclusive = false, message = "Giá phải lớn hơn 0")
        private BigDecimal price;

        @NotNull(message = "Số lượng tồn kho không được để trống")
        @Min(value = 0, message = "Số lượng không được âm")
        private Integer stock;

        @Size(max = 100, message = "Danh mục tối đa 100 ký tự")
        private String category;

        private String imageUrl;
    }

    /**
     * Response DTO: dữ liệu server trả về cho client
     */
    @Data
    public static class Response {
        private Long id;
        private String name;
        private String description;
        private BigDecimal price;
        private Integer stock;
        private String category;
        private String imageUrl;
        private String createdAt;
        private String updatedAt;
    }
}
