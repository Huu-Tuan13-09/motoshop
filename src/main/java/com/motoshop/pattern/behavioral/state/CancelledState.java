package com.motoshop.pattern.behavioral.state;

import com.motoshop.model.enums.OrderStatus;

/**
 * Trang thai ket thuc: da huy don (CANCELLED).
 */
public class CancelledState extends AbstractOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CANCELLED;
    }
}
