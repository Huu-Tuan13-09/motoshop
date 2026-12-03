package com.motoshop.pattern.behavioral.state;

import com.motoshop.exception.IllegalStateTransitionException;

/**
 * Lop co so cho cac ConcreteState, mac dinh tu choi moi chuyen trang thai khong duoc phep.
 */
abstract class AbstractOrderState implements OrderState {

    protected IllegalStateTransitionException invalid(String action) {
        return new IllegalStateTransitionException(
                "Không thể thực hiện '" + action + "' khi đơn hàng đang ở trạng thái " + getStatus().getDisplayName() + ".");
    }

    @Override
    public OrderState confirm() {
        throw invalid("xác nhận đơn");
    }

    @Override
    public OrderState deposit() {
        throw invalid("xác nhận đặt cọc");
    }

    @Override
    public OrderState markReady() {
        throw invalid("chuẩn bị giao xe");
    }

    @Override
    public OrderState deliver() {
        throw invalid("giao xe");
    }

    @Override
    public OrderState cancel() {
        throw invalid("hủy đơn");
    }
}
