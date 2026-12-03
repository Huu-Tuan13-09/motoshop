package com.motoshop.pattern.structural.adapter;

import java.math.BigDecimal;

/**
 * Yeu cau thanh toan chuan hoa truyen vao {@link PaymentGateway}.
 */
public record PaymentRequest(
        Long orderId,
        BigDecimal amount,
        String customerEmail,
        String description
) {
}
