# Tính năng Quán local & Món đặc sản

## URL mới

- Trang giao diện: `GET /am-thuc-dia-phuong`
- Lọc quán: `?filter=all|cakes|snacks|under-100|thap-ba`
- Lọc món: `?category=SAVORY_CAKE|SEAFOOD_SPECIALTY|LOCAL_SNACK|GIFT|OTHER`
- REST API: `GET /api/specialty-dishes`
- REST API có lọc: `GET /api/specialty-dishes?category=SAVORY_CAKE`

## Dữ liệu bổ sung

- 8 quán local: bánh căn, bánh xèo tôm mực, bánh ướt Diên Khánh và bánh đập.
- 6 món đặc sản có mô tả, cách ăn, giá tham khảo và quán gợi ý.
- Thêm loại địa điểm `LOCAL_EATERY` và `SPECIALTY_SHOP`.
- Thêm bảng `specialty_dishes` liên kết tùy chọn tới `places`.

## Lưu ý dữ liệu

- Rating để `NULL` khi chưa có dữ liệu nền tảng đủ tin cậy.
- Giờ mở cửa và giá có thể thay đổi; giao diện hiển thị cảnh báo kiểm tra lại trước khi đi.
- Ảnh trong dữ liệu mẫu là ảnh minh họa và có thể được thay bằng Pexels hoặc ảnh nhập thủ công trong admin.

## Nâng cấp database hiện có

Dự án đang cấu hình `spring.sql.init.mode=always`, vì vậy `schema.sql` sẽ tự tạo bảng mới bằng `CREATE TABLE IF NOT EXISTS`, còn `data.sql` dùng `INSERT IGNORE` để bổ sung dữ liệu mà không chèn trùng ID.

Chạy lại:

```powershell
mvn clean spring-boot:run
```

Truy cập:

```text
http://localhost:8080/am-thuc-dia-phuong
```

Nếu bạn dùng cổng 8081 thì thay thành:

```text
http://localhost:8081/am-thuc-dia-phuong
```
