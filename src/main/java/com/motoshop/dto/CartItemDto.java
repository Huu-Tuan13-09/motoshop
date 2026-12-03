package com.motoshop.dto;

import java.io.Serializable;
import java.math.BigDecimal;

/**
 * Mot dong san pham trong gio hang luu session.
 */
public record CartItemDto(
        Long variantId,
        Long vehicleId,
        String vehicleName,
        String colorName,
        String colorHex,
        String sku,
        BigDecimal unitPrice,
        int quantity,
        int availableStock,
        String imageUrl
) implements Serializable {
    public BigDecimal lineTotal() {
        return unitPrice.multiply(BigDecimal.valueOf(quantity));
    }
}
