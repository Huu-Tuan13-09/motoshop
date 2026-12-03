package com.motoshop.dto;

import com.motoshop.model.enums.PaymentMethod;
import java.math.BigDecimal;
import java.util.List;

/**
 * Yeu cau dat hang gui vao {@link com.motoshop.pattern.structural.facade.CheckoutFacade}.
 */
public record CheckoutRequest(
        String customerEmail,
        List<CartItemLine> items,
        String province,
        List<Long> accessoryIds,
        Long insuranceId,
        String promotionCode,
        boolean payFull,
        BigDecimal customDepositAmount,
        PaymentMethod paymentMethod
) {
    public record CartItemLine(Long variantId, int quantity) {
    }
}
