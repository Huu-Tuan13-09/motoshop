# Giai đoạn 6: Sự kiện & Thông báo (Observer + Bridge)

## 1. Mục tiêu
- Tách rời luồng gửi thông báo theo **Bridge** (6.6) giữa loại thông báo và kênh gửi (`EMAIL`, `SMS`, `IN_APP`).
- Áp dụng **Observer** (6.13) để phản ứng tự động khi tạo đơn (`OrderCreatedEvent`), đổi trạng thái đơn (`OrderStatusChangedEvent`), và tồn kho xuống thấp (`LowStockEvent`).
- Bổ sung trang `/notifications` hiển thị danh sách thông báo cho người dùng đã đăng nhập.

## 2. Thiết kế Pattern

### 2.1. Bridge (`com.motoshop.pattern.structural.bridge`)
- **Abstraction**: `Notification` giữ tham chiếu tới `MessageChannel`, định nghĩa `sendTo(User recipient)`.
- **Refined Abstractions**:
  - `OrderStatusNotification`
  - `TestDriveReminderNotification`
  - `LowStockAlertNotification`
- **Implementor**: `MessageChannel` (`getChannelType()`, `send(User recipient, String title, String content)`).
- **Concrete Implementors**: `EmailChannel`, `SmsChannel`, `InAppChannel` (kế thừa `AbstractPersistentMessageChannel` để ghi log và lưu bản ghi `Notification` vào CSDL).

### 2.2. Observer (`com.motoshop.pattern.behavioral.observer`)
- **Events**:
  - `OrderCreatedEvent`
  - `OrderStatusChangedEvent`
  - `LowStockEvent`
- **Listeners**:
  - `InventoryListener`: cập nhật/hoàn tồn kho biến thể xe và phát `LowStockEvent` khi tồn kho `<= 3` (`LOW_STOCK_THRESHOLD = 3`).
  - `AuditListener`: ghi nhận lịch sử chuyển trạng thái vào `OrderStatusHistory`.
  - `NotificationListener`: gửi `OrderStatusNotification` cho khách hàng qua Bridge (`InAppChannel`, `EmailChannel`).
  - `LowStockListener`: gửi `LowStockAlertNotification` tới các tài khoản `Role.ADMIN` qua Bridge (`InAppChannel`, `EmailChannel`).
- **Tích hợp nghiệp vụ**: `OrderServiceImpl` (`cancelOrderByCustomer`, `transitionOrderStatus`) sử dụng `OrderStateFactory` và phát `OrderStatusChangedEvent` qua `ApplicationEventPublisher`.

## 3. Giao diện & Kiểm thử
- **UI**: `NotificationController` (`GET /notifications`), `NotificationService` / `NotificationServiceImpl`, `NotificationDto`, template `templates/web/notifications.html`, liên kết menu tại `templates/layout/fragments.html`.
- **Unit & Integration Tests**:
  - `NotificationBridgeTest`: kiểm thử 9 tổ hợp (3 loại thông báo × 3 kênh) với Mockito.
  - `OrderObserverTest`: kiểm thử các listener Observer với `@SpringBootTest` và `@MockitoSpyBean`.
  - `ObserverBridgeIntegrationTest`: kiểm thử luồng đặt hàng tồn kho thấp cảnh báo Admin và chuyển trạng thái đơn cập nhật lịch sử/thông báo/hoàn kho.
