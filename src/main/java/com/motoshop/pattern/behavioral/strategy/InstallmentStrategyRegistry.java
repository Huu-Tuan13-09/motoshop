package com.motoshop.pattern.behavioral.strategy;

import java.util.EnumMap;
import java.util.Map;

/**
 * Chon {@link InstallmentStrategy} tuong ung theo {@link InstallmentStrategyType}.
 */
public class InstallmentStrategyRegistry {

    private final Map<InstallmentStrategyType, InstallmentStrategy> strategies =
            new EnumMap<>(InstallmentStrategyType.class);

    public InstallmentStrategyRegistry() {
        strategies.put(InstallmentStrategyType.FLAT_RATE, new FlatRateInstallment());
        strategies.put(InstallmentStrategyType.REDUCING_BALANCE, new ReducingBalanceInstallment());
        strategies.put(InstallmentStrategyType.ZERO_INTEREST, new ZeroInterestPromoInstallment());
    }

    public InstallmentStrategy getStrategy(InstallmentStrategyType type) {
        if (type == null || !strategies.containsKey(type)) {
            throw new IllegalArgumentException("Phương thức tính trả góp không hợp lệ: " + type);
        }
        return strategies.get(type);
    }
}
