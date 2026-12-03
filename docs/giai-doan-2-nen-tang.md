# Tài liệu Giai đoạn 2 — Nền tảng MotoShop

## 1. Thực thể & Repository (ERD Mục 4)
Đã cài đặt đủ 16 entity JPA trong `com.motoshop.model.entity`, 9 enum trong `com.motoshop.model.enums` và 16 interface repository trong `com.motoshop.repository`:
- Người dùng & phân quyền: `User` (bảng `users`, `Role`: `GUEST`, `CUSTOMER`, `STAFF`, `ADMIN`).
- Danh mục & sản phẩm: `Category` (cây cha-con 3 cấp), `Brand`, `Vehicle` (`MOTORBIKE` / `SCOOTER`), `VehicleVariant`.
- Bán hàng & đơn hàng: `Accessory`, `InsurancePackage`, `Promotion`, `Order` (bảng `orders`), `OrderItem`, `OrderAccessory`, `OrderStatusHistory`, `Payment`.
- Tương tác & quản trị: `TestDrive`, `Notification`, `AdminActionLog`.

Tất cả các trường tiền tệ và tỷ lệ cấu hình dùng `BigDecimal`.

## 2. Dữ liệu mẫu (`src/main/resources/data.sql`)
- 4 người dùng: 1 Admin (`admin@motoshop.vn`), 1 Staff (`staff@motoshop.vn`), 2 Customer (`an.nguyen@motoshop.vn`, `binh.tran@motoshop.vn`) với mật khẩu mã hóa BCrypt.
- 4 hãng xe: Honda, Yamaha, Suzuki, SYM.
- Cây danh mục 3 cấp (`Xe số` / `Xe ga` → Hãng → Dòng xe).
- 14 mẫu xe (7 xe số, 7 xe ga), 31 phiên bản màu sắc (`vehicle_variant`), 4 phụ kiện, 3 gói bảo hiểm, 3 mã khuyến mãi.

## 3. Bảo mật & Phân quyền 4 vai trò (`SecurityConfig`)
- **Guest (chưa đăng nhập)**: truy cập `/`, `/vehicles/**`, `/compare`, `/quote`, `/login`, `/register`, tài nguyên tĩnh.
- **Customer (`ROLE_CUSTOMER`)**: quyền Guest + `/cart/**`, `/checkout/**`, `/orders/**`, `/test-drive/**`.
- **Staff (`ROLE_STAFF`)**: quyền Customer + `/admin`, `/admin/orders/**`, `/admin/test-drives/**`.
- **Admin (`ROLE_ADMIN`)**: toàn quyền `/admin/**`.
- Bảo vệ CSRF bật mặc định, mật khẩu mã hóa bằng `BCryptPasswordEncoder`.

## 4. Design Pattern: Singleton (`ShopConfig`)
- Package: `com.motoshop.pattern.creational.singleton.ShopConfig`.
- Cài đặt theo Bill Pugh static inner `Holder` (lazy, an toàn đa luồng) kết hợp `ShopConfigProperties` nạp giá trị `motoshop.config.*` từ `application.properties` khi khởi động Spring Boot.
- Thuộc tính: `vatRate`, `depositPercent`, `defaultInterestRate`, `registrationFeeByProvince`.
- Kiểm thử: `ShopConfigTest` kiểm tra tham chiếu đơn, truy cập đồng thời trên 32 luồng và tra cứu tỷ lệ lệ phí theo tỉnh.
