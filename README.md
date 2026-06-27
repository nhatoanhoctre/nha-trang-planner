# Nha Trang Escape

Website Travel Planner 3 ngày 2 đêm tại Nha Trang, xây dựng bằng Spring Boot MVC, Thymeleaf và MySQL. Dự án hiển thị lịch trình dạng timeline, nhiều lựa chọn nhà hàng cho mỗi bữa, modal chi tiết tải bằng REST API, carousel ảnh, bản đồ Leaflet và trang quản trị CRUD cơ bản.

## 1. Tính năng chính

- Lịch trình 29/06/2026–01/07/2026 theo 3 tab ngày.
- 28 mốc hoạt động: đến nơi, nhận/trả phòng, tham quan, ăn uống, di chuyển và rời thành phố.
- Mỗi bữa trưa/tối có 3–4 lựa chọn phù hợp thực tế của lịch trình.
- 23 địa điểm, 69 ảnh mẫu, 59 tag được khởi tạo bằng `data.sql`.
- Modal chi tiết tải bằng `fetch()` từ `/api/places/{id}` và `/api/places/{id}/images`.
- Swiper carousel, skeleton loading, ảnh fallback và xử lý mất mạng.
- Trang SEO riêng `/dia-diem/{slug}`.
- Bản đồ Leaflet + OpenStreetMap, marker theo loại địa điểm.
- Trang admin thêm/sửa/xóa địa điểm và chỉnh sửa mốc lịch trình.
- API Pexels chỉ gọi từ backend, API key lấy từ biến môi trường.
- Spring Cache + Caffeine, DTO, batch fetch và `open-in-view=false`.
- CSRF mặc định của Spring Security cho form admin.

> Giá, rating và tọa độ nhà hàng trong dữ liệu mẫu được chuyển từ tài liệu kế hoạch hoặc dùng làm dữ liệu khởi tạo. Hãy xác minh lại trước chuyến đi và chỉnh sửa trong `/admin`.

## 2. Công nghệ

- Java 17+
- Spring Boot 3.3.5
- Spring MVC, Spring Data JPA, Hibernate
- Thymeleaf, Bootstrap 5, JavaScript thuần
- Swiper.js, Leaflet, Bootstrap Icons
- MySQL 8, Maven
- Caffeine Cache
- JUnit 5, Mockito, MockMvc, H2 cho test

## 3. Kiến trúc

```text
Browser
  ├─ Thymeleaf MVC pages
  ├─ fetch('/api/places/...')
  └─ Leaflet / Swiper
          │
Spring MVC Controllers + REST Controllers
          │
Services (Trip, Place, Image, Schedule)
          │
DTO mapping + validation + cache
          │
Spring Data JPA repositories
          │
MySQL 8

ImageService → PexelsImageProvider → Pexels API
             ↘ place_images cache in MySQL
```

## 4. Yêu cầu môi trường

- JDK 17 hoặc 21
- MySQL 8
- Maven 3.9+, hoặc dùng `mvnw`/`mvnw.cmd`
- Kết nối mạng để tải CDN frontend, OpenStreetMap và ảnh ngoài

Kiểm tra:

```bash
java -version
mvn -version
```

## 5. Tạo database

```sql
CREATE DATABASE nha_trang_planner
CHARACTER SET utf8mb4
COLLATE utf8mb4_unicode_ci;
```

`schema.sql` tự tạo bảng khi ứng dụng khởi động. `data.sql` dùng `INSERT IGNORE`, vì vậy có thể chạy lại mà không nhân đôi các bản ghi có cùng ID.

## 6. Cấu hình biến môi trường

### Windows PowerShell

```powershell
$env:DB_URL="jdbc:mysql://localhost:3306/nha_trang_planner?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Ho_Chi_Minh"
$env:DB_USERNAME="root"
$env:DB_PASSWORD="your_password"
$env:PEXELS_API_KEY="your_pexels_key"
```

### Linux/macOS

```bash
export DB_URL='jdbc:mysql://localhost:3306/nha_trang_planner?useUnicode=true&characterEncoding=utf8&serverTimezone=Asia/Ho_Chi_Minh'
export DB_USERNAME='root'
export DB_PASSWORD='your_password'
export PEXELS_API_KEY='your_pexels_key'
```

Không có `PEXELS_API_KEY`, website vẫn chạy bằng ảnh đã lưu trong `place_images` và ảnh fallback.

## 7. Chạy dự án

```bash
mvn clean install
mvn spring-boot:run
```

Hoặc:

```bash
./mvnw clean install
./mvnw spring-boot:run
```

Windows:

```bat
mvnw.cmd clean install
mvnw.cmd spring-boot:run
```

Truy cập:

- Website: `http://localhost:8080`
- Địa điểm: `http://localhost:8080/dia-diem`
- Ẩm thực: `http://localhost:8080/am-thuc`
- Khách sạn: `http://localhost:8080/khach-san`
- Admin: `http://localhost:8080/admin`

## 8. API chính

```http
GET /api/trips/1
GET /api/trips/1/days
GET /api/trips/1/days/2
GET /api/places/6
GET /api/places/6/images
GET /api/places?type=RESTAURANT
GET /api/images/search?keyword=Hon%20Tam%20Nha%20Trang&limit=6
```

Phản hồi thành công:

```json
{
  "success": true,
  "message": "Lấy dữ liệu thành công",
  "data": {}
}
```

## 9. Quản trị dữ liệu

Tại `/admin`:

- Thêm địa điểm.
- Sửa địa chỉ, giá, rating, ảnh bìa, tọa độ và mô tả.
- Xóa địa điểm không còn được tham chiếu.
- Thêm, xóa, sắp xếp ảnh và đặt ảnh bìa.
- Thêm/sửa/xóa lựa chọn nhà hàng, đổi thứ tự, giá, món đề xuất và đánh dấu lựa chọn ưu tiên.
- Chỉnh sửa tiêu đề, thời gian, giá và ghi chú của mốc lịch trình.

Dự án để mở quyền admin nhằm dễ chạy bản demo. Khi triển khai thật, hãy thêm đăng nhập và phân quyền `ROLE_ADMIN` trong `SecurityConfig`.

## 10. Tích hợp Pexels

Luồng xử lý:

1. Frontend gọi `/api/places/{id}/images`.
2. `ImageService` đọc `place_images`.
3. Nếu chưa có ảnh, backend gọi Pexels bằng `PEXELS_API_KEY`.
4. Kết quả được lưu vào MySQL.
5. Lần sau trả dữ liệu đã lưu, không gọi lại API ngoài.
6. Nếu API lỗi hoặc timeout, trả ảnh fallback.

Timeout kết nối 3 giây, timeout đọc 6 giây và retry tối đa 2 lần. Cache từ khóa Pexels trong 12 giờ.

## 11. Chạy test

```bash
mvn test
```

Test dùng H2 in-memory, không cần MySQL:

- Unit test fallback ảnh và lỗi không tìm thấy địa điểm.
- Unit test sắp xếp timeline và lựa chọn nhà hàng.
- Integration test trang chủ HTTP 200.
- Integration test API địa điểm, 404 và lịch trình theo ngày.

## 12. Cấu trúc thư mục

```text
src/main/java/com/example/nhatrangplanner
├── config
├── controller
├── dto
├── entity
├── enums
├── exception
├── repository
└── service

src/main/resources
├── static/css
├── static/js
├── static/images
├── templates/fragments
├── templates/admin
├── templates/error
├── application.yml
├── schema.sql
└── data.sql
```

## 13. Lỗi thường gặp

### `Access denied for user`

Kiểm tra `DB_USERNAME`, `DB_PASSWORD` và quyền của tài khoản MySQL.

### `Unknown database nha_trang_planner`

Chạy câu lệnh tạo database ở mục 5.

### Ảnh Pexels không xuất hiện

- Kiểm tra `PEXELS_API_KEY`.
- Địa điểm đã có ảnh trong `place_images` thì hệ thống ưu tiên ảnh đã lưu.
- Kiểm tra kết nối mạng và hạn mức API.

### Trang có CSS nhưng bản đồ trống

Kiểm tra trình duyệt có chặn tài nguyên CDN hoặc tile OpenStreetMap không.

### Xóa địa điểm bị lỗi khóa ngoại

Địa điểm đang được lịch trình hoặc lựa chọn nhà hàng sử dụng. Hãy đổi/xóa tham chiếu trước khi xóa địa điểm.

## 14. Production checklist

- Bật `spring.thymeleaf.cache=true`.
- Dùng tài khoản MySQL riêng, không dùng `root`.
- Thêm xác thực admin.
- Minify CSS/JS.
- Tự host hoặc tối ưu ảnh WebP.
- Thêm CSP phù hợp cho CDN, Pexels và OpenStreetMap.
- Sao lưu database trước khi cập nhật dữ liệu.

## Quán local và món đặc sản

Phiên bản 1.1 bổ sung trang `/am-thuc-dia-phuong` gồm quán bánh căn, bánh xèo tôm mực, bánh ướt Diên Khánh, bánh đập và danh sách món đặc sản. Trang hỗ trợ lọc theo món bánh, ăn xế, giá dưới 100.000 đồng và khu vực gần Tháp Bà.

Chi tiết kỹ thuật xem tại `LOCAL_FOOD_FEATURE.md`.
