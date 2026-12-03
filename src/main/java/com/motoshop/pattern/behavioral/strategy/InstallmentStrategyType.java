package com.motoshop.pattern.behavioral.strategy;

/**
 * Cac loai phuong thuc tinh tra gop ho tro trong he thong.
 */
public enum InstallmentStrategyType {
    REDUCING_BALANCE("Dư nợ giảm dần (niên kim)"),
    FLAT_RATE("Lãi phẳng (cố định trên dư nợ gốc)"),
    ZERO_INTEREST("Ưu đãi 0% lãi suất");

    private final String displayName;

    InstallmentStrategyType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
