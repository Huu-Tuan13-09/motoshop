package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;

/**
 * Ket qua thanh toan / hoan tien chuan hoa tra ve tu {@link PaymentGateway}.
 */
public record PaymentResult(
        boolean success,
        PaymentMethod gateway,
        String transactionRef,
        String message
) {
}
