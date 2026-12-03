package com.motoshop.model.enums;

/**
 * Loai xe may: xe so hoac xe tay ga.
 */
public enum VehicleType {
    MOTORBIKE("Xe số"),
    SCOOTER("Xe ga");

    private final String displayName;

    VehicleType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
