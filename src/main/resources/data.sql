-- =============================================================================
-- Du lieu mau MotoShop (gia lap de demo, an toan khi khoi dong lai nhieu lan)
-- =============================================================================

-- 1. Nguoi dung (1 Admin, 1 Staff, 2 Customer)
-- Mat khau demo: admin123 / staff123 / 123456
INSERT INTO users (email, password_hash, full_name, phone, role, enabled)
SELECT 'admin@motoshop.vn', '$2a$10$jahs4VWOLqmAcWbdNbM.e.P.h/vJpJZmmFLGm5m96YRjbejN1qEOC', 'Quản trị viên MotoShop', '0901000001', 'ADMIN', true
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'admin@motoshop.vn');

INSERT INTO users (email, password_hash, full_name, phone, role, enabled)
SELECT 'staff@motoshop.vn', '$2a$10$YFBAbKsAJjr/hXX0qebjWOYBn2C8qbIdFXVlo7N8XN/NzXrLBDZWS', 'Nhân viên Bán hàng', '0901000002', 'STAFF', true
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'staff@motoshop.vn');

INSERT INTO users (email, password_hash, full_name, phone, role, enabled)
SELECT 'an.nguyen@motoshop.vn', '$2a$10$qGqoDCHMGkOCIW.GY1dGXOvRkeie3kpEV5JaT2dthF9p3yyfFQsLS', 'Nguyễn Văn An', '0912345678', 'CUSTOMER', true
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'an.nguyen@motoshop.vn');

INSERT INTO users (email, password_hash, full_name, phone, role, enabled)
SELECT 'binh.tran@motoshop.vn', '$2a$10$qGqoDCHMGkOCIW.GY1dGXOvRkeie3kpEV5JaT2dthF9p3yyfFQsLS', 'Trần Thị Bình', '0987654321', 'CUSTOMER', true
WHERE NOT EXISTS (SELECT 1 FROM users WHERE email = 'binh.tran@motoshop.vn');

-- 2. Hang xe (4 hang)
INSERT INTO brand (name, logo)
SELECT 'Honda', '/img/placeholder-moto.svg'
WHERE NOT EXISTS (SELECT 1 FROM brand WHERE name = 'Honda');

INSERT INTO brand (name, logo)
SELECT 'Yamaha', '/img/placeholder-moto.svg'
WHERE NOT EXISTS (SELECT 1 FROM brand WHERE name = 'Yamaha');

INSERT INTO brand (name, logo)
SELECT 'Suzuki', '/img/placeholder-moto.svg'
WHERE NOT EXISTS (SELECT 1 FROM brand WHERE name = 'Suzuki');

INSERT INTO brand (name, logo)
SELECT 'SYM', '/img/placeholder-moto.svg'
WHERE NOT EXISTS (SELECT 1 FROM brand WHERE name = 'SYM');

-- 3. Cay danh muc (Cap 1: Loai xe -> Cap 2: Hang -> Cap 3: Dong xe)
INSERT INTO category (name, parent_id)
SELECT 'Xe số', NULL
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe số' AND parent_id IS NULL);

INSERT INTO category (name, parent_id)
SELECT 'Xe ga', NULL
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe ga' AND parent_id IS NULL);

-- Cap 2: Hang thuoc Xe so
INSERT INTO category (name, parent_id)
SELECT 'Honda (Xe số)', (SELECT id FROM category WHERE name = 'Xe số' AND parent_id IS NULL LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Honda (Xe số)');

INSERT INTO category (name, parent_id)
SELECT 'Yamaha (Xe số)', (SELECT id FROM category WHERE name = 'Xe số' AND parent_id IS NULL LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Yamaha (Xe số)');

INSERT INTO category (name, parent_id)
SELECT 'Suzuki (Xe số)', (SELECT id FROM category WHERE name = 'Xe số' AND parent_id IS NULL LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Suzuki (Xe số)');

INSERT INTO category (name, parent_id)
SELECT 'SYM (Xe số)', (SELECT id FROM category WHERE name = 'Xe số' AND parent_id IS NULL LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'SYM (Xe số)');

-- Cap 2: Hang thuoc Xe ga
INSERT INTO category (name, parent_id)
SELECT 'Honda (Xe ga)', (SELECT id FROM category WHERE name = 'Xe ga' AND parent_id IS NULL LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Honda (Xe ga)');

INSERT INTO category (name, parent_id)
SELECT 'Yamaha (Xe ga)', (SELECT id FROM category WHERE name = 'Xe ga' AND parent_id IS NULL LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Yamaha (Xe ga)');

INSERT INTO category (name, parent_id)
SELECT 'Suzuki (Xe ga)', (SELECT id FROM category WHERE name = 'Xe ga' AND parent_id IS NULL LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Suzuki (Xe ga)');

INSERT INTO category (name, parent_id)
SELECT 'SYM (Xe ga)', (SELECT id FROM category WHERE name = 'Xe ga' AND parent_id IS NULL LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'SYM (Xe ga)');

-- Cap 3: Dong xe
INSERT INTO category (name, parent_id)
SELECT 'Xe số phổ thông Honda', (SELECT id FROM category WHERE name = 'Honda (Xe số)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe số phổ thông Honda');

INSERT INTO category (name, parent_id)
SELECT 'Xe côn tay Honda', (SELECT id FROM category WHERE name = 'Honda (Xe số)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe côn tay Honda');

INSERT INTO category (name, parent_id)
SELECT 'Xe số phổ thông Yamaha', (SELECT id FROM category WHERE name = 'Yamaha (Xe số)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe số phổ thông Yamaha');

INSERT INTO category (name, parent_id)
SELECT 'Xe côn tay Yamaha', (SELECT id FROM category WHERE name = 'Yamaha (Xe số)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe côn tay Yamaha');

INSERT INTO category (name, parent_id)
SELECT 'Xe côn tay Suzuki', (SELECT id FROM category WHERE name = 'Suzuki (Xe số)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe côn tay Suzuki');

INSERT INTO category (name, parent_id)
SELECT 'Xe số phổ thông SYM', (SELECT id FROM category WHERE name = 'SYM (Xe số)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe số phổ thông SYM');

INSERT INTO category (name, parent_id)
SELECT 'Xe ga đô thị Honda', (SELECT id FROM category WHERE name = 'Honda (Xe ga)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe ga đô thị Honda');

INSERT INTO category (name, parent_id)
SELECT 'Xe ga cao cấp Honda', (SELECT id FROM category WHERE name = 'Honda (Xe ga)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe ga cao cấp Honda');

INSERT INTO category (name, parent_id)
SELECT 'Xe ga thời trang Yamaha', (SELECT id FROM category WHERE name = 'Yamaha (Xe ga)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe ga thời trang Yamaha');

INSERT INTO category (name, parent_id)
SELECT 'Xe ga thể thao Yamaha', (SELECT id FROM category WHERE name = 'Yamaha (Xe ga)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe ga thể thao Yamaha');

INSERT INTO category (name, parent_id)
SELECT 'Xe ga đô thị Suzuki', (SELECT id FROM category WHERE name = 'Suzuki (Xe ga)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe ga đô thị Suzuki');

INSERT INTO category (name, parent_id)
SELECT 'Xe ga phổ thông SYM', (SELECT id FROM category WHERE name = 'SYM (Xe ga)' LIMIT 1)
WHERE NOT EXISTS (SELECT 1 FROM category WHERE name = 'Xe ga phổ thông SYM');

-- 4. Mau xe (14 mau: 7 xe so, 7 xe ga)
INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Honda Wave Alpha 110', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Honda' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe số phổ thông Honda' LIMIT 1), 18500000, 110, '1.72 L/100km', 97, 769, '/img/vehicles/Honda_Wave_Alpha_110.png', 'Mẫu xe số phổ thông tiết kiệm nhiên liệu, bền bỉ cho di chuyển hằng ngày.', 'ACTIVE', 4, 'Ly hợp tự động', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Honda Wave Alpha 110');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Honda Future 125 FI', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Honda' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe số phổ thông Honda' LIMIT 1), 31500000, 125, '1.47 L/100km', 104, 756, '/img/vehicles/Honda_Future_125_FI.png', 'Xe số cao cấp với hệ thống phun xăng điện tử PGM-FI và cốp rộng.', 'ACTIVE', 4, 'Ly hợp tự động', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Honda Future 125 FI');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Honda Winner X 150', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Honda' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe côn tay Honda' LIMIT 1), 46000000, 150, '1.99 L/100km', 122, 795, '/img/vehicles/Honda_Winner_X_150.webp', 'Xe côn tay thể thao 6 cấp số, trang bị phanh ABS an toàn.', 'ACTIVE', 6, 'Côn tay', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Honda Winner X 150');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Yamaha Sirius FI', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Yamaha' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe số phổ thông Yamaha' LIMIT 1), 21200000, 115, '1.65 L/100km', 98, 775, '/img/vehicles/Yamaha_Sirius_FI.webp', 'Thiết kế gọn nhẹ, tăng tốc linh hoạt trong đô thị.', 'ACTIVE', 4, 'Ly hợp tự động', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Yamaha Sirius FI');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Yamaha Exciter 155 VVA', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Yamaha' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe côn tay Yamaha' LIMIT 1), 48000000, 155, '2.09 L/100km', 121, 795, '/img/vehicles/Yamaha_Exciter_155_VVA.webp', 'Động cơ VVA van biến thiên mạnh mẽ, hộp số 6 cấp.', 'ACTIVE', 6, 'Côn tay', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Yamaha Exciter 155 VVA');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Suzuki Raider R150', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Suzuki' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe côn tay Suzuki' LIMIT 1), 49500000, 150, '2.10 L/100km', 109, 765, '/img/vehicles/Suzuki_Raider_R150.png', 'Hyper-underbone DOHC 150cc tăng tốc vượt trội.', 'ACTIVE', 6, 'Côn tay', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Suzuki Raider R150');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'SYM Elegant 110', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'SYM' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe số phổ thông SYM' LIMIT 1), 17200000, 110, '1.70 L/100km', 95, 760, '/img/vehicles/SYM_Elegant_110.png', 'Xe số giá hợp lý, chi phí bảo dưỡng thấp.', 'ACTIVE', 4, 'Ly hợp tự động', NULL, NULL
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'SYM Elegant 110');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Honda Vision 110', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Honda' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe ga đô thị Honda' LIMIT 1), 32000000, 110, '1.85 L/100km', 94, 761, '/img/vehicles/Honda_Vision_110.webp', 'Xe tay ga quốc dân gọn nhẹ, khóa thông minh Smart Key.', 'ACTIVE', NULL, NULL, 15.8, true
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Honda Vision 110');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Honda Air Blade 125', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Honda' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe ga đô thị Honda' LIMIT 1), 42500000, 125, '2.14 L/100km', 113, 775, '/img/vehicles/Honda_Air_Blade_125.webp', 'Kiểu dáng thể thao nam tính, cốp 23.2 lít tích hợp cổng sạc.', 'ACTIVE', NULL, NULL, 23.2, true
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Honda Air Blade 125');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Honda SH 160i ABS', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Honda' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe ga cao cấp Honda' LIMIT 1), 96000000, 160, '2.37 L/100km', 133, 799, '/img/vehicles/Honda_SH_160i_ABS.webp', 'Xe tay ga cao cấp phong cách châu Âu, ABS 2 kênh.', 'ACTIVE', NULL, NULL, 28.0, true
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Honda SH 160i ABS');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Yamaha Grande Hybrid', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Yamaha' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe ga thời trang Yamaha' LIMIT 1), 46500000, 125, '1.66 L/100km', 101, 790, '/img/vehicles/Yamaha_Grande_Hybrid.webp', 'Xe tay ga thanh lịch siêu tiết kiệm xăng với trợ lực Hybrid.', 'ACTIVE', NULL, NULL, 27.0, true
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Yamaha Grande Hybrid');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Yamaha NVX 155 VVA', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Yamaha' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe ga thể thao Yamaha' LIMIT 1), 54500000, 155, '2.19 L/100km', 125, 790, '/img/vehicles/Yamaha_NVX_155_VVA.webp', 'Xe tay ga thể thao động cơ 155cc mạnh mẽ.', 'ACTIVE', NULL, NULL, 25.0, true
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Yamaha NVX 155 VVA');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'Suzuki Burgman Street 125', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Suzuki' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe ga đô thị Suzuki' LIMIT 1), 48500000, 125, '1.96 L/100km', 110, 780, '/img/vehicles/Suzuki_Burgman_Street_125.avif', 'Tư thế ngồi thoải mái đường dài, sàn để chân rộng.', 'ACTIVE', NULL, NULL, 21.5, false
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'Suzuki Burgman Street 125');

INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key)
SELECT 'SYM Attila 125', 'SCOOTER', (SELECT id FROM brand WHERE name = 'SYM' LIMIT 1), (SELECT id FROM category WHERE name = 'Xe ga phổ thông SYM' LIMIT 1), 33500000, 125, '2.15 L/100km', 108, 765, '/img/vehicles/SYM_Attila_125.png', 'Thiết kế cổ điển thanh lịch, cốp rộng cho nhu cầu gia đình.', 'ACTIVE', NULL, NULL, 20.0, false
WHERE NOT EXISTS (SELECT 1 FROM vehicle WHERE name = 'SYM Attila 125');

-- Cap nhat anh that cho cac mau xe da seed truoc do
UPDATE vehicle SET image_url = '/img/vehicles/Honda_Wave_Alpha_110.png' WHERE name = 'Honda Wave Alpha 110' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Honda_Future_125_FI.png' WHERE name = 'Honda Future 125 FI' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Honda_Winner_X_150.webp' WHERE name = 'Honda Winner X 150' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Yamaha_Sirius_FI.webp' WHERE name = 'Yamaha Sirius FI' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Yamaha_Exciter_155_VVA.webp' WHERE name = 'Yamaha Exciter 155 VVA' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Suzuki_Raider_R150.png' WHERE name = 'Suzuki Raider R150' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/SYM_Elegant_110.png' WHERE name = 'SYM Elegant 110' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Honda_Vision_110.webp' WHERE name = 'Honda Vision 110' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Honda_Air_Blade_125.webp' WHERE name = 'Honda Air Blade 125' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Honda_SH_160i_ABS.webp' WHERE name = 'Honda SH 160i ABS' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Yamaha_Grande_Hybrid.webp' WHERE name = 'Yamaha Grande Hybrid' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Yamaha_NVX_155_VVA.webp' WHERE name = 'Yamaha NVX 155 VVA' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/Suzuki_Burgman_Street_125.avif' WHERE name = 'Suzuki Burgman Street 125' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');
UPDATE vehicle SET image_url = '/img/vehicles/SYM_Attila_125.png' WHERE name = 'SYM Attila 125' AND (image_url IS NULL OR image_url LIKE '/img/placeholder-%');

-- 5. Phien ban mau sac va ton kho (chi them neu chua co phien ban nao)
INSERT INTO vehicle_variant (vehicle_id, color_name, color_hex, price_adjustment, stock_qty, sku)
SELECT v_id, color_name, color_hex, price_adjustment, stock_qty, sku FROM (
    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Wave Alpha 110' LIMIT 1) AS v_id, 'Đỏ Bạc' AS color_name, '#dc2626' AS color_hex, 0 AS price_adjustment, 12 AS stock_qty, 'HND-WAV-RED' AS sku UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Wave Alpha 110' LIMIT 1), 'Trắng Đen', '#f8fafc', 0, 10, 'HND-WAV-WHT' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Wave Alpha 110' LIMIT 1), 'Đen Nhám', '#1e293b', 400000, 6, 'HND-WAV-BLK' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Future 125 FI' LIMIT 1), 'Xanh Đen', '#1d4ed8', 0, 8, 'HND-FUT-BLU' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Future 125 FI' LIMIT 1), 'Trắng Đỏ', '#f1f5f9', 500000, 5, 'HND-FUT-WHT' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Winner X 150' LIMIT 1), 'Đỏ Đen HRC', '#b91c1c', 0, 7, 'HND-WIN-RED' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Winner X 150' LIMIT 1), 'Đen Bạc Nhám', '#0f172a', 1000000, 3, 'HND-WIN-BLK' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Sirius FI' LIMIT 1), 'Xám Đen', '#64748b', 0, 11, 'YMH-SIR-GRY' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Sirius FI' LIMIT 1), 'Đỏ Đen', '#dc2626', 300000, 9, 'YMH-SIR-RED' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Exciter 155 VVA' LIMIT 1), 'Xanh GP', '#2563eb', 0, 6, 'YMH-EXC-BLU' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Exciter 155 VVA' LIMIT 1), 'Đen Nhám', '#111827', 1200000, 4, 'YMH-EXC-BLK' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Exciter 155 VVA' LIMIT 1), 'Trắng Ngọc Trai', '#f8fafc', 800000, 2, 'YMH-EXC-WHT' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Suzuki Raider R150' LIMIT 1), 'Xanh GP', '#1d4ed8', 0, 5, 'SZK-RDR-BLU' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Suzuki Raider R150' LIMIT 1), 'Đen Đỏ', '#18181b', 500000, 3, 'SZK-RDR-BLK' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'SYM Elegant 110' LIMIT 1), 'Đỏ Đen', '#dc2626', 0, 14, 'SYM-ELG-RED' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'SYM Elegant 110' LIMIT 1), 'Xanh Đen', '#0f766e', 0, 9, 'SYM-ELG-GRN' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Vision 110' LIMIT 1), 'Trắng Đen', '#f8fafc', 0, 15, 'HND-VIS-WHT' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Vision 110' LIMIT 1), 'Đỏ Đô', '#991b1b', 500000, 10, 'HND-VIS-RED' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Vision 110' LIMIT 1), 'Xanh Nhám Đặc Biệt', '#1e3a8a', 1500000, 7, 'HND-VIS-BLU' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Air Blade 125' LIMIT 1), 'Đen Vàng', '#18181b', 0, 9, 'HND-ABL-BLK' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Honda Air Blade 125' LIMIT 1), 'Đỏ Bạc', '#b91c1c', 700000, 6, 'HND-ABL-RED' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Honda SH 160i ABS' LIMIT 1), 'Trắng Đen', '#f8fafc', 0, 4, 'HND-SH16-WHT' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Honda SH 160i ABS' LIMIT 1), 'Xám Xi Măng Thể Thao', '#475569', 2500000, 2, 'HND-SH16-GRY' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Grande Hybrid' LIMIT 1), 'Trắng Ngọc Trai', '#f8fafc', 0, 8, 'YMH-GRD-WHT' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Grande Hybrid' LIMIT 1), 'Hồng Ánh Đồng', '#db2777', 600000, 5, 'YMH-GRD-PNK' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha NVX 155 VVA' LIMIT 1), 'Xanh Đen', '#1d4ed8', 0, 6, 'YMH-NVX-BLU' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha NVX 155 VVA' LIMIT 1), 'Đen Xám', '#1f2937', 500000, 4, 'YMH-NVX-BLK' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'Suzuki Burgman Street 125' LIMIT 1), 'Xám Mờ', '#4b5563', 0, 5, 'SZK-BRG-GRY' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'Suzuki Burgman Street 125' LIMIT 1), 'Trắng Bạc', '#e2e8f0', 0, 4, 'SZK-BRG-WHT' UNION ALL

    SELECT (SELECT id FROM vehicle WHERE name = 'SYM Attila 125' LIMIT 1), 'Kem Sữa', '#fef3c7', 0, 7, 'SYM-ATL-CRM' UNION ALL
    SELECT (SELECT id FROM vehicle WHERE name = 'SYM Attila 125' LIMIT 1), 'Đen Bóng', '#0f172a', 300000, 6, 'SYM-ATL-BLK'
) seed_variants
WHERE NOT EXISTS (SELECT 1 FROM vehicle_variant vv WHERE vv.sku = seed_variants.sku);

-- 6. Phu kien
INSERT INTO accessory (name, price)
SELECT 'Mũ bảo hiểm 3/4 chính hãng', 550000
WHERE NOT EXISTS (SELECT 1 FROM accessory WHERE name = 'Mũ bảo hiểm 3/4 chính hãng');

INSERT INTO accessory (name, price)
SELECT 'Khóa đĩa chống trộm thép cao cấp', 350000
WHERE NOT EXISTS (SELECT 1 FROM accessory WHERE name = 'Khóa đĩa chống trộm thép cao cấp');

INSERT INTO accessory (name, price)
SELECT 'Áo mưa cánh dơi MotoShop', 180000
WHERE NOT EXISTS (SELECT 1 FROM accessory WHERE name = 'Áo mưa cánh dơi MotoShop');

INSERT INTO accessory (name, price)
SELECT 'Thảm lót sàn cao su chống trượt', 220000
WHERE NOT EXISTS (SELECT 1 FROM accessory WHERE name = 'Thảm lót sàn cao su chống trượt');

-- 7. Goi bao hiem
INSERT INTO insurance_package (name, price)
SELECT 'Bảo hiểm TNDS bắt buộc (1 năm)', 66000
WHERE NOT EXISTS (SELECT 1 FROM insurance_package WHERE name = 'Bảo hiểm TNDS bắt buộc (1 năm)');

INSERT INTO insurance_package (name, price)
SELECT 'Bảo hiểm vật chất xe cơ bản (1 năm)', 450000
WHERE NOT EXISTS (SELECT 1 FROM insurance_package WHERE name = 'Bảo hiểm vật chất xe cơ bản (1 năm)');

INSERT INTO insurance_package (name, price)
SELECT 'Bảo hiểm toàn diện mở rộng (2 năm)', 850000
WHERE NOT EXISTS (SELECT 1 FROM insurance_package WHERE name = 'Bảo hiểm toàn diện mở rộng (2 năm)');

-- 8. Ma khuyen mai
INSERT INTO promotion (code, type, promo_value, valid_from, valid_to, active)
SELECT 'TET2026', 'FIXED', 1000000, '2026-01-01', '2027-12-31', true
WHERE NOT EXISTS (SELECT 1 FROM promotion WHERE code = 'TET2026');

INSERT INTO promotion (code, type, promo_value, valid_from, valid_to, active)
SELECT 'GIAM5PT', 'PERCENT', 5, '2026-01-01', '2027-12-31', true
WHERE NOT EXISTS (SELECT 1 FROM promotion WHERE code = 'GIAM5PT');

INSERT INTO promotion (code, type, promo_value, valid_from, valid_to, active)
SELECT 'EXPIRED2024', 'FIXED', 500000, '2024-01-01', '2024-12-31', false
WHERE NOT EXISTS (SELECT 1 FROM promotion WHERE code = 'EXPIRED2024');
