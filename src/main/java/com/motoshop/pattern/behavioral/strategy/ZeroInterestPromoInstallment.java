package com.motoshop.pattern.behavioral.strategy;

import java.math.BigDecimal;

/**
 * Chien luoc tinh tra gop uu dai 0% lai suat: chia deu P cho n thang.
 */
public class ZeroInterestPromoInstallment extends AbstractInstallmentStrategy {

    @Override
    public InstallmentPlan calculate(BigDecimal principal, int months, double annualRate) {
        validateInputs(principal, months, annualRate);

        return buildEqualPrincipalPlan(
                "Ưu đãi 0% lãi suất",
                principal,
                months,
                0.0,
                BigDecimal.ZERO
        );
    }
}
