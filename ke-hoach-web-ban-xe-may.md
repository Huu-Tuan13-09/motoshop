# KẾ HOẠCH ĐỒ ÁN: WEB BÁN XE MÁY (MVC + DESIGN PATTERN)

> Đề tài: Website bán xe máy mới (xe số và xe ga)
> Kiến trúc: MVC | Chạy local | Quản lý mã nguồn: Git
> **Thư mục làm việc duy nhất: `D:\2027\KTPM\detai`** (mã nguồn, công cụ, thư viện, dữ liệu đều nằm trong đây, không ghi vào ổ C)
> Tài liệu này là bản kế hoạch gốc để giao cho AI Agent thực hiện từng giai đoạn.

---

## 1. Tổng quan

### 1.1 Mục tiêu
- Xây dựng website bán xe máy mới cho một cửa hàng/đại lý, gồm hai nhóm xe: **xe số** và **xe ga**.
- Áp dụng kiến trúc **MVC** rõ ràng và **16 design pattern** vào các chức năng cụ thể, mỗi pattern có lý do chọn được giải thích.
- Chạy được hoàn toàn trên máy local, có dữ liệu mẫu để demo.

### 1.2 Phạm vi
- Xe **mới**, một cửa hàng (không phải sàn trung gian).
- Thanh toán và gửi thông báo ở dạng **mô phỏng (mock)** vì chạy local. Các lớp Adapter/Bridge vẫn thiết kế đúng để thay bằng dịch vụ thật sau này.
- Không làm: xe cũ, xe điện, đa chi nhánh, app mobile.

### 1.3 Các quyết định tôi đã chọn thay bạn (có thể đổi)
| Hạng mục | Lựa chọn | Lý do |
|---|---|---|
| Ngôn ngữ | Java, mức ngôn ngữ 17 (biên dịch với `release 17`) | Hỗ trợ interface/abstract class tốt, hợp với design pattern kiểu GoF; code vẫn chạy được trên JDK 17 trở lên |
| JDK | **JDK 22 có sẵn trên máy** | Tận dụng cái đã có, không tải thêm JDK; chỉ đọc từ nơi đã cài nên không ghi thêm vào ổ C |
| Framework | Spring Boot 3.3 trở lên (Spring MVC), bản đủ mới để hỗ trợ Java 22 | MVC chuẩn, nhiều tài liệu, Agent sinh code ổn định |
| View | Thymeleaf + Bootstrap 5 | Server-side rendering, không cần dựng frontend riêng |
| ORM | Spring Data JPA (Hibernate) | Giảm code truy vấn lặp |
| CSDL | MySQL 8 (profile dev dùng H2 file để chạy nhanh) | Dễ cài, quen thuộc |
| Bảo mật | Spring Security (BCrypt, phân quyền theo vai trò) | Có 4 vai trò người dùng |
| Build | Maven | Đơn giản |
| Kiểm thử | JUnit 5 + Mockito | Mỗi pattern có test chứng minh |
| Quản lý mã | Git | Quy ước ở mục 9 |

> Nếu muốn đổi stack (ASP.NET MVC, Laravel, Node/Express, Python...), chỉ cần báo lại: phần mapping pattern ở mục 5 vẫn giữ nguyên, chỉ đổi cú pháp.

### 1.4 Thư mục làm việc và môi trường cô lập (không ảnh hưởng ổ C)

Toàn bộ dự án nằm trong **`D:\2027\KTPM\detai`**. Java/Maven không dùng `.venv` (đó là của Python), nên môi trường cô lập được dựng bằng `env.bat`. Nguyên tắc: **dùng cái đã có sẵn trên máy trước** (JDK 22, và Maven nếu máy đã có); chỉ phần nào chưa có mới tải bản **portable (zip)** đặt ngay trong thư mục dự án:

```
D:\2027\KTPM\detai\
├── .tools\                 # Maven (nếu cần), thư viện, thư mục tạm; KHÔNG đưa lên Git
│   ├── maven\              # Maven bản zip (CHỈ cần nếu máy chưa có Maven)
│   ├── m2-repo\            # kho thư viện Maven (thay cho C:\Users\...\.m2)
│   └── tmp\                # thư mục tạm cho phiên làm việc
├── data\                   # file CSDL H2 (profile dev), KHÔNG đưa lên Git
├── env.bat                 # kích hoạt môi trường cho cửa sổ terminal hiện tại
└── ... (mã nguồn theo mục 3.1)

JDK 22: dùng bản đã cài sẵn trên máy, không sao chép vào dự án.
```

**`env.bat`** (chạy mỗi khi mở terminal mới, đóng terminal là môi trường biến mất, không sửa biến môi trường hệ thống):

```bat
@echo off
set ROOT=D:\2027\KTPM\detai
REM === SUA 2 DONG DUOI CHO DUNG MAY BAN ===
REM JAVA_HOME: thu muc JDK 22 co san (xem buoc 2 ben duoi)
set JAVA_HOME=C:\Program Files\Java\jdk-22
REM MAVEN_HOME: Maven co san, hoac %ROOT%\.tools\maven neu ban tai ban zip
set MAVEN_HOME=%ROOT%\.tools\maven
REM ==========================================
set MAVEN_OPTS=-Dmaven.repo.local=%ROOT%\.tools\m2-repo
set TEMP=%ROOT%\.tools\tmp
set TMP=%ROOT%\.tools\tmp
set PATH=%JAVA_HOME%\bin;%MAVEN_HOME%\bin;%PATH%
cd /d %ROOT%
echo Moi truong du an da san sang. JAVA_HOME=%JAVA_HOME%
```

**Cách chuẩn bị (làm một lần):**
1. Tạo thư mục `D:\2027\KTPM\detai\.tools`, bên trong tạo sẵn hai thư mục trống `m2-repo` và `tmp`.
2. **JDK 22 có sẵn**: mở terminal, chạy `java -version` (phải thấy phiên bản 22) rồi `where java` để biết đường dẫn. Thư mục JDK là thư mục chứa `bin\java.exe` (ví dụ `C:\Program Files\Java\jdk-22`, bỏ phần `\bin\java.exe`). Ghi đường dẫn đó vào dòng `JAVA_HOME` trong `env.bat`. **Không cần tải JDK.**
3. **Maven**: chạy `mvn -v`.
   - Nếu máy **đã có Maven**: lấy đường dẫn thư mục Maven, ghi vào dòng `MAVEN_HOME` trong `env.bat`, bỏ qua việc tải.
   - Nếu **chưa có**: tải Maven bản **binary zip**, giải nén thành `.tools\maven` (giữ nguyên dòng `MAVEN_HOME` mặc định).
4. Tạo `env.bat` ở thư mục gốc như trên, mở terminal mới, chạy `env.bat`, rồi kiểm tra bằng `java -version` và `mvn -version`.

**Cấu hình `pom.xml` để chạy trên JDK 22 mà vẫn giữ mức Java 17:**
```xml
<properties>
  <java.version>17</java.version>
  <maven.compiler.release>17</maven.compiler.release>
</properties>
```
Dùng Spring Boot 3.3 trở lên. Nếu `mvn test` gặp lỗi tương thích (thường liên quan Mockito/ByteBuddy hoặc JaCoCo), nâng phiên bản Spring Boot lên bản mới hơn; chỉ khi vẫn lỗi mới tải JDK 17 bản zip vào `.tools\jdk-17` và đổi `JAVA_HOME` trong `env.bat`.

**Quy ước để giữ mọi thứ ngoài ổ C:**
- Cơ sở dữ liệu: dùng H2 lưu file trong `data\` (profile `dev`), **không cài MySQL**. Chỉ khi muốn thử profile `mysql` mới cài MySQL và chọn thư mục D: lúc cài.
- Git: chỉ dùng cấu hình cục bộ (`git config --local user.name ...`), không dùng `--global`.
- Không cài phần mềm toàn cục, không sửa `PATH`/biến môi trường của Windows.
- Lưu ý trung thực: IDE (IntelliJ, VS Code) và chính công cụ Agent bạn dùng vẫn có thể lưu một ít cache/cấu hình riêng ở `C:\Users\<tên>`; phần này nằm ngoài tầm kiểm soát của dự án và thường rất nhỏ so với JDK và `.m2`.
- Không dùng Docker hoặc dev container, vì Docker Desktop mặc định lưu image trên ổ C.
- Không tạo `.venv` (dự án không dùng Python).

**Cách kiểm tra đã cô lập thành công** (chạy sau khi nạp `env.bat`):
```bat
java -version             :: phải hiện phiên bản 22
where java                 :: phải trỏ tới đúng thư mục JDK 22 đã ghi trong env.bat
mvn -v                     :: Java version 22, Java home đúng như env.bat
mvn help:evaluate -Dexpression=settings.localRepository -q -DforceStdout
                           :: phải in ra đường dẫn trong D:\2027\KTPM\detai\.tools\m2-repo
```
Sau khi chạy thử dự án, kiểm tra `C:\Users\<tên>\.m2` không phát sinh thêm dung lượng đáng kể.

---

## 2. Vai trò và chức năng

### 2.1 Vai trò
| Vai trò | Mô tả |
|---|---|
| Khách vãng lai (Guest) | Xem danh mục, tìm kiếm, so sánh, tính giá lăn bánh và trả góp |
| Khách hàng (Customer) | Guest + đăng nhập, giỏ hàng, đặt xe, theo dõi đơn, đặt lịch lái thử |
| Nhân viên bán hàng (Staff) | Xử lý đơn, xác nhận cọc, quản lý lịch lái thử |
| Quản trị (Admin) | Toàn quyền: sản phẩm, danh mục, kho, khuyến mãi, người dùng, báo cáo |

### 2.2 Chức năng bắt buộc (Must)
1. Đăng ký, đăng nhập, phân quyền.
2. Danh mục xe dạng cây (loại xe → hãng → dòng xe), tìm kiếm và lọc (loại, hãng, khoảng giá, dung tích xi-lanh, màu).
3. Trang chi tiết xe (thông số, màu sắc, tồn kho).
4. So sánh tối đa 3 xe.
5. Tính **giá lăn bánh** (tổng chi phí để xe ra đường: giá xe + phụ kiện + bảo hiểm + phí đăng ký − khuyến mãi).
6. Tính **trả góp** (chọn kỳ hạn, lãi suất, trả trước).
7. Giỏ hàng, thanh toán (đặt cọc hoặc thanh toán đủ; cổng mô phỏng VNPay/MoMo/chuyển khoản/tại cửa hàng).
8. Theo dõi trạng thái đơn hàng.
9. Admin: CRUD xe, nhân bản xe, quản lý kho, quản lý đơn.
10. Thông báo cho khách khi đơn đổi trạng thái; cảnh báo admin khi sắp hết hàng.
11. Báo cáo: doanh thu, tồn kho, xe bán chạy (xuất CSV/HTML).
12. Hoàn tác thao tác quản trị gần nhất (đổi giá, điều chỉnh kho, ẩn/hiện xe) kèm nhật ký.

### 2.3 Chức năng nên có (Should)
- Mã khuyến mãi, đặt lịch lái thử, yêu thích (wishlist).

---

## 3. Kiến trúc MVC

```mermaid
flowchart LR
  B[Trinh duyet] --> C[Controller]
  C --> S[Service / Facade]
  S --> M[Model: Entity + logic nghiep vu]
  S --> R[Repository]
  R --> DB[(MySQL)]
  C --> V[View: Thymeleaf]
  M -.du lieu.-> V
```

| Thành phần MVC | Nội dung trong dự án |
|---|---|
| **Model** | Entity, enum, logic nghiệp vụ (giá, trạng thái đơn, validate), Service, Repository |
| **View** | Template Thymeleaf, fragment layout, Bootstrap 5 |
| **Controller** | `@Controller` nhận request, gọi Service/Facade, trả về View. **Không chứa nghiệp vụ** |

Quy tắc bắt buộc cho Agent:
- Controller chỉ làm 3 việc: nhận tham số, gọi Service/Facade, chọn View.
- Không truy cập Repository trực tiếp từ Controller.
- View không gọi logic nghiệp vụ, chỉ hiển thị dữ liệu từ Model/DTO.
- Design pattern đặt trong package riêng theo nhóm để dễ chỉ ra khi vấn đáp.

### 3.1 Cấu trúc thư mục

```
D:\2027\KTPM\detai\               # gốc dự án và cũng là gốc repo Git
├── AGENTS.md                     # quy tắc cho AI Agent (mục 10.1)
├── README.md
├── env.bat                       # nạp JDK 22 có sẵn + Maven (mục 1.4)
├── .tools/                       # Maven (nếu cần), m2-repo, tmp (không commit)
├── data/                         # file CSDL H2 (không commit)
├── pom.xml
├── docs/                         # SRS, use case, UML, ERD, báo cáo
├── src/main/java/com/motoshop/
│   ├── MotoShopApplication.java
│   ├── config/                   # Security, WebConfig, cache
│   ├── controller/
│   │   ├── web/                  # Home, Catalog, Cart, Checkout, Order, TestDrive
│   │   └── admin/                # Vehicle, Category, Stock, Order, Report, ActionLog
│   ├── model/
│   │   ├── entity/               # JPA entity
│   │   └── enums/
│   ├── repository/
│   ├── service/                  # interface + impl
│   ├── dto/
│   ├── exception/                # @ControllerAdvice
│   └── pattern/
│       ├── creational/           # singleton, factory, builder, prototype
│       ├── structural/           # adapter, bridge, composite, decorator, facade, proxy
│       └── behavioral/           # chain, command, observer, state, strategy, template
├── src/main/resources/
│   ├── templates/                # layout, web/, admin/
│   ├── static/                   # css, js, img (ảnh placeholder)
│   ├── application.properties
│   ├── application-dev.properties
│   └── data.sql                  # dữ liệu mẫu
└── src/test/java/...             # test theo từng pattern
```

---

## 4. Thiết kế CSDL (ERD)

```mermaid
erDiagram
  USER ||--o{ ORDERS : places
  USER ||--o{ TEST_DRIVE : books
  USER ||--o{ NOTIFICATION : receives
  USER ||--o{ ADMIN_ACTION_LOG : performs
  CATEGORY ||--o{ CATEGORY : "parent of"
  CATEGORY ||--o{ VEHICLE : classifies
  BRAND ||--o{ VEHICLE : makes
  VEHICLE ||--o{ VEHICLE_VARIANT : has
  VEHICLE ||--o{ TEST_DRIVE : "tested in"
  VEHICLE_VARIANT ||--o{ ORDER_ITEM : "ordered as"
  ORDERS ||--|{ ORDER_ITEM : contains
  ORDERS ||--o{ ORDER_ACCESSORY : includes
  ACCESSORY ||--o{ ORDER_ACCESSORY : "added as"
  ORDERS ||--o{ ORDER_STATUS_HISTORY : logs
  ORDERS ||--o{ PAYMENT : has
  PROMOTION ||--o{ ORDERS : "applied to"
  INSURANCE_PACKAGE ||--o{ ORDERS : "chosen in"
```

| Bảng | Trường chính |
|---|---|
| `user` | id, email, password_hash, full_name, phone, role (GUEST không lưu / CUSTOMER / STAFF / ADMIN) |
| `category` | id, name, parent_id (cây: Loại xe → Hãng → Dòng xe) |
| `brand` | id, name, logo |
| `vehicle` | id, name, vehicle_type (MOTORBIKE / SCOOTER), brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, description, status (DRAFT / ACTIVE / HIDDEN), + cột riêng theo loại (số cấp số, dung tích cốp, smart key...) |
| `vehicle_variant` | id, vehicle_id, color_name, color_hex, price_adjustment, stock_qty, sku |
| `accessory` | id, name, price |
| `insurance_package` | id, name, price |
| `promotion` | id, code, type (PERCENT / FIXED), value, valid_from, valid_to, active |
| `orders` | id, user_id, status, deposit_amount, total_price, promotion_id, insurance_id, province (tính phí đăng ký), payment_method, created_at |
| `order_item` | id, order_id, variant_id, quantity, unit_price |
| `order_accessory` | id, order_id, accessory_id |
| `order_status_history` | id, order_id, from_status, to_status, changed_by, changed_at |
| `payment` | id, order_id, gateway, amount, status, transaction_ref |
| `test_drive` | id, user_id, vehicle_id, scheduled_at, status |
| `notification` | id, user_id, channel, title, content, sent_at |
| `admin_action_log` | id, admin_id, command_type, payload_before, payload_after, executed_at, undone |

Seed data (`data.sql`): 4 hãng, khoảng 12–15 mẫu xe (số và ga), mỗi xe 2–4 màu, vài phụ kiện, gói bảo hiểm, mã khuyến mãi, 1 admin, 1 staff, 2 customer. Giá và ảnh chỉ là giá trị giả lập để demo, dùng ảnh placeholder.

---

## 5. ÁNH XẠ DESIGN PATTERN (phần cốt lõi)

### 5.1 Bảng tổng hợp: 16 pattern được dùng

| # | Pattern | Nhóm | Gắn với chức năng | Vị trí trong MVC | Lý do chọn |
|---|---|---|---|---|---|
| 1 | Singleton | Creational | Cấu hình cửa hàng (`ShopConfig`: VAT, tỷ lệ phí đăng ký theo tỉnh, % đặt cọc, lãi suất mặc định) | Model | Chỉ cần một bộ cấu hình dùng chung, đảm bảo mọi nơi tính giá cùng một thông số |
| 2 | Factory Method | Creational | Tạo đối tượng xe theo loại (xe số / xe ga) khi admin thêm xe | Model (Controller gọi qua Service) | Hai loại xe có thuộc tính khác nhau; tách logic khởi tạo khỏi code gọi, thêm loại mới không sửa code cũ |
| 3 | Builder | Creational | Dựng đơn hàng (`OrderBuilder`) gồm xe, màu, phụ kiện, bảo hiểm, khuyến mãi, giao hàng, thanh toán | Model | Đơn có nhiều phần tùy chọn, constructor dài dễ sai, Builder cho code dễ đọc và validate trước khi `build()` |
| 4 | Prototype | Creational | Nhân bản xe/phiên bản trong admin ("Tạo bản sao") | Model | Nhiều mẫu xe cùng thông số chỉ khác tên/màu, sao chép nhanh thay vì nhập lại |
| 5 | Adapter | Structural | Cổng thanh toán VNPay / MoMo / chuyển khoản | Model (Service) | Mỗi cổng có API khác nhau, Adapter đưa về một interface `PaymentGateway` chung |
| 6 | Bridge | Structural | Thông báo: loại thông báo × kênh gửi (Email, SMS, In-app) | Model (Service) | Hai chiều thay đổi độc lập, tránh bùng nổ lớp (3 loại × 3 kênh = 9 lớp nếu kế thừa) |
| 7 | Composite | Structural | Cây danh mục (Loại xe → Hãng → Dòng xe), đếm số xe đệ quy và dựng menu | Model + View | Xử lý nút lá và nút nhánh đồng nhất |
| 8 | Decorator | Structural | Tính **giá lăn bánh** bằng cách chồng phụ kiện, bảo hiểm, phí đăng ký, khuyến mãi | Model | Các khoản cộng/trừ kết hợp linh hoạt theo lựa chọn khách, vẫn xuất được từng dòng chi tiết |
| 9 | Facade | Structural | `CheckoutFacade`: đặt hàng trọn gói | Model (Service) | Che giấu 6–7 bước phức tạp, Controller chỉ gọi một hàm |
| 10 | Proxy | Structural | `CachedVehicleCatalogProxy`: cache danh sách/chi tiết xe | Model (Service) | Trang catalog được xem nhiều, cache giảm truy vấn DB, không sửa service gốc |
| 11 | Chain of Responsibility | Behavioral | Chuỗi kiểm tra đơn hàng: thông tin khách → tồn kho → khuyến mãi → số tiền cọc → phương thức thanh toán | Model | Các bước kiểm tra tách rời, thêm/bớt/đổi thứ tự dễ dàng |
| 12 | Command | Behavioral | Thao tác admin có thể hoàn tác: đổi giá, chỉnh kho, ẩn/hiện xe, kèm nhật ký | Model + Controller admin | Đóng gói thao tác thành đối tượng để lưu lịch sử và `undo()` |
| 13 | Observer | Behavioral | Sự kiện: đơn đổi trạng thái → thông báo khách, cập nhật kho, ghi log; tồn kho thấp → cảnh báo admin | Model | Tách các hành động phụ khỏi luồng chính, thêm listener mới không sửa code cũ |
| 14 | State | Behavioral | Vòng đời đơn hàng: Chờ xác nhận → Đã xác nhận → Đã đặt cọc → Sẵn sàng giao → Đã giao / Đã hủy | Model | Mỗi trạng thái có hành vi và quy tắc chuyển riêng, tránh chuỗi `if/else` dài |
| 15 | Strategy | Behavioral | Tính trả góp: lãi phẳng / dư nợ giảm dần / ưu đãi 0% | Model | Cùng một bài toán, nhiều thuật toán, người dùng chọn lúc chạy |
| 16 | Template Method | Behavioral | Xuất báo cáo (doanh thu, tồn kho, xe bán chạy) | Model + Controller admin | Cùng khung xử lý (lấy dữ liệu → tổng hợp → định dạng), khác ở từng bước |

### 5.2 Pattern KHÔNG dùng (và lý do)
Nêu rõ để khi vấn đáp giải thích được vì sao không dùng.

| Pattern | Lý do không dùng |
|---|---|
| Abstract Factory | Không có "họ sản phẩm" cần tạo đồng bộ; dùng sẽ gượng ép |
| Flyweight | Dữ liệu nhỏ (vài chục xe), không có hàng nghìn đối tượng giống nhau cần chia sẻ |
| Iterator | Java đã có `Iterator`/`Iterable` và `Page` của Spring Data, tự viết không thêm giá trị |
| Mediator | Ứng dụng web, không có nhiều thành phần UI giao tiếp chéo nhau |
| Memento | Nhu cầu hoàn tác đã được Command đảm nhận, dùng cả hai bị trùng chức năng |

Ghi chú: danh sách 21 mẫu của bạn không có Interpreter và Visitor (bộ GoF gốc có 23 mẫu), hai mẫu này cũng không cần cho đề tài.

---

## 6. Thiết kế chi tiết từng pattern

### 6.1 Singleton — `ShopConfig`
- **Lớp**: `pattern.creational.singleton.ShopConfig`
- **Thiết kế**: dùng enum singleton hoặc holder thread-safe, nạp giá trị từ `application.properties`. Thuộc tính: `vatRate`, `depositPercent`, `registrationFeeByProvince`, `defaultInterestRate`.
- **Dùng ở**: `RegistrationFeeDecorator`, `DepositAmountValidator`, `InstallmentStrategy`.
- **Test**: hai lần `getInstance()` trả cùng một đối tượng, gọi đa luồng vẫn một instance.
- **Lưu ý khi vấn đáp**: Spring bean mặc định cũng là singleton, nhưng ở đây tự cài đặt để thể hiện pattern.

### 6.2 Factory Method — tạo xe
- **Lớp**: `VehicleCreator` (abstract, `createVehicle(VehicleForm)`), `MotorbikeCreator`, `ScooterCreator`; sản phẩm: `Motorbike`, `Scooter` kế thừa `Vehicle`.
- **Khác biệt**: `Motorbike` có số cấp số, kiểu ly hợp; `Scooter` có dung tích cốp, smart key.
- **Luồng**: form admin gửi `vehicle_type` → `VehicleService` chọn creator tương ứng → trả `Vehicle` đã khởi tạo đúng loại.
- **Test**: truyền `MOTORBIKE` trả `Motorbike`, `SCOOTER` trả `Scooter`, loại lạ ném exception.

### 6.3 Builder — dựng đơn hàng
- **Lớp**: `OrderBuilder` với `forCustomer()`, `addVehicle(variant, qty)`, `withAccessories()`, `withInsurance()`, `withPromotion()`, `withProvince()`, `withPaymentMethod()`, `build()`.
- **Quy tắc**: `build()` kiểm tra bắt buộc (có khách, có ít nhất một xe, có phương thức thanh toán), thiếu thì ném exception rõ ràng.
- **Dùng ở**: `CheckoutFacade`.
- **Test**: thiếu trường bắt buộc thì lỗi; đủ thì đối tượng `Order` đúng dữ liệu.

### 6.4 Prototype — nhân bản xe
- **Lớp**: `Vehicle` có phương thức `copy()` (sao chép sâu, gồm danh sách `VehicleVariant`); bản sao có tên thêm "(bản sao)", trạng thái `DRAFT`, id rỗng.
- **Luồng**: admin bấm "Tạo bản sao" → `VehicleService.cloneVehicle(id)` → trang sửa bản sao.
- **Test**: sửa bản sao không ảnh hưởng bản gốc (kiểm tra sao chép sâu).

### 6.5 Adapter — cổng thanh toán
- **Interface đích**: `PaymentGateway { PaymentResult pay(PaymentRequest); PaymentResult refund(String ref); }`
- **Adaptee (giả lập, mỗi cái có API riêng)**: `VnPayMockClient`, `MomoMockClient`, `BankTransferMockClient`.
- **Adapter**: `VnPayAdapter`, `MomoAdapter`, `BankTransferAdapter` chuyển đổi tham số và kết quả về chuẩn chung.
- **Chọn adapter**: `PaymentGatewayRegistry` (map theo `payment_method`).
- **Test**: mỗi adapter map đúng tham số và trả `PaymentResult` chuẩn; method lạ thì lỗi.

### 6.6 Bridge — thông báo
- **Abstraction**: `Notification` (abstract, giữ `MessageChannel`), gồm `OrderStatusNotification`, `TestDriveReminderNotification`, `LowStockAlertNotification`.
- **Implementor**: `MessageChannel { send(recipient, title, content) }` gồm `EmailChannel`, `SmsChannel`, `InAppChannel` (giả lập: ghi log và lưu bảng `notification`).
- **Test**: ghép 3 loại thông báo với 3 kênh, kiểm tra nội dung và kênh nhận đúng.

### 6.7 Composite — cây danh mục
- **Lớp**: `CategoryComponent` (interface: `getName()`, `getProductCount()`, `render()`), `CategoryGroup` (nút nhánh, chứa danh sách con), `CategoryLeaf` (nút lá, dòng xe).
- **Cây mẫu**: Tất cả xe → Xe số / Xe ga → Hãng → Dòng xe.
- **Dùng ở**: menu bên trái trang catalog, đếm số xe mỗi nhánh đệ quy.
- **Test**: tổng số xe của nhánh cha bằng tổng nhánh con.

### 6.8 Decorator — giá lăn bánh
- **Interface**: `PriceComponent { BigDecimal getPrice(); List<PriceLine> getBreakdown(); }`
- **Thành phần gốc**: `BaseVehiclePrice` (giá xe + chênh lệch màu).
- **Decorator**: `AccessoryDecorator`, `InsuranceDecorator`, `RegistrationFeeDecorator` (lấy tỷ lệ từ `ShopConfig`), `PromotionDecorator` (khoản trừ).
- **Ví dụ lắp ghép**:
  ```java
  PriceComponent price = new BaseVehiclePrice(variant);
  price = new RegistrationFeeDecorator(price, province);
  price = new AccessoryDecorator(price, accessories);
  price = new InsuranceDecorator(price, insurance);
  price = new PromotionDecorator(price, promotion);
  ```
- **Dùng ở**: trang "Tính giá lăn bánh", bước checkout, hóa đơn.
- **Test**: từng decorator cộng/trừ đúng; thứ tự lắp khác nhau vẫn ra tổng đúng; `getBreakdown()` đủ dòng.

### 6.9 Facade — `CheckoutFacade`
- **Hàm chính**: `placeOrder(CheckoutRequest)`.
- **Trình tự**:
  1. Chạy chuỗi kiểm tra (Chain of Responsibility).
  2. Dựng đơn bằng `OrderBuilder`.
  3. Tính tổng bằng Decorator.
  4. Gọi cổng thanh toán qua Adapter.
  5. Khởi tạo trạng thái đơn (State).
  6. Lưu đơn và giữ chỗ tồn kho.
  7. Phát sự kiện `OrderCreatedEvent` (Observer).
- **Quy tắc**: `CheckoutController` chỉ gọi `checkoutFacade.placeOrder(...)`.
- **Test**: luồng thành công; lỗi ở bước nào thì rollback (`@Transactional`) và không gửi sự kiện.

### 6.10 Proxy — cache catalog
- **Interface**: `VehicleCatalogService`.
- **Thật**: `VehicleCatalogServiceImpl` (truy vấn DB).
- **Proxy**: `CachedVehicleCatalogProxy` (cùng interface, giữ cache trong bộ nhớ; hủy cache khi admin sửa/xóa/thêm xe).
- **Test**: gọi 2 lần cùng tham số thì lần 2 không chạm repository (Mockito `times(1)`); sau khi cập nhật xe, cache bị làm mới.

### 6.11 Chain of Responsibility — kiểm tra đơn hàng
- **Lớp**: `OrderValidationHandler` (abstract, `setNext`, `handle(OrderContext)`).
- **Mắt xích**: `CustomerInfoValidator` → `StockValidator` → `PromotionValidator` → `DepositAmountValidator` → `PaymentMethodValidator`.
- **Kết quả**: gặp lỗi đầu tiên thì dừng và trả thông báo rõ ràng để View hiển thị.
- **Test**: từng mắt xích bắt đúng lỗi của nó; đơn hợp lệ đi hết chuỗi.

### 6.12 Command — thao tác admin có hoàn tác
- **Interface**: `AdminCommand { void execute(); void undo(); String describe(); }`
- **Lệnh**: `UpdatePriceCommand`, `AdjustStockCommand`, `ChangeVehicleStatusCommand`.
- **Invoker**: `AdminCommandInvoker` thực thi, lưu `payload_before/after` vào `admin_action_log`.
- **UI**: màn hình "Nhật ký thao tác" có nút "Hoàn tác" cho lệnh gần nhất.
- **Test**: `execute()` rồi `undo()` đưa dữ liệu về như ban đầu.

### 6.13 Observer — sự kiện nghiệp vụ
- **Sự kiện**: `OrderCreatedEvent`, `OrderStatusChangedEvent`, `LowStockEvent` (dùng `ApplicationEventPublisher` của Spring hoặc tự cài `Subject/Observer`).
- **Listener**:
  - `NotificationListener` → gửi thông báo qua Bridge.
  - `InventoryListener` → giữ/trả tồn kho khi đổi trạng thái.
  - `AuditListener` → ghi `order_status_history`.
  - `LowStockListener` → cảnh báo admin khi tồn kho dưới ngưỡng.
- **Test**: phát sự kiện thì mỗi listener được gọi một lần; thêm listener mới không sửa code phát.

### 6.14 State — vòng đời đơn hàng

```mermaid
stateDiagram-v2
  [*] --> PENDING
  PENDING --> CONFIRMED: Nhan vien xac nhan
  CONFIRMED --> DEPOSITED: Khach dat coc
  DEPOSITED --> READY: Thanh toan du, chuan bi giao
  READY --> DELIVERED: Giao xe
  PENDING --> CANCELLED: Huy
  CONFIRMED --> CANCELLED: Huy
  DEPOSITED --> CANCELLED: Huy va hoan coc
  DELIVERED --> [*]
  CANCELLED --> [*]
```

- **Lớp**: `OrderState` (interface: `confirm`, `deposit`, `markReady`, `deliver`, `cancel`), gồm `PendingState`, `ConfirmedState`, `DepositedState`, `ReadyState`, `DeliveredState`, `CancelledState`.
- **Quy tắc**: chuyển trạng thái không hợp lệ ném `IllegalStateTransitionException`. Cột `status` trong DB là enum, một factory nhỏ ánh xạ enum → đối tượng State.
- **Phân quyền**: chỉ Staff/Admin được `confirm`, `markReady`, `deliver`; khách chỉ được `cancel` khi còn `PENDING`.
- **Test**: duyệt toàn bộ bảng chuyển hợp lệ và bất hợp lệ.

### 6.15 Strategy — trả góp
- **Interface**: `InstallmentStrategy { InstallmentPlan calculate(BigDecimal principal, int months, double annualRate); }`
- **Thuật toán**:
  - `FlatRateInstallment` (lãi phẳng): trả mỗi tháng = (P + P × r × n/12) / n.
  - `ReducingBalanceInstallment` (dư nợ giảm dần, niên kim): PMT = P × i / (1 − (1 + i)^−n), với i = r/12.
  - `ZeroInterestPromoInstallment`: chia đều P cho n tháng, không lãi (khi có chương trình).
- **UI**: khách chọn kỳ hạn, % trả trước, kiểu tính → hiển thị bảng chi tiết từng kỳ.
- **Test**: kiểm tra số liệu với ví dụ tính tay; tổng gốc các kỳ bằng P.

### 6.16 Template Method — báo cáo
- **Lớp**: `AbstractReportGenerator` với `final generate()` gọi lần lượt `fetchData()` → `aggregate()` → `format()`, có hook `addHeader()`.
- **Lớp con**: `RevenueReportGenerator`, `InventoryReportGenerator`, `TopSellingReportGenerator`.
- **Đầu ra**: trang HTML và tải CSV.
- **Test**: kiểm tra thứ tự gọi các bước; mỗi lớp con tạo đúng nội dung.

### 6.17 Sơ đồ phối hợp các pattern khi đặt hàng

```mermaid
sequenceDiagram
  participant C as CheckoutController
  participant F as CheckoutFacade
  participant V as ValidationChain
  participant B as OrderBuilder
  participant D as Decorator (gia)
  participant P as PaymentAdapter
  participant S as OrderState
  participant E as EventPublisher
  C->>F: placeOrder(request)
  F->>V: validate(context)
  V-->>F: OK hoac loi
  F->>B: build()
  F->>D: tinh tong
  F->>P: pay()
  F->>S: khoi tao PENDING
  F->>E: OrderCreatedEvent
  E-->>E: Notification (Bridge) + Inventory + Audit
  F-->>C: ket qua don hang
```

---

## 7. Danh sách trang và route

### 7.1 Khách hàng
| Route | Trang | Ghi chú |
|---|---|---|
| `GET /` | Trang chủ | Xe nổi bật, khuyến mãi |
| `GET /vehicles` | Danh sách xe | Lọc, tìm kiếm, phân trang, menu Composite |
| `GET /vehicles/{id}` | Chi tiết xe | Màu, thông số, nút so sánh, tính giá lăn bánh |
| `GET /compare` | So sánh xe | Tối đa 3 xe |
| `GET/POST /quote` | Tính giá lăn bánh + trả góp | Decorator + Strategy |
| `GET /cart` | Giỏ hàng | Lưu trong session |
| `GET/POST /checkout` | Thanh toán | `CheckoutFacade` |
| `GET /orders`, `/orders/{id}` | Lịch sử và chi tiết đơn | Hiển thị tiến trình theo State |
| `POST /orders/{id}/cancel` | Hủy đơn | Chỉ khi `PENDING` |
| `GET/POST /test-drive` | Đặt lịch lái thử | |
| `GET/POST /login`, `/register` | Tài khoản | |

### 7.2 Quản trị và nhân viên (`/admin/**`)
| Route | Trang | Vai trò |
|---|---|---|
| `/admin` | Dashboard | Staff, Admin |
| `/admin/vehicles` (+ `/new`, `/{id}/edit`, `/{id}/clone`) | CRUD xe, nhân bản | Admin |
| `/admin/categories` | Quản lý danh mục | Admin |
| `/admin/stock` | Tồn kho | Admin |
| `/admin/orders` (+ `/{id}/confirm`, `/deposit`, `/ready`, `/deliver`, `/cancel`) | Xử lý đơn | Staff, Admin |
| `/admin/test-drives` | Lịch lái thử | Staff, Admin |
| `/admin/promotions` | Khuyến mãi | Admin |
| `/admin/reports/{revenue\|inventory\|top-selling}` | Báo cáo | Admin |
| `/admin/action-log` (+ `/undo`) | Nhật ký và hoàn tác | Admin |
| `/admin/users` | Người dùng | Admin |

---

## 8. Yêu cầu phi chức năng
- **Bảo mật**: mã hóa mật khẩu BCrypt, CSRF bật, phân quyền theo URL và theo method, validate đầu vào bằng Bean Validation.
- **Xử lý lỗi**: `@ControllerAdvice` thống nhất, trang lỗi thân thiện.
- **Giao diện**: responsive (Bootstrap 5), tiếng Việt, định dạng tiền VNĐ.
- **Giao dịch dữ liệu**: các thao tác ghi quan trọng dùng `@Transactional`.
- **Chất lượng**: mỗi pattern có ít nhất một unit test; độ phủ test lớp pattern từ 80% trở lên; có vài integration test cho luồng đặt hàng.
- **Chạy local**: mở terminal, chạy `env.bat`, rồi `mvn spring-boot:run` với profile `dev` (H2 lưu file trong `data/`) là chạy được ngay; profile `mysql` chỉ dùng khi cần; `data.sql` tự nạp dữ liệu mẫu.
- **Cô lập môi trường**: toàn bộ công cụ và dữ liệu nằm trên D: theo mục 1.4, không ghi vào ổ C ngoài những file cấu hình nhỏ của IDE/Git/Agent.

---

## 9. Quy trình Git

### 9.1 Nhánh
- `main`: luôn chạy được, chỉ nhận code đã qua test.
- `develop`: nhánh tích hợp.
- `feature/<giai-doan>-<ten>`: ví dụ `feature/p3-composite-category`.

### 9.2 Quy ước commit (Conventional Commits)
```
feat(pattern): add Decorator for rolling price
fix(order): reject illegal state transition
test(strategy): add installment calculation tests
docs: update ERD
chore: configure maven and gitignore
```

### 9.3 Quy tắc
- Mỗi pattern là một nhánh/commit riêng, kèm test, để dễ chỉ ra khi vấn đáp.
- Kết thúc mỗi giai đoạn: merge vào `develop`, chạy toàn bộ test, gắn tag (`v0.1-foundation`, `v0.2-catalog`...), rồi merge `main` ở các mốc ổn định.
- `.gitignore`: `target/`, `.tools/`, `data/`, `.idea/`, `*.iml`, `*.log`, file cấu hình chứa mật khẩu thật. Vẫn commit `env.bat` để dự án chạy lại được, nhưng nhắc trong README rằng biến `ROOT` trong `env.bat` cần đổi nếu máy khác đặt dự án ở thư mục khác.
- Nếu các thành viên khác cùng commit: mỗi người một nhánh `feature/...`, hợp nhất qua Pull Request.
- Chạy `git log --oneline` phải thể hiện được tiến trình làm việc rõ ràng.

---

## 10. Các giai đoạn thực hiện (không gán thời gian)

Mỗi giai đoạn có đầu ra rõ ràng, chỉ sang giai đoạn sau khi giai đoạn trước đạt Definition of Done.

| GĐ | Tên | Nội dung | Pattern | Đầu ra / Định nghĩa hoàn thành |
|---|---|---|---|---|
| 0 | Khởi tạo | Chuẩn bị môi trường trong `D:\2027\KTPM\detai\.tools` (dùng JDK 22 có sẵn, Maven, `env.bat`, mục 1.4), tạo repo Git, khung Spring Boot, `AGENTS.md`, `README`, `.gitignore`, cấu hình profile dev/mysql | — | Lệnh kiểm tra ở mục 1.4 đều trỏ về `.tools` trong thư mục dự án, ứng dụng chạy lên trang trống, commit đầu tiên |
| 1 | Phân tích và thiết kế | Use case, ERD, class diagram theo nhóm pattern, sequence diagram checkout, danh sách trang | — | Thư mục `docs/` đủ tài liệu thiết kế |
| 2 | Nền tảng | Entity, repository, `data.sql`, layout Thymeleaf, đăng ký/đăng nhập, phân quyền | Singleton | Đăng nhập theo 4 vai trò, seed data nạp được |
| 3 | Danh mục xe | Catalog, lọc/tìm kiếm, chi tiết, so sánh, admin CRUD xe | Composite, Factory Method, Prototype, Proxy | Duyệt, lọc, thêm, nhân bản xe; cache hoạt động |
| 4 | Giá và trả góp | Trang tính giá lăn bánh, tính trả góp | Decorator, Strategy | Số liệu khớp test tính tay |
| 5 | Giỏ hàng và đặt hàng | Giỏ hàng, checkout, thanh toán mô phỏng, trạng thái đơn | Builder, Chain of Responsibility, Facade, Adapter, State | Đặt xe thành công từ đầu đến cuối |
| 6 | Sự kiện và thông báo | Phát sự kiện, thông báo khách, cảnh báo tồn kho | Observer, Bridge | Đổi trạng thái đơn tạo thông báo và cập nhật kho |
| 7 | Quản trị và báo cáo | Xử lý đơn, lái thử, khuyến mãi, nhật ký + hoàn tác, báo cáo | Command, Template Method | Admin thao tác được và hoàn tác được |
| 8 | Hoàn thiện | Test tổng, sửa lỗi, UML cuối, báo cáo, slide, README, kịch bản demo | — | Gói nộp bài đầy đủ (mục 12) |

### 10.1 Tệp `AGENTS.md` đặt ở thư mục gốc (Agent đọc trước mỗi nhiệm vụ)

```markdown
# Quy tắc dự án MotoShop
- Môi trường: chỉ tạo và sửa file trong `D:\2027\KTPM\detai`. Không cài phần mềm toàn cục, không sửa biến môi trường hệ thống, không ghi vào ổ C. Dùng JDK 22 có sẵn trên máy (đường dẫn nằm trong `env.bat`, không tải hay cài thêm JDK) và Maven (có sẵn hoặc ở `.tools\maven`), nạp bằng `env.bat`; kho thư viện Maven ở `.tools\m2-repo`. Không tạo `.venv`, không dùng Docker. CSDL mặc định là H2 lưu file trong `data/`, không cài MySQL. Git chỉ dùng `git config --local`.
- Stack: Java mức ngôn ngữ 17 (`maven.compiler.release=17`, chạy trên JDK 22), Spring Boot 3.3+, Spring MVC, Thymeleaf, Spring Data JPA, MySQL (dev: H2), Maven.
- Kiến trúc MVC: Controller chỉ nhận request, gọi Service/Facade, trả View. Không đặt nghiệp vụ trong Controller hoặc template.
- Design pattern đặt trong package `pattern.creational|structural|behavioral`, mỗi pattern có Javadoc ghi: tên pattern, vấn đề giải quyết, vai trò từng lớp.
- Mỗi pattern có unit test (JUnit 5, Mockito).
- Chỉ làm đúng giai đoạn được giao, không tự thêm pattern ngoài kế hoạch.
- Tiền tệ dùng BigDecimal. Giao diện tiếng Việt.
- Commit theo Conventional Commits; một pattern một commit kèm test.
- Sau mỗi giai đoạn: chạy `mvn test`, cập nhật README và docs.
```

### 10.2 Mẫu prompt giao việc cho Agent (từng giai đoạn)

> Dán nội dung mục liên quan trong file này vào prompt để Agent có đủ ngữ cảnh.

**GĐ0**
```
Đọc file kế hoạch ke-hoach-web-ban-xe-may.md. Thực hiện Giai đoạn 0. Chỉ làm việc trong
D:\2027\KTPM\detai, không cài gì lên ổ C và không sửa biến môi trường hệ thống.
Tạo env.bat theo mục 1.4. Dùng JDK 22 có sẵn trên máy, thư mục JDK là <DUONG_DAN_JDK22>
(không tải hay cài thêm JDK); Maven là <DUONG_DAN_MAVEN hoặc ".tools\maven">. Cấu hình pom.xml
với maven.compiler.release=17. Chạy các lệnh kiểm tra ở mục 1.4 và báo kết quả. Sau đó khởi tạo project Spring Boot theo cấu
trúc ở mục 3.1, tạo AGENTS.md (mục 10.1), README, .gitignore, cấu hình profile dev (H2 lưu
file trong data/) và mysql. Chạy thử ứng dụng, sau đó git init và commit đầu tiên.
```

**GĐ2**
```
Thực hiện Giai đoạn 2 theo kế hoạch: tạo entity và repository theo ERD (mục 4), data.sql
theo mô tả seed data, layout Thymeleaf, đăng ký/đăng nhập, phân quyền 4 vai trò, và
cài đặt Singleton ShopConfig (mục 6.1) kèm unit test. Chạy mvn test và commit.
```

**GĐ3**
```
Thực hiện Giai đoạn 3: catalog xe, lọc/tìm kiếm, chi tiết, so sánh, admin CRUD xe.
Cài đặt Composite (6.7), Factory Method (6.2), Prototype (6.4), Proxy (6.10) đúng thiết kế,
mỗi pattern một commit kèm test. Controller chỉ gọi Service.
```

**GĐ4**
```
Thực hiện Giai đoạn 4: trang tính giá lăn bánh dùng Decorator (6.8) và trang tính trả góp
dùng Strategy (6.15). Hiển thị bảng chi tiết từng khoản và từng kỳ. Viết test đối chiếu
số liệu với ví dụ tính tay.
```

**GĐ5**
```
Thực hiện Giai đoạn 5: giỏ hàng, checkout, thanh toán mô phỏng, trạng thái đơn.
Cài đặt Builder (6.3), Chain of Responsibility (6.11), Adapter (6.5), State (6.14) và
CheckoutFacade (6.9) theo đúng trình tự mô tả. CheckoutController chỉ gọi Facade.
```

**GĐ6**
```
Thực hiện Giai đoạn 6: cài đặt Observer (6.13) và Bridge (6.6). Đổi trạng thái đơn phải
tạo thông báo cho khách, cập nhật tồn kho và ghi lịch sử; tồn kho thấp cảnh báo admin.
```

**GĐ7**
```
Thực hiện Giai đoạn 7: trang xử lý đơn cho Staff/Admin, lịch lái thử, khuyến mãi,
nhật ký thao tác có hoàn tác bằng Command (6.12), báo cáo bằng Template Method (6.16).
```

**GĐ8**
```
Chạy toàn bộ test và sửa lỗi. Sinh UML (PlantUML hoặc Mermaid) cho từng nhóm pattern,
sequence diagram checkout, ERD cuối cùng vào thư mục docs/. Cập nhật README với hướng
dẫn chạy và tài khoản mẫu. Soạn bảng "pattern - chức năng - file - lý do" cho báo cáo.
```

---

## 11. Kiểm thử

| Pattern | Kiểm tra chính |
|---|---|
| Singleton | Cùng một instance, an toàn đa luồng |
| Factory Method | Đúng loại xe theo `vehicle_type`, loại lạ báo lỗi |
| Builder | Thiếu trường bắt buộc thì lỗi, đủ thì đúng dữ liệu |
| Prototype | Sao chép sâu, sửa bản sao không ảnh hưởng bản gốc |
| Adapter | Map đúng tham số/kết quả cho từng cổng |
| Bridge | Mọi tổ hợp loại thông báo × kênh hoạt động |
| Composite | Đếm đệ quy đúng |
| Decorator | Tổng và breakdown đúng, độc lập thứ tự lắp |
| Facade | Luồng thành công và rollback khi lỗi |
| Proxy | Lần gọi thứ hai không chạm DB, cache làm mới khi dữ liệu đổi |
| Chain | Từng mắt xích bắt đúng lỗi |
| Command | `execute` rồi `undo` trả về trạng thái cũ |
| Observer | Mỗi listener được gọi đúng một lần |
| State | Bảng chuyển trạng thái hợp lệ/bất hợp lệ |
| Strategy | Khớp công thức, tổng gốc bằng P |
| Template Method | Đúng thứ tự các bước, mỗi lớp con đúng nội dung |

Ngoài ra: vài integration test cho luồng đặt hàng đầy đủ và test phân quyền URL `/admin/**`.

---

## 12. Gói nộp bài và chuẩn bị vấn đáp

### 12.1 Danh sách nộp
- [ ] Source code trên Git, lịch sử commit rõ ràng, có tag theo giai đoạn
- [ ] `README.md`: cách chạy, tài khoản mẫu
- [ ] `data.sql` dữ liệu mẫu
- [ ] Tài liệu: SRS/use case, ERD, class diagram theo nhóm pattern, sequence diagram checkout
- [ ] Báo cáo gồm bảng "Pattern – Chức năng – Vị trí trong MVC – Lý do chọn – Lý do không chọn các pattern còn lại"
- [ ] Slide thuyết trình
- [ ] Kết quả chạy test (`mvn test`)
- [ ] Kịch bản demo

### 12.2 Kịch bản demo gợi ý (theo thứ tự)
1. Khách duyệt catalog (Composite menu, Proxy cache), lọc xe ga theo hãng.
2. Mở chi tiết xe, tính giá lăn bánh (Decorator) và trả góp (Strategy).
3. Thêm vào giỏ, checkout với một cổng thanh toán (Facade, Chain, Builder, Adapter).
4. Staff xác nhận đơn → đặt cọc → giao (State), khách nhận thông báo (Observer + Bridge).
5. Admin nhân bản xe (Prototype), đổi giá rồi hoàn tác (Command), xuất báo cáo (Template Method).

### 12.3 Chuẩn bị vấn đáp
Vì Agent viết phần lớn code, hãy đảm bảo cả nhóm trả lời được bằng lời của mình. Với mỗi pattern, chuẩn bị 3 câu:
1. Pattern này giải quyết vấn đề gì trong dự án? (Cột "Lý do chọn" ở mục 5.1)
2. Lớp nào đóng vai trò gì? (Mục 6)
3. Nếu bỏ pattern, code sẽ tệ đi như thế nào? (ví dụ: bỏ State thì `OrderService` đầy `if/else` theo trạng thái)

Mẹo: nhờ Agent giải thích từng pattern theo file trong repo, rồi tự mở code đọc lại một lượt trước ngày vấn đáp.

---

## 13. Rủi ro và cách xử lý

| Rủi ro | Cách xử lý |
|---|---|
| Agent thêm pattern ngoài kế hoạch hoặc dùng sai chỗ | `AGENTS.md` ràng buộc, kiểm tra Javadoc và test của từng pattern |
| Nghiệp vụ nằm trong Controller | Review theo quy tắc mục 3; yêu cầu Agent chuyển sang Service/Facade |
| Code chạy được nhưng không giải thích được | Làm mục 12.3, đọc lại Javadoc của từng pattern |
| Pattern dùng gượng ép | Giữ danh sách 16 pattern gắn chức năng thật như mục 5; mục 5.2 giải thích các pattern bỏ qua |
| Sai số khi tính tiền | Dùng `BigDecimal`, có test đối chiếu số liệu tính tay |
| Lỗi hồi quy khi thêm giai đoạn mới | Chạy `mvn test` sau mỗi giai đoạn, chỉ merge khi xanh |
| JDK 22 (bản không LTS) gây lỗi tương thích thư viện | Dùng Spring Boot 3.3 trở lên, giữ `release 17`; nếu vẫn lỗi thì nâng Spring Boot, cuối cùng mới dùng JDK 17 bản zip trong `.tools` |
| Agent tự cài phần mềm hoặc ghi dữ liệu lên ổ C | Quy tắc môi trường trong `AGENTS.md`, luôn chạy `env.bat` trước, chạy lệnh kiểm tra ở mục 1.4 sau giai đoạn 0, thỉnh thoảng kiểm tra dung lượng `C:\Users\<tên>\.m2` |

---

*Hết kế hoạch.*
