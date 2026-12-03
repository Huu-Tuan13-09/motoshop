package com.motoshop.pattern.behavioral.state;

import com.motoshop.model.enums.OrderStatus;

/**
 * Trang thai san sang giao xe (READY): chi duoc phep giao xe.
 */
public class ReadyState extends AbstractOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.READY;
    }

    @Override
    public OrderState deliver() {
        return new DeliveredState();
    }
}
