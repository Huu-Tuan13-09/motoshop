# Sequence Diagram — Luồng Đặt Hàng & Thanh Toán (Checkout)

Biểu đồ tuần tự mô tả luồng `CheckoutController` → `CheckoutFacade.placeOrder(CheckoutRequest)` phối hợp **7 pattern** (**Facade**, **Decorator**, **Chain of Responsibility**, **Builder**, **State**, **Adapter**, **Proxy**, **Observer** + **Bridge**):

```mermaid
sequenceDiagram
    autonumber
    actor Customer as Khách hàng
    participant Ctrl as CheckoutController
    participant Facade as CheckoutFacade
    participant Price as Decorator (PriceComponent)
    participant Chain as Chain (OrderValidationHandler)
    participant Builder as OrderBuilder
    participant State as OrderStateFactory
    participant DB as OrderRepository / VariantRepository
    participant Adapter as PaymentGatewayRegistry / PaymentGateway
    participant Proxy as CachedVehicleCatalogProxy
    participant Events as ApplicationEventPublisher (Observer + Bridge)

    Customer->>Ctrl: POST /checkout (CheckoutForm)
    Ctrl->>Facade: placeOrder(CheckoutRequest)

    Note over Facade,Price: Tính tổng tiền lăn bánh bằng Decorator
    Facade->>Price: BaseVehiclePrice + RegistrationFee + Accessory + Insurance - Promotion
    Price-->>Facade: totalPrice, depositAmount

    Note over Facade,Chain: Kiểm tra 5 mắt xích validation
    Facade->>Chain: createDefaultChain().handle(OrderValidationContext)
    Chain-->>Facade: Hợp lệ (hoặc ném OrderValidationException)

    Note over Facade,Builder: Dựng thực thể Order bằng Builder
    Facade->>Builder: forCustomer().addVehicle()...build()
    Builder-->>Facade: Order

    Note over Facade,State: Khởi tạo trạng thái ban đầu PENDING
    Facade->>State: fromStatus(PENDING)
    State-->>Facade: PendingState

    Facade->>DB: save(order) lấy orderId
    DB-->>Facade: savedOrder

    Note over Facade,Adapter: Thanh toán mô phỏng qua cổng Adapter
    Facade->>Adapter: getGateway(paymentMethod).pay(PaymentRequest)
    Adapter-->>Facade: PaymentResult(success, transactionRef)

    Facade->>DB: Trừ tồn kho variantRepository.save() & lưu payment
    Facade->>Proxy: evictAll()

    Note over Facade,Events: Phát sự kiện bất đồng bộ/decoupled qua Observer
    Facade->>Events: publishEvent(OrderCreatedEvent)
    Events->>Events: NotificationListener -> OrderStatusNotification (Bridge: InApp + Email)
    Events->>Events: InventoryListener -> kiểm tra tồn <= 3 -> LowStockEvent
    Events->>Events: LowStockListener -> LowStockAlertNotification tới ADMIN

    Facade-->>Ctrl: OrderConfirmationDto
    Ctrl-->>Customer: Redirect /orders/{id} (hiển thị chi tiết đơn)
```
