package com.shopapp.service;

import com.shopapp.dto.ProductDTO;
import com.shopapp.entity.Product;
import com.shopapp.exception.ResourceNotFoundException;
import com.shopapp.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.format.DateTimeFormatter;

/**
 * Service chứa business logic cho Product
 *
 * @Service : Đánh dấu là Spring Service Bean
 * @RequiredArgsConstructor : Lombok tạo constructor inject các field final
 * @Transactional : Đảm bảo các operation chạy trong 1 transaction
 */
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;

    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss");

    /**
     * Lấy tất cả sản phẩm
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO.Response> getAllProducts(Pageable pageable) {
        return productRepository.findByDeletedFalse(pageable)
                .map(this::toResponse);
    }

    /**
     * Tìm sản phẩm theo ID
     */
    @Transactional(readOnly = true)
    public ProductDTO.Response getProductById(Long id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + id));
        return toResponse(product);
    }

    /**
     * Tìm kiếm sản phẩm theo keyword
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO.Response> searchProducts(String keyword, Pageable pageable) {
        return productRepository.searchByKeywordAndDeletedFalse(keyword, pageable)
                .map(this::toResponse);
    }

    /**
     * Tạo sản phẩm mới
     */
    @Transactional
    public ProductDTO.Response createProduct(ProductDTO.Request request) {
        Product product = new Product();
        // Map dữ liệu từ DTO vào Entity
        mapRequestToEntity(request, product);

        Product saved = productRepository.save(product);
        return toResponse(saved);
    }

    /**
     * Cập nhật sản phẩm
     */
    @Transactional
    public ProductDTO.Response updateProduct(Long id, ProductDTO.Request request) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + id));

        mapRequestToEntity(request, product);

        Product updated = productRepository.save(product);
        return toResponse(updated);
    }

    /**
     * Xóa sản phẩm
     */
    @Transactional
    public void deleteProduct(Long id) {
        Product product = productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm với ID: " + id));

        product.setDeleted(true);
        productRepository.save(product);
    }

    /**
     * Lấy danh sách sản phẩm còn hàng (dành cho user đặt hàng)
     */
    @Transactional(readOnly = true)
    public Page<ProductDTO.Response> getAvailableProducts(Pageable pageable) {
        return productRepository.findByStockGreaterThanAndDeletedFalse(0, pageable)
                .map(this::toResponse);
    }

    // =============================================
    // PRIVATE HELPER METHODS
    // =============================================

    /**
     * Map dữ liệu từ Request DTO vào Entity
     */
    private void mapRequestToEntity(ProductDTO.Request request, Product product) {
        product.setName(request.getName());
        product.setDescription(request.getDescription());
        product.setPrice(request.getPrice());
        product.setStock(request.getStock());
        product.setCategory(request.getCategory());
        product.setImageUrl(request.getImageUrl());
    }

    /**
     * Convert Entity sang Response DTO
     */
    private ProductDTO.Response toResponse(Product product) {
        ProductDTO.Response response = new ProductDTO.Response();
        response.setId(product.getId());
        response.setName(product.getName());
        response.setDescription(product.getDescription());
        response.setPrice(product.getPrice());
        response.setStock(product.getStock());
        response.setCategory(product.getCategory());
        response.setImageUrl(product.getImageUrl());
        if (product.getCreatedAt() != null) {
            response.setCreatedAt(product.getCreatedAt().format(FORMATTER));
        }
        if (product.getUpdatedAt() != null) {
            response.setUpdatedAt(product.getUpdatedAt().format(FORMATTER));
        }
        return response;
    }
}
