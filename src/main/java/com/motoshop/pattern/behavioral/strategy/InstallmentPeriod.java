package com.motoshop.pattern.behavioral.strategy;

import java.math.BigDecimal;

/**
 * Chi tiet mot ky thanh toan trong lich tra gop.
 */
public record InstallmentPeriod(
        int period,
        BigDecimal openingBalance,
        BigDecimal principalAmount,
        BigDecimal interestAmount,
        BigDecimal totalAmount,
        BigDecimal closingBalance
) {
}
