package com.shopapp.config;

import com.shopapp.entity.Product;
import com.shopapp.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

/**
 * DataSeeder - Tự động tạo dữ liệu mẫu khi khởi động app (nếu DB trống)
 *
 * CommandLineRunner: chạy sau khi Spring Boot khởi động xong
 */
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

        private final ProductRepository productRepository;

        @Override
        public void run(String... args) throws Exception {
                // Chỉ seed nếu chưa có data
                if (productRepository.count() == 0) {
                        seedProducts();
                        System.out.println("✅ Đã tạo dữ liệu mẫu thành công!");
                }
        }

        private void seedProducts() {
                Product[] products = {
                                createProduct("iPhone 15 Pro", "Smartphone cao cấp của Apple, chip A17 Pro",
                                                new BigDecimal("29990000"), 50, "Điện thoại",
                                                "https://cdn2.cellphones.com.vn/insecure/rs:fill:358:358/q:90/plain/https://cellphones.com.vn/media/catalog/product/i/p/iphone-15-pro-max_2__5_2_1_1.jpg"),

                                createProduct("Samsung Galaxy S24", "Điện thoại flagship Android 2024",
                                                new BigDecimal("22990000"), 35, "Điện thoại",
                                                "https://cdn2.fptshop.com.vn/unsafe/1920x0/filters:format(webp):quality(75)/2024_1_29_638421471246167545_samsung-galaxy-s24-xam-1.png"),

                                createProduct("MacBook Air M3", "Laptop Apple siêu mỏng nhẹ, hiệu năng mạnh",
                                                new BigDecimal("32990000"), 20, "Laptop",
                                                "https://asmcbenefits.org/specsv3/images/MacBook_Air_Silver_2-up_Screen__USEN.jpg"),

                                createProduct("Dell XPS 15", "Laptop cao cấp cho dân sáng tạo",
                                                new BigDecimal("35990000"), 15, "Laptop",
                                                "https://asmcbenefits.org/specsv3/images/MacBook_Air_Silver_2-up_Screen__USEN.jpg"),

                                createProduct("AirPods Pro 2", "Tai nghe không dây chống ồn chủ động",
                                                new BigDecimal("6490000"), 100, "Phụ kiện",
                                                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcQZ5ydpG4l1ru1pheQ2rq0CtE8LSQATZ3VTjw&s"),

                                createProduct("Bàn phím cơ Keychron K2", "Bàn phím cơ compact 75% wireless",
                                                new BigDecimal("2290000"), 60, "Phụ kiện",
                                                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcT3XZupcfrm_61k0bcJCGoFmCql_sOF0HFRXw&s"),

                                createProduct("iPad Air 5", "Máy tính bảng Apple chip M1",
                                                new BigDecimal("16990000"), 25, "Máy tính bảng",
                                                "https://cdn2.fptshop.com.vn/unsafe/1920x0/filters:format(webp):quality(75)/2022_12_5_638058448653988352_ipad-air-5-wf-5g-xam-1.jpg"),

                                createProduct("Chuột Logitech MX Master 3", "Chuột không dây cao cấp cho công việc",
                                                new BigDecimal("2190000"), 80, "Phụ kiện",
                                                "https://encrypted-tbn0.gstatic.com/images?q=tbn:ANd9GcSOdfQI5elQ3G03j9ZeV5vPYhe_317983eBxA&s"),
                };

                for (Product p : products) {
                        productRepository.save(p);
                }
        }

        private Product createProduct(String name, String desc, BigDecimal price,
                        int stock, String category, String imageUrl) {
                Product p = new Product();
                p.setName(name);
                p.setDescription(desc);
                p.setPrice(price);
                p.setStock(stock);
                p.setCategory(category);
                p.setImageUrl(imageUrl);
                return p;
        }
}
