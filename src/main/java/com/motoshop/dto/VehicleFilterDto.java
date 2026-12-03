package com.motoshop.dto;

import com.motoshop.model.enums.VehicleType;
import java.math.BigDecimal;

/**
 * Dieu kien loc va tim kiem xe tren trang catalog.
 */
public record VehicleFilterDto(
        String keyword,
        VehicleType vehicleType,
        Long brandId,
        Long categoryId,
        BigDecimal minPrice,
        BigDecimal maxPrice,
        Integer minCc,
        Integer maxCc,
        String color
) {
    public static VehicleFilterDto empty() {
        return new VehicleFilterDto(null, null, null, null, null, null, null, null, null);
    }

    public VehicleFilterDto normalized() {
        return new VehicleFilterDto(
                normalizeText(keyword),
                vehicleType,
                brandId,
                categoryId,
                minPrice,
                maxPrice,
                minCc,
                maxCc,
                normalizeText(color)
        );
    }

    private static String normalizeText(String s) {
        if (s == null) {
            return null;
        }
        String trimmed = s.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
