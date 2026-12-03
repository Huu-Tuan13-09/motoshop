package com.motoshop.pattern.behavioral.state;

import com.motoshop.model.enums.OrderStatus;

/**
 * Trang thai cho xac nhan (PENDING): co the xac nhan hoac huy.
 */
public class PendingState extends AbstractOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.PENDING;
    }

    @Override
    public OrderState confirm() {
        return new ConfirmedState();
    }

    @Override
    public OrderState cancel() {
        return new CancelledState();
    }
}
