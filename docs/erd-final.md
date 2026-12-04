# ERD Cuối Cùng — Cơ sở dữ liệu MotoShop

Sơ đồ thực thể liên kết (16 bảng trong CSDL H2/MySQL, ánh xạ bởi 18 lớp JPA Entity do `vehicle` dùng chiến lược Single Table Inheritance cho `Motorbike` và `Scooter`).

```mermaid
erDiagram
    USERS {
        bigint id PK
        varchar email UK
        varchar password_hash
        varchar full_name
        varchar phone
        varchar role
        boolean enabled
    }

    BRAND {
        bigint id PK
        varchar name UK
        varchar logo
    }

    CATEGORY {
        bigint id PK
        varchar name
        bigint parent_id FK
    }

    VEHICLE {
        bigint id PK
        varchar name
        varchar vehicle_type
        bigint brand_id FK
        bigint category_id FK
        decimal base_price
        int engine_cc
        varchar fuel_consumption
        int weight
        int seat_height
        varchar image_url
        text description
        varchar status
        int gear_count
        varchar clutch_type
        int trunk_capacity
        boolean smart_key
    }

    VEHICLE_VARIANT {
        bigint id PK
        bigint vehicle_id FK
        varchar color_name
        varchar color_hex
        decimal price_adjustment
        int stock_qty
        varchar sku UK
    }

    ACCESSORY {
        bigint id PK
        varchar name
        decimal price
    }

    INSURANCE_PACKAGE {
        bigint id PK
        varchar name
        decimal price
    }

    PROMOTION {
        bigint id PK
        varchar code UK
        varchar type
        decimal promo_value
        date valid_from
        date valid_to
        boolean active
    }

    ORDERS {
        bigint id PK
        bigint user_id FK
        varchar status
        decimal deposit_amount
        decimal total_price
        bigint promotion_id FK
        bigint insurance_id FK
        varchar province
        varchar payment_method
        datetime created_at
    }

    ORDER_ITEM {
        bigint id PK
        bigint order_id FK
        bigint variant_id FK
        int quantity
        decimal unit_price
    }

    ORDER_ACCESSORY {
        bigint id PK
        bigint order_id FK
        bigint accessory_id FK
    }

    ORDER_STATUS_HISTORY {
        bigint id PK
        bigint order_id FK
        varchar from_status
        varchar to_status
        varchar changed_by
        datetime changed_at
    }

    PAYMENT {
        bigint id PK
        bigint order_id FK
        varchar gateway
        decimal amount
        varchar status
        varchar transaction_ref
    }

    TEST_DRIVE {
        bigint id PK
        bigint user_id FK
        bigint vehicle_id FK
        datetime scheduled_at
        varchar status
    }

    NOTIFICATION {
        bigint id PK
        bigint user_id FK
        varchar channel
        varchar title
        text content
        datetime sent_at
    }

    ADMIN_ACTION_LOG {
        bigint id PK
        bigint admin_id FK
        varchar command_type
        text payload_before
        text payload_after
        datetime executed_at
        boolean undone
    }

    BRAND ||--o{ VEHICLE : owns
    CATEGORY ||--o{ CATEGORY : parent_of
    CATEGORY ||--o{ VEHICLE : classifies
    VEHICLE ||--o{ VEHICLE_VARIANT : has_variants
    VEHICLE ||--o{ TEST_DRIVE : booked_for

    USERS ||--o{ ORDERS : places
    USERS ||--o{ TEST_DRIVE : books
    USERS ||--o{ NOTIFICATION : receives
    USERS ||--o{ ADMIN_ACTION_LOG : executes

    PROMOTION ||--o{ ORDERS : applied_to
    INSURANCE_PACKAGE ||--o{ ORDERS : covers
    ORDERS ||--o{ ORDER_ITEM : contains
    VEHICLE_VARIANT ||--o{ ORDER_ITEM : ordered_in
    ORDERS ||--o{ ORDER_ACCESSORY : includes
    ACCESSORY ||--o{ ORDER_ACCESSORY : attached_to
    ORDERS ||--o{ ORDER_STATUS_HISTORY : tracks
    ORDERS ||--o{ PAYMENT : paid_by
```
