package com.motoshop.dto;

import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import java.math.BigDecimal;

/**
 * Dong du lieu bang danh sach xe trong trang quan tri.
 */
public record AdminVehicleRowDto(
        Long id,
        String name,
        VehicleType vehicleType,
        String vehicleTypeLabel,
        String brandName,
        String categoryName,
        BigDecimal basePrice,
        VehicleStatus status,
        String statusLabel,
        int variantCount,
        int totalStock
) {
}
