package com.motoshop.dto;

import com.motoshop.model.enums.VehicleType;
import java.math.BigDecimal;
import java.util.List;

/**
 * Thong tin tom tat mot mau xe tren danh sach catalog.
 */
public record VehicleSummaryDto(
        Long id,
        String name,
        String brandName,
        VehicleType vehicleType,
        String vehicleTypeLabel,
        BigDecimal basePrice,
        Integer engineCc,
        String imageUrl,
        int totalStock,
        List<String> colorNames
) {
}
