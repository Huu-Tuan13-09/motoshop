package com.motoshop.pattern.behavioral.chain;

import com.motoshop.exception.OrderValidationException;

/**
 * <h3>Design Pattern: Chain of Responsibility (Behavioral)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Trước khi cho phép đặt xe, hệ thống cần kiểm tra nhiều điều kiện
 * độc lập theo thứ tự: thông tin khách hàng → tồn kho → mã khuyến mãi → số tiền đặt cọc →
 * phương thức thanh toán. Tách từng bước thành mắt xích giúp dễ thêm/bớt/đổi thứ tự
 * và dừng ngay tại lỗi đầu tiên.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code OrderValidationHandler}: Handler trừu tượng giữ liên kết {@code next},
 *   gọi {@link #doValidate(OrderValidationContext)} rồi chuyển tiếp nếu hợp lệ.</li>
 *   <li>{@link CustomerInfoValidator}, {@link StockValidator}, {@link PromotionValidator},
 *   {@link DepositAmountValidator}, {@link PaymentMethodValidator}: ConcreteHandler thực hiện từng bước kiểm tra.</li>
 *   <li>{@link OrderValidationChainFactory}: Lắp ráp chuỗi kiểm tra mặc định.</li>
 * </ul>
 */
public abstract class OrderValidationHandler {

    private OrderValidationHandler next;

    public OrderValidationHandler setNext(OrderValidationHandler next) {
        this.next = next;
        return next;
    }

    public final void handle(OrderValidationContext context) {
        if (context == null) {
            throw new OrderValidationException("Dữ liệu kiểm tra đơn hàng không hợp lệ.");
        }
        doValidate(context);
        if (next != null) {
            next.handle(context);
        }
    }

    protected abstract void doValidate(OrderValidationContext context);
}
