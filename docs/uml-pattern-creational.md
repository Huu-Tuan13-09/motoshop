# UML Class Diagram — Nhóm Creational Patterns

Bao gồm 4 pattern tạo sinh đã cài đặt trong package `com.motoshop.pattern.creational`:
1. **Singleton** (`ShopConfig`)
2. **Factory Method** (`VehicleCreator` → `MotorbikeCreator`, `ScooterCreator`, `VehicleCreatorRegistry`)
3. **Builder** (`OrderBuilder`)
4. **Prototype** (`VehiclePrototype` → `Vehicle`, `Motorbike`, `Scooter`, `VehicleVariant`)

```mermaid
classDiagram
    direction TB

    class ShopConfig {
        -BigDecimal vatRate
        -BigDecimal depositPercent
        -BigDecimal defaultInterestRate
        -Map~String, BigDecimal~ registrationFeeByProvince
        -ShopConfig()
        +getInstance()$ ShopConfig
        +getVatRate() BigDecimal
        +getDepositPercent() BigDecimal
        +getDefaultInterestRate() BigDecimal
        +getRegistrationFeeRate(String province) BigDecimal
    }

    class VehicleCreator {
        <<abstract>>
        +createVehicle(VehicleForm form)* Vehicle
        #applyCommonFields(Vehicle target, VehicleForm form) void
    }

    class MotorbikeCreator {
        +createVehicle(VehicleForm form) Vehicle
    }

    class ScooterCreator {
        +createVehicle(VehicleForm form) Vehicle
    }

    class VehicleCreatorRegistry {
        +createVehicle(VehicleForm form) Vehicle
    }

    class VehiclePrototype {
        <<interface>>
        +copy() Vehicle
    }

    class Vehicle {
        <<abstract>>
        -Long id
        -String name
        -BigDecimal basePrice
        -VehicleStatus status
        -List~VehicleVariant~ variants
        +copy()* Vehicle
        #copyCommonFieldsTo(Vehicle target) void
    }

    class Motorbike {
        -Integer gearCount
        -String clutchType
        +copy() Vehicle
    }

    class Scooter {
        -Integer trunkCapacity
        -Boolean smartKey
        +copy() Vehicle
    }

    class VehicleVariant {
        -Long id
        -String colorName
        -BigDecimal priceAdjustment
        -Integer stockQty
        -String sku
        +copyFor(Vehicle targetVehicle) VehicleVariant
    }

    class OrderBuilder {
        -User customer
        -List~OrderItem~ items
        -List~OrderAccessory~ accessories
        -InsurancePackage insurance
        -Promotion promotion
        -String province
        -PaymentMethod paymentMethod
        -BigDecimal depositAmount
        -BigDecimal totalPrice
        +forCustomer(User customer) OrderBuilder
        +addVehicle(VehicleVariant variant, int quantity) OrderBuilder
        +withAccessories(List~Accessory~ accessories) OrderBuilder
        +withInsurance(InsurancePackage insurance) OrderBuilder
        +withPromotion(Promotion promotion) OrderBuilder
        +withProvince(String province) OrderBuilder
        +withPaymentMethod(PaymentMethod paymentMethod) OrderBuilder
        +withDepositAmount(BigDecimal depositAmount) OrderBuilder
        +withTotalPrice(BigDecimal totalPrice) OrderBuilder
        +build() Order
    }

    class Order

    VehicleCreator <|-- MotorbikeCreator
    VehicleCreator <|-- ScooterCreator
    VehicleCreatorRegistry --> VehicleCreator : selects
    VehicleCreator ..> Vehicle : creates
    VehiclePrototype <|.. Vehicle
    Vehicle <|-- Motorbike
    Vehicle <|-- Scooter
    Vehicle *-- VehicleVariant : clones via copyFor
    OrderBuilder ..> Order : builds
```
