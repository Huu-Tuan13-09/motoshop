package com.motoshop.pattern.structural.adapter;

import com.motoshop.model.enums.PaymentMethod;

import java.math.BigDecimal;

public record WebhookVerificationResult(
        boolean signatureValid,
        boolean paymentSucceeded,
        PaymentMethod gateway,
        String eventKey,
        String transactionRef,
        String providerOrderId,
        BigDecimal amount,
        String message,
        String ackBody
) {
}
