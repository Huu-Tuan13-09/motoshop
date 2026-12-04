# MotoShop — Hướng Dẫn Chi Tiết 16 GoF Design Patterns & Quy Ước Kỹ Thuật

Tài liệu này mô tả chi tiết cách thiết kế, cài đặt, phối hợp và kiểm thử **16 GoF Design Patterns** trong hệ thống **MotoShop**, cùng các quy ước kỹ thuật dành cho lập trình viên khi bảo trì và mở rộng mã nguồn.

---

## Mục lục

1. [Tổng quan phân bổ 16 Design Patterns](#1-tổng-quan-phân-bổ-16-design-patterns)
2. [Nhóm Creational Patterns (Khởi tạo)](#2-nhóm-creational-patterns-khởi-tạo)
3. [Nhóm Structural Patterns (Cấu trúc)](#3-nhóm-structural-patterns-cấu-trúc)
4. [Nhóm Behavioral Patterns (Hành vi)](#4-nhóm-behavioral-patterns-hành-vi)
5. [Phối hợp liên hoàn Patterns trong nghiệp vụ thực tế](#5-phối-hợp-liên-hoàn-patterns-trong-nghiệp-vụ-thực-tế)
6. [Lý do không áp dụng 7 GoF Patterns còn lại](#6-lý-do-không-áp-dụng-7-gof-patterns-còn-lại)
7. [Quy ước lập trình & Mở rộng hệ thống](#7-quy-ước-lập-trình--mở-rộng-hệ-thống)

---

## 1. Tổng quan phân bổ 16 Design Patterns

Toàn bộ các pattern được tổ chức tách biệt trong package `com.motoshop.pattern` theo 3 nhóm chuẩn GoF:

```text
src/main/java/com/motoshop/pattern/
├── creational/
│   ├── singleton/      # 1. Singleton (ShopConfig)
│   ├── factory/        # 2. Factory Method (VehicleCreator, MotorbikeCreator, ScooterCreator)
│   ├── builder/        # 3. Builder (OrderBuilder)
│   └── prototype/      # 4. Prototype (VehiclePrototype)
├── structural/
│   ├── adapter/        # 5. Adapter (PaymentGateway, VNPay, MoMo, BankTransfer, Cash)
│   ├── bridge/         # 6. Bridge (Notification x MessageChannel)
│   ├── composite/      # 7. Composite (CategoryComponent, CategoryGroup, CategoryLeaf)
│   ├── decorator/      # 8. Decorator (PriceComponent & 4 PriceDecorators)
│   ├── facade/         # 9. Facade (CheckoutFacade)
│   └── proxy/          # 10. Proxy (CachedVehicleCatalogProxy)
└── behavioral/
    ├── chain/          # 11. Chain of Responsibility (OrderValidationHandler - 5 mắt xích)
    ├── command/        # 12. Command (AdminCommand & LIFO Undo)
    ├── observer/       # 13. Observer (Domain Events & 4 Listeners)
    ├── state/          # 14. State (OrderState - 6 trạng thái đơn hàng)
    ├── strategy/       # 15. Strategy (InstallmentStrategy - 3 gói trả góp)
    └── template/       # 16. Template Method (AbstractReportGenerator - 3 báo cáo)
```

---

## 2. Nhóm Creational Patterns (Khởi tạo)

### 2.1. Singleton — Cấu hình cửa hàng dùng chung (`ShopConfig`)
- **Bài toán:** Toàn bộ luồng tính giá lăn bánh, đặt cọc và trả góp cần đọc đồng bộ một nguồn cấu hình duy nhất (VAT, % tiền cọc tối thiểu, lãi suất mặc định, lệ phí trước bạ theo tỉnh/thành).
- **File cài đặt:**
  - `src/main/java/com/motoshop/pattern/creational/singleton/ShopConfig.java`
  - `src/main/java/com/motoshop/config/ShopConfigProperties.java`
- **Cơ chế:** Cung cấp điểm truy cập toàn cục an toàn đa luồng, đồng bộ thông số cấu hình từ `application.properties` (`motoshop.config.*`).
- **Unit Test:** `src/test/java/com/motoshop/pattern/creational/singleton/ShopConfigTest.java`

### 2.2. Factory Method — Khởi tạo thực thể xe máy (`VehicleCreator`)
- **Bài toán:** Xe số (`Motorbike`: số cấp hộp số `gearCount`, loại côn `clutchType`) và xe tay ga (`Scooter`: dung tích cốp `trunkCapacity`, khóa thông minh `smartKey`) có cấu trúc kế thừa và thuộc tính riêng.
- **File cài đặt:**
  - Creator trừu tượng: `pattern/creational/factory/VehicleCreator.java`
  - Concrete Creators: `MotorbikeCreator.java`, `ScooterCreator.java`
  - Registry chọn creator theo `VehicleType`: `VehicleCreatorRegistry.java`
- **Cơ chế:** `AdminVehicleServiceImpl` ủy quyền tạo đối tượng cho `VehicleCreatorRegistry`; khi mở rộng dòng xe mới (như xe điện) chỉ cần thêm Creator mới mà không sửa code gọi.
- **Unit Test:** `src/test/java/com/motoshop/pattern/creational/factory/VehicleFactoryMethodTest.java`

### 2.3. Builder — Lắp ráp đối tượng đơn hàng phức tạp (`OrderBuilder`)
- **Bài toán:** Một `Order` gồm nhiều thông tin tùy chọn: khách hàng, địa chỉ/tỉnh thành, danh sách xe + biến thể màu, danh sách phụ kiện, gói bảo hiểm, mã khuyến mãi, tiền cọc và bảng kê giá.
- **File cài đặt:** `src/main/java/com/motoshop/pattern/creational/builder/OrderBuilder.java`
- **Cơ chế:** Cung cấp Fluent API từng bước (`customer(...)`, `addItem(...)`, `accessories(...)`, `insurance(...)`, `promotion(...)`, `build()`), kiểm tra hợp lệ các trường bắt buộc ngay trong `build()`.
- **Unit Test:** `src/test/java/com/motoshop/pattern/creational/builder/OrderBuilderTest.java`

### 2.4. Prototype — Nhân bản mẫu xe & biến thể màu (`VehiclePrototype`)
- **Bài toán:** Khi Admin tạo mẫu xe đời mới gần giống mẫu cũ, việc nhập lại toàn bộ thông số kỹ thuật và danh sách biến thể màu mất nhiều công sức.
- **File cài đặt:**
  - Interface: `src/main/java/com/motoshop/pattern/creational/prototype/VehiclePrototype.java`
  - Entities triển khai: `model/entity/Vehicle.java`, `Motorbike.java`, `Scooter.java`, `VehicleVariant.java`
- **Cơ chế:** Thực hiện **deep copy** thực thể xe cùng toàn bộ danh sách `VehicleVariant` (`Vehicle.copy()`, `VehicleVariant.copyFor()`), gán SKU mới và đặt trạng thái `DRAFT` để chỉnh sửa độc lập với bản gốc.
- **Unit Test:** `src/test/java/com/motoshop/pattern/creational/prototype/VehiclePrototypeTest.java`

---

## 3. Nhóm Structural Patterns (Cấu trúc)

### 3.1. Adapter — Chuẩn hóa cổng thanh toán (`PaymentGateway`)
- **Bài toán:** Mỗi phương thức thanh toán (VNPay, MoMo, Chuyển khoản ngân hàng VietQR, Tiền mặt tại cửa hàng) có API, chữ ký HMAC và cơ chế IPN/Webhook khác nhau.
- **File cài đặt:**
  - Target interface & Registry: `PaymentGateway.java`, `PaymentGatewayRegistry.java`, `PaymentRequest.java`, `PaymentResult.java`, `WebhookVerificationResult.java`, `HmacUtil.java`
  - Adapters: `VnPayAdapter.java`, `MomoAdapter.java`, `BankTransferAdapter.java`, `CashAtStoreAdapter.java`
- **Cơ chế:** Quy tất cả cổng thanh toán về hợp đồng chung `PaymentGateway` (hỗ trợ tạo giao dịch thanh toán và xác thực chữ ký HMAC-SHA512 / HMAC-SHA256 từ IPN/Webhook).
- **Unit Test:** `src/test/java/com/motoshop/pattern/structural/adapter/PaymentAdapterTest.java`

### 3.2. Bridge — Tách loại thông báo & kênh gửi (`Notification` × `MessageChannel`)
- **Bài toán:** Hệ thống có 3 loại thông báo nghiệp vụ × 3 kênh gửi (`InApp`, `Email`, `SMS`). Nếu dùng kế thừa trực tiếp sẽ tạo ra `3 × 3 = 9` lớp con cứng nhắc.
- **File cài đặt:**
  - Abstraction: `Notification.java`, `OrderStatusNotification.java`, `TestDriveReminderNotification.java`, `LowStockAlertNotification.java`
  - Implementor: `MessageChannel.java`, `AbstractPersistentMessageChannel.java`, `InAppChannel.java`, `EmailChannel.java`, `SmsChannel.java`
- **Cơ chế:** Hai chiều thay đổi độc lập; thêm kênh mới (như Push/Zalo) không cần sửa bất kỳ lớp `Notification` nào.
- **Unit Test:** `src/test/java/com/motoshop/pattern/structural/bridge/NotificationBridgeTest.java`

### 3.3. Composite — Cây danh mục xe đa cấp (`CategoryComponent`)
- **Bài toán:** Danh mục phân cấp tự nhiên dạng cây (`Tất cả xe` → `Loại xe` → `Hãng` → `Dòng xe`) và cần đếm tổng số xe hoạt động theo từng nhánh đệ quy.
- **File cài đặt:** `CategoryComponent.java`, `CategoryGroup.java`, `CategoryLeaf.java`
- **Cơ chế:** Nhánh (`CategoryGroup`) và lá (`CategoryLeaf`) triển khai chung `CategoryComponent`, hỗ trợ tuần tự hóa JSON sạch cho React SPA và Redis Cache.
- **Unit Test:** `src/test/java/com/motoshop/pattern/structural/composite/CategoryCompositeTest.java`

### 3.4. Decorator — Tính giá lăn bánh linh hoạt kèm bảng kê (`PriceComponent`)
- **Bài toán:** Giá lăn bánh thay đổi động theo các lựa chọn cộng/trừ: giá xe + chênh lệch màu sắc + lệ phí trước bạ theo tỉnh + phụ kiện + bảo hiểm - mã giảm giá, đồng thời phải trả về bảng kê chi tiết từng dòng (`PriceLine`).
- **File cài đặt:**
  - Component & Base: `PriceComponent.java`, `BaseVehiclePrice.java`, `PriceLine.java`
  - Decorators: `PriceDecorator.java`, `RegistrationFeeDecorator.java`, `AccessoryDecorator.java`, `InsuranceDecorator.java`, `PromotionDecorator.java`
- **Cơ chế:** Bọc lồng các `PriceDecorator` tại runtime theo cấu hình người dùng ở cả API `/quote` và `/checkout`.
- **Unit Test:** `src/test/java/com/motoshop/pattern/structural/decorator/RollingPriceDecoratorTest.java`

### 3.5. Facade — Điều phối trọn gói đặt hàng (`CheckoutFacade`)
- **Bài toán:** Quy trình đặt hàng yêu cầu phối hợp hàng loạt thành phần: kiểm tra idempotency, validate 5 bước, tính giá, build đơn, trừ tồn kho nguyên tử, gọi cổng thanh toán, gán state, lưu DB, xóa cache và bắn sự kiện.
- **File cài đặt:** `src/main/java/com/motoshop/pattern/structural/facade/CheckoutFacade.java`
- **Cơ chế:** Cung cấp một điểm vào duy nhất `placeOrder(...)` chạy trong ranh giới `@Transactional`, giúp `CheckoutApiController` gọn nhẹ và không phụ thuộc chéo vào nội bộ các pattern.
- **Unit Test:** `src/test/java/com/motoshop/pattern/structural/facade/CheckoutFacadeTest.java`

### 3.6. Proxy — Bộ nhớ đệm danh mục & tự động vô hiệu hóa cache (`CachedVehicleCatalogProxy`)
- **Bài toán:** Trang chủ và danh mục xe có tần suất đọc rất lớn nhưng ít thay đổi, cần giảm tải truy vấn DB mà không trộn lẫn code caching vào logic nghiệp vụ gốc.
- **File cài đặt:** `src/main/java/com/motoshop/pattern/structural/proxy/CachedVehicleCatalogProxy.java`
- **Cơ chế:** Bọc `VehicleCatalogServiceImpl` (cùng implement `VehicleCatalogService`), đọc/ghi qua `CacheManager` (Caffeine ở `dev`, Redis TTL ở `prod`) và tự gọi `evictAll()` khi Admin sửa giá, sửa kho hoặc xóa/nhân bản xe.
- **Unit Test:** `src/test/java/com/motoshop/pattern/structural/proxy/CachedVehicleCatalogProxyTest.java`

---

## 4. Nhóm Behavioral Patterns (Hành vi)

### 4.1. Chain of Responsibility — Chuỗi kiểm tra hợp lệ đơn hàng (5 mắt xích)
- **Bài toán:** Cần kiểm tra tuần tự nhiều điều kiện độc lập trước khi cho phép đặt hàng và dừng ngay ở lỗi đầu tiên với thông báo rõ ràng.
- **File cài đặt:** `OrderValidationHandler.java`, `OrderValidationChainFactory.java`, `OrderValidationContext.java` và 5 validators:
  1. `CustomerInfoValidator.java` — thông tin khách hàng hợp lệ
  2. `StockValidator.java` — kiểm tra tồn kho biến thể & trạng thái xe
  3. `PromotionValidator.java` — hiệu lực thời gian & lượt sử dụng mã giảm giá
  4. `DepositAmountValidator.java` — tỷ lệ đặt cọc tối thiểu từ `ShopConfig`
  5. `PaymentMethodValidator.java` — phương thức thanh toán được hỗ trợ
- **Unit Test:** `src/test/java/com/motoshop/pattern/behavioral/chain/OrderValidationChainTest.java`

### 4.2. Command — Đóng gói thao tác Admin, Audit Log & Hoàn tác LIFO (`AdminCommand`)
- **Bài toán:** Các thao tác nhạy cảm của Admin/Staff (điều chỉnh giá bán, cập nhật tồn kho, thay đổi trạng thái xe) cần được ghi nhận lịch sử JSON trước/sau và có thể hoàn tác an toàn khi thao tác nhầm.
- **File cài đặt:** `AdminCommand.java`, `AbstractAdminCommand.java`, `AdminCommandInvoker.java`, `CommandPayload.java`, `UpdatePriceCommand.java`, `AdjustStockCommand.java`, `ChangeVehicleStatusCommand.java`
- **Cơ chế:** Mỗi lệnh lưu `payload_before` / `payload_after` vào bảng `admin_action_log`, hỗ trợ hoàn tác theo log gần nhất (LIFO) hoặc theo ID log qua `/api/v1/admin/action-logs/{id}/undo`.
- **Unit Test:** `src/test/java/com/motoshop/pattern/behavioral/command/AdminCommandTest.java`

### 4.3. Observer — Xử lý sự kiện bất đồng bộ/tách rời (`ApplicationEvent`)
- **Bài toán:** Khi tạo đơn hoặc đổi trạng thái đơn hàng, hệ thống phải đồng thời tạo thông báo cho khách, hoàn kho khi hủy đơn, ghi lịch sử trạng thái và cảnh báo Admin nếu tồn kho xuống ngưỡng thấp.
- **File cài đặt:**
  - Events: `OrderCreatedEvent.java`, `OrderStatusChangedEvent.java`, `LowStockEvent.java`
  - Listeners: `NotificationListener.java`, `InventoryListener.java`, `AuditListener.java`, `LowStockListener.java`
- **Cơ chế:** Giao tiếp lỏng lẻo qua cơ chế Spring Event (`@EventListener`); bổ sung listener mới không phải sửa `CheckoutFacade` hay `OrderServiceImpl`.
- **Unit Test:** `src/test/java/com/motoshop/pattern/behavioral/observer/OrderObserverTest.java`

### 4.4. State — Máy trạng thái vòng đời đơn hàng (`OrderState`)
- **Bài toán:** Đơn hàng đi qua 6 trạng thái (`PENDING` → `CONFIRMED` → `DEPOSITED` → `READY` → `DELIVERED`, hoặc `CANCELLED` từ các trạng thái chưa giao). Nếu dùng `if/else` tập trung sẽ khó bảo trì khi thêm quy tắc chuyển trạng thái.
- **File cài đặt:** `OrderState.java`, `AbstractOrderState.java`, `OrderStateFactory.java`, `PendingState.java`, `ConfirmedState.java`, `DepositedState.java`, `ReadyState.java`, `DeliveredState.java`, `CancelledState.java`
- **Cơ chế:** Mỗi lớp trạng thái quy định rõ các bước chuyển hợp lệ và ném `IllegalStateTransitionException` (HTTP `409 Conflict`) khi thao tác sai quy trình.
- **Unit Test:** `src/test/java/com/motoshop/pattern/behavioral/state/OrderStateTest.java`

### 4.5. Strategy — Tính lịch trả góp theo phương án (`InstallmentStrategy`)
- **Bài toán:** Khách hàng cần so sánh lịch trả góp từng kỳ theo nhiều chính sách lãi suất khác nhau.
- **File cài đặt:** `InstallmentStrategy.java`, `AbstractInstallmentStrategy.java`, `InstallmentStrategyRegistry.java`, `InstallmentStrategyType.java`, `InstallmentPlan.java`, `InstallmentPeriod.java`:
  1. `FlatRateInstallment.java` — Lãi phẳng trên dư nợ gốc ban đầu
  2. `ReducingBalanceInstallment.java` — Lãi tính trên dư nợ giảm dần
  3. `ZeroInterestPromoInstallment.java` — Gói ưu đãi lãi suất 0%
- **Cơ chế:** Dùng `BigDecimal` với `RoundingMode.HALF_UP`, tự động bù sai số làm tròn vào kỳ cuối để tổng tiền gốc hoàn trả khớp tuyệt đối 100%.
- **Unit Test:** `src/test/java/com/motoshop/pattern/behavioral/strategy/InstallmentStrategyTest.java`

### 4.6. Template Method — Quy trình xuất báo cáo chuẩn hóa (`AbstractReportGenerator`)
- **Bài toán:** Các báo cáo (Doanh thu, Tồn kho, Xe bán chạy) đều có chung quy trình sinh dữ liệu, tính tổng hợp, gắn tiêu đề và xuất ra JSON hoặc CSV, chỉ khác phần truy vấn & gom nhóm số liệu.
- **File cài đặt:** `AbstractReportGenerator.java`, `ReportBody.java`, `ReportResult.java`, `RevenueReportGenerator.java`, `InventoryReportGenerator.java`, `TopSellingReportGenerator.java`
- **Cơ chế:** Phương thức khung `generate()` cố định pipeline `fetchData()` → `aggregate()` → `buildHeader()` → `formatCsv()`, kết hợp `@EntityGraph` để tối ưu truy vấn.
- **Unit Test:** `src/test/java/com/motoshop/pattern/behavioral/template/ReportTemplateMethodTest.java`

---

## 5. Phối hợp liên hoàn Patterns trong nghiệp vụ thực tế

```mermaid
sequenceDiagram
    autonumber
    actor Customer
    participant Ctrl as CheckoutApiController
    participant Facade as CheckoutFacade (Facade)
    participant Chain as OrderValidationChain (Chain)
    participant Deco as PriceDecorator (Decorator + Singleton)
    participant Builder as OrderBuilder (Builder)
    participant Adapter as PaymentGateway (Adapter)
    participant State as OrderState (State)
    participant Proxy as CachedVehicleCatalogProxy (Proxy)
    participant Obs as Listeners (Observer + Bridge)

    Customer->>Ctrl: POST /api/v1/checkout (Idempotency-Key)
    Ctrl->>Facade: placeOrder(request)
    Facade->>Chain: validate(context) [5 mắt xích]
    Facade->>Deco: calculateRollingPrice() [Xe + Phí + Phụ kiện + Bảo hiểm - KM]
    Facade->>Builder: build Order entity
    Facade->>Facade: Atomic stock lock & promotion decrement
    Facade->>Adapter: pay(paymentRequest) [VNPay / MoMo / VietQR / Cash]
    Facade->>State: initializeState(PENDING / CONFIRMED)
    Facade->>Proxy: evictAll()
    Facade->>Obs: publish(OrderCreatedEvent, LowStockEvent)
    Obs-->>Customer: Bridge (InAppChannel / EmailChannel / SmsChannel)
    Facade-->>Ctrl: OrderConfirmationDto
```

---

## 6. Lý do không áp dụng 7 GoF Patterns còn lại

| Pattern | Nhóm | Lý do không áp dụng trong MotoShop |
|---|---|---|
| **Abstract Factory** | Creational | Không tạo các "họ sản phẩm" nhiều thành phần phụ thuộc chủ đề; chỉ cần phân nhánh `Motorbike` / `Scooter` bằng **Factory Method** là đủ gọn và tự nhiên. |
| **Flyweight** | Structural | Quy mô danh mục xe chỉ vài chục mẫu và biến thể, không phát sinh áp lực bộ nhớ từ hàng nghìn đối tượng trùng trạng thái nội tại. |
| **Iterator** | Structural | Java Collections (`List`, `Iterable`) và cơ chế `CursorPageDto` của ứng dụng đã đáp ứng hoàn chỉnh việc duyệt tập dữ liệu. |
| **Mediator** | Behavioral | Ứng dụng chạy theo mô hình HTTP REST + React Context; các component không giao tiếp chéo phức tạp trong một cây UI desktop đồng bộ. |
| **Memento** | Behavioral | Nhu cầu ghi nhận trạng thái trước/sau và hoàn tác cho Admin đã được đáp ứng trọn vẹn bởi **Command** kết hợp `payload_before` / `payload_after` trong `admin_action_log`. |
| **Interpreter** | Behavioral | Hệ thống không cần phân tích cú pháp một ngôn ngữ truy vấn (DSL) tùy biến. |
| **Visitor** | Behavioral | Không có nhu cầu thêm nhiều phép toán đệ quy tách rời trên cấu trúc cây cố định ngoài việc tổng hợp số lượng đã giải quyết bằng **Composite**. |

---

## 7. Quy ước lập trình & Mở rộng hệ thống

1. **Tách biệt tầng REST Controller và Nghiệp vụ:**
   - Controller (`controller/api/**`) chỉ làm nhiệm vụ nhận request, kiểm tra `@Valid`, lấy thông tin user hiện tại và gọi Service / Facade; tuyệt đối không chứa business logic hoặc truy cập trực tiếp `Repository`.
2. **Định dạng tiền tệ & Toán học tài chính:**
   - Mọi giá trị tiền tệ, phần trăm thuế/lệ phí, lãi suất trên Backend phải dùng `BigDecimal` (tránh `double`/`float`), làm tròn thống nhất theo `RoundingMode.HALF_UP`.
3. **Truy vấn dữ liệu & Phân trang:**
   - Các API danh sách có thể tăng trưởng lớn (`vehicles`, `orders`, `test-drives`, `notifications`, `action-logs`, `users`) sử dụng `CursorPageDto<T>` kết hợp `@EntityGraph` ở Repository để tránh N+1 query.
4. **Tính an toàn đồng thời (Concurrency & Idempotency):**
   - Thao tác trừ/hoàn tồn kho và trừ lượt khuyến mãi phải đi qua câu lệnh cập nhật nguyên tử hoặc `@Version` Optimistic Lock.
   - API tạo đơn `/api/v1/checkout` hỗ trợ header `Idempotency-Key` để ngăn tạo trùng đơn hàng khi mạng chập chờn hoặc người dùng bấm đúp.
5. **Xóa mềm (Soft-Delete) & Cache Eviction:**
   - Khi xóa xe ở Admin, sử dụng xóa mềm (`deleted = true`) thay vì xóa vật lý để giữ nguyên toàn vẹn lịch sử đơn hàng; mọi thao tác thay đổi dữ liệu xe/giá/tồn kho phải kích hoạt `CachedVehicleCatalogProxy.evictAll()`.
6. **Bổ sung Pattern hoặc Tính năng mới:**
   - Mỗi pattern mới bổ sung vào `com.motoshop.pattern.{creational|structural|behavioral}` phải kèm Javadoc mô tả vấn đề/vai trò và tối thiểu một unit test trong `src/test/java/com/motoshop/pattern/...`.
   - Sau khi sửa đổi mã nguồn, chạy lại đầy đủ `mvn test` và `cd frontend && npm run build` trước khi commit.
