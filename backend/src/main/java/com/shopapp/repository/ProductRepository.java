package com.shopapp.repository;

import com.shopapp.entity.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repository để thao tác với bảng products
 *
 * JpaRepository<Product, Long>:
 * - Product: Entity type
 * - Long: Kiểu dữ liệu của Primary Key
 *
 * Spring Data JPA tự động implement các method CRUD cơ bản:
 * - save(), findById(), findAll(), deleteById(), count(), ...
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {

    /**
     * Tìm sản phẩm theo tên (không phân biệt hoa thường)
     * Spring Data JPA tự generate SQL từ tên method:
     * SELECT * FROM products WHERE LOWER(name) LIKE LOWER('%keyword%')
     */
    List<Product> findByNameContainingIgnoreCase(String name);

    /**
     * Tìm sản phẩm theo danh mục
     */
    List<Product> findByCategory(String category);

    /**
     * Tìm sản phẩm còn hàng (stock > 0)
     */
    List<Product> findByStockGreaterThan(Integer stock);

    Page<Product> findByDeletedFalse(Pageable pageable);

    Page<Product> findByStockGreaterThanAndDeletedFalse(Integer stock, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.deleted = false AND " +
            "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(p.category) LIKE LOWER(CONCAT('%', :keyword, '%')))")
    Page<Product> searchByKeywordAndDeletedFalse(@Param("keyword") String keyword, Pageable pageable);

    java.util.Optional<Product> findByIdAndDeletedFalse(Long id);

    /**
     * Lấy danh sách category không trùng lặp
     */
    @Query("SELECT DISTINCT p.category FROM Product p WHERE p.category IS NOT NULL AND p.deleted = false ORDER BY p.category")
    List<String> findAllCategories();
}
