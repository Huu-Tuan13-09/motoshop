package com.motoshop.pattern.behavioral.strategy;

import java.math.BigDecimal;
import java.util.List;

/**
 * Ket qua tinh toan ke hoach tra gop va lich tra no tung ky.
 */
public record InstallmentPlan(
        String strategyName,
        BigDecimal principal,
        int months,
        double annualRate,
        BigDecimal monthlyPayment,
        BigDecimal totalInterest,
        BigDecimal totalPayment,
        List<InstallmentPeriod> schedule
) {
    public BigDecimal totalPrincipalPaid() {
        return schedule.stream()
                .map(InstallmentPeriod::principalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
