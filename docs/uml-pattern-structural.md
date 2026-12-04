# UML Class Diagram — Nhóm Structural Patterns

Bao gồm 6 pattern cấu trúc đã cài đặt trong package `com.motoshop.pattern.structural`:
1. **Adapter** (`PaymentGateway`, `VnPayAdapter`, `MomoAdapter`, `BankTransferAdapter`, `CashAtStoreAdapter`, `PaymentGatewayRegistry`)
2. **Bridge** (`Notification`, `MessageChannel`)
3. **Composite** (`CategoryComponent`, `CategoryGroup`, `CategoryLeaf`)
4. **Decorator** (`PriceComponent`, `BaseVehiclePrice`, `PriceDecorator` và 4 decorator)
5. **Facade** (`CheckoutFacade`)
6. **Proxy** (`VehicleCatalogService`, `VehicleCatalogServiceImpl`, `CachedVehicleCatalogProxy`)

```mermaid
classDiagram
    direction TB

    class PaymentGateway {
        <<interface>>
        +pay(PaymentRequest request) PaymentResult
        +refund(String transactionRef) PaymentResult
    }
    class VnPayAdapter
    class MomoAdapter
    class BankTransferAdapter
    class CashAtStoreAdapter
    class PaymentGatewayRegistry {
        +getGateway(PaymentMethod method) PaymentGateway
    }
    class VnPayMockClient
    class MomoMockClient
    class BankTransferMockClient
    class CashAtStoreMockClient

    PaymentGateway <|.. VnPayAdapter
    PaymentGateway <|.. MomoAdapter
    PaymentGateway <|.. BankTransferAdapter
    PaymentGateway <|.. CashAtStoreAdapter
    VnPayAdapter --> VnPayMockClient
    MomoAdapter --> MomoMockClient
    BankTransferAdapter --> BankTransferMockClient
    CashAtStoreAdapter --> CashAtStoreMockClient
    PaymentGatewayRegistry o-- PaymentGateway

    class Notification {
        <<abstract>>
        #MessageChannel channel
        +sendTo(User recipient)* void
    }
    class OrderStatusNotification
    class TestDriveReminderNotification
    class LowStockAlertNotification
    class MessageChannel {
        <<interface>>
        +getChannelType() NotificationChannel
        +send(User recipient, String title, String content) void
    }
    class AbstractPersistentMessageChannel {
        <<abstract>>
        +send(User recipient, String title, String content) void
        #logDispatch(User recipient, String title, String content, Logger log)* void
    }
    class EmailChannel
    class SmsChannel
    class InAppChannel

    Notification <|-- OrderStatusNotification
    Notification <|-- TestDriveReminderNotification
    Notification <|-- LowStockAlertNotification
    Notification o-- MessageChannel : bridge
    MessageChannel <|.. AbstractPersistentMessageChannel
    AbstractPersistentMessageChannel <|-- EmailChannel
    AbstractPersistentMessageChannel <|-- SmsChannel
    AbstractPersistentMessageChannel <|-- InAppChannel

    class CategoryComponent {
        <<interface>>
        +getId() Long
        +getName() String
        +getProductCount() int
        +getChildren() List~CategoryComponent~
        +isLeaf() boolean
        +render() String
    }
    class CategoryGroup
    class CategoryLeaf

    CategoryComponent <|.. CategoryGroup
    CategoryComponent <|.. CategoryLeaf
    CategoryGroup o-- CategoryComponent : children

    class PriceComponent {
        <<interface>>
        +getPrice() BigDecimal
        +getVehicleBasePrice() BigDecimal
        +getBreakdown() List~PriceLine~
    }
    class BaseVehiclePrice
    class PriceDecorator {
        <<abstract>>
        #PriceComponent wrapped
    }
    class RegistrationFeeDecorator
    class AccessoryDecorator
    class InsuranceDecorator
    class PromotionDecorator

    PriceComponent <|.. BaseVehiclePrice
    PriceComponent <|.. PriceDecorator
    PriceDecorator o-- PriceComponent : wraps
    PriceDecorator <|-- RegistrationFeeDecorator
    PriceDecorator <|-- AccessoryDecorator
    PriceDecorator <|-- InsuranceDecorator
    PriceDecorator <|-- PromotionDecorator

    class VehicleCatalogService {
        <<interface>>
        +searchVehicles(VehicleFilterDto filter, int page, int size) PageResultDto
        +getVehicleDetail(Long id) VehicleDetailDto
        +getCategoryTree() CategoryComponent
    }
    class VehicleCatalogServiceImpl
    class CachedVehicleCatalogProxy {
        +evictAll() void
    }

    VehicleCatalogService <|.. VehicleCatalogServiceImpl
    VehicleCatalogService <|.. CachedVehicleCatalogProxy
    CachedVehicleCatalogProxy o-- VehicleCatalogServiceImpl : delegates

    class CheckoutFacade {
        +getCheckoutOptions() CheckoutOptionsDto
        +placeOrder(CheckoutRequest request) OrderConfirmationDto
    }

    CheckoutFacade --> PaymentGatewayRegistry
    CheckoutFacade --> PriceComponent
    CheckoutFacade --> CachedVehicleCatalogProxy
```
