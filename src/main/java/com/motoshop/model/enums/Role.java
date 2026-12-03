package com.motoshop.model.enums;

/**
 * Vai tro nguoi dung trong he thong MotoShop.
 */
public enum Role {
    GUEST("Khách vãng lai"),
    CUSTOMER("Khách hàng"),
    STAFF("Nhân viên bán hàng"),
    ADMIN("Quản trị viên");

    private final String displayName;

    Role(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
