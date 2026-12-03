package com.motoshop.pattern.structural.decorator;

import com.motoshop.pattern.creational.singleton.ShopConfig;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Decorator cong le phi truoc ba / dang ky xe theo tinh thanh lay tu Singleton {@link ShopConfig}.
 */
public class RegistrationFeeDecorator extends PriceDecorator {

    private final String provinceCode;
    private final BigDecimal rate;

    public RegistrationFeeDecorator(PriceComponent wrapped, String provinceCode) {
        super(wrapped);
        this.provinceCode = (provinceCode == null || provinceCode.isBlank()) ? "KHAC" : provinceCode.trim().toUpperCase();
        this.rate = ShopConfig.getInstance().getRegistrationFeeRate(this.provinceCode);
    }

    private BigDecimal computeFee() {
        return getVehicleBasePrice().multiply(rate).setScale(0, RoundingMode.HALF_UP);
    }

    @Override
    public BigDecimal getPrice() {
        return wrapped.getPrice().add(computeFee());
    }

    @Override
    public List<PriceLine> getBreakdown() {
        List<PriceLine> lines = new ArrayList<>(wrapped.getBreakdown());
        BigDecimal percentDisplay = rate.multiply(new BigDecimal("100")).stripTrailingZeros();
        lines.add(new PriceLine(
                "Lệ phí trước bạ (" + provinceCode + " - " + percentDisplay.toPlainString() + "%)",
                computeFee()
        ));
        return Collections.unmodifiableList(lines);
    }
}
