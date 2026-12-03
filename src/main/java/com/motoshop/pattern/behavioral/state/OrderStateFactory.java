package com.motoshop.pattern.behavioral.state;

import com.motoshop.model.enums.OrderStatus;
import java.util.EnumMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Anh xa tu {@link OrderStatus} trong CSDL sang doi tuong {@link OrderState}.
 */
public final class OrderStateFactory {

    private static final Map<OrderStatus, Supplier<OrderState>> STATE_MAP = new EnumMap<>(OrderStatus.class);

    static {
        STATE_MAP.put(OrderStatus.PENDING, PendingState::new);
        STATE_MAP.put(OrderStatus.CONFIRMED, ConfirmedState::new);
        STATE_MAP.put(OrderStatus.DEPOSITED, DepositedState::new);
        STATE_MAP.put(OrderStatus.READY, ReadyState::new);
        STATE_MAP.put(OrderStatus.DELIVERED, DeliveredState::new);
        STATE_MAP.put(OrderStatus.CANCELLED, CancelledState::new);
    }

    private OrderStateFactory() {
    }

    public static OrderState fromStatus(OrderStatus status) {
        if (status == null || !STATE_MAP.containsKey(status)) {
            throw new IllegalArgumentException("Trạng thái đơn hàng không hợp lệ: " + status);
        }
        return STATE_MAP.get(status).get();
    }
}
