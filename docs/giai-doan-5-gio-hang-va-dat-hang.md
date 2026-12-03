# Tài liệu Giai đoạn 5 — Giỏ hàng, Checkout & Trạng thái đơn hàng

## 1. Chức năng đã triển khai
- **Giỏ hàng (`/cart`, `/cart/add`, `/cart/update`, `/cart/remove/{variantId}`, `/cart/clear`)**: lưu trong `HttpSession`, kiểm tra tồn kho thực tế trước khi thêm hoặc cập nhật số lượng (`CartService`).
- **Checkout (`/checkout`)**: `CheckoutController` chỉ gọi duy nhất `CheckoutFacade`; cho phép chọn tỉnh/thành đăng ký, phụ kiện, gói bảo hiểm, mã khuyến mãi, thanh toán đặt cọc hoặc đủ 100%, và chọn cổng thanh toán mô phỏng (`VNPay`, `MoMo`, `Chuyển khoản`, `Tại cửa hàng`).
- **Theo dõi & Hủy đơn (`/orders`, `/orders/{id}`, `/orders/{id}/cancel`)**: hiển thị tiến trình vòng đời đơn hàng theo State, lịch sử thay đổi trạng thái, thông tin giao dịch thanh toán; khách chỉ được hủy đơn khi trạng thái còn `PENDING` (kèm hoàn trả tồn kho).

## 2. Các Design Pattern đã áp dụng (kèm test)
| Pattern | Nhóm | Package / Lớp chính | Vai trò & Kiểm thử |
|---|---|---|---|
| **Builder** | Creational | `pattern.creational.builder` (`OrderBuilder`) | Dựng `Order` fluent và kiểm tra điều kiện bắt buộc trước `build()` (`OrderBuilderTest`). |
| **Chain of Responsibility** | Behavioral | `pattern.behavioral.chain` (`OrderValidationHandler`, `CustomerInfoValidator`, `StockValidator`, `PromotionValidator`, `DepositAmountValidator`, `PaymentMethodValidator`) | Kiểm tra hợp lệ đơn hàng theo chuỗi 5 mắt xích, dừng ngay ở lỗi đầu tiên (`OrderValidationChainTest`). |
| **Adapter** | Structural | `pattern.structural.adapter` (`PaymentGateway`, `VnPayAdapter`, `MomoAdapter`, `BankTransferAdapter`, `CashAtStoreAdapter`, `PaymentGatewayRegistry`) | Chuẩn hóa API khác nhau của 4 cổng thanh toán mô phỏng về interface `PaymentGateway` (`PaymentAdapterTest`). |
| **State** | Behavioral | `pattern.behavioral.state` (`OrderState`, `PendingState`, `ConfirmedState`, `DepositedState`, `ReadyState`, `DeliveredState`, `CancelledState`, `OrderStateFactory`) | Đóng gói quy tắc chuyển trạng thái đơn hàng, từ chối chuyển trái phép bằng `IllegalStateTransitionException` (`OrderStateTest`). |
| **Facade** | Structural | `pattern.structural.facade` (`CheckoutFacade`) | Che giấu 7 bước đặt hàng (`Chain → Builder → Decorator → Adapter → State → Lưu DB/Giữ tồn kho → OrderCreatedEvent`), đảm bảo `@Transactional` rollback khi lỗi (`CheckoutFacadeTest`). |
