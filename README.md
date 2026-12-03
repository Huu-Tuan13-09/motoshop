# MotoShop — Website Bán Xe Máy Mới (MVC + Design Pattern)

Dự án website bán xe máy mới (xe số và xe ga) xây dựng theo kiến trúc **MVC** với **Spring Boot** và áp dụng **16 Design Patterns**.

## 1. Công nghệ sử dụng
- **Java**: Ngôn ngữ mức 17 (`maven.compiler.release=17`), chạy trên JDK 22 có sẵn.
- **Framework**: Spring Boot 3.4.3 (Spring Web MVC, Thymeleaf, Spring Data JPA, Spring Security, Validation, Bootstrap 5 WebJars).
- **Cơ sở dữ liệu**:
  - Profile `dev` (mặc định): H2 Database lưu file tại `data/`.
  - Profile `mysql`: MySQL 8 (`localhost:3306/motoshop`).
- **Build tool**: Apache Maven 3.9.9 (portable tại `.tools/maven`, local repository tại `.tools/m2-repo`).

## 2. Thiết lập môi trường cô lập (không ghi vào ổ C)
1. Mở terminal tại thư mục dự án và chạy:
   ```bat
   env.bat
   ```
   > **Lưu ý khi chuyển sang máy hoặc thư mục khác**: Mở `env.bat` và cập nhật biến `ROOT`, `JAVA_HOME` (trỏ tới JDK 22 trên máy bạn) và `MAVEN_HOME` cho phù hợp.
2. Kiểm tra môi trường đã nạp đúng:
   ```bat
   java -version
   where java
   mvn -v
   mvn help:evaluate -Dexpression=settings.localRepository -q -DforceStdout
   ```

## 3. Chạy kiểm thử và ứng dụng
Sau khi đã chạy `env.bat`:

- **Chạy unit/integration test**:
  ```bat
  mvn test
  ```
- **Chạy ứng dụng với profile `dev` (H2 file trong `data/`)**:
  ```bat
  mvn spring-boot:run
  ```
  Truy cập: `http://localhost:8080` (H2 Console tại `http://localhost:8080/h2-console`).
- **Chạy ứng dụng với profile `mysql`** (tạo database `motoshop` trước và truyền biến môi trường `MYSQL_USER` / `MYSQL_PASSWORD` nếu cần):
  ```bat
  mvn spring-boot:run -Dspring-boot.run.profiles=mysql
  ```

## 4. Cấu trúc thư mục chính
```text
├── AGENTS.md                   # Quy tắc làm việc cho AI Agent
├── env.bat                     # Kích hoạt môi trường JDK 22 + Maven cục bộ
├── pom.xml                     # Cấu hình Maven (Java 17 release, Spring Boot 3.4.3)
├── docs/                       # Tài liệu phân tích, thiết kế, UML, ERD
└── src/
    ├── main/
    │   ├── java/com/motoshop/  # config, controller, model, repository, service, dto, exception, pattern
    │   └── resources/          # templates, static, application*.properties, data.sql
    └── test/java/com/motoshop/ # Unit & integration tests
```

## 5. Tài khoản mẫu (`data.sql`)
| Vai trò | Email | Mật khẩu |
|---|---|---|
| Admin (`ROLE_ADMIN`) | `admin@motoshop.vn` | `admin123` |
| Nhân viên (`ROLE_STAFF`) | `staff@motoshop.vn` | `staff123` |
| Khách hàng (`ROLE_CUSTOMER`) | `an.nguyen@motoshop.vn` | `123456` |
| Khách hàng (`ROLE_CUSTOMER`) | `binh.tran@motoshop.vn` | `123456` |

## 6. Tiến độ thực hiện
- [x] **Giai đoạn 0**: Khởi tạo môi trường cô lập, cấu trúc project Spring Boot, cấu hình `dev` (H2) & `mysql`, `AGENTS.md`, `.gitignore`, `README.md`, và khởi tạo Git.
- [ ] **Giai đoạn 1**: Phân tích và thiết kế chi tiết (`docs/`).
- [x] **Giai đoạn 2**: Entity & Repository theo ERD, `data.sql` dữ liệu mẫu, layout Thymeleaf (Bootstrap 5), đăng ký/đăng nhập (BCrypt), phân quyền 4 vai trò, và Singleton `ShopConfig`.
- [x] **Giai đoạn 3**: Danh mục xe, lọc/tìm kiếm, chi tiết, so sánh tối đa 3 xe, Admin CRUD & nhân bản xe; áp dụng **Composite**, **Factory Method**, **Prototype**, **Proxy**.
- [x] **Giai đoạn 4**: Trang tính giá lăn bánh (`Decorator`) và tính trả góp từng kỳ (`Strategy`) tại `/quote`.
- [x] **Giai đoạn 5**: Giỏ hàng (`/cart`), thanh toán đặt cọc/đủ (`/checkout`), theo dõi & hủy đơn (`/orders/**`); áp dụng **Builder**, **Chain of Responsibility**, **Adapter**, **State** và **CheckoutFacade**.
- [x] **Giai đoạn 6**: Thông báo & sự kiện (`/notifications`); áp dụng **Bridge** và **Observer** cho cập nhật tồn kho, lịch sử trạng thái đơn và cảnh báo tồn kho thấp.
- [x] **Giai đoạn 7**: Quản trị & báo cáo (`/admin/orders`, `/admin/test-drives`, `/admin/promotions`, `/admin/stock`, `/admin/action-log`, `/admin/reports/**`, `/test-drive`); áp dụng **Command** (có hoàn tác) và **Template Method** (HTML & CSV).
- [ ] **Giai đoạn 8**: Hoàn thiện, kiểm thử tổng thể, UML & tài liệu nộp bài.
