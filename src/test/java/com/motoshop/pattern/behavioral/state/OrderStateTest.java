package com.motoshop.pattern.behavioral.state;

import com.motoshop.exception.IllegalStateTransitionException;
import com.motoshop.model.enums.OrderStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit test cho pattern State ({@link OrderState}, {@link OrderStateFactory})
 * duyet toan bo bang chuyen trang thai hop le va bat hop le.
 */
class OrderStateTest {

    @Test
    void happyPathLifecycleTransitionsThroughAllStates() {
        OrderState state = OrderStateFactory.fromStatus(OrderStatus.PENDING);
        assertEquals(OrderStatus.PENDING, state.getStatus());

        state = state.confirm();
        assertEquals(OrderStatus.CONFIRMED, state.getStatus());

        state = state.deposit();
        assertEquals(OrderStatus.DEPOSITED, state.getStatus());

        state = state.markReady();
        assertEquals(OrderStatus.READY, state.getStatus());

        state = state.deliver();
        assertEquals(OrderStatus.DELIVERED, state.getStatus());
    }

    @Test
    void cancelAllowedFromPendingConfirmedDepositedOnly() {
        assertEquals(OrderStatus.CANCELLED, new PendingState().cancel().getStatus());
        assertEquals(OrderStatus.CANCELLED, new ConfirmedState().cancel().getStatus());
        assertEquals(OrderStatus.CANCELLED, new DepositedState().cancel().getStatus());

        assertThrows(IllegalStateTransitionException.class, () -> new ReadyState().cancel());
        assertThrows(IllegalStateTransitionException.class, () -> new DeliveredState().cancel());
        assertThrows(IllegalStateTransitionException.class, () -> new CancelledState().cancel());
    }

    @Test
    void allIllegalTransitionsThrowException() {
        OrderState pending = new PendingState();
        assertThrows(IllegalStateTransitionException.class, pending::deposit);
        assertThrows(IllegalStateTransitionException.class, pending::markReady);
        assertThrows(IllegalStateTransitionException.class, pending::deliver);

        OrderState confirmed = new ConfirmedState();
        assertThrows(IllegalStateTransitionException.class, confirmed::confirm);
        assertThrows(IllegalStateTransitionException.class, confirmed::markReady);
        assertThrows(IllegalStateTransitionException.class, confirmed::deliver);

        OrderState deposited = new DepositedState();
        assertThrows(IllegalStateTransitionException.class, deposited::confirm);
        assertThrows(IllegalStateTransitionException.class, deposited::deposit);
        assertThrows(IllegalStateTransitionException.class, deposited::deliver);

        OrderState ready = new ReadyState();
        assertThrows(IllegalStateTransitionException.class, ready::confirm);
        assertThrows(IllegalStateTransitionException.class, ready::deposit);
        assertThrows(IllegalStateTransitionException.class, ready::markReady);

        OrderState delivered = new DeliveredState();
        assertThrows(IllegalStateTransitionException.class, delivered::confirm);
        assertThrows(IllegalStateTransitionException.class, delivered::deposit);
        assertThrows(IllegalStateTransitionException.class, delivered::markReady);
        assertThrows(IllegalStateTransitionException.class, delivered::deliver);

        OrderState cancelled = new CancelledState();
        assertThrows(IllegalStateTransitionException.class, cancelled::confirm);
        assertThrows(IllegalStateTransitionException.class, cancelled::deposit);
        assertThrows(IllegalStateTransitionException.class, cancelled::markReady);
        assertThrows(IllegalStateTransitionException.class, cancelled::deliver);

        assertThrows(IllegalArgumentException.class, () -> OrderStateFactory.fromStatus(null));
    }
}
