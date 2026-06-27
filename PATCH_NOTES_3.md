# Patch 1.1.1 — Sửa lỗi fetch SpecialtyDish.recommendedPlace

## Lỗi

Khi mở trang chủ hoặc `/am-thuc-dia-phuong`, Hibernate báo:

```text
JpaSystemException: Could not generate fetch : SpecialtyDish -> recommendedPlace
```

## Nguyên nhân

`SpecialtyDishRepository` dùng `@EntityGraph` để fetch cùng lúc:

- `recommendedPlace`
- `recommendedPlace.tags`
- `recommendedPlace.images`

Trong `Place`, `tags` và `images` đều là `List`. Hibernate xử lý chúng như hai bag collection và không thể tạo fetch plan ổn định khi fetch đồng thời qua cùng một entity graph.

## Cách sửa

- Bỏ nested `@EntityGraph`.
- Dùng JPQL `LEFT JOIN FETCH` chỉ với quan hệ `recommendedPlace`.
- Giữ `tags` và `images` ở chế độ lazy.
- Chúng được tải trong transaction của `SpecialtyDishService` và được gom batch nhờ `hibernate.default_batch_fetch_size: 50`.

Không cần xóa hoặc tạo lại database.

## Chạy lại

```powershell
mvn clean test
mvn spring-boot:run
```

Truy cập theo cổng hiển thị trong log, ví dụ:

```text
http://localhost:8081/
http://localhost:8081/am-thuc-dia-phuong
```

Cảnh báo thiếu `favicon.ico` không liên quan đến lỗi JPA và không làm ứng dụng dừng.
