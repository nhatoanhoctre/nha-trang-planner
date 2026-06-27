# Changelog 1.1.0 – Quán local & món đặc sản

## Backend

- Thêm `PlaceType.LOCAL_EATERY` và `PlaceType.SPECIALTY_SHOP`.
- Thêm `DishCategory`.
- Thêm entity/repository/service/DTO `SpecialtyDish`.
- Thêm MVC controller `/am-thuc-dia-phuong`.
- Thêm REST API `/api/specialty-dishes`.
- Thêm bộ lọc quán theo món bánh, ăn xế, dưới 100.000đ và gần Tháp Bà.
- Thêm cache `specialtyDishes` và cache invalidation khi chỉnh sửa địa điểm/ảnh.

## Frontend

- Thêm trang `local-food.html`.
- Thêm section món local trên trang chủ.
- Thêm mục “Món local” vào header và bottom navigation.
- Thêm card món đặc sản, pill filter và responsive CSS.

## Database

- Thêm bảng `specialty_dishes`.
- Thêm 8 quán địa phương, 6 món đặc sản, tag và ảnh minh họa.
- Không tự gán rating khi chưa có nguồn xác thực.

## Build

- `pom.xml` bản đầy đủ có Caffeine.
- Đã loại bỏ `thymeleaf-extras-java8time` gây lỗi thiếu version.
