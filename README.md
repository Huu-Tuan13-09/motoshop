# MotoShop — Hệ thống Bán Xe Máy Chính Hãng (RESTful API + React SPA + 16 Design Patterns)

Hệ thống bán xe máy mới (xe số & xe ga) được nâng cấp theo kiến trúc tách biệt **RESTful API (Spring Boot 3.4.3)** và **CSR/SPA (React 18 + TypeScript + Vite)**, sẵn sàng triển khai thực tế với **Flyway**, **Redis Cache (TTL/Eviction)**, **Spring Session**, **JWT + RBAC**, **Rate Limiting**, **Atomic Inventory Lock**, **Soft-Delete**, **Cursor Pagination + `@EntityGraph`**, **Thanh toán thật (VNPay/MoMo/VietQR Webhook + Idempotency)**, **SMTP/SMS thật** và **16 GoF Design Patterns**.

---

## 1. Kiến trúc & Công nghệ

### Backend (`src/main/java/com/motoshop/`)
- **Ngôn ngữ & Framework:** Java 17 (`maven.compiler.release=17`), Spring Boot 3.4.3 (Spring Web REST, Spring Data JPA, Spring Security + JWT `jjwt 0.12.6`, Bean Validation, JavaMailSender, RestClient, Actuator).
- **Cơ sở dữ liệu & Migration:**
  - **Flyway** (`src/main/resources/db/migration/V1__init_schema.sql`, `V2__seed_data.sql`) kết hợp `spring.jpa.hibernate.ddl-auto=validate`.
  - Profile `prod` / `mysql`: **MySQL 8/9**.
  - Profile `dev` (mặc định chạy cục bộ): **H2 File (`MODE=MySQL`)** tại `data/motoshop_v2`.
- **Cache & Session:**
  - Profile `prod` / `mysql`: **Redis Cache (`RedisCacheManager` với TTL riêng theo vùng)** và **Spring Session Redis (`spring-session-data-redis`)** cho giỏ hàng & so sánh xe.
  - Profile `dev`: **Caffeine Cache (TTL 5 phút, `maximumSize=500`)** và **Spring Session JDBC (`spring-session-jdbc`)**.
- **Bảo mật & Giám sát:**
  - Stateless **JWT Bearer Auth** + **RBAC 4 vai trò** (`GUEST`, `CUSTOMER`, `STAFF`, `ADMIN`).
  - **Reset Password** qua token ngẫu nhiên băm SHA-256 (hiệu lực 15 phút) gửi qua SMTP thật.
  - **Rate Limiting** (`RateLimitingFilter` dùng Redis/Caffeine) bảo vệ `/api/v1/auth/**` & `/api/**` (trả HTTP `429`).
  - **Ẩn lỗi 500** (`GlobalExceptionHandler` trả `traceId`, không lộ stacktrace/SQL).
  - **Tắt hoàn toàn H2 Console** ở `prod` (`spring.h2.console.enabled=false`).
  - **Spring Boot Actuator**: `/actuator/health`, `/actuator/info`, `/actuator/metrics`.
- **Hiệu năng & Toàn vẹn dữ liệu:**
  - **Cursor-based Pagination (`CursorPageDto<T>`)** + **`@EntityGraph`** cho Catalog, Đơn hàng, Admin, Thông báo, Lịch lái thử, Báo cáo (loại bỏ N+1 query).
  - **Atomic SQL Update + `@Version` Optimistic Lock** khi trừ/hoàn tồn kho và trừ lượt dùng khuyến mãi.
  - **Soft-Delete** cho `Vehicle` (`@SQLRestriction("deleted = false")`) bảo toàn lịch sử đơn hàng.

### Frontend SPA (`frontend/`)
- **React 18 + TypeScript + Vite + React Router v6 + Axios + Bootstrap 5 + Lucide Icons**.
- Giao diện tách rời hoàn toàn, giao tiếp với Backend qua `/api/v1/**` (JWT Bearer token + `withCredentials: true` cho Spring Session).

---

## 2. 16 GoF Design Patterns áp dụng nhất quán

| Nhóm | Pattern | Cài đặt & Vai trò thực tế |
|---|---|---|
| **Creational** | **Singleton** | `ShopConfig` + `ShopConfigProperties`: Cấu hình VAT, % đặt cọc, lãi suất mặc định, lệ phí trước bạ theo tỉnh. |
| **Creational** | **Factory Method** | `VehicleCreator`, `MotorbikeCreator`, `ScooterCreator`, `VehicleCreatorRegistry`: Khởi tạo `Motorbike`/`Scooter`. |
| **Creational** | **Prototype** | `VehiclePrototype`, `Vehicle.copy()`, `VehicleVariant.copyFor()`: Nhân bản sâu mẫu xe & biến thể màu. |
| **Creational** | **Builder** | `OrderBuilder`: Lắp ráp `Order` phức tạp với danh sách xe, phụ kiện, bảo hiểm, khuyến mãi, tiền cọc. |
| **Structural** | **Adapter** | `PaymentGateway`, `VnPayAdapter` (HMAC-SHA512 + IPN), `MomoAdapter` (API v2 HTTP + HMAC-SHA256 + IPN), `BankTransferAdapter` (VietQR + Webhook), `CashAtStoreAdapter`. |
| **Structural** | **Bridge** | `Notification` × `MessageChannel` (`InAppChannel`, `EmailChannel` qua `JavaMailSender`, `SmsChannel` qua `RestClient`). |
| **Structural** | **Composite** | `CategoryComponent`, `CategoryGroup`, `CategoryLeaf`: Cây danh mục xe đa cấp (hỗ trợ JSON serialization cho SPA & Redis). |
| **Structural** | **Decorator** | `PriceComponent`, `BaseVehiclePrice` + 4 Decorator tính giá lăn bánh minh bạch từng dòng. |
| **Structural** | **Facade** | `CheckoutFacade`: Điều phối Idempotency → Chain → Decorator → Builder → Atomic Stock Lock → Adapter → State → Observer. |
| **Structural** | **Proxy** | `CachedVehicleCatalogProxy`: Cache danh mục, chi tiết, bộ lọc qua `CacheManager` (Redis TTL / Caffeine TTL) và `evictAll()`. |
| **Behavioral** | **Chain of Responsibility** | `OrderValidationHandler` (5 mắt xích: Khách hàng → Tồn kho → Khuyến mãi còn lượt → Tiền cọc → Phương thức thanh toán). |
| **Behavioral** | **Command** | `AdminCommand`, `AdminCommandInvoker`: Đóng gói chỉnh giá/kho/trạng thái kèm nhật ký JSON và hoàn tác LIFO an toàn. |
| **Behavioral** | **Observer** | `OrderCreatedEvent`, `OrderStatusChangedEvent`, `LowStockEvent` + 4 Listener (Thông báo, Hoàn kho nguyên tử, Audit, Cảnh báo Admin). |
| **Behavioral** | **State** | `OrderState` (6 trạng thái: `PENDING → CONFIRMED → DEPOSITED → READY → DELIVERED / CANCELLED`). |
| **Behavioral** | **Strategy** | `InstallmentStrategy` (`FlatRateInstallment`, `ReducingBalanceInstallment`, `ZeroInterestPromoInstallment`). |
| **Behavioral** | **Template Method** | `AbstractReportGenerator` + 3 lớp báo cáo dùng `@EntityGraph` xuất JSON & CSV. |

---

## 3. Biến môi trường cấu hình thực tế (Production)

Các thông số tích hợp thật được cấu hình qua biến môi trường (xem `src/main/resources/application.properties` và `application-prod.properties`):

- **Database & Redis:** `SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `MYSQL_USER`, `MYSQL_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD`
- **JWT & CORS:** `JWT_SECRET` (Base64 >= 32 bytes), `JWT_EXPIRATION_MS`, `FRONTEND_BASE_URL`, `CORS_ALLOWED_ORIGINS`
- **SMTP Email:** `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASS`, `SMTP_FROM`
- **SMS Gateway:** `SMS_API_URL`, `SMS_API_KEY`, `SMS_SENDER`
- **Thanh toán:**
  - VNPay: `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET`, `VNPAY_PAY_URL`, `VNPAY_RETURN_URL`
  - MoMo: `MOMO_PARTNER_CODE`, `MOMO_ACCESS_KEY`, `MOMO_SECRET_KEY`, `MOMO_ENDPOINT`, `MOMO_RETURN_URL`, `MOMO_IPN_URL`
  - Ngân hàng (VietQR): `BANK_ID`, `BANK_ACCOUNT_NO`, `BANK_ACCOUNT_NAME`, `BANK_WEBHOOK_SECRET`

---

## 4. Hướng dẫn chạy & kiểm thử

### Backend (RESTful API — cổng `8081`)
```bash
# Chạy toàn bộ unit & integration test
mvn test

# Chạy Backend ở profile dev (H2 + Flyway + Spring Session JDBC)
mvn spring-boot:run

# Chạy Backend ở profile prod (MySQL + Redis Cache + Spring Session Redis)
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Frontend SPA (`frontend/` — cổng `5173`)
```bash
cd frontend
npm install
npm run dev      # Chạy dev server (proxy /api -> http://localhost:8081)
npm run build    # Kiểm tra TypeScript & build production vào frontend/dist/
```

---

## 5. Tài khoản mẫu (`V2__seed_data.sql`)

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin (`ROLE_ADMIN`) | `admin@motoshop.vn` | `admin123` |
| Nhân viên (`ROLE_STAFF`) | `staff@motoshop.vn` | `staff123` |
| Khách hàng (`ROLE_CUSTOMER`) | `an.nguyen@motoshop.vn` | `123456` |
| Khách hàng (`ROLE_CUSTOMER`) | `binh.tran@motoshop.vn` | `123456` |

> Mã khuyến mãi mẫu: `TET2026` (giảm 1.000.000 ₫), `GIAM5PT` (giảm 5%), `EXPIRED2024` (mã hết hạn để kiểm thử).

---

## 6. Nhóm Endpoint RESTful API chính (`/api/v1`)
- **Auth:** `POST /auth/login`, `POST /auth/register`, `GET /auth/me`, `POST /auth/forgot-password`, `POST /auth/reset-password`
- **Public & Mua hàng:** `GET /home`, `GET /vehicles` (cursor), `GET /vehicles/filters`, `GET /vehicles/{id}`, `GET/POST/DELETE /compare`, `GET/POST /quote`, `GET/POST/PUT/DELETE /cart`
- **Checkout & Webhook:** `GET /checkout/options`, `POST /checkout` (header `Idempotency-Key`), `GET/POST /payments/vnpay/ipn`, `POST /payments/momo/ipn`, `POST /payments/bank-transfer/webhook`
- **Khách hàng:** `GET /orders` (cursor), `GET /orders/{id}`, `POST /orders/{id}/cancel`, `GET/POST /test-drives`, `GET/POST /notifications`
- **Quản trị (Staff/Admin):** `/admin/dashboard`, `/admin/orders/**` (cursor), `/admin/test-drives/**` (cursor), `/admin/vehicles/**` (cursor + soft-delete), `/admin/categories/**`, `/admin/promotions/**`, `/admin/stock/**` (cursor), `/admin/action-logs/**` (cursor + LIFO undo), `/admin/reports/{revenue|inventory|top-selling}[/csv]`, `/admin/users/**` (cursor).
