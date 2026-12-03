package com.motoshop.pattern.structural.decorator;

import com.motoshop.model.entity.Accessory;
import com.motoshop.model.entity.InsurancePackage;
import com.motoshop.model.entity.Motorbike;
import com.motoshop.model.entity.Promotion;
import com.motoshop.model.entity.VehicleVariant;
import com.motoshop.model.enums.PromotionType;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Decorator ({@link PriceComponent} va cac lop Decorator gia lan banh).
 */
class RollingPriceDecoratorTest {

    @Test
    void decoratorsCalculateHandComputedTotalAndFullBreakdown() {
        // Gia xe 40.000.000 + chenh lech mau 1.000.000 = 41.000.000
        VehicleVariant variant = sampleVariant(new BigDecimal("40000000"), new BigDecimal("1000000"));
        List<Accessory> accessories = List.of(
                accessory("Mũ bảo hiểm 3/4", new BigDecimal("550000")),
                accessory("Khóa đĩa", new BigDecimal("350000"))
        );
        InsurancePackage insurance = insurance("Bảo hiểm cơ bản", new BigDecimal("450000"));
        Promotion fixedPromo = promotion("TET2026", PromotionType.FIXED, new BigDecimal("1000000"), true);

        // Tinh tay:
        // Base = 41.000.000
        // Le phi HA_NOI (5%) = 2.050.000
        // Phu kien = 550.000 + 350.000 = 900.000
        // Bao hiem = 450.000
        // Khuyen mai = -1.000.000
        // Tong = 43.400.000
        PriceComponent price = new BaseVehiclePrice(variant);
        price = new RegistrationFeeDecorator(price, "HA_NOI");
        price = new AccessoryDecorator(price, accessories);
        price = new InsuranceDecorator(price, insurance);
        price = new PromotionDecorator(price, fixedPromo, LocalDate.of(2026, 6, 1));

        assertEquals(0, new BigDecimal("43400000").compareTo(price.getPrice()));
        List<PriceLine> breakdown = price.getBreakdown();
        assertEquals(6, breakdown.size());
        BigDecimal sumBreakdown = breakdown.stream()
                .map(PriceLine::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, price.getPrice().compareTo(sumBreakdown));
    }

    @Test
    void percentPromotionAppliesOnVehicleBasePrice() {
        VehicleVariant variant = sampleVariant(new BigDecimal("40000000"), new BigDecimal("1000000"));
        Promotion percentPromo = promotion("GIAM5PT", PromotionType.PERCENT, new BigDecimal("5"), true);

        // 41.000.000 + 2% (DA_NANG = 820.000) - 5% (2.050.000) = 39.770.000
        PriceComponent price = new BaseVehiclePrice(variant);
        price = new RegistrationFeeDecorator(price, "DA_NANG");
        price = new PromotionDecorator(price, percentPromo, LocalDate.of(2026, 6, 1));

        assertEquals(0, new BigDecimal("39770000").compareTo(price.getPrice()));
    }

    @Test
    void differentWrappingOrdersProduceSameTotal() {
        VehicleVariant variant = sampleVariant(new BigDecimal("40000000"), new BigDecimal("1000000"));
        List<Accessory> accessories = List.of(
                accessory("Mũ bảo hiểm 3/4", new BigDecimal("550000")),
                accessory("Khóa đĩa", new BigDecimal("350000"))
        );
        InsurancePackage insurance = insurance("Bảo hiểm cơ bản", new BigDecimal("450000"));
        Promotion percentPromo = promotion("GIAM5PT", PromotionType.PERCENT, new BigDecimal("5"), true);
        LocalDate refDate = LocalDate.of(2026, 6, 1);

        // Thu tu 1: Registration -> Accessory -> Insurance -> Promotion
        PriceComponent order1 = new PromotionDecorator(
                new InsuranceDecorator(
                        new AccessoryDecorator(
                                new RegistrationFeeDecorator(new BaseVehiclePrice(variant), "TP_HCM"),
                                accessories),
                        insurance),
                percentPromo, refDate);

        // Thu tu 2: Promotion -> Insurance -> Accessory -> Registration
        PriceComponent order2 = new RegistrationFeeDecorator(
                new AccessoryDecorator(
                        new InsuranceDecorator(
                                new PromotionDecorator(new BaseVehiclePrice(variant), percentPromo, refDate),
                                insurance),
                        accessories),
                "TP_HCM");

        // Thu tu 3: Accessory -> Promotion -> Registration -> Insurance
        PriceComponent order3 = new InsuranceDecorator(
                new RegistrationFeeDecorator(
                        new PromotionDecorator(
                                new AccessoryDecorator(new BaseVehiclePrice(variant), accessories),
                                percentPromo, refDate),
                        "TP_HCM"),
                insurance);

        BigDecimal expected = new BigDecimal("42350000"); // 41M + 2.05M + 900k + 450k - 2.05M
        assertEquals(0, expected.compareTo(order1.getPrice()));
        assertEquals(0, order1.getPrice().compareTo(order2.getPrice()));
        assertEquals(0, order1.getPrice().compareTo(order3.getPrice()));
        assertEquals(6, order2.getBreakdown().size());
    }

    @Test
    void inactiveOrExpiredPromotionAddsZeroDiscount() {
        PriceComponent base = new BaseVehiclePrice("Xe mẫu", new BigDecimal("20000000"), BigDecimal.ZERO);
        Promotion inactive = promotion("OFF", PromotionType.FIXED, new BigDecimal("1000000"), false);

        PriceComponent decorated = new PromotionDecorator(base, inactive, LocalDate.of(2026, 6, 1));
        assertEquals(0, new BigDecimal("20000000").compareTo(decorated.getPrice()));
        assertEquals(1, decorated.getBreakdown().size());
    }

    private VehicleVariant sampleVariant(BigDecimal basePrice, BigDecimal adjustment) {
        Motorbike bike = new Motorbike();
        bike.setName("Honda Test");
        bike.setBasePrice(basePrice);
        VehicleVariant variant = new VehicleVariant();
        variant.setVehicle(bike);
        variant.setColorName("Đỏ");
        variant.setPriceAdjustment(adjustment);
        return variant;
    }

    private Accessory accessory(String name, BigDecimal price) {
        Accessory a = new Accessory();
        a.setName(name);
        a.setPrice(price);
        return a;
    }

    private InsurancePackage insurance(String name, BigDecimal price) {
        InsurancePackage ins = new InsurancePackage();
        ins.setName(name);
        ins.setPrice(price);
        return ins;
    }

    private Promotion promotion(String code, PromotionType type, BigDecimal value, boolean active) {
        Promotion p = new Promotion();
        p.setCode(code);
        p.setType(type);
        p.setPromoValue(value);
        p.setValidFrom(LocalDate.of(2026, 1, 1));
        p.setValidTo(LocalDate.of(2027, 12, 31));
        p.setActive(active);
        return p;
    }
}
