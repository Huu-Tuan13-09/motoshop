# Giai đoạn 7: Quản trị & Báo cáo (Command + Template Method)

## 1. Mục tiêu
- Xây dựng màn hình xử lý đơn hàng (`/admin/orders/**`) cho Staff/Admin sử dụng **State** + **Observer** + **Bridge**.
- Xây dựng luồng đặt lịch lái thử cho khách hàng (`/test-drive`) và quản lý lịch hẹn (`/admin/test-drives`) cho Staff/Admin, gửi nhắc lịch qua **Bridge** (`TestDriveReminderNotification`) khi xác nhận.
- Xây dựng CRUD & bật/tắt mã khuyến mãi (`/admin/promotions`) cho Admin.
- Cài đặt **Command** (6.12) cho điều chỉnh tồn kho, đổi giá, đổi trạng thái xe kèm nhật ký và hoàn tác (`/admin/stock`, `/admin/action-log`).
- Cài đặt **Template Method** (6.16) tạo báo cáo HTML & xuất CSV (`/admin/reports/{revenue|inventory|top-selling}`).

## 2. Thiết kế Pattern

### 2.1. Command (`com.motoshop.pattern.behavioral.command`)
- **Interface**: `AdminCommand` (`execute()`, `undo()`, `describe()`, `getCommandType()`, `getPayloadBefore()`, `getPayloadAfter()`).
- **ConcreteCommands**:
  - `UpdatePriceCommand`: cập nhật giá bán `Vehicle.basePrice` và hoàn tác về giá cũ.
  - `AdjustStockCommand`: điều chỉnh tồn kho `VehicleVariant.stockQty` và hoàn tác về số cũ.
  - `ChangeVehicleStatusCommand`: đổi trạng thái `Vehicle.status` và hoàn tác về trạng thái cũ.
- **Invoker**: `AdminCommandInvoker` thực thi lệnh, lưu JSON `payload_before` / `payload_after` (`CommandPayload`) vào `admin_action_log`, đồng thời tái tạo lệnh từ nhật ký khi hoàn tác qua `/admin/action-log/undo` hoặc `/admin/action-log/{id}/undo`. Cả thực thi lẫn hoàn tác đều gọi `CachedVehicleCatalogProxy.evictAll()`.

### 2.2. Template Method (`com.motoshop.pattern.behavioral.template`)
- **AbstractClass**: `AbstractReportGenerator<T>` với `final ReportResult generate()` gọi cố định:
  `fetchData()` → `aggregate(rawData)` → `addHeader()` (hook) → `format(headerNote, body)`.
- **ConcreteClasses**:
  - `RevenueReportGenerator`: báo cáo doanh thu & tiền cọc theo đơn hàng (loại trừ đơn hủy khỏi tổng cộng).
  - `InventoryReportGenerator`: báo cáo tồn kho & giá trị hàng tồn từng biến thể, gắn cờ tồn thấp (`<= 3`).
  - `TopSellingReportGenerator`: thống kê top mẫu xe bán chạy theo số lượng bán & doanh thu (loại trừ đơn hủy).
- **Đầu ra**: HTML table trên `templates/admin/reports.html` và tải xuống UTF-8 CSV tại `/admin/reports/{type}/csv`.

## 3. Chức năng & Kiểm thử
- **Controller (strict MVC)**: `AdminOrderController`, `TestDriveController`, `AdminTestDriveController`, `AdminPromotionController`, `AdminStockController`, `AdminActionLogController`, `AdminReportController`.
- **Service**: `OrderService` (`listOrdersForStaff`, `transitionOrderStatus`), `TestDriveService`, `AdminPromotionService`, `AdminActionService`, `ReportService`.
- **Unit & Integration Tests**:
  - `AdminCommandTest`: kiểm thử `execute()` → `undo()` cho cả 3 lệnh và `AdminCommandInvoker`.
  - `ReportTemplateMethodTest`: kiểm thử thứ tự gọi bước của Template Method và nội dung 3 loại báo cáo + CSV.
  - `Phase7AdminIntegrationTest`: kiểm thử phân quyền 3 vai trò, xử lý vòng đời đơn hàng, đặt & xác nhận lịch lái thử, tạo khuyến mãi, thực thi/hoàn tác Command và xuất báo cáo HTML/CSV.
