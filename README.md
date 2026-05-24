# 🛒 ShopApp

## 1. Mô tả ngắn gọn

ShopApp là một hệ thống quản lý sản phẩm và đơn hàng. Dự án tập trung vào các yêu cầu chính của bài toán thực tế:

- **Admin quản lý sản phẩm**: xem, thêm, sửa, xóa sản phẩm.
- **User tạo đơn hàng**: chọn sản phẩm còn hàng, gửi thông tin khách hàng và tạo đơn.
- **Admin quản lý đơn hàng**: xem danh sách đơn hàng, lọc theo trạng thái và cập nhật trạng thái.
- **Frontend React** để thao tác trực tiếp trên trình duyệt, kết nối với Spring Boot REST API.

> Mục tiêu của dự án là mô phỏng một chu trình bán hàng đơn giản nhưng đầy đủ: quản lý sản phẩm, đơn hàng và đặt hàng.

---

## 2. Tính năng & tư duy xử lý nghiệp vụ

### 2.1 Quản lý sản phẩm

- Hỗ trợ **CRUD sản phẩm** cho Admin.
- Sản phẩm được **xóa mềm (soft delete)**: dữ liệu vẫn được giữ trong DB, nhưng sẽ bị loại khỏi các API lấy danh sách, tìm kiếm và sản phẩm còn hàng.
- Áp dụng **validation ở Backend** bằng `jakarta.validation` để chặn các dữ liệu sai:
  - `name` bắt buộc, không được rỗng.
  - `price` phải lớn hơn 0.
  - `stock` không được âm.
- Cấu trúc DTO `ProductDTO.Request` và `ProductDTO.Response` giúp tách dữ liệu giao tiếp với DB và client.
- `DELETE /api/products/{id}` hiện thực hiện soft delete thay vì xóa vĩnh viễn.

### 2.2 Tạo đơn hàng

- Endpoint tạo đơn sử dụng `@Transactional` để đảm bảo **tính toàn vẹn dữ liệu** khi lưu đơn hàng và trừ tồn kho.
- Backend **tự tính lại tổng tiền** theo từng dòng sản phẩm thay vì tin tưởng dữ liệu từ Frontend.
- Trước khi tạo đơn, hệ thống **kiểm tra tồn kho** và từ chối khi sản phẩm không đủ hàng.
- Mỗi dòng đơn được lưu trong bảng `order_items` với `unitPrice` tại thời điểm mua để đảm bảo lịch sử giá không bị thay đổi khi sản phẩm được cập nhật sau đó.

### 2.3 Phân trang

- Dữ liệu sản phẩm và đơn hàng được phân trang bằng **Spring Data JPA Pageable** kết hợp `PageRequest.of(page, size, sort)`.
- Việc phân trang giúp hệ thống tối ưu hiệu năng khi dữ liệu lớn và giảm tải cho UI.

### 2.4 Xác thực & phân quyền

- Hệ thống có **JWT-based authentication** thông qua `/api/auth/login`.
- Có hai tài khoản mẫu được tạo sẵn trong `SecurityConfig`:
  - `admin` / `admin123`
  - `user` / `user123`

---

## 3. Công nghệ sử dụng

### 3.1 Backend

- **Java 17**
- **Spring Boot 3.2.5**
- **Spring Data JPA**
- **Spring Security**
- **Spring Validation**
- **JWT (jjwt-api / jjwt-impl / jjwt-jackson)**
- **Lombok**

### 3.2 Frontend

- **React 18.3.1**
- **React Router DOM 6.14.2**
- **Vite 5.4.1**

### 3.3 Database

- **PostgreSQL** (khuyến nghị phiên bản 16.x hoặc tương thích)

### 3.4 Các thư viện bổ trợ

- `spring-boot-starter-validation`
- `spring-boot-starter-security`
- `spring-boot-starter-data-jpa`
- `spring-boot-starter-web`
- `postgresql` driver
- `Lombok`

---

## 4. Kiến trúc mã nguồn & thiết kế Database

### 4.1 Kiến trúc mã nguồn

Dự án được tổ chức theo mô hình **Layered Architecture**:

- **Controller**: nhận HTTP request, validate đầu vào và trả response.
- **Service**: chứa business logic, transaction (`@Transactional`), kiểm tra tồn kho, tính tổng tiền.
- **Repository**: truy vấn dữ liệu với Spring Data JPA.
- **Entity**: ánh xạ trực tiếp với bảng DB.
- **DTO**: đóng gói dữ liệu truyền giữa client và server.
- **Config**: cấu hình security, CORS, và data seeding.

> Nguyên tắc quan trọng: **không viết logic nghiệp vụ trong Controller**; mọi xử lý đều phải đi qua Service.

### 4.2 Thiết kế Database

Hệ thống sử dụng các entity chính:

- `products`
- `orders`
- `order_items`

Quan hệ giữa `Order` và `Product` được xử lý thông qua entity trung gian `OrderItem`, tránh việc lưu trực tiếp mối quan hệ many-to-many thuần túy. Điều này giúp lưu trữ nhiều thông tin bổ sung của từng dòng sản phẩm như:

- `quantity`
- `unit_price`
- `sub_total`

Đặc biệt, trường `unit_price` được lưu lại **tại thời điểm mua hàng** (`price at purchase`) để đảm bảo lịch sử giá không bị ảnh hưởng khi giá sản phẩm thay đổi về sau.

---

## 5. Hướng dẫn cài đặt & chạy ứng dụng

### 5.1 Tạo database

Tạo cơ sở dữ liệu PostgreSQL với tên:

```sql
CREATE DATABASE shopapp_db;
```

### 5.2 Cấu hình môi trường

File cấu hình backend nằm tại:

- `backend/src/main/resources/application.properties`

Sửa các thông tin sau:

```properties
spring.datasource.url=jdbc:postgresql://localhost:5432/shopapp_db
spring.datasource.username=postgres
spring.datasource.password=your_password
```

### 5.3 Dữ liệu mẫu / Seed Data

Dữ liệu mẫu được seed tự động bởi:

- `backend/src/main/java/com/shopapp/config/DataSeeder.java`

Khi app khởi động và bảng `products` chưa có dữ liệu, hệ thống sẽ tự động insert dữ liệu mẫu.

### 5.4 Chạy backend

Từ thư mục `backend`:

```bash
mvn spring-boot:run
```

Hoặc build JAR:

```bash
mvn clean package
java -jar target/shopapp-1.0.0.jar
```

### 5.5 Chạy frontend

Từ thư mục `frontend`:

```bash
npm install
npm run dev
```

Frontend sẽ chạy tại:

- `http://localhost:3000`

Backend mặc định chạy tại:

- `http://localhost:8080`

---

## 6. Đường dẫn truy cập thử nghiệm

### 6.1 Frontend

- `http://localhost:3000/login`
- `http://localhost:3000/admin/products`
- `http://localhost:3000/admin/orders`
- `http://localhost:3000/products`
- `http://localhost:3000/orders/create`

### 6.2 Backend API

#### Auth

- `POST /api/auth/login`

#### Products

- `GET /api/products`
- `GET /api/products/available`
- `GET /api/products/search?keyword=abc`
- `GET /api/products/{id}`
- `POST /api/products`
- `PUT /api/products/{id}`
- `DELETE /api/products/{id}`

#### Orders

- `GET /api/orders`
- `GET /api/orders/{id}`
- `GET /api/orders/status/{status}`
- `POST /api/orders`
- `PATCH /api/orders/{id}/status`

---

## 7. Tài khoản dùng thử

### Admin

- Username: `admin`
- Password: `admin123`

### User

- Username: `user`
- Password: `user123`

> Tài khoản này được tạo bằng `InMemoryUserDetailsManager` trong `SecurityConfig`.

---

## 8. Định hướng phát triển thêm

Dù dự án hiện tại đã đáp ứng được các yêu cầu chính của bài test, vẫn còn nhiều hạng mục có thể mở rộng để trở thành sản phẩm thực tế hơn:

- **Unit tests** cho tầng Service và Repository để tăng độ bảo vệ cho logic nghiệp vụ.
- **Thêm API versioning** như `/api/v1/...` để dễ mở rộng về sau.
- **Bổ sung dashboard cho Admin** để thống kê doanh thu, trạng thái đơn hàng, sản phẩm bán chạy.
- **Tối ưu frontend** với bộ lọc, tìm kiếm và trạng thái xử lý trực quan hơn.
- **Thêm tích hợp CI/CD** để tự động build và test khi có thay đổi.

---

## 9. Tóm tắt nhanh

ShopApp là một dự án demo hoàn chỉnh cho bài test Java Developer với:

- Backend Spring Boot + Spring Security + JPA
- Frontend React + Vite
- CRUD sản phẩm cho Admin
- Tạo đơn hàng và quản lý đơn hàng
- Phân trang bằng Pageable
- JWT auth
- Seed data tự động
