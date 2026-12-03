package com.motoshop.dto;

import com.motoshop.model.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Tom tat mot don hang trong danh sach lich su don hang.
 */
public record OrderSummaryDto(
        Long id,
        OrderStatus status,
        String statusLabel,
        BigDecimal totalPrice,
        BigDecimal depositAmount,
        String paymentMethodLabel,
        LocalDateTime createdAt,
        int totalVehicles,
        String primaryVehicleName
) {
}
