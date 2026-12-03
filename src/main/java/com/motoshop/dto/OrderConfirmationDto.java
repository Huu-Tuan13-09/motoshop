package com.motoshop.dto;

import com.motoshop.model.enums.OrderStatus;
import com.motoshop.model.enums.PaymentMethod;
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
        String transactionRef,
        String message
) {
}
