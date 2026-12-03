package com.motoshop.pattern.structural.decorator;

import com.motoshop.model.entity.Promotion;
import com.motoshop.model.enums.PromotionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Decorator tru khoan khuyen mai (co dinh hoac phan tram tren gia xe).
 */
public class PromotionDecorator extends PriceDecorator {

    private final Promotion promotion;
    private final LocalDate referenceDate;

    public PromotionDecorator(PriceComponent wrapped, Promotion promotion) {
        this(wrapped, promotion, LocalDate.now());
    }

    public PromotionDecorator(PriceComponent wrapped, Promotion promotion, LocalDate referenceDate) {
        super(wrapped);
        this.promotion = promotion;
        this.referenceDate = referenceDate != null ? referenceDate : LocalDate.now();
    }

    private boolean isApplicable() {
        if (promotion == null || !promotion.isActive() || promotion.getPromoValue() == null) {
            return false;
        }
        if (promotion.getValidFrom() != null && referenceDate.isBefore(promotion.getValidFrom())) {
            return false;
        }
        if (promotion.getValidTo() != null && referenceDate.isAfter(promotion.getValidTo())) {
            return false;
        }
        return true;
    }

    private BigDecimal computeDiscount() {
        if (!isApplicable()) {
            return BigDecimal.ZERO;
        }
        if (promotion.getType() == PromotionType.PERCENT) {
            return getVehicleBasePrice()
                    .multiply(promotion.getPromoValue())
                    .divide(new BigDecimal("100"), 0, RoundingMode.HALF_UP);
        }
        return promotion.getPromoValue().min(getVehicleBasePrice());
    }

    @Override
    public BigDecimal getPrice() {
        BigDecimal discounted = wrapped.getPrice().subtract(computeDiscount());
        return discounted.max(BigDecimal.ZERO);
    }

    @Override
    public List<PriceLine> getBreakdown() {
        List<PriceLine> lines = new ArrayList<>(wrapped.getBreakdown());
        BigDecimal discount = computeDiscount();
        if (discount.compareTo(BigDecimal.ZERO) > 0) {
            lines.add(new PriceLine("Khuyến mãi (" + promotion.getCode() + ")", discount.negate()));
        }
        return Collections.unmodifiableList(lines);
    }
}
