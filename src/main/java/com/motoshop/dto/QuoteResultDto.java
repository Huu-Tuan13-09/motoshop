package com.motoshop.dto;

import com.motoshop.pattern.behavioral.strategy.InstallmentPlan;
import com.motoshop.pattern.structural.decorator.PriceLine;
import java.math.BigDecimal;
import java.util.List;

/**
 * Ket qua tinh gia lan banh (Decorator) va ke hoach tra gop (Strategy).
 */
public record QuoteResultDto(
        VehicleDetailDto vehicle,
        VehicleVariantDto selectedVariant,
        String provinceLabel,
        List<PriceLine> priceBreakdown,
        BigDecimal rollingPrice,
        int downPaymentPercent,
        BigDecimal downPaymentAmount,
        BigDecimal loanPrincipal,
        InstallmentPlan installmentPlan,
        String promotionWarning
) {
}
