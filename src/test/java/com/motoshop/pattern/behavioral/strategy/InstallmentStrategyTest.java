package com.motoshop.pattern.behavioral.strategy;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern Strategy ({@link InstallmentStrategy} va 3 chien luoc tinh tra gop),
 * doi chieu so lieu voi vi du tinh tay.
 */
class InstallmentStrategyTest {

    @Test
    void flatRateMatchesHandCalculatedExampleAndPrincipalSumEqualsP() {
        // Vi du tinh tay: P = 24.000.000, n = 12 thang, r = 12%/nam (0.12)
        // Tong lai = 24.000.000 * 0.12 * 12 / 12 = 2.880.000
        // Goc moi thang = 2.000.000; Lai moi thang = 240.000 -> Tra moi thang = 2.240.000
        // Tong phai tra = 26.880.000
        InstallmentStrategy strategy = new FlatRateInstallment();
        BigDecimal principal = new BigDecimal("24000000");

        InstallmentPlan plan = strategy.calculate(principal, 12, 0.12);

        assertEquals(12, plan.schedule().size());
        assertEquals(0, new BigDecimal("2240000").compareTo(plan.monthlyPayment()));
        assertEquals(0, new BigDecimal("2880000").compareTo(plan.totalInterest()));
        assertEquals(0, new BigDecimal("26880000").compareTo(plan.totalPayment()));
        assertEquals(0, principal.compareTo(plan.totalPrincipalPaid()));
        assertEquals(0, BigDecimal.ZERO.compareTo(plan.schedule().get(11).closingBalance()));
    }

    @Test
    void reducingBalanceMatchesHandCalculatedPmtAndPrincipalSumEqualsP() {
        // Vi du tinh tay: P = 30.000.000, n = 12 thang, r = 12%/nam -> i = 1%/thang (0.01)
        // PMT = 30.000.000 * 0.01 / (1 - 1.01^-12) = 2.665.464
        // Ky 1: Lai = 300.000, Goc = 2.365.464, Du no cuoi ky = 27.634.536
        // Ky 2: Lai = 276.345, Goc = 2.389.119
        InstallmentStrategy strategy = new ReducingBalanceInstallment();
        BigDecimal principal = new BigDecimal("30000000");

        InstallmentPlan plan = strategy.calculate(principal, 12, 0.12);

        assertEquals(12, plan.schedule().size());
        assertEquals(0, new BigDecimal("2665464").compareTo(plan.monthlyPayment()));

        InstallmentPeriod p1 = plan.schedule().get(0);
        assertEquals(0, new BigDecimal("30000000").compareTo(p1.openingBalance()));
        assertEquals(0, new BigDecimal("300000").compareTo(p1.interestAmount()));
        assertEquals(0, new BigDecimal("2365464").compareTo(p1.principalAmount()));
        assertEquals(0, new BigDecimal("27634536").compareTo(p1.closingBalance()));

        InstallmentPeriod p2 = plan.schedule().get(1);
        assertEquals(0, new BigDecimal("276345").compareTo(p2.interestAmount()));
        assertEquals(0, new BigDecimal("2389119").compareTo(p2.principalAmount()));

        assertEquals(0, principal.compareTo(plan.totalPrincipalPaid()));
        assertEquals(0, BigDecimal.ZERO.compareTo(plan.schedule().get(11).closingBalance()));
        assertTrue(plan.totalInterest().compareTo(new BigDecimal("3600000")) < 0);
    }

    @Test
    void zeroInterestMatchesHandCalculatedExampleEvenWithRemainder() {
        // P = 25.000.000, n = 12 thang -> chia deu 2.083.333, ky cuoi dieu chinh sao cho tong goc = 25.000.000
        InstallmentStrategy strategy = new ZeroInterestPromoInstallment();
        BigDecimal principal = new BigDecimal("25000000");

        InstallmentPlan plan = strategy.calculate(principal, 12, 0.085);

        assertEquals(12, plan.schedule().size());
        assertEquals(0, BigDecimal.ZERO.compareTo(plan.totalInterest()));
        assertEquals(0, principal.compareTo(plan.totalPayment()));
        assertEquals(0, principal.compareTo(plan.totalPrincipalPaid()));
        assertEquals(0, new BigDecimal("2083333").compareTo(plan.monthlyPayment()));
        assertEquals(0, BigDecimal.ZERO.compareTo(plan.schedule().get(11).closingBalance()));
    }

    @Test
    void registrySelectsExpectedStrategyAndRejectsInvalidInputs() {
        InstallmentStrategyRegistry registry = new InstallmentStrategyRegistry();

        assertInstanceOf(FlatRateInstallment.class, registry.getStrategy(InstallmentStrategyType.FLAT_RATE));
        assertInstanceOf(ReducingBalanceInstallment.class, registry.getStrategy(InstallmentStrategyType.REDUCING_BALANCE));
        assertInstanceOf(ZeroInterestPromoInstallment.class, registry.getStrategy(InstallmentStrategyType.ZERO_INTEREST));

        assertThrows(IllegalArgumentException.class, () -> registry.getStrategy(null));
        InstallmentStrategy flat = registry.getStrategy(InstallmentStrategyType.FLAT_RATE);
        assertThrows(IllegalArgumentException.class, () -> flat.calculate(BigDecimal.ZERO, 12, 0.1));
        assertThrows(IllegalArgumentException.class, () -> flat.calculate(new BigDecimal("10000000"), 0, 0.1));
        assertThrows(IllegalArgumentException.class, () -> flat.calculate(new BigDecimal("10000000"), 12, -0.05));
    }
}
