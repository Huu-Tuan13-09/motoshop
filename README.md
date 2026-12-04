# MotoShop — Website Bán Xe Máy Mới (MVC + Design Pattern)

Dự án website bán xe máy mới (xe số và xe ga) xây dựng theo kiến trúc **MVC** với **Spring Boot** và áp dụng đầy đủ **16 Design Patterns** gắn với nghiệp vụ thực tế.

## 1. Công nghệ sử dụng
- **Java**: Mức ngôn ngữ 17 (`maven.compiler.release=17`), chạy trên JDK 22 có sẵn trên máy.
- **Framework**: Spring Boot 3.4.3 (Spring Web MVC, Thymeleaf, Spring Data JPA, Spring Security, Bean Validation, Bootstrap 5 WebJars).
- **Cơ sở dữ liệu**:
  - Profile `dev` (mặc định): H2 Database lưu file tại `data/`.
  - Profile `mysql`: MySQL 8 (`localhost:3306/motoshop`).
- **Build tool**: Apache Maven 3.9.9 (portable tại `.tools/maven`, local repository tại `.tools/m2-repo`).

## 2. Thiết lập môi trường cô lập (không ghi vào ổ C)
1. Mở terminal tại thư mục dự án (`D:\2027\KTPM\detai`) và chạy:
   ```bat
   env.bat
   ```
   > **Lưu ý khi chuyển sang máy hoặc thư mục khác**: Mở `env.bat` và cập nhật biến `ROOT`, `JAVA_HOME` (trỏ tới thư mục JDK 22 trên máy bạn) và `MAVEN_HOME` cho phù hợp.
2. Kiểm tra môi trường đã nạp đúng:
   ```bat
   java -version
   where java
   mvn -v
   mvn help:evaluate -Dexpression=settings.localRepository -q -DforceStdout
   ```

## 3. Chạy kiểm thử và ứng dụng
Sau khi đã nạp `env.bat`:

- **Chạy toàn bộ unit & integration test**:
  ```bat
  mvn test
  ```
- **Chạy ứng dụng với profile `dev` (mặc định, H2 lưu file trong `data/`, tự nạp `data.sql`)**:
  ```bat
  mvn spring-boot:run
  ```
  - Cửa hàng: `http://localhost:8080`
  - H2 Console: `http://localhost:8080/h2-console` (JDBC URL: `jdbc:h2:file:./data/motoshop`, User: `sa`, mật khẩu trống)
- **Chạy ứng dụng với profile `mysql`** (tạo database `motoshop` trước và truyền `MYSQL_USER` / `MYSQL_PASSWORD` nếu cần):
  ```bat
  mvn spring-boot:run -Dspring-boot.run.profiles=mysql
  ```

## 4. Tài khoản mẫu (`data.sql`)
| Vai trò | Email | Mật khẩu | Phạm vi truy cập |
|---|---|---|---|
| Admin (`ROLE_ADMIN`) | `admin@motoshop.vn` | `admin123` | Toàn bộ khu vực `/admin/**`, nhân bản xe, kho/giá/hoàn tác, khuyến mãi, báo cáo CSV |
| Nhân viên (`ROLE_STAFF`) | `staff@motoshop.vn` | `staff123` | `/admin`, `/admin/orders/**`, `/admin/test-drives/**` |
| Khách hàng (`ROLE_CUSTOMER`) | `an.nguyen@motoshop.vn` | `123456` | Mua xe, giỏ hàng, thanh toán, lịch sử đơn, đặt lịch lái thử, xem thông báo |
| Khách hàng (`ROLE_CUSTOMER`) | `binh.tran@motoshop.vn` | `123456` | Tài khoản khách hàng mẫu thứ hai |

> Mã khuyến mãi mẫu hợp lệ trong `data.sql`: `TET2026` (giảm cố định 1.000.000 ₫), `GIAM5PT` (giảm 5%). Mã hết hạn để kiểm thử validation: `EXPIRED2024`.

## 5. Các nhóm chức năng & Route chính
- **Khách & Công khai**: `/`, `/vehicles`, `/vehicles/{id}`, `/compare`, `/quote` (Giá lăn bánh + Trả góp), `/login`, `/register`.
- **Khách đã đăng nhập**: `/cart`, `/checkout`, `/orders`, `/orders/{id}`, `/test-drive`, `/notifications`.
- **Staff & Admin**: `/admin`, `/admin/orders`, `/admin/test-drives`.
- **Chỉ Admin**: `/admin/vehicles`, `/admin/categories`, `/admin/stock`, `/admin/action-log`, `/admin/promotions`, `/admin/reports/{revenue|inventory|top-selling}`, `/admin/users`.

## 6. Cấu trúc thư mục & Tài liệu (`docs/`)
```text
├── AGENTS.md                   # Quy tắc làm việc cho AI Agent
├── env.bat                     # Kích hoạt môi trường JDK 22 + Maven cục bộ
├── pom.xml                     # Cấu hình Maven (Java 17 release, Spring Boot 3.4.3)
├── docs/                       # Tài liệu phân tích, thiết kế, UML, ERD & báo cáo
│   ├── srs-use-case.md
│   ├── uml-pattern-creational.md
│   ├── uml-pattern-structural.md
│   ├── uml-pattern-behavioral.md
│   ├── sequence-checkout.md
│   ├── erd-final.md
│   ├── bao-cao-tong-hop-patterns.md
│   ├── slide-thuyet-trinh.md
│   └── giai-doan-2..7-*.md
└── src/
    ├── main/
    │   ├── java/com/motoshop/  # config, controller, model, repository, service, dto, exception, pattern
    │   └── resources/          # templates, static, application*.properties, data.sql
    └── test/java/com/motoshop/ # Unit & integration tests (76 tests)
```

## 7. Tiến độ thực hiện
- [x] **Giai đoạn 0**: Khởi tạo môi trường cô lập, cấu trúc project Spring Boot, cấu hình `dev` (H2) & `mysql`, `AGENTS.md`, `.gitignore`, `README.md`, và khởi tạo Git.
- [x] **Giai đoạn 1**: Phân tích & thiết kế (`docs/srs-use-case.md`, ERD, UML, Sequence Diagram Checkout).
- [x] **Giai đoạn 2**: Entity & Repository theo ERD, `data.sql` dữ liệu mẫu, layout Thymeleaf (Bootstrap 5), đăng ký/đăng nhập (BCrypt), phân quyền 4 vai trò, và Singleton `ShopConfig`.
- [x] **Giai đoạn 3**: Danh mục xe, lọc/tìm kiếm, chi tiết, so sánh tối đa 3 xe, Admin CRUD & nhân bản xe; áp dụng **Composite**, **Factory Method**, **Prototype**, **Proxy**.
- [x] **Giai đoạn 4**: Trang tính giá lăn bánh (`Decorator`) và tính trả góp từng kỳ (`Strategy`) tại `/quote`.
- [x] **Giai đoạn 5**: Giỏ hàng (`/cart`), thanh toán đặt cọc/đủ (`/checkout`), theo dõi & hủy đơn (`/orders/**`); áp dụng **Builder**, **Chain of Responsibility**, **Adapter**, **State** và **CheckoutFacade**.
- [x] **Giai đoạn 6**: Thông báo & sự kiện (`/notifications`); áp dụng **Bridge** và **Observer** cho cập nhật tồn kho, lịch sử trạng thái đơn và cảnh báo tồn kho thấp.
- [x] **Giai đoạn 7**: Quản trị & báo cáo (`/admin/orders`, `/admin/test-drives`, `/admin/promotions`, `/admin/categories`, `/admin/users`, `/admin/stock`, `/admin/action-log`, `/admin/reports/**`, `/test-drive`); áp dụng **Command** (có hoàn tác) và **Template Method** (HTML & CSV).
- [x] **Giai đoạn 8**: Kiểm thử tổng thể (`mvn test` — 76/76 test đạt), hoàn thiện UML các nhóm pattern, Sequence Diagram checkout, ERD cuối cùng, bảng tổng hợp báo cáo, slide thuyết trình và `README.md`.
