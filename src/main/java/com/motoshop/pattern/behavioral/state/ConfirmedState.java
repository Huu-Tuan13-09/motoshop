package com.motoshop.pattern.behavioral.state;

import com.motoshop.model.enums.OrderStatus;

/**
 * Trang thai da xac nhan (CONFIRMED): co the ghi nhan dat coc hoac huy.
 */
public class ConfirmedState extends AbstractOrderState {

    @Override
    public OrderStatus getStatus() {
        return OrderStatus.CONFIRMED;
    }

    @Override
    public OrderState deposit() {
        return new DepositedState();
    }

    @Override
    public OrderState cancel() {
        return new CancelledState();
    }
}
