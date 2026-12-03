package com.motoshop.dto;

import com.motoshop.model.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Dong du lieu don hang trong man hinh xu ly don cua Staff/Admin.
 */
public record AdminOrderRowDto(
        Long id,
        String customerName,
        String customerEmail,
        OrderStatus status,
        String statusLabel,
        BigDecimal totalPrice,
        BigDecimal depositAmount,
        String paymentMethodLabel,
        LocalDateTime createdAt,
        int totalVehicles,
        String primaryVehicleName,
        boolean canConfirm,
        boolean canDeposit,
        boolean canMarkReady,
        boolean canDeliver,
        boolean canCancel
) {
}
