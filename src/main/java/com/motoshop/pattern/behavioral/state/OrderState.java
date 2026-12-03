package com.motoshop.pattern.behavioral.state;

import com.motoshop.model.enums.OrderStatus;

/**
 * <h3>Design Pattern: State (Behavioral)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Đơn hàng trải qua vòng đời nhiều bước
 * ({@code PENDING → CONFIRMED → DEPOSITED → READY → DELIVERED}, hoặc {@code CANCELLED} ở một số bước).
 * Nếu dùng chuỗi {@code if/else} theo enum trạng thái trong Service sẽ dài dòng, dễ sót nhánh.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code OrderState}: State interface định nghĩa các hành vi chuyển trạng thái.</li>
 *   <li>{@link PendingState}, {@link ConfirmedState}, {@link DepositedState},
 *   {@link ReadyState}, {@link DeliveredState}, {@link CancelledState}: ConcreteState cài đặt
 *   quy tắc chuyển hợp lệ của từng trạng thái và ném {@link com.motoshop.exception.IllegalStateTransitionException}
 *   nếu chuyển trái phép.</li>
 *   <li>{@link OrderStateFactory}: Ánh xạ từ {@link OrderStatus} sang đối tượng {@code OrderState}.</li>
 * </ul>
 */
public interface OrderState {

    OrderStatus getStatus();

    OrderState confirm();

    OrderState deposit();

    OrderState markReady();

    OrderState deliver();

    OrderState cancel();
}
