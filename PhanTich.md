# Phân Tích & Tối Ưu Hóa Quy Trình Refresh Token

## Phần 1: Phân Tích Logic

### 1.1 Vấn Đề Hiện Tại
- Hệ thống không có cơ chế quản lý Refresh Token liên kết với thiết bị cụ thể
- Khi người dùng đăng xuất trên một thiết bị, các phiên khác vẫn hoạt động → rủi ro bảo mật
- Không có cơ chế tự động dọn dẹp token hết hạn → tích tụ dữ liệu thừa
- Thiếu khả năng vô hiệu hóa tất cả phiên trên tất cả thiết bị

### 1.2 Hạn Chế Chính
1. **Thiếu định danh thiết bị**: Không biết token nào thuộc phiên làm việc nào
2. **Logout không toàn diện**: Chỉ xóa token cụ thể, không xóa tất cả khi cần thiết
3. **Tích tụ dữ liệu**: Token hết hạn không bị xóa tự động
4. **Rủi ro bảo mật**: Token cũ vẫn tồn tại trong DB dù đã hết hạn

### 1.3 Giải Pháp Đề Xuất
1. **Thêm deviceId vào RefreshToken Entity**: Định danh duy nhất mỗi phiên/thiết bị
2. **Hai kiểu Logout**:
   - Logout hiện tại: Chỉ vô hiệu hóa token của thiết bị đó
   - Logout tất cả: Vô hiệu hóa toàn bộ token của người dùng
3. **Tự động dọn dẹp**: Scheduled task xóa token hết hạn
4. **Quản lý trạng thái token**: Thêm trường `revoked` để theo dõi token bị thu hồi

## Phần 2: Triển Khai Kỹ Thuật

### 2.1 Cấu Trúc Entity RefreshToken
- `id`: Khóa chính
- `userId`: Liên kết tới người dùng
- `token`: Giá trị token
- `deviceId`: Định danh thiết bị/phiên (UUID)
- `expiryDate`: Thời hạn token
- `revoked`: Trạng thái thu hồi
- `createdAt`: Thời gian tạo

### 2.2 RefreshTokenRepository
- `findByUserIdAndDeviceId()`: Tìm token của user trên device cụ thể
- `findAllByUserId()`: Lấy tất cả token của user
- `deleteAllByUserId()`: Xóa toàn bộ token của user
- `deleteAllByExpiryDateBefore()`: Xóa token hết hạn

### 2.3 RefreshTokenService
- `createRefreshToken()`: Tạo token mới với deviceId
- `logout()`: Vô hiệu hóa token hiện tại (device cụ thể)
- `logoutAllDevices()`: Vô hiệu hóa toàn bộ token của user
- `cleanupExpiredTokens()`: Xóa token hết hạn (@Scheduled)
- `validateToken()`: Kiểm tra token còn hạn và chưa bị revoke

### 2.4 API Endpoints
- `POST /api/auth/logout`: Logout device hiện tại (cần deviceId từ header)
- `POST /api/auth/logoutAllDevices`: Logout tất cả device
- `POST /api/auth/refresh`: Làm mới token (gửi kèm deviceId)

### 2.5 Cơ Chế Tự Động Dọn Dẹp
```
Scheduled Task (mỗi 24h):
- Tìm tất cả token với expiryDate < now()
- Xóa những token đó khỏi database
- Log số lượng token đã xóa
```

## Kết Luận
Triển khai deviceId cho phép quản lý token linh hoạt và bảo mật, hỗ trợ cả logout riêng lẻ và toàn diện, tối ưu tài nguyên thông qua tự động dọn dẹp.

