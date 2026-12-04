# MotoShop — Hệ Thống Bán Xe Máy Chính Hãng (RESTful API + React SPA)

Hệ thống thương mại điện tử kinh doanh xe máy chính hãng (xe số & xe tay ga), được xây dựng theo kiến trúc **Client–Server tách biệt hoàn toàn** giữa **Backend RESTful API (Spring Boot 3.4.3 / Java 17)** và **Frontend SPA (React 18 / TypeScript / Vite)**, kết hợp **Flyway Migration**, **JWT + RBAC 4 vai trò**, **Spring Session**, **Redis/Caffeine Cache**, **Atomic Inventory Lock**, **Cursor Pagination**, tích hợp thanh toán (**VNPay / MoMo / VietQR**) và **16 GoF Design Patterns**.

> Tài liệu phân tích chi tiết **16 GoF Design Patterns**, cơ chế phối hợp trong luồng nghiệp vụ và quy ước kỹ thuật xem tại [`instructions.md`](instructions.md).

---

## Mục lục

1. [Kiến trúc hệ thống (System Architecture)](#1-kiến-trúc-hệ-thống-system-architecture)
2. [Công nghệ sử dụng (Tech Stack)](#2-công-nghệ-sử-dụng-tech-stack)
3. [Cấu trúc thư mục (Directory Structure)](#3-cấu-trúc-thư-mục-directory-structure)
4. [Phân quyền & Chức năng hệ thống](#4-phân-quyền--chức-năng-hệ-thống)
5. [Nhóm RESTful API chính (`/api/v1`)](#5-nhóm-restful-api-chính-apiv1)
6. [Hướng dẫn cài đặt & Khởi chạy](#6-hướng-dẫn-cài-đặt--khởi-chạy)
7. [Cấu hình biến môi trường (Production)](#7-cấu-hình-biến-môi-trường-production)
8. [Tài khoản & Dữ liệu mẫu](#8-tài-khoản--dữ-liệu-mẫu)
9. [Kiểm thử & Tài liệu tham khảo](#9-kiểm-thử--tài-liệu-tham-khảo)

---

## 1. Kiến trúc hệ thống (System Architecture)

MotoShop áp dụng kiến trúc phân tầng (**Layered & Modular Architecture**) theo mô hình **Stateless REST API + Single Page Application (CSR/SPA)**:

```mermaid
flowchart TB
    subgraph Client["Frontend SPA (React 18 + TypeScript + Vite)"]
        UI["Pages & Components\n(Bootstrap 5 + Lucide Icons)"]
        Ctx["Context Providers\n(AuthContext, CartContext)"]
        Axios["Axios Client (/api/v1/**)\nJWT Bearer + withCredentials"]
        UI --> Ctx --> Axios
    end

    subgraph Security["HTTP Filter & Security Layer"]
        RL["RateLimitingFilter\n(HTTP 429 Protection)"]
        JWT["JwtAuthenticationFilter\n(Stateless JWT Bearer)"]
        RBAC["SecurityConfig (RBAC)\nGUEST / CUSTOMER / STAFF / ADMIN"]
        GEH["GlobalExceptionHandler\n(Chuẩn hóa JSON Error + traceId)"]
        RL --> JWT --> RBAC
    end

    subgraph API["REST Controller Layer (/api/v1/**)"]
        PubCtrl["Public Controllers\nHome, Catalog, Compare, Quote, Cart"]
        CustCtrl["Customer Controllers\nAuth, Checkout, Order, TestDrive, Notification"]
        AdminCtrl["Admin Controllers\nDashboard, Vehicle, Stock, Order, Report, User"]
        HookCtrl["PaymentWebhookApiController\nVNPay IPN, MoMo IPN, Bank Webhook"]
    end

    subgraph Business["Service & GoF Design Patterns Layer"]
        Proxy["CachedVehicleCatalogProxy\n(Read-through Cache + Eviction)"]
        Facade["CheckoutFacade\n(Chain -> Decorator -> Builder -> Adapter -> State)"]
        Services["Domain Services\n(Order, Quote, Vehicle, AdminCommand, Report...)"]
        Events["Spring ApplicationEventPublisher\n(Observer -> Bridge Channels)"]
    end

    subgraph Data["Persistence, Cache & External Integrations"]
        JPA["Spring Data JPA + @EntityGraph\n(Cursor Pagination & Soft-Delete)"]
        DB[("H2 File (dev) / MySQL 8 (prod)\nQuản lý schema bởi Flyway")]
        Cache[("Caffeine (dev) / Redis (prod)\nCache + Rate Limit + Session")]
        Ext["Cổng ngoài\nVNPay / MoMo / VietQR / SMTP / SMS"]
    end

    Axios -->|HTTP / JSON| RL
    RBAC --> API
    PubCtrl --> Proxy
    CustCtrl --> Facade
    CustCtrl --> Services
    AdminCtrl --> Services
    HookCtrl --> Services
    Proxy --> JPA
    Facade --> Services
    Facade --> Events
    Services --> JPA
    Events --> Ext
    Facade --> Ext
    Services --> Cache
    Proxy --> Cache
    JPA --> DB
```

### Các nguyên lý kiến trúc cốt lõi

1. **Tách biệt Frontend SPA & Backend API:**
   - Frontend (`frontend/`) render hoàn toàn phía trình duyệt (CSR), giao tiếp qua `/api/v1/**` bằng Axios (`withCredentials: true` + `Authorization: Bearer <token>`).
   - Môi trường dev sử dụng Vite proxy chuyển tiếp `/api`, `/img`, `/image`, `/actuator` về Backend (`http://localhost:8081`).
2. **Bảo mật nhiều lớp (Defense-in-Depth):**
   - `RateLimitingFilter`: Giới hạn tần suất cho `/api/v1/auth/**` (mặc định 15 req/60s) và `/api/**` (120 req/60s), trả `HTTP 429` khi vượt ngưỡng.
   - `JwtAuthenticationFilter` + `SecurityConfig`: Xác thực JWT `HS256` (`jjwt 0.12.6`) kết hợp `@PreAuthorize` phân quyền chi tiết `GUEST`, `CUSTOMER`, `STAFF`, `ADMIN`.
   - `GlobalExceptionHandler`: Chuẩn hóa thông báo lỗi qua `ApiErrorResponse` và ẩn hoàn toàn stacktrace/SQL nội bộ (`server.error.include-stacktrace=never`), chỉ trả về `traceId` cho lỗi `500`.
3. **Toàn vẹn dữ liệu & Hiệu năng truy vấn:**
   - **Schema & Seed nhất quán:** Quản lý hoàn toàn bằng **Flyway** (`V1__init_schema.sql`, `V2__seed_data.sql`) với `spring.jpa.hibernate.ddl-auto=validate` và `spring.jpa.open-in-view=false`.
   - **Cursor Pagination + `@EntityGraph`:** Tải danh sách xe, đơn hàng, lịch lái thử, thông báo, nhật ký thao tác theo con trỏ không trùng/bỏ sót trang và triệt tiêu N+1 query.
   - **Atomic Lock & Idempotency:** Đặt hàng hỗ trợ `Idempotency-Key`, khóa tồn kho bằng `@Version` Optimistic Lock + cập nhật nguyên tử, và hoàn kho tự động qua Observer khi hủy đơn.
   - **Soft-Delete:** Thực thể `Vehicle` dùng `@SQLRestriction("deleted = false")` giúp ẩn xe đã xóa khỏi catalog nhưng vẫn bảo toàn lịch sử đơn hàng cũ.
4. **Hỗ trợ song song 2 profile môi trường (`dev` & `prod`):**
   - **`dev` (mặc định):** H2 File (`MODE=MySQL`) tại `data/motoshop_v2`, Caffeine Cache, Spring Session JDBC.
   - **`prod`:** MySQL 8+, Redis Cache với TTL riêng theo vùng cache, Spring Session Data Redis, tắt H2 Console.

---

## 2. Công nghệ sử dụng (Tech Stack)

| Thành phần | Công nghệ / Phiên bản | Vai trò |
|---|---|---|
| **Backend Core** | Java 17 (`maven.compiler.release=17`), Spring Boot 3.4.3 | RESTful API Server |
| **Web & Validation** | Spring Web MVC, Bean Validation (`jakarta.validation`) | Xử lý HTTP/JSON & kiểm tra DTO |
| **ORM & Migration** | Spring Data JPA (Hibernate), Flyway Core + Flyway MySQL | Truy vấn dữ liệu & quản lý phiên bản DB |
| **Database** | H2 Database (`dev`), MySQL 8+ (`prod`) | Lưu trữ dữ liệu quan hệ |
| **Cache & Session** | Caffeine (`dev`), Redis (`prod`), Spring Session JDBC/Redis | Bộ nhớ đệm catalog, giỏ hàng, so sánh xe |
| **Security** | Spring Security 6, JJWT 0.12.6, Rate Limiting | JWT Bearer Auth, RBAC, chống brute-force |
| **Integration & Ops** | JavaMailSender, RestClient, Spring Boot Actuator | Email SMTP, SMS REST, thanh toán & `/actuator` |
| **Frontend Core** | React 18.3.1, TypeScript 5.6.3, Vite 6.0.3 | Giao diện SPA & build pipeline |
| **UI & Routing** | React Router DOM 6.28.0, Axios 1.7.9, Bootstrap 5.3.3, Lucide React | Điều hướng, gọi API, bố cục responsive |
| **Testing** | JUnit 5, Mockito, Spring Boot Test (`MockMvc`) | 82 Unit Tests & Integration Tests |

---

## 3. Cấu trúc thư mục (Directory Structure)

```text
motoshop/
├── pom.xml                                 # Cấu hình Maven & dependencies Spring Boot 3.4.3
├── README.md                               # Tài liệu tổng quan dự án & hướng dẫn vận hành
├── instructions.md                         # Tài liệu chi tiết 16 GoF Design Patterns & quy ước code
├── env.bat                                 # Script nạp biến môi trường Java/Maven cục bộ (nếu cần)
├── ke-hoach-web-ban-xe-may.md              # Kế hoạch triển khai ban đầu theo từng giai đoạn
├── docs/                                   # Bộ tài liệu phân tích, thiết kế & kiểm thử
│   ├── ROLE_FUNCTIONS_AND_TEST_CASES.md    # Danh sách chức năng theo 4 vai trò & Test Cases
│   ├── bao-cao-tong-hop-patterns.md        # Bảng ánh xạ tổng hợp 16 Patterns & kịch bản demo
│   ├── erd-final.md                        # Sơ đồ thực thể kết hợp (ERD)
│   ├── sequence-checkout.md                # Biểu đồ tuần tự quy trình Checkout
│   ├── srs-use-case.md                     # Đặc tả yêu cầu phần mềm & Use Cases
│   ├── uml-pattern-*.md                    # Sơ đồ UML nhóm Creational / Structural / Behavioral
│   └── giai-doan-*.md                      # Tài liệu nghiệm thu từng giai đoạn (2 -> 7)
├── image/                                  # Kho ảnh gốc sản phẩm xe máy
├── frontend/                               # Ứng dụng React SPA (TypeScript + Vite)
│   ├── index.html
│   ├── package.json
│   ├── tsconfig.json
│   ├── vite.config.ts                      # Dev server & proxy /api, /img, /actuator -> :8081
│   ├── public/
│   │   └── favicon.svg
│   └── src/
│       ├── main.tsx                        # Điểm khởi chạy React DOM
│       ├── App.tsx                         # Cấu hình React Router (Public, Auth, Admin, 404)
│       ├── styles.css                      # CSS tùy chỉnh giao diện MotoShop
│       ├── api/
│       │   └── client.ts                   # Axios instance, interceptors JWT & helper format
│       ├── types/
│       │   └── index.ts                    # Định nghĩa TypeScript interfaces/DTO dùng chung
│       ├── context/
│       │   ├── AuthContext.tsx             # Trạng thái đăng nhập, JWT & phân quyền UI
│       │   └── CartContext.tsx             # Trạng thái giỏ hàng & đồng bộ badge header
│       ├── components/
│       │   ├── Navbar.tsx                  # Header 5 menu dropdown + tài khoản
│       │   ├── Footer.tsx                  # Chân trang căn giữa & thông tin cửa hàng
│       │   ├── CategoryTree.tsx            # Component cây danh mục đa cấp (Composite)
│       │   └── ProtectedRoute.tsx          # Route guard theo đăng nhập & Role
│       └── pages/
│           ├── HomePage.tsx                # Trang chủ (xe nổi bật + nút Xem tất cả)
│           ├── VehiclesPage.tsx            # Danh mục xe (lọc, cây danh mục, 3x5 phân trang)
│           ├── VehicleDetailPage.tsx       # Chi tiết xe, biến thể màu, thêm giỏ hàng
│           ├── ComparePage.tsx             # So sánh tối đa 3 xe
│           ├── QuotePage.tsx               # Tính giá lăn bánh & lịch trả góp
│           ├── CartPage.tsx                # Giỏ hàng & điều chỉnh số lượng
│           ├── CheckoutPage.tsx            # Đặt hàng, chọn thanh toán & Idempotency
│           ├── OrdersPage.tsx              # Lịch sử đơn hàng & chi tiết đơn hàng
│           ├── TestDrivePage.tsx           # Đăng ký & theo dõi lịch lái thử
│           ├── NotificationsPage.tsx       # Hộp thư thông báo khách hàng
│           ├── ProfilePage.tsx             # Cập nhật hồ sơ cá nhân & đổi mật khẩu
│           ├── AuthPages.tsx               # Đăng nhập, Đăng ký, Quên/Đặt lại mật khẩu
│           └── admin/                      # Phân hệ Quản trị (STAFF / ADMIN)
│               ├── AdminDashboardPage.tsx  # Tổng quan KPI cửa hàng
│               ├── AdminVehiclesPage.tsx   # CRUD xe, nhân bản Prototype, quản lý biến thể
│               ├── AdminOrdersPage.tsx     # Xử lý đơn hàng theo máy trạng thái
│               ├── AdminStockAndLogPage.tsx# Chỉnh kho/giá/trạng thái & Hoàn tác LIFO
│               └── AdminCatalogOpsPage.tsx # Danh mục, Khuyến mãi, Lịch lái thử, Báo cáo, Tài khoản
└── src/
    ├── main/
    │   ├── java/com/motoshop/
    │   │   ├── MotoShopApplication.java    # Entry point Spring Boot
    │   │   ├── config/                     # Security, JWT, CORS, Cache, RateLimit, ShopConfigProps
    │   │   ├── controller/api/             # REST Controllers công khai & khách hàng (/api/v1/*)
    │   │   │   └── admin/                  # REST Controllers quản trị (/api/v1/admin/*)
    │   │   ├── dto/                        # Request/Response DTO & CursorPageDto
    │   │   ├── exception/                  # Custom Exceptions & GlobalExceptionHandler
    │   │   ├── model/
    │   │   │   ├── entity/                 # 20 JPA Entities (Vehicle, Motorbike, Scooter, Order...)
    │   │   │   └── enums/                  # 9 Enums (Role, OrderStatus, PaymentMethod...)
    │   │   ├── pattern/                    # 16 GoF Design Patterns (chi tiết tại instructions.md)
    │   │   │   ├── creational/             # singleton, factory, builder, prototype
    │   │   │   ├── structural/             # adapter, bridge, composite, decorator, facade, proxy
    │   │   │   └── behavioral/             # chain, command, observer, state, strategy, template
    │   │   ├── repository/                 # 19 Spring Data JPA Repositories
    │   │   └── service/                    # Service interfaces
    │   │       └── impl/                   # Service implementations
    │   └── resources/
    │       ├── application.properties      # Cấu hình dùng chung, cổng 8081, JWT, SMTP, Payment
    │       ├── application-dev.properties  # Profile dev: H2 File + Caffeine + Session JDBC
    │       ├── application-mysql.properties# Profile mysql
    │       ├── application-prod.properties # Profile prod: MySQL 8 + Redis Cache + Session Redis
    │       ├── db/migration/               # Flyway SQL migrations (V1__init_schema, V2__seed_data)
    │       └── static/                     # Tài nguyên tĩnh (/img/vehicles/*, placeholders)
    └── test/java/com/motoshop/
        ├── *IntegrationTest.java           # 8 Integration Test suites toàn hệ thống
        ├── pattern/                        # 16 Unit Test suites tương ứng 16 Design Patterns
        └── service/                        # Unit Tests cho AuthService & CompareService
```

---

## 4. Phân quyền & Chức năng hệ thống

Hệ thống áp dụng mô hình **RBAC 4 vai trò**:

| Vai trò | Phạm vi quyền hạn chính |
|---|---|
| **`GUEST`** | Xem trang chủ, duyệt/lọc danh mục xe, xem chi tiết biến thể, so sánh tối đa 3 xe, tính giá lăn bánh & trả góp, thao tác giỏ hàng theo phiên, đăng ký (luôn gán `CUSTOMER`), quên/đặt lại mật khẩu. |
| **`CUSTOMER`** | Toàn bộ quyền Guest + cập nhật hồ sơ & đổi mật khẩu, đặt hàng (Idempotency), theo dõi/hủy đơn ở trạng thái hợp lệ, đặt & hủy lịch lái thử, xem/đánh dấu đã đọc thông báo. |
| **`STAFF`** | Quản lý & chuyển trạng thái đơn hàng, xác nhận/hoàn thành/hủy lịch lái thử, quản lý xe & biến thể (tạo, nhân bản, xóa mềm), chỉnh kho/giá/trạng thái & hoàn tác, quản lý danh mục/khuyến mãi, xem/xuất CSV báo cáo. |
| **`ADMIN`** | Toàn bộ quyền Staff + quản lý tài khoản người dùng (phân quyền `CUSTOMER`/`STAFF`/`ADMIN`, khóa/mở khóa tài khoản) và nhận cảnh báo tồn kho thấp. |

> Danh sách đầy đủ chức năng theo từng role và bộ Test Case đối chiếu xem tại [`docs/ROLE_FUNCTIONS_AND_TEST_CASES.md`](docs/ROLE_FUNCTIONS_AND_TEST_CASES.md).

---

## 5. Nhóm RESTful API chính (`/api/v1`)

| Nhóm API | Endpoint tiêu biểu | Quyền |
|---|---|---|
| **Auth & Hồ sơ** | `POST /auth/login`, `POST /auth/register`, `GET/PUT /auth/me`, `POST /auth/change-password`, `POST /auth/forgot-password`, `POST /auth/reset-password` | Public / Authenticated |
| **Catalog & Mua sắm** | `GET /home`, `GET /vehicles` (cursor), `GET /vehicles/filters`, `GET /vehicles/{id}`, `GET/POST/DELETE /compare`, `GET/POST /quote`, `GET/POST/PUT/DELETE /cart` | Public |
| **Checkout & Webhook** | `GET /checkout/options`, `POST /checkout` (`Idempotency-Key`), `GET/POST /payments/vnpay/ipn`, `POST /payments/momo/ipn`, `POST /payments/bank-transfer/webhook` | `CUSTOMER+` / Webhook Secret |
| **Khách hàng** | `GET /orders` (cursor), `GET /orders/{id}`, `POST /orders/{id}/cancel`, `GET/POST /test-drives`, `POST /test-drives/{id}/cancel`, `GET/POST /notifications` | Authenticated |
| **Quản trị** | `/admin/dashboard`, `/admin/orders/**`, `/admin/test-drives/**`, `/admin/vehicles/**`, `/admin/categories/**`, `/admin/promotions/**`, `/admin/stock/**`, `/admin/action-logs/**`, `/admin/reports/{revenue\|inventory\|top-selling}[/csv]`, `/admin/users/**` | `STAFF` / `ADMIN` |
| **Giám sát (Actuator)** | `GET /actuator/health`, `GET /actuator/info`, `GET /actuator/metrics` | Public / Authorized |

---

## 6. Hướng dẫn cài đặt & Khởi chạy

### Yêu cầu môi trường
- **Java:** JDK 17 trở lên (`maven.compiler.release=17`)
- **Build Tool:** Apache Maven 3.9+
- **Frontend:** Node.js 18+ và npm

### Bước 1: Chạy Backend (cổng `8081`)

```bash
# Chạy Backend ở chế độ dev mặc định (H2 File ./data/motoshop_v2 + Flyway + Caffeine + JDBC Session)
mvn spring-boot:run
```

Hoặc chạy ở chế độ Production (MySQL 8+ & Redis):
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

> **Lưu ý khi chạy `mvn test`:** Profile `dev` dùng H2 dạng file (`./data/motoshop_v2`), vì vậy hãy **dừng Backend server trước khi chạy `mvn test`** để tránh xung đột khóa file H2.

### Bước 2: Chạy Frontend SPA (cổng `5173`)

```bash
cd frontend
npm install
npm run dev
```

Truy cập ứng dụng tại `http://localhost:5173` (nếu cổng `5173` đã được tiến trình khác sử dụng, có thể chạy `npx vite --port 5174 --strictPort` — Backend đã cấu hình sẵn CORS cho cả `5173` và `5174`).

Build kiểm tra TypeScript & đóng gói production:
```bash
cd frontend
npm run build   # Sinh bundle tối ưu tại frontend/dist/
```

---

## 7. Cấu hình biến môi trường (Production)

Xem chi tiết tại `src/main/resources/application.properties` và `src/main/resources/application-prod.properties`:

| Nhóm | Biến môi trường |
|---|---|
| **Database & Redis** | `SPRING_PROFILES_ACTIVE=prod`, `DB_URL`, `MYSQL_USER`, `MYSQL_PASSWORD`, `REDIS_HOST`, `REDIS_PORT`, `REDIS_PASSWORD` |
| **Server, JWT & CORS** | `SERVER_PORT`, `JWT_SECRET` (Base64 >= 32 bytes), `JWT_EXPIRATION_MS`, `RESET_TOKEN_MINUTES`, `FRONTEND_BASE_URL`, `CORS_ALLOWED_ORIGINS` |
| **Rate Limit** | `RATE_LIMIT_AUTH_MAX`, `RATE_LIMIT_AUTH_WINDOW`, `RATE_LIMIT_API_MAX`, `RATE_LIMIT_API_WINDOW` |
| **Email & SMS** | `SMTP_HOST`, `SMTP_PORT`, `SMTP_USER`, `SMTP_PASS`, `SMTP_FROM`, `SMS_API_URL`, `SMS_API_KEY`, `SMS_SENDER` |
| **VNPay** | `VNPAY_TMN_CODE`, `VNPAY_HASH_SECRET`, `VNPAY_PAY_URL`, `VNPAY_RETURN_URL`, `VNPAY_IPN_URL` |
| **MoMo** | `MOMO_PARTNER_CODE`, `MOMO_ACCESS_KEY`, `MOMO_SECRET_KEY`, `MOMO_ENDPOINT`, `MOMO_RETURN_URL`, `MOMO_IPN_URL` |
| **VietQR / Ngân hàng** | `BANK_ID`, `BANK_ACCOUNT_NO`, `BANK_ACCOUNT_NAME`, `BANK_WEBHOOK_SECRET` |

---

## 8. Tài khoản & Dữ liệu mẫu

Dữ liệu khởi tạo tự động qua Flyway (`src/main/resources/db/migration/V2__seed_data.sql`):

| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin (`ROLE_ADMIN`) | `admin@motoshop.vn` | `admin123` |
| Nhân viên (`ROLE_STAFF`) | `staff@motoshop.vn` | `staff123` |
| Khách hàng (`ROLE_CUSTOMER`) | `an.nguyen@motoshop.vn` | `123456` |
| Khách hàng (`ROLE_CUSTOMER`) | `binh.tran@motoshop.vn` | `123456` |

- **Mã khuyến mãi mẫu:** `TET2026` (giảm 1.000.000 ₫), `GIAM5PT` (giảm 5%), `EXPIRED2024` (mã hết hạn để kiểm thử validation).

---

## 9. Kiểm thử & Tài liệu tham khảo

Chạy toàn bộ bộ test tự động (gồm 16 test suite Design Pattern, test Service và 8 Integration Test suite):

```bash
mvn test
```

### Danh mục tài liệu liên quan
- [`instructions.md`](instructions.md) — Đặc tả chi tiết **16 GoF Design Patterns**, luồng phối hợp & quy ước phát triển.
- [`docs/ROLE_FUNCTIONS_AND_TEST_CASES.md`](docs/ROLE_FUNCTIONS_AND_TEST_CASES.md) — Ma trận chức năng và test case theo từng vai trò.
- [`docs/bao-cao-tong-hop-patterns.md`](docs/bao-cao-tong-hop-patterns.md) — Bảng tổng hợp ánh xạ Pattern – MVC – Kịch bản vấn đáp.
- [`docs/erd-final.md`](docs/erd-final.md) — Thiết kế cơ sở dữ liệu quan hệ (ERD).
- [`docs/sequence-checkout.md`](docs/sequence-checkout.md) — Biểu đồ tuần tự luồng Checkout.
