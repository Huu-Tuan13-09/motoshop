# UML Class Diagram — Nhóm Behavioral Patterns

Bao gồm 6 pattern hành vi đã cài đặt trong package `com.motoshop.pattern.behavioral`:
1. **Chain of Responsibility** (`OrderValidationHandler` và 5 validator)
2. **Command** (`AdminCommand`, `UpdatePriceCommand`, `AdjustStockCommand`, `ChangeVehicleStatusCommand`, `AdminCommandInvoker`)
3. **Observer** (`OrderCreatedEvent`, `OrderStatusChangedEvent`, `LowStockEvent` và 4 listener)
4. **State** (`OrderState`, 6 concrete state, `OrderStateFactory`)
5. **Strategy** (`InstallmentStrategy`, 3 chiến lược tính trả góp, `InstallmentStrategyRegistry`)
6. **Template Method** (`AbstractReportGenerator`, 3 lớp báo cáo con)

```mermaid
classDiagram
    direction TB

    class OrderValidationHandler {
        <<abstract>>
        -OrderValidationHandler next
        +setNext(OrderValidationHandler next) OrderValidationHandler
        +handle(OrderValidationContext context) void
        #doValidate(OrderValidationContext context)* void
    }
    class CustomerInfoValidator
    class StockValidator
    class PromotionValidator
    class DepositAmountValidator
    class PaymentMethodValidator
    class OrderValidationChainFactory

    OrderValidationHandler <|-- CustomerInfoValidator
    OrderValidationHandler <|-- StockValidator
    OrderValidationHandler <|-- PromotionValidator
    OrderValidationHandler <|-- DepositAmountValidator
    OrderValidationHandler <|-- PaymentMethodValidator
    OrderValidationHandler o-- OrderValidationHandler : next
    OrderValidationChainFactory ..> OrderValidationHandler : builds

    class AdminCommand {
        <<interface>>
        +execute() void
        +undo() void
        +describe() String
        +getCommandType() String
        +getPayloadBefore() String
        +getPayloadAfter() String
    }
    class AbstractAdminCommand {
        <<abstract>>
    }
    class UpdatePriceCommand
    class AdjustStockCommand
    class ChangeVehicleStatusCommand
    class AdminCommandInvoker {
        +execute(AdminCommand command, String adminEmail) AdminActionLog
        +undoLatest() AdminActionLog
        +undoById(Long logId) AdminActionLog
    }

    AdminCommand <|.. AbstractAdminCommand
    AbstractAdminCommand <|-- UpdatePriceCommand
    AbstractAdminCommand <|-- AdjustStockCommand
    AbstractAdminCommand <|-- ChangeVehicleStatusCommand
    AdminCommandInvoker --> AdminCommand : executes & reconstructs

    class OrderState {
        <<interface>>
        +getStatus() OrderStatus
        +confirm() OrderState
        +deposit() OrderState
        +markReady() OrderState
        +deliver() OrderState
        +cancel() OrderState
    }
    class AbstractOrderState {
        <<abstract>>
    }
    class PendingState
    class ConfirmedState
    class DepositedState
    class ReadyState
    class DeliveredState
    class CancelledState
    class OrderStateFactory

    OrderState <|.. AbstractOrderState
    AbstractOrderState <|-- PendingState
    AbstractOrderState <|-- ConfirmedState
    AbstractOrderState <|-- DepositedState
    AbstractOrderState <|-- ReadyState
    AbstractOrderState <|-- DeliveredState
    AbstractOrderState <|-- CancelledState
    OrderStateFactory ..> OrderState : maps

    class InstallmentStrategy {
        <<interface>>
        +calculate(BigDecimal principal, int months, double annualRate) InstallmentPlan
    }
    class AbstractInstallmentStrategy {
        <<abstract>>
    }
    class FlatRateInstallment
    class ReducingBalanceInstallment
    class ZeroInterestPromoInstallment
    class InstallmentStrategyRegistry

    InstallmentStrategy <|.. AbstractInstallmentStrategy
    AbstractInstallmentStrategy <|-- FlatRateInstallment
    AbstractInstallmentStrategy <|-- ReducingBalanceInstallment
    AbstractInstallmentStrategy <|-- ZeroInterestPromoInstallment
    InstallmentStrategyRegistry o-- InstallmentStrategy

    class AbstractReportGenerator {
        <<abstract>>
        +generate() ReportResult
        #fetchData()* List
        #aggregate(List rawData)* ReportBody
        #addHeader() String
        #format(String headerNote, ReportBody body)* ReportResult
    }
    class RevenueReportGenerator
    class InventoryReportGenerator
    class TopSellingReportGenerator

    AbstractReportGenerator <|-- RevenueReportGenerator
    AbstractReportGenerator <|-- InventoryReportGenerator
    AbstractReportGenerator <|-- TopSellingReportGenerator

    class ApplicationEventPublisher
    class NotificationListener
    class InventoryListener
    class AuditListener
    class LowStockListener

    ApplicationEventPublisher ..> NotificationListener : publishes events
    ApplicationEventPublisher ..> InventoryListener : publishes events
    ApplicationEventPublisher ..> AuditListener : publishes events
    InventoryListener ..> LowStockListener : emits LowStockEvent
```
