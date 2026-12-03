package com.motoshop.dto;

import com.motoshop.model.enums.VehicleStatus;
import java.math.BigDecimal;

/**
 * Dong du lieu ton kho va gia/trang thai xe trong man hinh Admin Stock.
 */
public record AdminStockRowDto(
        Long variantId,
        Long vehicleId,
        String vehicleName,
        String sku,
        String colorName,
        BigDecimal basePrice,
        BigDecimal priceAdjustment,
        Integer stockQty,
        VehicleStatus vehicleStatus,
        String vehicleStatusLabel,
        boolean lowStock
) {
}
