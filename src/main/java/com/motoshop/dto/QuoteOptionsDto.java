package com.motoshop.dto;

import com.motoshop.pattern.behavioral.strategy.InstallmentStrategyType;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * Danh sach lua chon hien thi tren form tinh gia lan banh va tra gop.
 */
public record QuoteOptionsDto(
        List<VehicleSummaryDto> vehicles,
        List<VehicleVariantDto> variantsOfSelectedVehicle,
        List<AccessoryOptionDto> accessories,
        List<InsuranceOptionDto> insurancePackages,
        Map<String, String> provinces,
        InstallmentStrategyType[] installmentTypes
) {
    public record AccessoryOptionDto(Long id, String name, BigDecimal price) {
    }

    public record InsuranceOptionDto(Long id, String name, BigDecimal price) {
    }
}
