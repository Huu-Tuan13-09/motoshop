package com.motoshop.dto;

import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * Chi tiet day du cua mot don hang dung cho trang theo doi don.
 */
public record OrderDetailDto(
        Long id,
        OrderStatus status,
        String statusLabel,
        String customerName,
        String customerEmail,
        String customerPhone,
        String province,
        BigDecimal totalPrice,
        BigDecimal depositAmount,
        String paymentMethodLabel,
        String promotionCode,
        String insuranceName,
        LocalDateTime createdAt,
        boolean cancellableByCustomer,
        List<OrderItemView> items,
        List<AccessoryView> accessories,
        List<PaymentView> payments,
        List<HistoryView> histories
) {
    public record OrderItemView(
            String vehicleName,
            String colorName,
            String sku,
            int quantity,
            BigDecimal unitPrice,
            BigDecimal lineTotal
    ) {
    }

    public record AccessoryView(String name, BigDecimal price) {
    }

    public record PaymentView(
            String gatewayLabel,
            BigDecimal amount,
            PaymentStatus status,
            String transactionRef
    ) {
    }

    public record HistoryView(
            String fromStatusLabel,
            String toStatusLabel,
            String changedBy,
            LocalDateTime changedAt
    ) {
    }
}
