# Patch 2 - Thymeleaf fragment parameter binding

## Lỗi đã sửa

Trang chủ lỗi với:

`Property or field 'blockType' cannot be found on null`

Nguyên nhân: lời gọi fragment dùng cú pháp có khoảng trắng và named argument:

```html
~{fragments/timeline-card :: timeline (block=${block})}
```

Trong Thymeleaf 3.1, fragment được tìm thấy nhưng tham số `block` không được bind đúng trong trường hợp này.

## Cách sửa

Đổi sang positional argument:

```html
~{fragments/timeline-card :: timeline(${block})}
```

Đồng thời đổi toàn bộ lời gọi `place-card`:

```html
~{fragments/place-card :: card(${place}, null)}
~{fragments/place-card :: card(${option.place}, ${option})}
```

## File đã cập nhật

- `src/main/resources/templates/home.html`
- `src/main/resources/templates/trip-detail.html`
- `src/main/resources/templates/place-list.html`
- `src/main/resources/templates/place-grid.html`
- `src/main/resources/templates/fragments/timeline-card.html`

## Chạy lại

Dừng server cũ rồi chạy:

```powershell
mvn clean test
mvn spring-boot:run
```

Ứng dụng hiện được cấu hình chạy ở cổng `8081`.
