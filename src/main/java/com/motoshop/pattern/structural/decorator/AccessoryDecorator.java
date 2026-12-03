package com.motoshop.pattern.structural.decorator;

import com.motoshop.model.entity.Accessory;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Decorator cong chi phi cac phu kien mua kem xe.
 */
public class AccessoryDecorator extends PriceDecorator {

    private final List<Accessory> accessories;

    public AccessoryDecorator(PriceComponent wrapped, List<Accessory> accessories) {
        super(wrapped);
        this.accessories = accessories == null ? List.of() : List.copyOf(accessories);
    }

    @Override
    public BigDecimal getPrice() {
        BigDecimal total = wrapped.getPrice();
        for (Accessory accessory : accessories) {
            if (accessory != null && accessory.getPrice() != null) {
                total = total.add(accessory.getPrice());
            }
        }
        return total;
    }

    @Override
    public List<PriceLine> getBreakdown() {
        List<PriceLine> lines = new ArrayList<>(wrapped.getBreakdown());
        for (Accessory accessory : accessories) {
            if (accessory != null && accessory.getPrice() != null) {
                lines.add(new PriceLine("Phụ kiện: " + accessory.getName(), accessory.getPrice()));
            }
        }
        return Collections.unmodifiableList(lines);
    }
}
