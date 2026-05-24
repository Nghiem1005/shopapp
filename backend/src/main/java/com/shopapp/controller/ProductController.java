package com.shopapp.controller;

import com.shopapp.dto.ProductDTO;
import com.shopapp.service.ProductService;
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
 * REST Controller xử lý các request liên quan đến Product
 *
 * @RestController : = @Controller + @ResponseBody (tự serialize response thành
 *                 JSON)
 * @RequestMapping : Prefix URL cho tất cả endpoint trong class
 * @CrossOrigin : Cho phép gọi API từ domain khác (CORS)
 * @RequiredArgsConstructor : Lombok inject ProductService qua constructor
 */
@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * GET /api/products
     * Lấy tất cả sản phẩm (Admin)
     */
    @GetMapping
    public ResponseEntity<Page<ProductDTO.Response>> getAllProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = buildPageable(page, size);
        return ResponseEntity.ok(productService.getAllProducts(pageable));
    }

    /**
     * GET /api/products/available
     * Lấy sản phẩm còn hàng (User đặt hàng)
     */
    @GetMapping("/available")
    public ResponseEntity<Page<ProductDTO.Response>> getAvailableProducts(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "6") int size) {
        Pageable pageable = buildPageable(page, size);
        return ResponseEntity.ok(productService.getAvailableProducts(pageable));
    }

    /**
     * GET /api/products/{id}
     * Lấy chi tiết 1 sản phẩm
     *
     * @PathVariable : lấy {id} từ URL
     */
    @GetMapping("/{id}")
    public ResponseEntity<ProductDTO.Response> getProductById(@PathVariable Long id) {
        ProductDTO.Response product = productService.getProductById(id);
        return ResponseEntity.ok(product);
    }

    /**
     * GET /api/products/search?keyword=abc
     * Tìm kiếm sản phẩm
     *
     * @RequestParam : lấy query parameter từ URL
     */
    @GetMapping("/search")
    public ResponseEntity<Page<ProductDTO.Response>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size) {
        Pageable pageable = buildPageable(page, size);
        return ResponseEntity.ok(productService.searchProducts(keyword, pageable));
    }

    /**
     * POST /api/products
     * Tạo sản phẩm mới (Admin)
     *
     * @RequestBody : đọc JSON body từ request
     * @Valid : kích hoạt validation cho DTO
     */
    @PostMapping
    public ResponseEntity<ProductDTO.Response> createProduct(
            @Valid @RequestBody ProductDTO.Request request) {
        ProductDTO.Response created = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    /**
     * PUT /api/products/{id}
     * Cập nhật sản phẩm (Admin)
     */
    @PutMapping("/{id}")
    public ResponseEntity<ProductDTO.Response> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductDTO.Request request) {
        ProductDTO.Response updated = productService.updateProduct(id, request);
        return ResponseEntity.ok(updated);
    }

    /**
     * DELETE /api/products/{id}
     * Xóa sản phẩm (Admin)
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.noContent().build(); // 204 No Content
    }

    private Pageable buildPageable(int page, int size) {
        return PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
    }
}
