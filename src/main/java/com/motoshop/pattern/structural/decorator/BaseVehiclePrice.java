package com.motoshop.pattern.structural.decorator;

import com.motoshop.model.entity.VehicleVariant;
import java.math.BigDecimal;
import java.util.List;

/**
 * Thanh phan goc trong Decorator: gia niem yet xe cong chenh lech phien ban mau sac.
 */
public class BaseVehiclePrice implements PriceComponent {

    private final String label;
    private final BigDecimal vehiclePrice;

    public BaseVehiclePrice(VehicleVariant variant) {
        if (variant == null || variant.getVehicle() == null) {
            throw new IllegalArgumentException("Phiên bản xe không hợp lệ");
        }
        BigDecimal base = variant.getVehicle().getBasePrice() != null
                ? variant.getVehicle().getBasePrice() : BigDecimal.ZERO;
        BigDecimal adj = variant.getPriceAdjustment() != null
                ? variant.getPriceAdjustment() : BigDecimal.ZERO;
        this.vehiclePrice = base.add(adj);
        this.label = "Giá xe (" + variant.getVehicle().getName() + " - " + variant.getColorName() + ")";
    }

    public BaseVehiclePrice(String label, BigDecimal basePrice, BigDecimal priceAdjustment) {
        BigDecimal base = basePrice != null ? basePrice : BigDecimal.ZERO;
        BigDecimal adj = priceAdjustment != null ? priceAdjustment : BigDecimal.ZERO;
        this.vehiclePrice = base.add(adj);
        this.label = label != null && !label.isBlank() ? label : "Giá xe";
    }

    @Override
    public BigDecimal getPrice() {
        return vehiclePrice;
    }

    @Override
    public BigDecimal getVehicleBasePrice() {
        return vehiclePrice;
    }

    @Override
    public List<PriceLine> getBreakdown() {
        return List.of(new PriceLine(label, vehiclePrice));
    }
}
