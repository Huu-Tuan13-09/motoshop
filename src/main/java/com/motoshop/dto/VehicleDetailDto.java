package com.motoshop.dto;

import com.motoshop.model.enums.VehicleStatus;
import com.motoshop.model.enums.VehicleType;
import java.math.BigDecimal;
import java.util.List;

/**
 * Thong tin chi tiet day du cua mot mau xe (dung cho trang chi tiet va so sanh).
 */
public record VehicleDetailDto(
        Long id,
        String name,
        VehicleType vehicleType,
        String vehicleTypeLabel,
        Long brandId,
        String brandName,
        Long categoryId,
        String categoryName,
        BigDecimal basePrice,
        Integer engineCc,
        String fuelConsumption,
        Integer weight,
        Integer seatHeight,
        String imageUrl,
        String description,
        VehicleStatus status,
        Integer gearCount,
        String clutchType,
        Double trunkCapacity,
        Boolean smartKey,
        List<VehicleVariantDto> variants
) {
    public int totalStock() {
        return variants.stream().mapToInt(v -> v.stockQty() != null ? v.stockQty() : 0).sum();
    }
}
