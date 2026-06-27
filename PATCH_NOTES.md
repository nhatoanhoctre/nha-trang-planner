# Patch notes – 2026-06-27

Các lỗi được sửa sau lần chạy `mvn test` đầu tiên:

1. **Home template parsing**
   - Thêm `thymeleaf-extras-java8time` để hỗ trợ `#temporals`.
   - Không đặt `th:each` và `th:replace` trên cùng một phần tử nữa.
   - Dùng fragment arguments có tên (`block=...`, `place=...`, `option=...`).

2. **Trip day API không trả schedule block trong integration test**
   - `TripService` lấy `TripDay` và `ScheduleBlock` trực tiếp từ repository thay vì phụ thuộc vào collection hai chiều có thể đang cũ trong persistence context.

3. **Mockito PotentialStubbingProblem**
   - Không gọi `PlaceService.toSummary(...)` khi hotel hoặc primary place là `null`.
   - Unit test mock thêm `ScheduleBlockRepository`.

Chạy kiểm tra lại:

```bash
mvn clean test
mvn spring-boot:run
```
