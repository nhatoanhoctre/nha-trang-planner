# Phân tích và kiến trúc hệ thống

## Phân tích yêu cầu

Website là một Travel Planner MVC, không phải trang quản trị thuần. Dữ liệu lịch trình, địa điểm, hình ảnh và lựa chọn nhà hàng được chuẩn hóa trong MySQL. Trang chính được render bằng Thymeleaf để hỗ trợ SEO; dữ liệu chi tiết chỉ được tải khi mở modal nhằm giảm thời gian tải ban đầu.

## Sơ đồ module

```mermaid
flowchart LR
    U[Desktop / Tablet / Mobile] --> MVC[Spring MVC + Thymeleaf]
    U --> API[REST API]
    MVC --> TS[TripService]
    API --> PS[PlaceService]
    API --> IS[ImageService]
    TS --> JPA[Spring Data JPA]
    PS --> JPA
    IS --> JPA
    IS --> PX[Pexels API]
    JPA --> DB[(MySQL 8)]
```

## Quyết định kỹ thuật

- DTO tách API khỏi entity, tránh vòng lặp JSON.
- `open-in-view=false`; việc mapping DTO nằm trong service transaction.
- `hibernate.default_batch_fetch_size=50` giảm truy vấn N+1.
- Caffeine cache cho trip, place và kết quả Pexels.
- `place_images` là cache bền vững cho API ảnh.
- Spring Security cho CSRF; quyền truy cập đang mở để chạy demo.
- Leaflet + OpenStreetMap không yêu cầu API key.
- Modal desktop chuyển thành bottom sheet gần toàn màn hình trên mobile.
