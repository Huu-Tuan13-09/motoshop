package com.motoshop.pattern.creational.singleton;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * <h3>Design Pattern: Singleton (Creational)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Trong toàn bộ hệ thống MotoShop, nhiều module (tính giá lăn bánh,
 * kiểm tra tiền đặt cọc, tính lãi suất trả góp) cùng cần các thông số cấu hình chung của cửa hàng.
 * Nếu mỗi nơi tự khởi tạo hoặc đọc rời rạc sẽ dễ sai lệch số liệu khi tính tiền.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code ShopConfig}: Lớp Singleton giữ một thể hiện duy nhất trong bộ nhớ, cài đặt bằng
 *   kỹ thuật Bill Pugh static inner {@code Holder} đảm bảo khởi tạo lười (lazy) và an toàn đa luồng,
 *   constructor {@code private}, truy cập qua {@link #getInstance()}.</li>
 *   <li>{@code ShopConfigProperties} (trong package {@code config}): Lớp cầu nối Spring Boot đọc giá trị
 *   từ {@code application.properties} và nạp vào {@code ShopConfig.getInstance()} khi ứng dụng khởi động.</li>
 * </ul>
 */
public final class ShopConfig {

    private volatile BigDecimal vatRate;
    private volatile BigDecimal depositPercent;
    private volatile BigDecimal defaultInterestRate;
    private final Map<String, BigDecimal> registrationFeeByProvince = new ConcurrentHashMap<>();

    private ShopConfig() {
        this.vatRate = new BigDecimal("0.10");
        this.depositPercent = new BigDecimal("0.10");
        this.defaultInterestRate = new BigDecimal("0.085");
        this.registrationFeeByProvince.put("HA_NOI", new BigDecimal("0.05"));
        this.registrationFeeByProvince.put("TP_HCM", new BigDecimal("0.05"));
        this.registrationFeeByProvince.put("DA_NANG", new BigDecimal("0.02"));
        this.registrationFeeByProvince.put("HAI_PHONG", new BigDecimal("0.02"));
        this.registrationFeeByProvince.put("CAN_THO", new BigDecimal("0.02"));
        this.registrationFeeByProvince.put("KHAC", new BigDecimal("0.02"));
    }

    private static final class Holder {
        private static final ShopConfig INSTANCE = new ShopConfig();
    }

    /**
     * Tra ve the hien duy nhat cua {@link ShopConfig}.
     */
    public static ShopConfig getInstance() {
        return Holder.INSTANCE;
    }

    /**
     * Cap nhat thong so cau hinh tu {@code application.properties}.
     */
    public synchronized void configure(BigDecimal vatRate,
                                         BigDecimal depositPercent,
                                         BigDecimal defaultInterestRate,
                                         Map<String, BigDecimal> provinceRates) {
        if (vatRate != null) {
            this.vatRate = vatRate;
        }
        if (depositPercent != null) {
            this.depositPercent = depositPercent;
        }
        if (defaultInterestRate != null) {
            this.defaultInterestRate = defaultInterestRate;
        }
        if (provinceRates != null && !provinceRates.isEmpty()) {
            this.registrationFeeByProvince.clear();
            provinceRates.forEach((k, v) -> {
                if (k != null && v != null) {
                    this.registrationFeeByProvince.put(k.trim().toUpperCase(), v);
                }
            });
            this.registrationFeeByProvince.putIfAbsent("KHAC", new BigDecimal("0.02"));
        }
    }

    public BigDecimal getVatRate() {
        return vatRate;
    }

    public BigDecimal getDepositPercent() {
        return depositPercent;
    }

    public BigDecimal getDefaultInterestRate() {
        return defaultInterestRate;
    }

    public Map<String, BigDecimal> getRegistrationFeeByProvince() {
        return Collections.unmodifiableMap(new LinkedHashMap<>(registrationFeeByProvince));
    }

    /**
     * Lay ty le le phi truoc ba theo ma tinh/thanh, mac dinh lay muc {@code KHAC} neu khong khop.
     */
    public BigDecimal getRegistrationFeeRate(String province) {
        if (province == null || province.isBlank()) {
            return registrationFeeByProvince.getOrDefault("KHAC", new BigDecimal("0.02"));
        }
        String key = province.trim().toUpperCase();
        return registrationFeeByProvince.getOrDefault(
                key,
                registrationFeeByProvince.getOrDefault("KHAC", new BigDecimal("0.02"))
        );
    }
}
