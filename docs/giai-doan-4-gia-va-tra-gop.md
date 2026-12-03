# Tài liệu Giai đoạn 4 — Tính giá lăn bánh & Trả góp

## 1. Chức năng đã triển khai (`GET/POST /quote`)
- Cho phép khách vãng lai và người dùng chọn mẫu xe, phiên bản màu sắc, tỉnh/thành đăng ký biển số, phụ kiện mua kèm, gói bảo hiểm và mã khuyến mãi (`TET2026`, `GIAM5PT`).
- Hiển thị **bảng chi tiết từng khoản giá lăn bánh** và **tổng giá lăn bánh**.
- Cho phép nhập tỷ lệ trả trước (%), kỳ hạn trả góp (6–36 tháng), lãi suất năm (%/năm) và phương pháp tính trả góp, sau đó hiển thị tóm tắt và **bảng lịch trả góp chi tiết từng kỳ** (dư nợ đầu kỳ, tiền gốc, tiền lãi, tổng trả kỳ, dư nợ cuối kỳ).
- `QuoteController` tuân thủ MVC: chỉ gọi `QuoteService`, không chứa nghiệp vụ hay truy vấn Repository trực tiếp.

## 2. Các Design Pattern đã áp dụng (kèm test)
| Pattern | Nhóm | Package / Lớp chính | Vai trò & Kiểm thử |
|---|---|---|---|
| **Decorator** | Structural | `pattern.structural.decorator` (`PriceComponent`, `BaseVehiclePrice`, `PriceDecorator`, `RegistrationFeeDecorator`, `AccessoryDecorator`, `InsuranceDecorator`, `PromotionDecorator`, `PriceLine`) | Chồng các khoản lệ phí trước bạ (lấy từ Singleton `ShopConfig`), phụ kiện, bảo hiểm và khuyến mãi; độc lập thứ tự lắp (`RollingPriceDecoratorTest`). |
| **Strategy** | Behavioral | `pattern.behavioral.strategy` (`InstallmentStrategy`, `FlatRateInstallment`, `ReducingBalanceInstallment`, `ZeroInterestPromoInstallment`, `InstallmentStrategyRegistry`, `InstallmentPlan`, `InstallmentPeriod`) | Hoán đổi 3 thuật toán tính trả góp (lãi phẳng, dư nợ giảm dần niên kim, ưu đãi 0%); đối chiếu số liệu tính tay và đảm bảo tổng gốc các kỳ bằng `P` (`InstallmentStrategyTest`). |
