package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;

public record PaymentResult(
        boolean success,
        PaymentMethod gateway,
        PaymentStatus status,
        String transactionRef,
        String providerOrderId,
        String paymentUrl,
        String message
) {
    public PaymentResult(boolean success, PaymentMethod gateway, String transactionRef, String message) {
        this(success, gateway, success ? PaymentStatus.SUCCESS : PaymentStatus.FAILED, transactionRef, transactionRef, null, message);
    }
}
