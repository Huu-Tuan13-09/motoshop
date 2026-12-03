package com.motoshop.pattern.behavioral.strategy;

import java.math.BigDecimal;

/**
 * <h3>Design Pattern: Strategy (Behavioral)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Khách hàng mua xe trả góp có thể chọn nhiều phương thức tính lãi
 * khác nhau (lãi phẳng, dư nợ giảm dần theo niên kim, hoặc chương trình ưu đãi 0%).
 * Cần cho phép hoán đổi thuật toán tính toán lúc chạy mà không phải viết chuỗi {@code if/else}
 * trong Service hay Controller.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code InstallmentStrategy}: Strategy interface định nghĩa phương thức
 *   {@link #calculate(BigDecimal, int, double)}.</li>
 *   <li>{@link FlatRateInstallment}, {@link ReducingBalanceInstallment},
 *   {@link ZeroInterestPromoInstallment}: ConcreteStrategy cài đặt từng công thức tính trả góp.</li>
 *   <li>{@link InstallmentStrategyRegistry}: Chọn và cung cấp chiến lược phù hợp theo
 *   {@link InstallmentStrategyType}.</li>
 * </ul>
 */
public interface InstallmentStrategy {

    InstallmentPlan calculate(BigDecimal principal, int months, double annualRate);
}
