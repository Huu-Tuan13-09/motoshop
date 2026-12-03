package com.motoshop.pattern.behavioral.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Chien luoc tinh tra gop theo du no giam dan (nien kim - PMT):
 * PMT = P * i / (1 - (1 + i)^(-n)), voi i = r / 12.
 */
public class ReducingBalanceInstallment extends AbstractInstallmentStrategy {

    @Override
    public InstallmentPlan calculate(BigDecimal principal, int months, double annualRate) {
        validateInputs(principal, months, annualRate);

        if (annualRate == 0.0) {
            return buildEqualPrincipalPlan(
                    "Dư nợ giảm dần (niên kim)",
                    principal,
                    months,
                    0.0,
                    BigDecimal.ZERO
            );
        }

        BigDecimal roundedPrincipal = principal.setScale(0, RoundingMode.HALF_UP);
        double monthlyRate = annualRate / 12.0;
        double denominator = 1.0 - Math.pow(1.0 + monthlyRate, -months);
        double pmtDouble = roundedPrincipal.doubleValue() * monthlyRate / denominator;
        BigDecimal standardPmt = BigDecimal.valueOf(pmtDouble).setScale(0, RoundingMode.HALF_UP);
        BigDecimal monthlyRateBd = BigDecimal.valueOf(monthlyRate);

        List<InstallmentPeriod> schedule = new ArrayList<>(months);
        BigDecimal remaining = roundedPrincipal;
        BigDecimal totalInterest = BigDecimal.ZERO;
        BigDecimal totalPayment = BigDecimal.ZERO;

        for (int period = 1; period <= months; period++) {
            BigDecimal interest = remaining.multiply(monthlyRateBd).setScale(0, RoundingMode.HALF_UP);
            boolean isLast = (period == months);
            BigDecimal periodPrincipal = isLast
                    ? remaining
                    : standardPmt.subtract(interest).min(remaining).max(BigDecimal.ZERO);
            BigDecimal periodTotal = isLast ? periodPrincipal.add(interest) : standardPmt;
            BigDecimal closing = remaining.subtract(periodPrincipal);

            schedule.add(new InstallmentPeriod(
                    period, remaining, periodPrincipal, interest, periodTotal, closing
            ));
            remaining = closing;
            totalInterest = totalInterest.add(interest);
            totalPayment = totalPayment.add(periodTotal);
        }

        return new InstallmentPlan(
                "Dư nợ giảm dần (niên kim)",
                roundedPrincipal,
                months,
                annualRate,
                standardPmt,
                totalInterest,
                totalPayment,
                Collections.unmodifiableList(schedule)
        );
    }
}
