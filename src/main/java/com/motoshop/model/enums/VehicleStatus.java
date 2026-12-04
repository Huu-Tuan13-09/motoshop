package com.motoshop.model.enums;

/**
 * Trang thai hien thi cua mau xe.
 */
public enum VehicleStatus {
    DRAFT("Nháp"),
    ACTIVE("Đang bán"),
    HIDDEN("Đã ẩn"),
    DISCONTINUED("Ngừng kinh doanh");

    private final String displayName;

    VehicleStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
