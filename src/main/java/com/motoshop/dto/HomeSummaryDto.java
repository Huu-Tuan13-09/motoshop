package com.motoshop.dto;

import java.math.BigDecimal;
import java.util.List;

/**
 * Du lieu tom tat hien thi tren trang chu.
 */
public record HomeSummaryDto(
                long totalActiveVehicles,
                long motorbikeCount,
                long scooterCount,
                long brandCount,
                List<VehicleCardDto> featuredVehicles) {
        public record VehicleCardDto(
                        Long id,
                        String name,
                        String brandName,
                        String vehicleTypeLabel,
                        BigDecimal basePrice,
                        Integer engineCc,
                        String imageUrl) {
        }
}
