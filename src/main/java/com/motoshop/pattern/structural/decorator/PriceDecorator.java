package com.motoshop.pattern.structural.decorator;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Lop Decorator truu tuong boc mot {@link PriceComponent}.
 */
public abstract class PriceDecorator implements PriceComponent {

    protected final PriceComponent wrapped;

    protected PriceDecorator(PriceComponent wrapped) {
        this.wrapped = Objects.requireNonNull(wrapped, "PriceComponent được bọc không được null");
    }

    @Override
    public BigDecimal getVehicleBasePrice() {
        return wrapped.getVehicleBasePrice();
    }
}
