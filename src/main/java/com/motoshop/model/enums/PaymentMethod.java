package com.motoshop.model.enums;

/**
 * Phuong thuc thanh toan.
 */
public enum PaymentMethod {
    VNPAY("VNPay"),
    MOMO("Ví MoMo"),
    BANK_TRANSFER("Chuyển khoản ngân hàng"),
    CASH_AT_STORE("Thanh toán tại cửa hàng");

    private final String displayName;

    PaymentMethod(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
