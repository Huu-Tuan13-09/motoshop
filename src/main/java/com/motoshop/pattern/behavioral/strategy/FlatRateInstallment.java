package com.motoshop.pattern.behavioral.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Chien luoc tinh tra gop theo lai phang:
 * Moi thang = (P + P * r * n / 12) / n.
 */
public class FlatRateInstallment extends AbstractInstallmentStrategy {

    @Override
    public InstallmentPlan calculate(BigDecimal principal, int months, double annualRate) {
        validateInputs(principal, months, annualRate);

        BigDecimal totalInterest = principal
                .multiply(BigDecimal.valueOf(annualRate))
                .multiply(BigDecimal.valueOf(months))
                .divide(BigDecimal.valueOf(12), 0, RoundingMode.HALF_UP);

        return buildEqualPrincipalPlan(
                "Lãi phẳng (trên dư nợ gốc)",
                principal,
                months,
                annualRate,
                totalInterest
        );
    }
}
