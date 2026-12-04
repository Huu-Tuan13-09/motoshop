-- =============================================================================
-- V2: Du lieu khoi tao MotoShop
-- =============================================================================

INSERT INTO users (email, password_hash, full_name, phone, role, enabled)
VALUES
    ('admin@motoshop.vn', '$2a$10$jahs4VWOLqmAcWbdNbM.e.P.h/vJpJZmmFLGm5m96YRjbejN1qEOC', 'Quản trị viên MotoShop', '0901000001', 'ADMIN', TRUE),
    ('staff@motoshop.vn', '$2a$10$YFBAbKsAJjr/hXX0qebjWOYBn2C8qbIdFXVlo7N8XN/NzXrLBDZWS', 'Nhân viên Bán hàng', '0901000002', 'STAFF', TRUE),
    ('an.nguyen@motoshop.vn', '$2a$10$qGqoDCHMGkOCIW.GY1dGXOvRkeie3kpEV5JaT2dthF9p3yyfFQsLS', 'Nguyễn Văn An', '0912345678', 'CUSTOMER', TRUE),
    ('binh.tran@motoshop.vn', '$2a$10$qGqoDCHMGkOCIW.GY1dGXOvRkeie3kpEV5JaT2dthF9p3yyfFQsLS', 'Trần Thị Bình', '0987654321', 'CUSTOMER', TRUE);

INSERT INTO brand (name, logo)
VALUES
    ('Honda', '/img/placeholder-moto.svg'),
    ('Yamaha', '/img/placeholder-moto.svg'),
    ('Suzuki', '/img/placeholder-moto.svg'),
    ('SYM', '/img/placeholder-moto.svg');

-- Cap 1: Loai xe
INSERT INTO category (name, parent_id) VALUES ('Xe số', NULL), ('Xe ga', NULL);

-- Cap 2: Hang thuoc Xe so
INSERT INTO category (name, parent_id)
SELECT 'Honda (Xe số)', id FROM category WHERE name = 'Xe số' AND parent_id IS NULL;
INSERT INTO category (name, parent_id)
SELECT 'Yamaha (Xe số)', id FROM category WHERE name = 'Xe số' AND parent_id IS NULL;
INSERT INTO category (name, parent_id)
SELECT 'Suzuki (Xe số)', id FROM category WHERE name = 'Xe số' AND parent_id IS NULL;
INSERT INTO category (name, parent_id)
SELECT 'SYM (Xe số)', id FROM category WHERE name = 'Xe số' AND parent_id IS NULL;

-- Cap 2: Hang thuoc Xe ga
INSERT INTO category (name, parent_id)
SELECT 'Honda (Xe ga)', id FROM category WHERE name = 'Xe ga' AND parent_id IS NULL;
INSERT INTO category (name, parent_id)
SELECT 'Yamaha (Xe ga)', id FROM category WHERE name = 'Xe ga' AND parent_id IS NULL;
INSERT INTO category (name, parent_id)
SELECT 'Suzuki (Xe ga)', id FROM category WHERE name = 'Xe ga' AND parent_id IS NULL;
INSERT INTO category (name, parent_id)
SELECT 'SYM (Xe ga)', id FROM category WHERE name = 'Xe ga' AND parent_id IS NULL;

-- Cap 3: Dong xe
INSERT INTO category (name, parent_id) SELECT 'Xe số phổ thông Honda', id FROM category WHERE name = 'Honda (Xe số)';
INSERT INTO category (name, parent_id) SELECT 'Xe côn tay Honda', id FROM category WHERE name = 'Honda (Xe số)';
INSERT INTO category (name, parent_id) SELECT 'Xe số phổ thông Yamaha', id FROM category WHERE name = 'Yamaha (Xe số)';
INSERT INTO category (name, parent_id) SELECT 'Xe côn tay Yamaha', id FROM category WHERE name = 'Yamaha (Xe số)';
INSERT INTO category (name, parent_id) SELECT 'Xe côn tay Suzuki', id FROM category WHERE name = 'Suzuki (Xe số)';
INSERT INTO category (name, parent_id) SELECT 'Xe số phổ thông SYM', id FROM category WHERE name = 'SYM (Xe số)';
INSERT INTO category (name, parent_id) SELECT 'Xe ga đô thị Honda', id FROM category WHERE name = 'Honda (Xe ga)';
INSERT INTO category (name, parent_id) SELECT 'Xe ga cao cấp Honda', id FROM category WHERE name = 'Honda (Xe ga)';
INSERT INTO category (name, parent_id) SELECT 'Xe ga thời trang Yamaha', id FROM category WHERE name = 'Yamaha (Xe ga)';
INSERT INTO category (name, parent_id) SELECT 'Xe ga thể thao Yamaha', id FROM category WHERE name = 'Yamaha (Xe ga)';
INSERT INTO category (name, parent_id) SELECT 'Xe ga đô thị Suzuki', id FROM category WHERE name = 'Suzuki (Xe ga)';
INSERT INTO category (name, parent_id) SELECT 'Xe ga phổ thông SYM', id FROM category WHERE name = 'SYM (Xe ga)';

-- 14 Mau xe
INSERT INTO vehicle (name, vehicle_type, brand_id, category_id, base_price, engine_cc, fuel_consumption, weight, seat_height, image_url, description, status, gear_count, clutch_type, trunk_capacity, smart_key, deleted)
VALUES
    ('Honda Wave Alpha 110', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Honda'), (SELECT id FROM category WHERE name = 'Xe số phổ thông Honda'), 18500000, 110, '1.72 L/100km', 97, 769, '/img/vehicles/Honda_Wave_Alpha_110.png', 'Mẫu xe số phổ thông tiết kiệm nhiên liệu, bền bỉ cho di chuyển hằng ngày.', 'ACTIVE', 4, 'Ly hợp tự động', NULL, NULL, FALSE),
    ('Honda Future 125 FI', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Honda'), (SELECT id FROM category WHERE name = 'Xe số phổ thông Honda'), 31500000, 125, '1.47 L/100km', 104, 756, '/img/vehicles/Honda_Future_125_FI.png', 'Xe số cao cấp với hệ thống phun xăng điện tử PGM-FI và cốp rộng.', 'ACTIVE', 4, 'Ly hợp tự động', NULL, NULL, FALSE),
    ('Honda Winner X 150', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Honda'), (SELECT id FROM category WHERE name = 'Xe côn tay Honda'), 46000000, 150, '1.99 L/100km', 122, 795, '/img/vehicles/Honda_Winner_X_150.webp', 'Xe côn tay thể thao 6 cấp số, trang bị phanh ABS an toàn.', 'ACTIVE', 6, 'Côn tay', NULL, NULL, FALSE),
    ('Yamaha Sirius FI', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Yamaha'), (SELECT id FROM category WHERE name = 'Xe số phổ thông Yamaha'), 21200000, 115, '1.65 L/100km', 98, 775, '/img/vehicles/Yamaha_Sirius_FI.webp', 'Thiết kế gọn nhẹ, tăng tốc linh hoạt trong đô thị.', 'ACTIVE', 4, 'Ly hợp tự động', NULL, NULL, FALSE),
    ('Yamaha Exciter 155 VVA', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Yamaha'), (SELECT id FROM category WHERE name = 'Xe côn tay Yamaha'), 48000000, 155, '2.09 L/100km', 121, 795, '/img/vehicles/Yamaha_Exciter_155_VVA.webp', 'Động cơ VVA van biến thiên mạnh mẽ, hộp số 6 cấp.', 'ACTIVE', 6, 'Côn tay', NULL, NULL, FALSE),
    ('Suzuki Raider R150', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'Suzuki'), (SELECT id FROM category WHERE name = 'Xe côn tay Suzuki'), 49500000, 150, '2.10 L/100km', 109, 765, '/img/vehicles/Suzuki_Raider_R150.png', 'Hyper-underbone DOHC 150cc tăng tốc vượt trội.', 'ACTIVE', 6, 'Côn tay', NULL, NULL, FALSE),
    ('SYM Elegant 110', 'MOTORBIKE', (SELECT id FROM brand WHERE name = 'SYM'), (SELECT id FROM category WHERE name = 'Xe số phổ thông SYM'), 17200000, 110, '1.70 L/100km', 95, 760, '/img/vehicles/SYM_Elegant_110.png', 'Xe số giá hợp lý, chi phí bảo dưỡng thấp.', 'ACTIVE', 4, 'Ly hợp tự động', NULL, NULL, FALSE),
    ('Honda Vision 110', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Honda'), (SELECT id FROM category WHERE name = 'Xe ga đô thị Honda'), 32000000, 110, '1.85 L/100km', 94, 761, '/img/vehicles/Honda_Vision_110.webp', 'Xe tay ga quốc dân gọn nhẹ, khóa thông minh Smart Key.', 'ACTIVE', NULL, NULL, 15.8, TRUE, FALSE),
    ('Honda Air Blade 125', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Honda'), (SELECT id FROM category WHERE name = 'Xe ga đô thị Honda'), 42500000, 125, '2.14 L/100km', 113, 775, '/img/vehicles/Honda_Air_Blade_125.webp', 'Kiểu dáng thể thao nam tính, cốp 23.2 lít tích hợp cổng sạc.', 'ACTIVE', NULL, NULL, 23.2, TRUE, FALSE),
    ('Honda SH 160i ABS', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Honda'), (SELECT id FROM category WHERE name = 'Xe ga cao cấp Honda'), 96000000, 160, '2.37 L/100km', 133, 799, '/img/vehicles/Honda_SH_160i_ABS.webp', 'Xe tay ga cao cấp phong cách châu Âu, ABS 2 kênh.', 'ACTIVE', NULL, NULL, 28.0, TRUE, FALSE),
    ('Yamaha Grande Hybrid', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Yamaha'), (SELECT id FROM category WHERE name = 'Xe ga thời trang Yamaha'), 46500000, 125, '1.66 L/100km', 101, 790, '/img/vehicles/Yamaha_Grande_Hybrid.webp', 'Xe tay ga thanh lịch siêu tiết kiệm xăng với trợ lực Hybrid.', 'ACTIVE', NULL, NULL, 27.0, TRUE, FALSE),
    ('Yamaha NVX 155 VVA', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Yamaha'), (SELECT id FROM category WHERE name = 'Xe ga thể thao Yamaha'), 54500000, 155, '2.19 L/100km', 125, 790, '/img/vehicles/Yamaha_NVX_155_VVA.webp', 'Xe tay ga thể thao động cơ 155cc mạnh mẽ.', 'ACTIVE', NULL, NULL, 25.0, TRUE, FALSE),
    ('Suzuki Burgman Street 125', 'SCOOTER', (SELECT id FROM brand WHERE name = 'Suzuki'), (SELECT id FROM category WHERE name = 'Xe ga đô thị Suzuki'), 48500000, 125, '1.96 L/100km', 110, 780, '/img/vehicles/Suzuki_Burgman_Street_125.avif', 'Tư thế ngồi thoải mái đường dài, sàn để chân rộng.', 'ACTIVE', NULL, NULL, 21.5, FALSE, FALSE),
    ('SYM Attila 125', 'SCOOTER', (SELECT id FROM brand WHERE name = 'SYM'), (SELECT id FROM category WHERE name = 'Xe ga phổ thông SYM'), 33500000, 125, '2.15 L/100km', 108, 765, '/img/vehicles/SYM_Attila_125.png', 'Thiết kế cổ điển thanh lịch, cốp rộng cho nhu cầu gia đình.', 'ACTIVE', NULL, NULL, 20.0, FALSE, FALSE);

-- Bien the mau sac & ton kho
INSERT INTO vehicle_variant (vehicle_id, color_name, color_hex, price_adjustment, stock_qty, sku, version)
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Wave Alpha 110'), 'Đỏ Bạc', '#dc2626', 0, 12, 'HND-WAV-RED', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Wave Alpha 110'), 'Trắng Đen', '#f8fafc', 0, 10, 'HND-WAV-WHT', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Wave Alpha 110'), 'Đen Nhám', '#1e293b', 400000, 6, 'HND-WAV-BLK', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Future 125 FI'), 'Xanh Đen', '#1d4ed8', 0, 8, 'HND-FUT-BLU', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Future 125 FI'), 'Trắng Đỏ', '#f1f5f9', 500000, 5, 'HND-FUT-WHT', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Winner X 150'), 'Đỏ Đen HRC', '#b91c1c', 0, 7, 'HND-WIN-RED', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Winner X 150'), 'Đen Bạc Nhám', '#0f172a', 1000000, 3, 'HND-WIN-BLK', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Sirius FI'), 'Xám Đen', '#64748b', 0, 11, 'YMH-SIR-GRY', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Sirius FI'), 'Đỏ Đen', '#dc2626', 300000, 9, 'YMH-SIR-RED', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Exciter 155 VVA'), 'Xanh GP', '#2563eb', 0, 6, 'YMH-EXC-BLU', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Exciter 155 VVA'), 'Đen Nhám', '#111827', 1200000, 4, 'YMH-EXC-BLK', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Exciter 155 VVA'), 'Trắng Ngọc Trai', '#f8fafc', 800000, 2, 'YMH-EXC-WHT', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Suzuki Raider R150'), 'Xanh GP', '#1d4ed8', 0, 5, 'SZK-RDR-BLU', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Suzuki Raider R150'), 'Đen Đỏ', '#18181b', 500000, 3, 'SZK-RDR-BLK', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'SYM Elegant 110'), 'Đỏ Đen', '#dc2626', 0, 14, 'SYM-ELG-RED', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'SYM Elegant 110'), 'Xanh Đen', '#0f766e', 0, 9, 'SYM-ELG-GRN', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Vision 110'), 'Trắng Đen', '#f8fafc', 0, 15, 'HND-VIS-WHT', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Vision 110'), 'Đỏ Đô', '#991b1b', 500000, 10, 'HND-VIS-RED', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Vision 110'), 'Xanh Nhám Đặc Biệt', '#1e3a8a', 1500000, 7, 'HND-VIS-BLU', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Air Blade 125'), 'Đen Vàng', '#18181b', 0, 9, 'HND-ABL-BLK', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda Air Blade 125'), 'Đỏ Bạc', '#b91c1c', 700000, 6, 'HND-ABL-RED', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda SH 160i ABS'), 'Trắng Đen', '#f8fafc', 0, 4, 'HND-SH16-WHT', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Honda SH 160i ABS'), 'Xám Xi Măng Thể Thao', '#475569', 2500000, 2, 'HND-SH16-GRY', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Grande Hybrid'), 'Trắng Ngọc Trai', '#f8fafc', 0, 8, 'YMH-GRD-WHT', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha Grande Hybrid'), 'Hồng Ánh Đồng', '#db2777', 600000, 5, 'YMH-GRD-PNK', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha NVX 155 VVA'), 'Xanh Đen', '#1d4ed8', 0, 6, 'YMH-NVX-BLU', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Yamaha NVX 155 VVA'), 'Đen Xám', '#1f2937', 500000, 4, 'YMH-NVX-BLK', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Suzuki Burgman Street 125'), 'Xám Mờ', '#4b5563', 0, 5, 'SZK-BRG-GRY', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'Suzuki Burgman Street 125'), 'Trắng Bạc', '#e2e8f0', 0, 4, 'SZK-BRG-WHT', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'SYM Attila 125'), 'Kem Sữa', '#fef3c7', 0, 7, 'SYM-ATL-CRM', 0 UNION ALL
SELECT (SELECT id FROM vehicle WHERE name = 'SYM Attila 125'), 'Đen Bóng', '#0f172a', 300000, 6, 'SYM-ATL-BLK', 0;

INSERT INTO accessory (name, price)
VALUES
    ('Mũ bảo hiểm 3/4 chính hãng', 550000),
    ('Khóa đĩa chống trộm thép cao cấp', 350000),
    ('Áo mưa cánh dơi MotoShop', 180000),
    ('Thảm lót sàn cao su chống trượt', 220000);

INSERT INTO insurance_package (name, price)
VALUES
    ('Bảo hiểm TNDS bắt buộc (1 năm)', 66000),
    ('Bảo hiểm vật chất xe cơ bản (1 năm)', 450000),
    ('Bảo hiểm toàn diện mở rộng (2 năm)', 850000);

INSERT INTO promotion (code, type, promo_value, valid_from, valid_to, active, max_uses, used_count)
VALUES
    ('TET2026', 'FIXED', 1000000, '2026-01-01', '2027-12-31', TRUE, 500, 0),
    ('GIAM5PT', 'PERCENT', 5, '2026-01-01', '2027-12-31', TRUE, 1000, 0),
    ('EXPIRED2024', 'FIXED', 500000, '2024-01-01', '2024-12-31', FALSE, 100, 0);
