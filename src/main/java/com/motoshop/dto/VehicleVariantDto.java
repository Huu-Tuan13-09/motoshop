package com.motoshop.dto;

import java.math.BigDecimal;

/**
 * Thong tin phien ban mau sac va gia thuc te cua xe.
 */
public record VehicleVariantDto(
        Long id,
        String colorName,
        String colorHex,
        BigDecimal priceAdjustment,
        BigDecimal effectivePrice,
        Integer stockQty,
        String sku
) {
}
