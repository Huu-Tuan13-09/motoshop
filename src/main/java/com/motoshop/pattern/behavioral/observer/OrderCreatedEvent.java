package com.motoshop.pattern.behavioral.observer;

import java.math.BigDecimal;

/**
 * Su kien nghiep vu phat ra khi mot don hang moi duoc tao thanh cong.
 * (Cac Observer listener se duoc bo sung o Giai doan 6).
 */
public record OrderCreatedEvent(
        Long orderId,
        Long customerId,
        String customerEmail,
        BigDecimal totalPrice,
        BigDecimal depositAmount
) {
}
