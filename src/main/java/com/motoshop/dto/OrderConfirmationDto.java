package com.motoshop.dto;

import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
import com.motoshop.model.enums.PaymentStatus;
import java.math.BigDecimal;

/**
 * Ket qua tra ve sau khi dat hang thanh cong qua CheckoutFacade.
 */
public record OrderConfirmationDto(
        Long orderId,
        OrderStatus status,
        BigDecimal totalPrice,
        BigDecimal depositAmount,
        PaymentMethod paymentMethod,
        PaymentStatus paymentStatus,
        String transactionRef,
        String paymentUrl,
        String message
) {
    public OrderConfirmationDto(Long orderId,
                                OrderStatus status,
                                BigDecimal totalPrice,
                                BigDecimal depositAmount,
                                PaymentMethod paymentMethod,
                                String transactionRef,
                                String message) {
        this(orderId, status, totalPrice, depositAmount, paymentMethod, PaymentStatus.PENDING, transactionRef, null, message);
    }
}
