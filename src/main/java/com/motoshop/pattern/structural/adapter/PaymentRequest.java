package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;

import java.math.BigDecimal;

public record PaymentRequest(
        Long orderId,
        BigDecimal amount,
        String customerEmail,
        String description,
        String clientIp,
        String idempotencyKey
) {
    public PaymentRequest(Long orderId, BigDecimal amount, String customerEmail, String description) {
        this(orderId, amount, customerEmail, description, "127.0.0.1", null);
    }
}
