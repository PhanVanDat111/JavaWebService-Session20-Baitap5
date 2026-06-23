# BT5 - Concert Ticketing System

Tài khoản mẫu:

- `fan1@example.com` / `123456`

Điểm chính:

- Access Token chứa `sessionId` để filter kiểm tra trạng thái phiên trong DB.
- API xem vé dùng `filter` và `Collectors.groupingBy` để gom nhóm vé theo concert.
- API checkout dùng Stream API để tính tổng tiền và tạo `BookingItem`.
- OpenFeign gọi mock API QR nội bộ; nếu lỗi sẽ rơi vào `try-catch`, đơn vẫn được lưu với trạng thái `PENDING_QR`.

Muốn test nhánh lỗi Feign đúng theo đề, sửa `qr.client.url` thành URL sai rồi khởi động lại ứng dụng.
