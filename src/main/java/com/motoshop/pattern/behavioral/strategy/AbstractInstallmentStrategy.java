package com.motoshop.pattern.behavioral.strategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Lop co so dung chung kiem tra dau vao va dung lich tra gop cho cac ConcreteStrategy.
 */
abstract class AbstractInstallmentStrategy implements InstallmentStrategy {

    protected void validateInputs(BigDecimal principal, int months, double annualRate) {
        if (principal == null || principal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Số tiền vay (P) phải lớn hơn 0");
        }
        if (months <= 0) {
            throw new IllegalArgumentException("Kỳ hạn trả góp phải lớn hơn 0 tháng");
        }
        if (annualRate < 0) {
            throw new IllegalArgumentException("Lãi suất năm không được âm");
        }
    }

    protected InstallmentPlan buildEqualPrincipalPlan(String strategyName,
                                                      BigDecimal principal,
                                                      int months,
                                                      double effectiveAnnualRate,
                                                      BigDecimal totalInterest) {
        BigDecimal roundedPrincipal = principal.setScale(0, RoundingMode.HALF_UP);
        BigDecimal roundedTotalInterest = totalInterest.setScale(0, RoundingMode.HALF_UP);
        BigDecimal monthsBd = BigDecimal.valueOf(months);

        BigDecimal basePrincipalPerMonth = roundedPrincipal.divide(monthsBd, 0, RoundingMode.HALF_UP);
        BigDecimal baseInterestPerMonth = roundedTotalInterest.divide(monthsBd, 0, RoundingMode.HALF_UP);

        List<InstallmentPeriod> schedule = new ArrayList<>(months);
        BigDecimal remaining = roundedPrincipal;
        BigDecimal interestPaid = BigDecimal.ZERO;

        for (int period = 1; period <= months; period++) {
            boolean isLast = (period == months);
            BigDecimal periodPrincipal = isLast ? remaining : basePrincipalPerMonth.min(remaining);
            BigDecimal periodInterest = isLast
                    ? roundedTotalInterest.subtract(interestPaid).max(BigDecimal.ZERO)
                    : baseInterestPerMonth;
            BigDecimal periodTotal = periodPrincipal.add(periodInterest);
            BigDecimal closing = remaining.subtract(periodPrincipal);

            schedule.add(new InstallmentPeriod(
                    period, remaining, periodPrincipal, periodInterest, periodTotal, closing
            ));
            remaining = closing;
            interestPaid = interestPaid.add(periodInterest);
        }

        BigDecimal firstMonthly = schedule.get(0).totalAmount();
        BigDecimal totalPayment = roundedPrincipal.add(roundedTotalInterest);
        return new InstallmentPlan(
                strategyName,
                roundedPrincipal,
                months,
                effectiveAnnualRate,
                firstMonthly,
                roundedTotalInterest,
                totalPayment,
                Collections.unmodifiableList(schedule)
        );
    }
}
