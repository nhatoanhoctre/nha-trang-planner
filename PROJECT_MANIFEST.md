# Project Manifest

## Nội dung được triển khai

- Spring Boot MVC + Thymeleaf + MySQL.
- 7 entity chuẩn hóa và 2 enum.
- Repository, DTO, service và exception handler.
- API chuyến đi, ngày, địa điểm và hình ảnh.
- Pexels provider với timeout, retry, cache và lưu URL vào MySQL.
- Timeline 3 ngày, modal chi tiết, Swiper, Leaflet và responsive mobile.
- Bộ lọc loại, giá, rating, tag và sắp xếp.
- Admin CRUD địa điểm, quản lý ảnh, chỉnh mốc lịch trình và lựa chọn nhà hàng.
- `schema.sql`, `data.sql`, test unit/integration và README.

## Dữ liệu khởi tạo

- 1 chuyến đi.
- 3 ngày.
- 23 địa điểm.
- 28 schedule block.
- 16 lựa chọn nhà hàng, chia đều 4 lựa chọn cho 4 bữa chính.
- 69 ảnh mẫu.
- 59 tag.

## Kiểm tra tĩnh đã thực hiện

- Kiểm tra tham chiếu khóa ngoại trong `data.sql`.
- Kiểm tra thời gian kết thúc không trước thời gian bắt đầu.
- Kiểm tra slug không trùng.
- Kiểm tra số lựa chọn của từng bữa.
- Parse thành công YAML, XML, SVG và toàn bộ template HTML.
- `node --check` thành công với toàn bộ JavaScript.
- Kiểm tra cân bằng package/thư mục, ngoặc và cú pháp Java cơ bản.

## Ghi chú dữ liệu

Rating chỉ được lưu vào cột nền tảng tương ứng khi tài liệu xác định rõ nền tảng. Điểm tổng hợp hoặc điểm từ nền tảng chưa có cột tương ứng được mô tả trong nội dung nhưng để trường rating là `NULL`.
