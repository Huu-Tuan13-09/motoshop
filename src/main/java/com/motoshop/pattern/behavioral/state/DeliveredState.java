package com.motoshop.pattern.behavioral.state;

import com.motoshop.model.enums.OrderStatus;

/**
 * Trang thai ket thuc: da giao xe (DELIVERED).
 */
public class DeliveredState extends AbstractOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.DELIVERED;
    }
}
