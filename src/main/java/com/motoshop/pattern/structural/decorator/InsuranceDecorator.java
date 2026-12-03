package com.motoshop.pattern.structural.decorator;

import com.motoshop.model.entity.InsurancePackage;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Decorator cong chi phi goi bao hiem xe may.
 */
public class InsuranceDecorator extends PriceDecorator {

    private final InsurancePackage insurancePackage;

    public InsuranceDecorator(PriceComponent wrapped, InsurancePackage insurancePackage) {
        super(wrapped);
        this.insurancePackage = insurancePackage;
    }

    @Override
    public BigDecimal getPrice() {
        if (insurancePackage == null || insurancePackage.getPrice() == null) {
            return wrapped.getPrice();
        }
        return wrapped.getPrice().add(insurancePackage.getPrice());
    }

    @Override
    public List<PriceLine> getBreakdown() {
        List<PriceLine> lines = new ArrayList<>(wrapped.getBreakdown());
        if (insurancePackage != null && insurancePackage.getPrice() != null) {
            lines.add(new PriceLine("Bảo hiểm: " + insurancePackage.getName(), insurancePackage.getPrice()));
        }
        return Collections.unmodifiableList(lines);
    }
}
