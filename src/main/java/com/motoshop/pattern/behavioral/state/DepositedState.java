package com.motoshop.pattern.behavioral.state;

import com.motoshop.model.enums.OrderStatus;

/**
 * Trang thai da dat coc (DEPOSITED): co the chuyen san sang giao hoac huy (kem hoan coc).
 */
public class DepositedState extends AbstractOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.DEPOSITED;
    }

    @Override
    public OrderState markReady() {
        return new ReadyState();
    }

    @Override
    public OrderState cancel() {
        return new CancelledState();
    }
}
