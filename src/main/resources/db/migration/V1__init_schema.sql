-- =============================================================================
-- V1: Khoi tao schema day du cho MotoShop Production
-- Tuong thich H2 (MODE=MySQL) va MySQL 8/9
-- =============================================================================

CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    email VARCHAR(120) NOT NULL UNIQUE,
    password_hash VARCHAR(100) NOT NULL,
    full_name VARCHAR(120) NOT NULL,
    phone VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE brand (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(80) NOT NULL UNIQUE,
    logo VARCHAR(255)
);

CREATE TABLE category (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    parent_id BIGINT,
    CONSTRAINT fk_category_parent FOREIGN KEY (parent_id) REFERENCES category(id)
);

CREATE TABLE vehicle (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    vehicle_type VARCHAR(20) NOT NULL,
    brand_id BIGINT NOT NULL,
    category_id BIGINT NOT NULL,
    base_price DECIMAL(15, 2) NOT NULL,
    engine_cc INT,
    fuel_consumption VARCHAR(50),
    weight INT,
    seat_height INT,
    image_url VARCHAR(255),
    description TEXT,
    status VARCHAR(20) NOT NULL,
    gear_count INT,
    clutch_type VARCHAR(60),
    trunk_capacity DOUBLE,
    smart_key BOOLEAN,
    deleted BOOLEAN NOT NULL DEFAULT FALSE,
    deleted_at TIMESTAMP NULL,
    CONSTRAINT fk_vehicle_brand FOREIGN KEY (brand_id) REFERENCES brand(id),
    CONSTRAINT fk_vehicle_category FOREIGN KEY (category_id) REFERENCES category(id)
);

CREATE INDEX idx_vehicle_active_cursor ON vehicle (deleted, status, id);

CREATE TABLE vehicle_variant (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    vehicle_id BIGINT NOT NULL,
    color_name VARCHAR(60) NOT NULL,
    color_hex VARCHAR(16),
    price_adjustment DECIMAL(15, 2) NOT NULL DEFAULT 0,
    stock_qty INT NOT NULL DEFAULT 0,
    sku VARCHAR(60) NOT NULL UNIQUE,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT fk_variant_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle(id)
);

CREATE INDEX idx_variant_stock ON vehicle_variant (stock_qty, id);

CREATE TABLE accessory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    price DECIMAL(15, 2) NOT NULL
);

CREATE TABLE insurance_package (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(120) NOT NULL,
    price DECIMAL(15, 2) NOT NULL
);

CREATE TABLE promotion (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(50) NOT NULL UNIQUE,
    type VARCHAR(20) NOT NULL,
    promo_value DECIMAL(15, 2) NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    max_uses INT NULL,
    used_count INT NOT NULL DEFAULT 0
);

CREATE TABLE orders (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    status VARCHAR(20) NOT NULL,
    deposit_amount DECIMAL(15, 2) NOT NULL,
    total_price DECIMAL(15, 2) NOT NULL,
    promotion_id BIGINT,
    insurance_id BIGINT,
    province VARCHAR(60),
    payment_method VARCHAR(30) NOT NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_orders_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_orders_promotion FOREIGN KEY (promotion_id) REFERENCES promotion(id),
    CONSTRAINT fk_orders_insurance FOREIGN KEY (insurance_id) REFERENCES insurance_package(id)
);

CREATE INDEX idx_orders_user_cursor ON orders (user_id, id);
CREATE INDEX idx_orders_status_cursor ON orders (status, id);

CREATE TABLE order_item (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    variant_id BIGINT NOT NULL,
    quantity INT NOT NULL,
    unit_price DECIMAL(15, 2) NOT NULL,
    CONSTRAINT fk_order_item_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_item_variant FOREIGN KEY (variant_id) REFERENCES vehicle_variant(id)
);

CREATE TABLE order_accessory (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    accessory_id BIGINT NOT NULL,
    CONSTRAINT fk_order_acc_order FOREIGN KEY (order_id) REFERENCES orders(id),
    CONSTRAINT fk_order_acc_accessory FOREIGN KEY (accessory_id) REFERENCES accessory(id)
);

CREATE TABLE order_status_history (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    from_status VARCHAR(20),
    to_status VARCHAR(20) NOT NULL,
    changed_by VARCHAR(120) NOT NULL,
    changed_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_order_history_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE TABLE payment (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    order_id BIGINT NOT NULL,
    gateway VARCHAR(30) NOT NULL,
    amount DECIMAL(15, 2) NOT NULL,
    status VARCHAR(20) NOT NULL,
    transaction_ref VARCHAR(100),
    idempotency_key VARCHAR(100) UNIQUE,
    provider_order_id VARCHAR(120),
    payment_url TEXT,
    webhook_payload TEXT,
    paid_at TIMESTAMP NULL,
    updated_at TIMESTAMP NULL,
    CONSTRAINT fk_payment_order FOREIGN KEY (order_id) REFERENCES orders(id)
);

CREATE INDEX idx_payment_tx_ref ON payment (transaction_ref);

CREATE TABLE test_drive (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    vehicle_id BIGINT NOT NULL,
    scheduled_at TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL,
    CONSTRAINT fk_test_drive_user FOREIGN KEY (user_id) REFERENCES users(id),
    CONSTRAINT fk_test_drive_vehicle FOREIGN KEY (vehicle_id) REFERENCES vehicle(id)
);

CREATE INDEX idx_test_drive_user_cursor ON test_drive (user_id, id);

CREATE TABLE notification (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    channel VARCHAR(20) NOT NULL,
    title VARCHAR(200) NOT NULL,
    content TEXT NOT NULL,
    sent_at TIMESTAMP NOT NULL,
    is_read BOOLEAN NOT NULL DEFAULT FALSE,
    delivery_status VARCHAR(30),
    provider_message_id VARCHAR(120),
    CONSTRAINT fk_notification_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE INDEX idx_notification_user_cursor ON notification (user_id, id);

CREATE TABLE admin_action_log (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    admin_id BIGINT NOT NULL,
    command_type VARCHAR(80) NOT NULL,
    payload_before TEXT,
    payload_after TEXT,
    executed_at TIMESTAMP NOT NULL,
    undone BOOLEAN NOT NULL DEFAULT FALSE,
    CONSTRAINT fk_action_log_admin FOREIGN KEY (admin_id) REFERENCES users(id)
);

CREATE TABLE password_reset_token (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    user_id BIGINT NOT NULL,
    token_hash VARCHAR(128) NOT NULL UNIQUE,
    expires_at TIMESTAMP NOT NULL,
    used_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL,
    CONSTRAINT fk_reset_token_user FOREIGN KEY (user_id) REFERENCES users(id)
);

CREATE TABLE idempotency_record (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    idempotency_key VARCHAR(120) NOT NULL UNIQUE,
    user_email VARCHAR(120) NOT NULL,
    request_hash VARCHAR(128) NOT NULL,
    response_status INT NOT NULL,
    response_body TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL
);

CREATE TABLE payment_webhook_event (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    gateway VARCHAR(30) NOT NULL,
    event_key VARCHAR(150) NOT NULL UNIQUE,
    transaction_ref VARCHAR(120),
    verified BOOLEAN NOT NULL,
    status VARCHAR(30) NOT NULL,
    raw_payload TEXT,
    received_at TIMESTAMP NOT NULL
);
